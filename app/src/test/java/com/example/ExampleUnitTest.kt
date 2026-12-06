package com.example

import com.example.location.LocationClient
import com.example.model.AtlantaHubConfig
import com.example.model.EmergencyDispatchUiState
import com.example.model.EmergencyType
import com.example.model.GpsLockState
import com.example.model.WaterDepth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun `dispatch summary includes locked gps address, pin, and hazards`() {
    val state =
      EmergencyDispatchUiState(
        selectedEmergency = EmergencyType.BURST_PIPE,
        isWaterShutOff = false,
        isPowerNearWater = true,
        waterDepth = WaterDepth.ANKLE_DEEP,
        gpsState =
          GpsLockState.Locked(
            latitude = 33.7490,
            longitude = -84.3880,
            accuracyMeters = 12f,
            streetAddress = "100 Peachtree St NW, Atlanta, GA 30303",
            distanceMilesFromHub = 6.8,
            estimatedArrivalWindow = "25–40 min crew ETA",
            timestampMillis = 1_700_000_000_000L,
          ),
      )

    val summary = state.buildDispatchSummary()
    assertTrue(summary.contains("Water Damage Restore Atlanta"))
    assertTrue(summary.contains("Burst Pipe / Supply Leak"))
    assertTrue(summary.contains("NO - Active water flow"))
    assertTrue(summary.contains("YES - Hazard near standing water"))
    assertTrue(summary.contains("100 Peachtree St NW, Atlanta, GA 30303"))
    assertTrue(summary.contains("https://maps.google.com/?q=33.749000,-84.388000"))
    assertTrue(summary.contains("6.8 mi"))
  }

  @Test
  fun `dispatch summary falls back cleanly when gps is pending`() {
    val state = EmergencyDispatchUiState(gpsState = GpsLockState.PermissionRequired)
    val summary = state.buildDispatchSummary()
    assertTrue(summary.contains("(678) 607-9080"))
    assertTrue(summary.contains("GPS: Pending"))
  }

  @Test
  fun `arrival window scales with distance from atlanta hub`() {
    assertEquals("25–40 min crew ETA", LocationClient.estimateArrivalWindow(5.0))
    assertEquals("35–55 min crew ETA", LocationClient.estimateArrivalWindow(20.0))
    assertEquals("50–75 min crew ETA", LocationClient.estimateArrivalWindow(38.0))
    assertEquals("Call to confirm dispatch ETA", LocationClient.estimateArrivalWindow(65.0))
  }

  @Test
  fun `atlanta hub config uses expected emergency phone uri`() {
    assertEquals("tel:+16786079080", AtlantaHubConfig.PHONE_URI)
    assertEquals("smsto:+16786079080", AtlantaHubConfig.SMS_URI)
  }

  @Test
  fun `restoration services all point to website domain`() {
    assertTrue(AtlantaHubConfig.SERVICES.isNotEmpty())
    AtlantaHubConfig.SERVICES.forEach { service ->
      assertTrue(service.serviceUrl.startsWith(AtlantaHubConfig.WEBSITE_URL))
    }
  }
}
