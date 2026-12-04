# 32 Teeth Hospital backend: Bot-Hosting.net par deploy

Ye server sirf **32 Teeth Hospital** ke liye hai. SaaS (customers, plans, Razorpay billing,
licence) band hai. Pehli baar start hote hi AI ko clinic ki saari jaankari mil jaati hai
(address, doctors, treatments, booking, fees ka rule, emergency), calls aur WhatsApp dono ke liye.
Aapko sirf AI key daalni hai.

Clinic ki jaankari code mein yahan hai: [`server/src/clinic.ts`](server/src/clinic.ts). Console
mein **Live calls → Everything the receptionist should know** se bhi badal sakte hain; console ki
edit restart ke baad bhi rehti hai.

---

## 1. Server banana

1. bot-hosting.net panel mein **Node.js** server banayein.
2. **Startup** tab:
   - Docker image / Node version: **Node.js 22 ya 24** (22.13 se naya hona chahiye).
   - Startup file (`JS_FILE` / main file): **`index.js`**
   - Agar Git repo ka option hai: `https://github.com/kiroai62-create/openline.git`, branch `main`.
     Isse "Reinstall/Pull" se naya code aa jaayega.
3. Git option na ho to GitHub se repo ka ZIP download karke **Files** mein upload aur unzip karein.
   Files root mein hon (`index.js` aur `package.json` seedhe `/home/container` mein, kisi
   sub-folder mein nahi). `node_modules` upload mat karein.

Panel start pe khud `npm install` chalata hai (root ka `package.json`). Koi build step nahi hai:
`index.js` TypeScript server ko seedha chalata hai.

## 2. Settings (.env)

Files mein `.env.example` ko copy karke `.env` naam dein aur bharein:

```ini
GEMINI_API_KEY=AIza...            # https://aistudio.google.com/apikey
HTTP_GATEWAY_API_KEY=koi-lamba-random-secret   # optional
PUBLIC_URL=https://<aapka-subdomain>          # optional, step 3 ke baad
```

`HTTP_GATEWAY_API_KEY` na daalein to pehle start pe server khud ek key banata hai, console log mein
ek baar dikhata hai aur `data/api-key.txt` mein save karta hai.

Port mat daalein: panel `SERVER_PORT` deta hai aur server wahi use karta hai.

## 3. HTTPS address

Panel mein **Network / Subdomain** se free subdomain chalu karein (jaise
`32teeth.apps.bot-hosting.cloud`). Server `0.0.0.0` aur `SERVER_PORT` pe sunta hai, isliye wahi
address kaam karega. Wahi address `.env` ke `PUBLIC_URL` mein daalkar restart karein.

## 4. Start aur check

**Start** dabayein. Console log mein ye dikhna chahiye:

```
32 Teeth Hospital server listening on http://0.0.0.0:<port>
AI assistant ready (...)
```

`AI assistant off until an AI key is set` dikhe to Gemini key nahi mili: `.env` check karein ya
console mein **AI providers** se key daalein.

Browser se check karein:

| Address | Kya aana chahiye |
|---|---|
| `https://<address>/health` | `{"ok":true,...}` |
| `https://<address>/` | Console ka login page |

API key se check (terminal ya Postman):

```bash
curl -H "x-api-key: <API_KEY>" https://<address>/v1/agent
# settings.businessName = "32 Teeth Hospital", about mein clinic ki jaankari

curl -X POST -H "x-api-key: <API_KEY>" https://<address>/v1/ai/providers/<id>/test
# AI key kaam kar rahi hai ya nahi (id console ke AI providers page pe hai)
```

## 5. Console account

`https://<address>/console` kholein → pehla account banayein (email + password). **Setup key**
maange to `HTTP_GATEWAY_API_KEY` (ya `data/api-key.txt` wali key) daalein. Iske baad sab console se:

- **Dashboard:** period chuno (aaj, 7/30/90 din, 12 mahine), sab numbers us period ke:
  - Calls: total, answered, missed, AI ne li, booking link, staff ke liye message, unique callers,
    talk time, har din ka chart, busiest hours
  - WhatsApp: messages aaye, kitne patients ne likha, AI replies, staff replies, AI ka average
    reply time, staff ke intezaar mein, fail hue messages, har din ka chart
  - **What patients asked about:** root canal, implant, braces, extraction, cosmetic, filling,
    check-up, dard, fees, timing/location, appointment. Calls aur WhatsApp alag-alag. Label AI
    lagata hai (har call/chat pe thode tokens); "Use AI" band karo to sirf keywords (free).
    Call khatam hone ya chat 20 minute shaant rehne ke baad 5 minute ke andar label lagta hai,
    ya "Update now" dabao.
  - **Calls list:** saari calls, 50 per page, number / naam / baat ke shabd se search, filter
    (missed, AI, link sent, message...). Click karo to transcript aur details.
  - **Calls CSV / WhatsApp CSV:** period ki har call (transcript aur topics ke saath) aur har
    WhatsApp message Excel mein. Hindi sahi dikhti hai.
- **Patients:** har patient ek jagah (number ke last 10 digit se calls aur WhatsApp jude): naam,
  calls, missed, messages, topics, last contact. Patient kholo to poori history din-wise:
  calls (transcript ke saath), staff ke liye message, aur har WhatsApp message.
- **Live calls:** receptionist ki jaankari, voice, auto-answer
- **WhatsApp:** clinic ka number QR se link karein (WhatsApp → Linked devices). AI khud reply
  karta hai, inbox mein saari chats, staff reply kare to us chat mein AI ruk jaata hai. Booking
  link bhi calls ke baad isi number se jaata hai.
- **Phones:** Android app ko QR se pair karein (calls ke liye)
- **AI providers:** Gemini aur backup keys (Groq, Cloudflare, OpenRouter...), Test button
- **Settings:** booking message, country code, webhook

WhatsApp API se message bhejna:

```bash
curl -X POST https://<address>/v1/whatsapp/send \
  -H "x-api-key: <API_KEY>" -H "content-type: application/json" \
  -d '{"to":"9876543210","text":"Namaste! Aapka appointment kal 11 baje confirm hai."}'
```

## 6. Clinic se confirm karke bharni wali baatein

Ye jaankari abhi kahin likhi nahi thi, isliye AI inke liye "WhatsApp pe confirm karein" bolta hai.
Clinic se poochkar console (**Live calls → Everything the receptionist should know**) mein jodein:

- Khulne aur band hone ka exact time, lunch break, Sunday/holiday timing
- Kaun doctor kis din aur kis time milte hain
- Check-up / consultation fee (agar phone pe batana theek ho)
- Bina appointment (walk-in) dekhte hain ya nahi

## Dhyan dein

- **Data** `data/` folder mein hai (SQLite: calls, chats, settings, WhatsApp login). Isko delete
  mat karein; reinstall se pehle iska backup le lein.
- **Phone app** server se WebSocket (`wss://<address>/v1/device-channel`) se judta hai. Bot-Hosting
  ka subdomain WebSocket chalaata hai ya nahi, ye yahan test nahi hua. Phone pair hone ke baad
  "Connected" na dikhe to panel support se WebSocket ke baare mein poochein. WhatsApp automation
  aur API iske bina bhi chalti hain.
- **RAM:** WhatsApp (Baileys) + server ko lagbhag 200-300 MB chahiye. Panel mein memory dekh lein.
- Baileys WhatsApp ki official API nahi hai; bahut zyada messages se number block ho sakta hai.
- SaaS wapas chahiye ho to `.env` mein `SAAS_MODE=true` (code abhi bhi repo mein hai, bas band hai).
