package com.example.emergencyhelp_india.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.SmsManager
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.URLSpan
import android.text.util.Linkify
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.example.emergencyhelp_india.BuildConfig
import com.example.emergencyhelp_india.R
import com.example.emergencyhelp_india.data.model.PersonalContact

object EmergencyActionHelper {

    fun dialNumber(context: Context, number: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$number")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open dialer: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard?.setPrimaryClip(clip)
        Toast.makeText(context, context.getString(R.string.copied_to_clipboard, text), Toast.LENGTH_SHORT).show()
    }

    fun shareHelpline(context: Context, name: String, number: String, description: String) {
        val shareText = "🚨 Emergency Helpline (India):\n$name: $number\n$description\n\nShared via Emergency Help - India (v${BuildConfig.VERSION_NAME})"
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share Emergency Helpline").apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        })
    }

    fun sendSosSms(context: Context, contacts: List<PersonalContact>, locationInfo: LocationInfo?): Int {
        if (contacts.isEmpty()) {
            Toast.makeText(context, "No emergency contacts configured yet. Add them in the Contacts tab.", Toast.LENGTH_LONG).show()
            return 0
        }

        val locationPart = if (locationInfo != null) {
            "My current live GPS position: ${locationInfo.mapsUrl} (Accuracy ~${locationInfo.accuracyMeters.toInt()}m)"
        } else {
            "Location unavailable at this moment."
        }

        val message = "🚨 EMERGENCY SOS! I need immediate help! $locationPart - Sent via Emergency Help - India v${BuildConfig.VERSION_NAME}"

        var sentCount = 0
        try {
            @Suppress("DEPRECATION")
            val smsManager: SmsManager = SmsManager.getDefault()
            for (contact in contacts) {
                val cleanNumber = contact.phone.replace("\\s+".toRegex(), "")
                if (cleanNumber.isNotBlank()) {
                    val parts = smsManager.divideMessage(message)
                    smsManager.sendMultipartTextMessage(cleanNumber, null, parts, null, null)
                    sentCount++
                }
            }
            Toast.makeText(context, "SOS SMS dispatched to $sentCount emergency contact(s)", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            // Fallback to SMS Intent if SEND_SMS permission isn't granted
            try {
                val numbers = contacts.joinToString(";") { it.phone.replace("\\s+".toRegex(), "") }
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("smsto:$numbers")
                    putExtra("sms_body", message)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
                sentCount = contacts.size
            } catch (ex: Exception) {
                Toast.makeText(context, "Failed to send SMS: ${ex.message}", Toast.LENGTH_SHORT).show()
            }
        }
        return sentCount
    }

    fun openNearbyMapSearch(context: Context, query: String) {
        try {
            val uri = Uri.parse("geo:0,0?q=" + Uri.encode(query))
            val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(mapIntent)
        } catch (e: Exception) {
            // Fallback to browser
            val webUri = Uri.parse("https://www.google.com/maps/search/" + Uri.encode(query))
            val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(webIntent)
        }
    }

    fun openWebUrl(context: Context, url: String) {
        try {
            val fullUrl = if (!url.startsWith("http://") && !url.startsWith("https://")) {
                "https://$url"
            } else {
                url
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fullUrl)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open browser: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun makeLinksClickable(textView: TextView) {
        val text = textView.text?.toString().orEmpty()
        if (text.isBlank() || text.contains("[district]")) {
            textView.movementMethod = null
            return
        }
        val spannable = SpannableString(text)
        Linkify.addLinks(spannable, Linkify.WEB_URLS or Linkify.EMAIL_ADDRESSES)
        val spans = spannable.getSpans(0, spannable.length, URLSpan::class.java)
        if (spans.isEmpty()) {
            textView.movementMethod = null
            return
        }
        for (span in spans) {
            val start = spannable.getSpanStart(span)
            val end = spannable.getSpanEnd(span)
            val url = span.url
            spannable.removeSpan(span)
            spannable.setSpan(object : URLSpan(url) {
                override fun onClick(widget: View) {
                    if (url.startsWith("mailto:", ignoreCase = true)) {
                        try {
                            val emailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse(url)).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            widget.context.startActivity(emailIntent)
                        } catch (e: Exception) {
                            Toast.makeText(widget.context, "No email app available", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        openWebUrl(widget.context, url)
                    }
                }
            }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        textView.text = spannable
        textView.movementMethod = LinkMovementMethod.getInstance()
        textView.setLinkTextColor(ContextCompat.getColor(textView.context, R.color.accent_saffron))
    }
}
