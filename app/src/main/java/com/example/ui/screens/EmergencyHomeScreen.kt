package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flood
import androidx.compose.material.icons.filled.HomeRepairService
import androidx.compose.material.icons.filled.Plumbing
import androidx.compose.material.icons.filled.Roofing
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AtlantaHubConfig
import com.example.model.EmergencyDispatchUiState
import com.example.model.EmergencyType
import com.example.model.RestorationService
import com.example.ui.components.EmergencyHeroHeader
import com.example.ui.components.GpsTelemetryCard
import com.example.ui.components.OfficialWebsiteFooter
import com.example.ui.components.OneTapCallCtaButton
import com.example.ui.components.ServiceDirectoryCard
import com.example.ui.components.UrgentHazardAlertBanner

@Composable
fun EmergencyHomeScreen(
  uiState: EmergencyDispatchUiState,
  onCallNow: () -> Unit,
  onRequestLocation: () -> Unit,
  onOpenSettings: () -> Unit,
  onSendSmsDispatch: () -> Unit,
  onSharePin: () -> Unit,
  onCopyGps: () -> Unit,
  onOpenInMaps: (Double, Double) -> Unit,
  onSelectEmergency: (EmergencyType) -> Unit,
  onNavigateToDispatchKit: () -> Unit,
  onOpenServicePage: (RestorationService) -> Unit,
  onOpenWebsite: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item { EmergencyHeroHeader() }

    item {
      OneTapCallCtaButton(
        onCallClick = onCallNow,
        tag = "home_call_dispatch_button",
      )
    }

    item {
      UrgentHazardAlertBanner(
        isPowerNearWater = uiState.isPowerNearWater,
        selectedEmergency = uiState.selectedEmergency,
      )
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Instant GPS Location Sharing",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        GpsTelemetryCard(
          gpsState = uiState.gpsState,
          onRequestLocation = onRequestLocation,
          onOpenSettings = onOpenSettings,
          onSendSmsDispatch = onSendSmsDispatch,
          onSharePin = onSharePin,
          onCopyGps = onCopyGps,
          onOpenInMaps = onOpenInMaps,
        )
      }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "What's Happening Right Now?",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Tap to tag dispatch",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        val pairs = EmergencyType.entries.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          pairs.forEach { rowItems ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              rowItems.forEach { emergency ->
                EmergencyTypeQuickCard(
                  emergency = emergency,
                  selected = uiState.selectedEmergency == emergency,
                  onClick = { onSelectEmergency(emergency) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }

    item {
      OutlinedButton(
        onClick = onNavigateToDispatchKit,
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("open_full_dispatch_kit_button"),
        shape = MaterialTheme.shapes.small,
      ) {
        Text("Customize Shutoff & Depth Details")
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
          imageVector = Icons.Filled.ArrowForward,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
      }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = stringResource(R.string.section_our_services),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = stringResource(R.string.section_services_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    AtlantaHubConfig.SERVICES.forEach { service ->
      item(key = "service_${service.id}") {
        ServiceDirectoryCard(
          service = service,
          onClick = { onOpenServicePage(service) },
        )
      }
    }

    item {
      OfficialWebsiteFooter(onWebsiteClick = onOpenWebsite)
    }
  }
}

@Composable
private fun EmergencyTypeQuickCard(
  emergency: EmergencyType,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val containerColor =
    if (selected) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surface
  val borderColor =
    if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
  val contentColor =
    if (selected) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurface

  Card(
    modifier =
      modifier
        .height(104.dp)
        .clickable(onClick = onClick)
        .testTag("emergency_type_${emergency.name.lowercase()}"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(12.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color =
            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
            else MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Icon(
            imageVector = emergencyIcon(emergency),
            contentDescription = null,
            tint =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(6.dp).size(20.dp),
          )
        }
        if (selected) {
          Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = "Selected",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
      Text(
        text = emergency.title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        color = contentColor,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

private fun emergencyIcon(type: EmergencyType): ImageVector =
  when (type) {
    EmergencyType.BURST_PIPE -> Icons.Filled.Plumbing
    EmergencyType.FLOODED_BASEMENT -> Icons.Filled.Flood
    EmergencyType.CEILING_LEAK -> Icons.Filled.Roofing
    EmergencyType.SEWAGE_BACKUP -> Icons.Filled.WarningAmber
    EmergencyType.STORM_DAMAGE -> Icons.Filled.Thunderstorm
    EmergencyType.APPLIANCE_OVERFLOW -> Icons.Filled.HomeRepairService
  }
