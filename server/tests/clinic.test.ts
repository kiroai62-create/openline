import { mkdtempSync } from "node:fs";
import { tmpdir } from "node:os";
import path from "node:path";
import request from "supertest";
import { describe, expect, it } from "vitest";
import { buildInstructions } from "../src/agent/gemini-call-agent.js";
import { THIRTY_TWO_TEETH } from "../src/clinic.js";
import { createGatewayServer } from "../src/server.js";
import { systemPrompt } from "../src/whatsapp/prompt.js";

const API_KEY = "test-api-key";
const root = { "x-api-key": API_KEY };

describe("32 Teeth Hospital deployment", () => {
  it("knows the clinic on calls and on WhatsApp from the first start", async () => {
    const gateway = createGatewayServer({ apiKey: API_KEY, clinic: THIRTY_TWO_TEETH });
    const http = gateway.httpServer;

    const agent = (await request(http).get("/v1/agent").set(root).expect(200)).body.settings;
    expect(agent).toMatchObject({ mode: "receptionist", autoAnswer: true, businessName: "32 Teeth Hospital", bookingUrl: "https://wa.me/918789354445", voice: "Kore" });
    expect(agent.about).toContain("1st Floor, Prakash Medical, Daudnagar");
    expect(agent.about).toContain("Dr. Pranav Siingh");
    expect(agent.about).toContain("Dr. Alka Singh");

    const callPrompt = buildInstructions({ mode: "receptionist", businessName: agent.businessName, ownerName: agent.ownerName, about: agent.about, sendBookingLink: true });
    expect(callPrompt).toContain("receptionist of 32 Teeth Hospital");
    expect(callPrompt).toContain("root canal");
    expect(callPrompt).not.toContain("TODO");

    const wa = gateway.whatsapp.settings("default");
    expect(wa.instructions).toContain("Never quote any price");
    expect(wa.quickReplies.length).toBeGreaterThan(0);
    const waPrompt = systemPrompt({ name: agent.businessName, about: agent.about, bookingUrl: agent.bookingUrl, instructions: wa.instructions }, { id: "c", jid: "j", phone: "919812345678" } as never);
    expect(waPrompt).toContain("WhatsApp assistant of 32 Teeth Hospital");
    expect(waPrompt).toContain("+91 87893 54445");

    const settings = (await request(http).get("/v1/settings").set(root).expect(200)).body.settings;
    expect(settings.brandName).toBe("32 Teeth Hospital");
    expect(settings.whatsappMessage).toContain("{link}");
  });

  it("runs without the SaaS: no customers, plans, billing or licences", async () => {
    const { httpServer: http } = createGatewayServer({ apiKey: API_KEY, clinic: THIRTY_TWO_TEETH });
    expect((await request(http).get("/v1/server").set(root)).body).toMatchObject({ saas: false, brandName: "32 Teeth Hospital" });
    expect((await request(http).get("/v1/customers").set(root)).status).toBe(404);
    expect((await request(http).get("/v1/plans").set(root)).status).toBe(404);
    expect((await request(http).get("/v1/pricing")).body.plans).toEqual([]);
    expect((await request(http).post("/v1/license/activate").send({ key: "OL-OLD-KEY-1234" })).body).toMatchObject({ valid: true });
    const home = await request(http).get("/");
    expect(home.status).toBe(302);
    expect(home.headers.location).toBe("/console");
    expect((await request(http).get("/console")).status).toBe(200);
    expect((await request(http).get("/health")).body.ok).toBe(true);
  });

  it("keeps what the clinic edits in the console across restarts", async () => {
    const dataDir = mkdtempSync(path.join(tmpdir(), "clinic-db-"));
    const first = createGatewayServer({ apiKey: API_KEY, dataDir, clinic: THIRTY_TWO_TEETH });
    await request(first.httpServer).put("/v1/agent").set(root).send({ about: "Open 10 am to 8 pm." }).expect(200);
    first.whatsapp.updateSettings("default", { instructions: "Reply in Hindi." });

    const second = createGatewayServer({ apiKey: API_KEY, dataDir, clinic: THIRTY_TWO_TEETH });
    expect(second.agents.settings.about).toBe("Open 10 am to 8 pm.");
    expect(second.agents.settings.businessName).toBe("32 Teeth Hospital");
    expect(second.whatsapp.settings("default").instructions).toBe("Reply in Hindi.");
  });
});
