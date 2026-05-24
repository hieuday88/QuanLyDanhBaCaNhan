package com.example.quanlydanhbacanhan.utils

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import com.example.quanlydanhbacanhan.R

object IntentUtils {
    fun hasCallPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasSmsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun dialPhoneNumber(context: Context, phoneNumber: String): Boolean {
        val trimmedPhoneNumber = phoneNumber.trim()
        if (trimmedPhoneNumber.isBlank() || !hasCallPermission(context)) {
            return false
        }

        return try {
            val intent =
                Intent(Intent.ACTION_CALL).apply {
                    data = Uri.parse("tel:$trimmedPhoneNumber")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    fun openSystemDialer(context: Context, phoneNumber: String): Boolean {
        val trimmedPhoneNumber = phoneNumber.trim()
        if (trimmedPhoneNumber.isBlank()) {
            return false
        }

        return try {
            val intent =
                Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$trimmedPhoneNumber")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun sendSMSDirect(context: Context, phoneNumber: String, message: String): Boolean {
        val trimmedPhoneNumber = phoneNumber.trim()
        val trimmedMessage = message.trim()
        if (trimmedPhoneNumber.isBlank() || trimmedMessage.isBlank() || !hasSmsPermission(context)) {
            return false
        }

        return try {
            val smsManager =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getSystemService(SmsManager::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    SmsManager.getDefault()
                }

            smsManager?.sendTextMessage(trimmedPhoneNumber, null, trimmedMessage, null, null)
            true
        } catch (_: IllegalArgumentException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    fun openSmsComposer(context: Context, phoneNumber: String, message: String = ""): Boolean {
        val trimmedPhoneNumber = phoneNumber.trim()
        if (trimmedPhoneNumber.isBlank()) {
            return false
        }

        return try {
            val intent =
                Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("smsto:$trimmedPhoneNumber")
                    if (message.isNotBlank()) {
                        putExtra("sms_body", message)
                    }
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun sendEmail(
        context: Context,
        email: String,
        subject: String = "",
        body: String = ""
    ): Boolean {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank()) {
            return false
        }

        return try {
            val intent =
                Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:$trimmedEmail")
                    putExtra(Intent.EXTRA_SUBJECT, subject)
                    putExtra(Intent.EXTRA_TEXT, body)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            try {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "message/rfc822"
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(trimmedEmail))
                    putExtra(Intent.EXTRA_SUBJECT, subject)
                    putExtra(Intent.EXTRA_TEXT, body)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val chooser = Intent.createChooser(sendIntent, context.getString(R.string.intent_choose_email_app))
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(chooser)
                true
            } catch (_: ActivityNotFoundException) {
                try {
                    val textIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(trimmedEmail))
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra(Intent.EXTRA_TEXT, body)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    val chooser = Intent.createChooser(textIntent, context.getString(R.string.intent_choose_email_app))
                    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(chooser)
                    true
                } catch (_: ActivityNotFoundException) {
                    false
                }
            }
        }
    }

    fun shareText(context: Context, title: String, content: String): Boolean {
        val trimmedContent = content.trim()
        if (trimmedContent.isBlank()) {
            return false
        }

        return try {
            val intent =
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, title)
                    putExtra(Intent.EXTRA_TEXT, trimmedContent)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            val chooser = Intent.createChooser(intent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
