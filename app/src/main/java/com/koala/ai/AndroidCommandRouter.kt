package com.koala.ai

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract

class AndroidCommandRouter(private val context: Context) {
    fun handle(raw: String): String? {
        val text = raw.lowercase().replace("hey koala", "").replace("koala", "").trim()
        if (text.startsWith("open ") || text.startsWith("ओपन ")) {
            val appName = text.removePrefix("open ").removePrefix("ओपन ").trim()
            val pm = context.packageManager
            val candidates = mapOf(
                "youtube" to "com.google.android.youtube",
                "chrome" to "com.android.chrome",
                "whatsapp" to "com.whatsapp",
                "settings" to "com.android.settings"
            )
            val pkg = candidates[appName] ?: return "I don't have an app shortcut for $appName yet."
            val launch = pm.getLaunchIntentForPackage(pkg) ?: return "$appName is not installed."
            context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return "Opening $appName."
        }
        if (text.startsWith("call ") || text.startsWith("कॉल ")) {
            val name = text.removePrefix("call ").removePrefix("कॉल ").trim()
            val number = findNumber(name) ?: return "I couldn't find a contact named $name."
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(number)}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return "Opening the dialer for $name. Please confirm the call."
        }
        return null
    }

    private fun findNumber(query: String): String? {
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        context.contentResolver.query(uri, arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        ), null, null, null)?.use { c ->
            while (c.moveToNext()) {
                val name = c.getString(0) ?: continue
                if (name.contains(query, true)) return c.getString(1)
            }
        }
        return null
    }
}
