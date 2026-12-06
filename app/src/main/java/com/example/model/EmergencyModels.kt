package com.example.model

import java.util.Locale

enum class EmergencyType(
  val title: String,
  val subtitle: String,
  val priorityTag: String,
) {
  BURST_PIPE(
    title = "Burst Pipe / Supply Leak",
    subtitle = "Active pressurized water leak inside walls or ceilings",
    priorityTag = "CRITICAL EXTRACTION",
  ),
  FLOODED_BASEMENT(
    title = "Flooded Basement",
    subtitle = "Standing water across floors, crawlspace, or lower level",
    priorityTag = "PUMP & DEHUMIDIFY",
  ),
  CEILING_LEAK(
    title = "Ceiling / Roof Leak",
    subtitle = "Water pooling above drywall or dripping through fixtures",
    priorityTag = "STRUCTURAL DRYING",
  ),
  SEWAGE_BACKUP(
    title = "Sewage / Drain Backup",
    subtitle = "Category 3 contaminated water requiring rapid sanitization",
    priorityTag = "HAZMAT SANITIZATION",
  ),
  STORM_DAMAGE(
    title = "Storm / Flash Flood",
    subtitle = "Exterior rainwater intrusion or fallen-tree roof breach",
    priorityTag = "STORM RESPONSE",
  ),
  APPLIANCE_OVERFLOW(
    title = "Appliance / Heater Leak",
    subtitle = "Water heater rupture, washer hose failure, or HVAC pan",
    priorityTag = "RAPID MITIGATION",
  ),
}

enum class WaterDepth(val label: String) {
  DAMP_SHALLOW("Damp / Puddles"),
  ANKLE_DEEP("1–4 in. Standing"),
  KNEE_DEEP_PLUS("5+ in. Deep Flood"),
}

data class SafetyStep(
  val id: String,
  val title: String,
  val detail: String,
  val isCritical: Boolean = false,
  val isChecked: Boolean = false,
)

sealed interface GpsLockState {
  data object PermissionRequired : GpsLockState

  data class PermissionDenied(val permanentlyDenied: Boolean = false) : GpsLockState

  data object Acquiring : GpsLockState

  data class Locked(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val streetAddress: String?,
    val distanceMilesFromHub: Double,
    val estimatedArrivalWindow: String,
    val timestampMillis: Long,
  ) : GpsLockState {
    val formattedCoords: String
      get() = String.format(Locale.US, "%.5f, %.5f", latitude, longitude)

    val mapsPinUrl: String
      get() = String.format(Locale.US, "https://maps.google.com/?q=%.6f,%.6f", latitude, longitude)
  }

  data class Error(val message: String) : GpsLockState
}

data class EmergencyDispatchUiState(
  val selectedEmergency: EmergencyType = EmergencyType.BURST_PIPE,
  val isWaterShutOff: Boolean? = null,
  val isPowerNearWater: Boolean = false,
  val waterDepth: WaterDepth = WaterDepth.DAMP_SHALLOW,
  val gpsState: GpsLockState = GpsLockState.PermissionRequired,
  val safetyChecklist: List<SafetyStep> = defaultSafetySteps(),
) {
  fun buildDispatchSummary(): String {
    val shutoffText =
      when (isWaterShutOff) {
        true -> "Yes (Main shut off)"
        false -> "NO - Active water flow"
        null -> "Unknown / Need guidance"
      }
    val powerText = if (isPowerNearWater) "YES - Hazard near standing water" else "No immediate hazard reported"

    return buildString {
      appendLine("URGENT DISPATCH REQUEST - Water Damage Restore Atlanta")
      appendLine("Issue: ${selectedEmergency.title} [${selectedEmergency.priorityTag}]")
      appendLine("Water Depth: ${waterDepth.label}")
      appendLine("Water Shut Off: $shutoffText")
      appendLine("Power Near Water: $powerText")
      when (val gps = gpsState) {
        is GpsLockState.Locked -> {
          if (!gps.streetAddress.isNullOrBlank()) {
            appendLine("Address: ${gps.streetAddress}")
          }
          appendLine("GPS: ${gps.formattedCoords} (±${gps.accuracyMeters.toInt()}m)")
          appendLine(
            String.format(
              Locale.US,
              "Distance from Atlanta Hub: %.1f mi (%s)",
              gps.distanceMilesFromHub,
              gps.estimatedArrivalWindow,
            )
          )
          append("Map Pin: ${gps.mapsPinUrl}")
        }
        else -> {
          append("GPS: Pending - Please confirm street address on call (678) 607-9080.")
        }
      }
    }
  }
}

fun defaultSafetySteps(): List<SafetyStep> =
  listOf(
    SafetyStep(
      id = "power",
      title = "Kill electricity to flooded zones",
      detail = "Never step into standing water if outlets, cords, or appliances are submerged. Shut off the main breaker if safe to reach.",
      isCritical = true,
    ),
    SafetyStep(
      id = "shutoff",
      title = "Close the main water shut-off valve",
      detail = "Turn the main supply valve clockwise (usually near your street meter, crawlspace entry, or garage wall) to stop active flow.",
      isCritical = true,
    ),
    SafetyStep(
      id = "sewage_avoid",
      title = "Avoid contaminated or dark water",
      detail = "Keep children and pets away from sewage backups or storm runoff until sanitized by certified technicians.",
    ),
    SafetyStep(
      id = "elevate",
      title = "Lift furniture legs & electronics",
      detail = "Place aluminum foil or wood blocks under furniture legs and move rugs, documents, and electronics to dry higher ground.",
    ),
    SafetyStep(
      id = "photo_doc",
      title = "Take quick photos for insurance",
      detail = "Snap wide shots of water lines and affected rooms before moving soaked items—we assist with insurance documentation.",
    ),
  )

object AtlantaHubConfig {
  const val HUB_LAT = 33.8414
  const val HUB_LNG = -84.4266
  const val HUB_ADDRESS = "3193 Howell Mill Rd NW, Atlanta, GA 30327"
  const val PHONE_DISPLAY = "(678) 607-9080"
  const val PHONE_URI = "tel:+16786079080"
  const val SMS_URI = "smsto:+16786079080"
  const val WEBSITE_URL = "https://waterdamagerestoreatlanta.com/"

  val SERVICE_ZONES =
    listOf(
      "Midtown & Downtown",
      "Buckhead",
      "Sandy Springs",
      "Marietta & Smyrna",
      "Decatur & Brookhaven",
      "Douglasville",
      "Snellville",
      "Conyers",
    )

  val SERVICES =
    listOf(
      RestorationService(
        id = "water_damage",
        title = "Water Damage Restoration",
        description = "24/7 emergency mitigation, structural drying, and insurance claim support.",
        badge = "CORE SERVICE",
        serviceUrl = "${WEBSITE_URL}water-damage-restoration/",
      ),
      RestorationService(
        id = "water_extraction",
        title = "Emergency Water Extraction",
        description = "High-capacity truck-mounted pumps for standing water and burst pipes.",
        badge = "RAPID PUMP-OUT",
        serviceUrl = "${WEBSITE_URL}water-extraction/",
      ),
      RestorationService(
        id = "flood_cleanup",
        title = "Flood & Basement Cleanup",
        description = "Industrial dehumidification and moisture mapping for flooded lower levels.",
        badge = "STRUCTURAL DRYING",
        serviceUrl = "${WEBSITE_URL}flood-damage-cleanup/",
      ),
      RestorationService(
        id = "mold_remediation",
        title = "Mold Remediation",
        description = "HEPA containment, antimicrobial treatment, and moisture source removal.",
        badge = "CERTIFIED REMOVAL",
        serviceUrl = "${WEBSITE_URL}mold-remediation/",
      ),
      RestorationService(
        id = "sewage_cleanup",
        title = "Sewage & Biohazard Cleanup",
        description = "Safe Category 3 blackwater extraction, sanitization, and odor neutralization.",
        badge = "SANITIZATION",
        serviceUrl = "${WEBSITE_URL}sewage-cleanup/",
      ),
      RestorationService(
        id = "fire_storm",
        title = "Fire & Storm Damage Repair",
        description = "Emergency roof tarping, board-ups, soot cleanup, and storm water recovery.",
        badge = "24/7 RECOVERY",
        serviceUrl = "${WEBSITE_URL}storm-damage-repair/",
      ),
    )
}

data class RestorationService(
  val id: String,
  val title: String,
  val description: String,
  val badge: String,
  val serviceUrl: String,
)
