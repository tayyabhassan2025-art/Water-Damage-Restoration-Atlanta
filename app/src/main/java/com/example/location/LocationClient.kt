package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.model.AtlantaHubConfig
import com.example.model.GpsLockState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

class LocationClient(private val context: Context) {

  private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

  fun hasLocationPermission(): Boolean {
    val fineGranted =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val coarseGranted =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    return fineGranted || coarseGranted
  }

  @SuppressLint("MissingPermission")
  suspend fun acquireCurrentGpsLock(): GpsLockState {
    if (!hasLocationPermission()) {
      return GpsLockState.PermissionRequired
    }

    val location =
      fetchFreshLocation()
        ?: fetchLastKnownLocation()
        ?: return GpsLockState.Error(
          "GPS signal unavailable right now. Ensure device Location is turned ON, or call (678) 607-9080 directly."
        )

    val addressText = reverseGeocode(location.latitude, location.longitude)
    val distanceMiles = calculateDistanceMiles(location.latitude, location.longitude)
    val etaWindow = estimateArrivalWindow(distanceMiles)

    return GpsLockState.Locked(
      latitude = location.latitude,
      longitude = location.longitude,
      accuracyMeters = if (location.hasAccuracy()) location.accuracy else 25f,
      streetAddress = addressText,
      distanceMilesFromHub = distanceMiles,
      estimatedArrivalWindow = etaWindow,
      timestampMillis = System.currentTimeMillis(),
    )
  }

  @SuppressLint("MissingPermission")
  private suspend fun fetchFreshLocation(): Location? =
    suspendCancellableCoroutine { continuation ->
      val cts = CancellationTokenSource()
      continuation.invokeOnCancellation { cts.cancel() }

      fusedClient
        .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
        .addOnSuccessListener { loc ->
          if (continuation.isActive) continuation.resume(loc)
        }
        .addOnFailureListener {
          if (continuation.isActive) continuation.resume(null)
        }
    }

  @SuppressLint("MissingPermission")
  private suspend fun fetchLastKnownLocation(): Location? =
    suspendCancellableCoroutine { continuation ->
      fusedClient.lastLocation
        .addOnSuccessListener { loc ->
          if (continuation.isActive) continuation.resume(loc)
        }
        .addOnFailureListener {
          if (continuation.isActive) continuation.resume(null)
        }
    }

  private suspend fun reverseGeocode(lat: Double, lng: Double): String? =
    withContext(Dispatchers.IO) {
      if (!Geocoder.isPresent()) return@withContext null
      try {
        val geocoder = Geocoder(context, Locale.US)
        val addresses: List<Address>? =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
              geocoder.getFromLocation(lat, lng, 1) { list ->
                if (cont.isActive) cont.resume(list)
              }
            }
          } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(lat, lng, 1)
          }

        val first = addresses?.firstOrNull() ?: return@withContext null
        val line0 = first.getAddressLine(0)
        if (!line0.isNullOrBlank()) {
          line0
        } else {
          listOfNotNull(first.subThoroughfare, first.thoroughfare, first.locality, first.adminArea, first.postalCode)
            .joinToString(" ")
            .ifBlank { null }
        }
      } catch (_: Exception) {
        null
      }
    }

  companion object {
    fun calculateDistanceMiles(lat: Double, lng: Double): Double {
      val results = FloatArray(1)
      Location.distanceBetween(
        AtlantaHubConfig.HUB_LAT,
        AtlantaHubConfig.HUB_LNG,
        lat,
        lng,
        results,
      )
      return results[0] / 1609.344
    }

    fun estimateArrivalWindow(distanceMiles: Double): String =
      when {
        distanceMiles <= 12.0 -> "25–40 min crew ETA"
        distanceMiles <= 25.0 -> "35–55 min crew ETA"
        distanceMiles <= 45.0 -> "50–75 min crew ETA"
        else -> "Call to confirm dispatch ETA"
      }
  }
}
