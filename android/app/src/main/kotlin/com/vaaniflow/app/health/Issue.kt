package com.vaaniflow.app.health

import com.vaaniflow.app.shell.ShellLauncher

/** Everything that can stop the AI from taking calls, most serious first. */
enum class IssueKind(val notificationId: Int) {
    UNSUPPORTED(7301),
    NOTIFICATIONS_OFF(7302),
    NOT_CONNECTED(7303),
    LICENCE(7304),
    OFFLINE(7305),
    PERMISSIONS(7306),
    AUDIO_SETUP(7307),
    DEV_OPTIONS_OFF(7313),
    AUDIO_NEEDS_WIFI(7308),
    WIRELESS_DEBUGGING_OFF(7314),
    AUDIO_STOPPED(7309),
    CALLS_ACCESS(7310),
    SETTINGS_PERMISSION(7315),
    BATTERY(7311),
    OVERLAY(7312),
}

/** One problem, with plain steps to fix it and the button that takes the user to the fix. */
data class Issue(
    val kind: IssueKind,
    val title: String,
    val summary: String,
    val steps: List<String>,
    val fixLabel: String,
)

/**
 * The texts for each problem, shown in the notification and in the AI tab. Written for clinic
 * staff, not technicians: simple Hinglish, what is wrong, what happens meanwhile, and taps to do.
 */
internal object Issues {
    val unsupported = Issue(
        IssueKind.UNSUPPORTED, "Ye phone AI ke liye purana hai", "AI ko calls uthane ke liye Android 12 ya naya phone chahiye.",
        listOf("Business SIM ko Android 12 ya naye phone mein daalein.", "Us phone mein VaaniFlow install karke QR dobara scan karein."),
        "OK",
    )
    val notificationsOff = Issue(
        IssueKind.NOTIFICATIONS_OFF, "VaaniFlow ki notifications band hain", "Inke bina app aapko problem aur setup code nahi bata sakta.",
        listOf("Settings kholo dabayein.", "VaaniFlow ki notifications on karein.", "Wapas VaaniFlow mein aayein."),
        "Settings kholo",
    )
    val notConnected = Issue(
        IssueKind.NOT_CONNECTED, "Phone server se juda nahi hai", "Jab tak ye nahi judta, AI calls nahi uthayega.",
        listOf(
            "Computer pe dashboard kholein → Phones → Show pairing code.",
            "Yahan Scan QR dabayein aur camera code ki taraf karein.",
            "AI tab mein Connected likha aane tak rukein.",
        ),
        "Scan QR",
    )
    fun licence(message: String?) = Issue(
        IssueKind.LICENCE, "Licence band hai", message ?: "Is licence pe AI calls nahi uthata.",
        listOf("Apne VaaniFlow provider se baat karein.", "Uske baad Dobara check dabayein."),
        "Dobara check",
    )
    val offline = Issue(
        IssueKind.OFFLINE, "Server se connection nahi hai", "Jab tak connection wapas nahi aata, calls normal bajengi.",
        listOf(
            "Check karein ki mobile data ya Wi-Fi on hai aur internet chal raha hai (koi website kholke dekhein).",
            "Reconnect dabayein.",
            "1 minute baad bhi na jude to server chal raha hai ya nahi dekhein, ya dashboard se QR dobara scan karein.",
        ),
        "Reconnect",
    )
    val permissions = Issue(
        IssueKind.PERMISSIONS, "VaaniFlow ko permission chahiye", "Calls dekhne aur saved contacts pehchanne ke liye.",
        listOf(
            "Allow dabayein.",
            "Phone, contacts, call history aur notifications sab ko Allow karein.",
            "Na pooche to: Settings → Apps → VaaniFlow → Permissions, har ek Allow karein.",
        ),
        "Allow",
    )

    /** [again]: it was paired before and the phone forgot it (reset, update, 7-day timeout). */
    fun audioSetup(again: Boolean) = Issue(
        IssueKind.AUDIO_SETUP,
        if (again) "Pairing toot gayi: ek baar dobara pair karein" else "AI awaaz ka setup baaki hai",
        if (again) "Phone ne VaaniFlow ki pairing bhula di. Calls normal bajengi jab tak dobara pair nahi hota." else "Ek baar ka kaam, Wi-Fi pe. Iske baad AI calls pe baat kar payega.",
        listOf(
            "Phone ko Wi-Fi se jodein (hotspot bhi chalega).",
            "Set up dabayein. Wireless debugging on karein, phir \"Pair device with pairing code\" dabayein.",
            "Upar se jo VaaniFlow notification aaye, usme 6 number ka code likhein.",
        ),
        "Set up",
    )

    val devOptionsOff = Issue(
        IssueKind.DEV_OPTIONS_OFF, "Developer options band ho gaye", "AI ki awaaz inke bina nahi chalti. Calls abhi normal bajengi.",
        listOf(
            "Settings kholo dabayein (About phone khulega).",
            "\"Build number\" pe 7 baar tap karein (Oppo/Realme: Version ke andar milega). Phone ka lock code maange to daalein.",
            "Wapas VaaniFlow kholein. Baaki app khud theek kar lega.",
        ),
        "Settings kholo",
    )

    /** [autoTry]: the app can try without Wi-Fi by itself (has the settings permission). */
    fun audioNeedsWifi(autoTry: Boolean) = Issue(
        IssueKind.AUDIO_NEEDS_WIFI, "AI ruka hai: ek baar Wi-Fi se jodein",
        "Phone restart hua (ya debugging band hui), isliye AI ki awaaz band hai. Calls normal bajengi." +
            if (autoTry) " App bina Wi-Fi ke bhi khud koshish kar raha hai." else "",
        listOf(
            "Wi-Fi kholo dabayein aur kisi bhi Wi-Fi se jodein. Doosre phone ka hotspot bhi chalega, internet zaroori nahi.",
            "Bas 1-2 minute rukein. VaaniFlow khud chalu ho jayega aur ye message hat jayega.",
            "\"Theek ho gaya\" message aane ke baad Wi-Fi band kar sakte hain. Mobile data pe chalta rahega.",
        ),
        "Wi-Fi kholo",
    )

    val wirelessDebuggingOff = Issue(
        IssueKind.WIRELESS_DEBUGGING_OFF, "Wireless debugging band hai", "Wi-Fi juda hai, par Wireless debugging off hai. Isliye AI ki awaaz chalu nahi ho rahi.",
        listOf(
            "Kholo dabayein (Developer options khulega).",
            "\"Wireless debugging\" dhoondhein aur on karein. \"Allow\" pooche to Allow karein.",
            "Wapas aayein. VaaniFlow khud chalu ho jayega.",
        ),
        "Kholo",
    )

    fun audioStopped(reason: String?) = Issue(
        IssueKind.AUDIO_STOPPED, "AI ki awaaz band hai",
        (reason?.let { "Kaaran: ${ShellLauncher.friendly(it)}. " } ?: "") + "App khud dobara koshish kar raha hai. Calls tab tak normal bajengi.",
        listOf(
            "Theek karo dabayein.",
            "Na ho to: Developer options mein Wireless debugging off karke on karein, phir Theek karo dabayein.",
            "Fir bhi na ho: AI tab mein Set up dabakar dobara pair karein.",
        ),
        "Theek karo",
    )
    val callsAccess = Issue(
        IssueKind.CALLS_ACCESS, "VaaniFlow calls nahi dekh pa raha", "Android ne calls ki access nahi di, isliye AI call nahi utha sakta.",
        listOf(
            "Theek karo dabayein. App khud access le lega.",
            "1 minute baad bhi dikhe to Wi-Fi se jodkar dobara dabayein.",
        ),
        "Theek karo",
    )

    /**
     * The phone refused the permission the app uses to repair itself (turn Wireless debugging
     * back on, work after a restart without Wi-Fi). Oppo/Realme/OnePlus and Xiaomi need a switch.
     */
    fun settingsPermission() = Issue(
        IssueKind.SETTINGS_PERMISSION, "Ek setting on karein taaki app khud theek ho sake",
        "Abhi AI chal sakta hai, par phone restart ke baad app khud chalu nahi ho payega.",
        when {
            ShellLauncher.isColorOs() -> listOf(
                "Kholo dabayein (Developer options khulega).",
                "Neeche \"Disable permission monitoring\" dhoondhein aur on karein (Oppo account login maange to kar lein).",
                "Wapas VaaniFlow kholein. App 1-2 minute mein khud baaki kar lega.",
            )
            ShellLauncher.isXiaomi() -> listOf(
                "Kholo dabayein (Developer options khulega).",
                "\"USB debugging (Security settings)\" on karein (Mi account aur SIM maang sakta hai).",
                "Wapas VaaniFlow kholein. App 1-2 minute mein khud baaki kar lega.",
            )
            else -> listOf(
                "Wi-Fi se jodein.",
                "Theek karo dabayein. App khud permission le lega.",
            )
        },
        if (ShellLauncher.isColorOs() || ShellLauncher.isXiaomi()) "Kholo" else "Theek karo",
    )
    val battery = Issue(
        IssueKind.BATTERY, "VaaniFlow ko background mein chalne dein", "Warna Android app band kar deta hai aur AI calls miss karta hai.",
        listOf("Allow dabayein aur Allow / Unrestricted chunein.", "Vivo, Oppo, Xiaomi pe Autostart / Background running bhi on karein."),
        "Allow",
    )
    val overlay = Issue(
        IssueKind.OVERLAY, "\"Give to AI\" button on karein", "Call screen ke upar wale button ke liye \"Display over other apps\" chahiye.",
        listOf("Allow dabayein.", "VaaniFlow pe \"Allow display over other apps\" on karein.", "Tab tak call notification mein Give to AI use karein."),
        "Allow",
    )
}
