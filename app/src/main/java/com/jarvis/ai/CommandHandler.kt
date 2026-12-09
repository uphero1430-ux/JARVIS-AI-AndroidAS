package com.jarvis.ai

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

object CommandHandler {

    private val aliases = mapOf(
        "whatsapp" to "com.whatsapp",
        "व्हाट्सएप" to "com.whatsapp",
        "व्हाट्सऐप" to "com.whatsapp",
        "youtube" to "com.google.android.youtube",
        "यूट्यूब" to "com.google.android.youtube",
        "camera" to "camera",
        "कैमरा" to "camera",
        "chrome" to "com.android.chrome",
        "क्रोम" to "com.android.chrome",
        "instagram" to "com.instagram.android",
        "इंस्टाग्राम" to "com.instagram.android",
        "gmail" to "com.google.android.gm",
        "जीमेल" to "com.google.android.gm",
        "maps" to "com.google.android.apps.maps",
        "मैप्स" to "com.google.android.apps.maps",
        "phonepe" to "com.phonepe.app",
        "फोनपे" to "com.phonepe.app",
        "telegram" to "org.telegram.messenger",
        "टेलीग्राम" to "org.telegram.messenger"
    )

    private val openWords = listOf("kholo", "खोलो", "खोलिए", "open", "ओपन", "चालू करो", "start")
    private val searchWords = listOf("search", "सर्च", "खोजो", "ढूंढो", "चलाओ", "चला", "play", "प्ले", "करो", "par", "पर")

    fun handle(context: Context, raw: String): String {
        val text = raw.lowercase().trim()

        // YouTube search
        if ((text.contains("youtube") || text.contains("यूट्यूब")) &&
            (text.contains("search") || text.contains("सर्च") || text.contains("चला") ||
                text.contains("play") || text.contains("प्ले") || text.contains("खोज") || text.contains("ढूंढ"))
        ) {
            var query = text
            for (w in listOf("youtube", "यूट्यूब") + searchWords) query = query.replace(w, " ")
            query = query.trim().replace(Regex("\\s+"), " ")
            if (query.isNotEmpty()) {
                val uri = Uri.parse("https://www.youtube.com/results?search_query=" + Uri.encode(query))
                return start(context, Intent(Intent.ACTION_VIEW, uri), "YouTube par $query search kar raha hoon")
            }
        }

        // Settings
        if (text.contains("wifi") || text.contains("वाईफाई") || text.contains("वाई-फाई")) {
            return start(context, Intent(Settings.ACTION_WIFI_SETTINGS), "WiFi settings khol raha hoon")
        }
        if (text.contains("bluetooth") || text.contains("ब्लूटूथ")) {
            return start(context, Intent(Settings.ACTION_BLUETOOTH_SETTINGS), "Bluetooth settings khol raha hoon")
        }
        if (text.contains("settings") || text.contains("सेटिंग")) {
            return start(context, Intent(Settings.ACTION_SETTINGS), "Settings khol raha hoon")
        }

        // Open app
        if (openWords.any { text.contains(it) }) {
            var name = text
            for (w in openWords) name = name.replace(w, " ")
            name = name.trim().replace(Regex("\\s+"), " ")
            return openApp(context, name)
        }

        // Fallback: Google search
        val intent = Intent(Intent.ACTION_WEB_SEARCH).putExtra("query", raw)
        return start(context, intent, "Google par search kar raha hoon: $raw")
    }

    private fun openApp(context: Context, name: String): String {
        val pm = context.packageManager
        var pkg: String? = null

        for ((key, value) in aliases) {
            if (name.contains(key)) {
                pkg = value
                break
            }
        }

        if (pkg == "camera") {
            return start(context, Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE), "Camera khol raha hoon")
        }

        if (pkg == null) {
            val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val apps = pm.queryIntentActivities(launcher, 0)
            for (info in apps) {
                val label = info.loadLabel(pm).toString().lowercase()
                if (name.isNotEmpty() && (label.contains(name) || name.contains(label))) {
                    pkg = info.activityInfo.packageName
                    break
                }
            }
        }

        val launch = pkg?.let { pm.getLaunchIntentForPackage(it) }
        return if (launch != null) {
            start(context, launch, "$name khol raha hoon")
        } else {
            "Mujhe $name naam ka app nahi mila"
        }
    }

    private fun start(context: Context, intent: Intent, reply: String): String {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            reply
        } catch (e: Exception) {
            "Ye kaam nahi ho paaya"
        }
    }
}
