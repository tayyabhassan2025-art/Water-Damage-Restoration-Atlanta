package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.example.R
import com.example.model.AtlantaHubConfig

object EmergencyIntents {

  fun dialDispatch(context: Context): String? {
    val intent =
      Intent(Intent.ACTION_DIAL).apply {
        data = Uri.parse(AtlantaHubConfig.PHONE_URI)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return tryLaunch(context, intent, context.getString(R.string.msg_no_dialer))
  }

  fun sendGpsSms(context: Context, dispatchBody: String): String? {
    val intent =
      Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse(AtlantaHubConfig.SMS_URI)
        putExtra("sms_body", dispatchBody)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return tryLaunch(context, intent, context.getString(R.string.msg_no_sms))
  }

  fun shareDispatchPacket(context: Context, dispatchBody: String) {
    val sendIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Emergency Water Damage Dispatch - Atlanta")
        putExtra(Intent.EXTRA_TEXT, dispatchBody)
      }
    val chooser =
      Intent.createChooser(sendIntent, "Share GPS Dispatch Details").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    try {
      context.startActivity(chooser)
    } catch (_: ActivityNotFoundException) {
      // No share targets available
    }
  }

  fun openInMaps(context: Context, lat: Double, lng: Double, label: String): String? {
    val encodedLabel = Uri.encode(label)
    val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($encodedLabel)")
    val intent =
      Intent(Intent.ACTION_VIEW, geoUri).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    return tryLaunch(context, intent, context.getString(R.string.msg_no_maps))
  }

  fun openWebsite(context: Context): String? = openUrl(context, AtlantaHubConfig.WEBSITE_URL)

  fun openUrl(context: Context, url: String): String? {
    val intent =
      Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return tryLaunch(context, intent, context.getString(R.string.msg_no_browser))
  }

  fun openAppLocationSettings(context: Context) {
    val intent =
      Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
      )
        .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    try {
      context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
      // Ignore if settings unavailable
    }
  }

  private fun tryLaunch(context: Context, intent: Intent, fallbackError: String): String? =
    try {
      context.startActivity(intent)
      null
    } catch (_: ActivityNotFoundException) {
      fallbackError
    }
}
