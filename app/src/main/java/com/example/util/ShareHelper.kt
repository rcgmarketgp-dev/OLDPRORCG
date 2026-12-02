package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.ai.SocialPlatform

object ShareHelper {

  fun shareToMessenger(
    context: Context,
    platform: SocialPlatform,
    caption: String,
    imageUris: List<Uri> = emptyList()
  ) {
    val packageName = when (platform) {
      SocialPlatform.TELEGRAM -> "org.telegram.messenger"
      SocialPlatform.EITAA -> "ir.eitaa.messenger"
      SocialPlatform.BALE -> "ir.nasim"
      SocialPlatform.WHATSAPP -> "com.whatsapp"
      SocialPlatform.INSTAGRAM -> "com.instagram.android"
    }

    try {
      val intent = Intent().apply {
        if (imageUris.isEmpty()) {
          action = Intent.ACTION_SEND
          type = "text/plain"
          putExtra(Intent.EXTRA_TEXT, caption)
        } else if (imageUris.size == 1) {
          action = Intent.ACTION_SEND
          type = "image/*"
          putExtra(Intent.EXTRA_TEXT, caption)
          putExtra(Intent.EXTRA_STREAM, imageUris.first())
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
          action = Intent.ACTION_SEND_MULTIPLE
          type = "image/*"
          putExtra(Intent.EXTRA_TEXT, caption)
          putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(imageUris))
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        setPackage(packageName)
      }

      // Check if the specific messenger app is installed
      val pm = context.packageManager
      val canHandle = intent.resolveActivity(pm) != null

      if (canHandle) {
        context.startActivity(intent)
      } else {
        // Fallback to generic chooser
        val chooser = Intent.createChooser(
          Intent().apply {
            if (imageUris.isEmpty()) {
              action = Intent.ACTION_SEND
              type = "text/plain"
              putExtra(Intent.EXTRA_TEXT, caption)
            } else if (imageUris.size == 1) {
              action = Intent.ACTION_SEND
              type = "image/*"
              putExtra(Intent.EXTRA_TEXT, caption)
              putExtra(Intent.EXTRA_STREAM, imageUris.first())
              addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
              action = Intent.ACTION_SEND_MULTIPLE
              type = "image/*"
              putExtra(Intent.EXTRA_TEXT, caption)
              putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(imageUris))
              addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
          },
          "ارسال به ${platform.displayName} یا سایر برنامه‌ها"
        )
        context.startActivity(chooser)
        Toast.makeText(
          context,
          "برنامه ${platform.displayName} یافت نشد، منوی اشتراک‌گذاری باز شد",
          Toast.LENGTH_SHORT
        ).show()
      }
    } catch (e: Exception) {
      // General fallback
      val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, caption)
      }
      context.startActivity(Intent.createChooser(fallbackIntent, "اشتراک‌گذاری آگهی"))
    }
  }

  fun shareGeneral(context: Context, caption: String, imageUris: List<Uri> = emptyList()) {
    val intent = Intent().apply {
      if (imageUris.isEmpty()) {
        action = Intent.ACTION_SEND
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, caption)
      } else if (imageUris.size == 1) {
        action = Intent.ACTION_SEND
        type = "image/*"
        putExtra(Intent.EXTRA_TEXT, caption)
        putExtra(Intent.EXTRA_STREAM, imageUris.first())
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      } else {
        action = Intent.ACTION_SEND_MULTIPLE
        type = "image/*"
        putExtra(Intent.EXTRA_TEXT, caption)
        putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(imageUris))
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    }
    context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری آگهی دستگاه"))
  }

  fun copyToClipboard(context: Context, text: String, label: String = "Device Caption") {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText(label, text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "متن کپشن در حافظه کپی شد", Toast.LENGTH_SHORT).show()
  }
}
