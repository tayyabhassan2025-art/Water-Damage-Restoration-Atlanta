package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.EmergencyDispatchUiState
import com.example.model.EmergencyType
import com.example.model.WaterDepth
import com.example.ui.components.GpsTelemetryCard
import com.example.ui.components.UrgentHazardAlertBanner
import com.example.ui.theme.LocalBrandStatusColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GpsDispatchScreen(
  uiState: EmergencyDispatchUiState,
  onRequestLocation: () -> Unit,
  onOpenSettings: () -> Unit,
  onSendSmsDispatch: () -> Unit,
  onSharePin: () -> Unit,
  onCopyGps: () -> Unit,
  onOpenInMaps: (Double, Double) -> Unit,
  onSelectEmergency: (EmergencyType) -> Unit,
  onSetWaterShutOff: (Boolean?) -> Unit,
  onTogglePowerNearWater: (Boolean) -> Unit,
  onSelectWaterDepth: (WaterDepth) -> Unit,
  modifier: Modifier = Modifier,
) {
  val brandColors = LocalBrandStatusColors.current

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "GPS Emergency Dispatch Kit",
          style = MaterialTheme.typography.headlineSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "Tag your water conditions in one tap and text or share your live GPS pin directly to our dispatch unit.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    item {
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

    item {
      UrgentHazardAlertBanner(
        isPowerNearWater = uiState.isPowerNearWater,
        selectedEmergency = uiState.selectedEmergency,
      )
    }

    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Emergency Type",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              EmergencyType.entries.forEach { type ->
                FilterChip(
                  selected = uiState.selectedEmergency == type,
                  onClick = { onSelectEmergency(type) },
                  label = { Text(type.title) },
                  modifier = Modifier.testTag("dispatch_chip_${type.name.lowercase()}"),
                )
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Is Main Water Shut Off?",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              FilterChip(
                selected = uiState.isWaterShutOff == true,
                onClick = { onSetWaterShutOff(true) },
                label = { Text("Yes, Shut Off") },
                modifier = Modifier.testTag("shutoff_yes_chip"),
              )
              FilterChip(
                selected = uiState.isWaterShutOff == false,
                onClick = { onSetWaterShutOff(false) },
                label = { Text("No, Still Flowing") },
                modifier = Modifier.testTag("shutoff_no_chip"),
              )
              FilterChip(
                selected = uiState.isWaterShutOff == null,
                onClick = { onSetWaterShutOff(null) },
                label = { Text("Need Help Finding Valve") },
                modifier = Modifier.testTag("shutoff_unknown_chip"),
              )
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Standing Water Depth",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              WaterDepth.entries.forEach { depth ->
                FilterChip(
                  selected = uiState.waterDepth == depth,
                  onClick = { onSelectWaterDepth(depth) },
                  label = { Text(depth.label) },
                  modifier = Modifier.testTag("depth_chip_${depth.name.lowercase()}"),
                )
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Power / Outlets Near Water?",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FilterChip(
                selected = !uiState.isPowerNearWater,
                onClick = { onTogglePowerNearWater(false) },
                label = { Text("Dry / Breaker Off") },
                modifier = Modifier.testTag("power_safe_chip"),
              )
              FilterChip(
                selected = uiState.isPowerNearWater,
                onClick = { onTogglePowerNearWater(true) },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Filled.ElectricBolt,
                    contentDescription = null,
                  )
                },
                label = { Text("Yes, Hazard Present") },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = brandColors.urgentBanner,
                    selectedLabelColor = brandColors.onUrgentBanner,
                    selectedLeadingIconColor = brandColors.urgentCall,
                  ),
                modifier = Modifier.testTag("power_hazard_chip"),
              )
            }
          }
        }
      }
    }

    item {
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "Dispatch Packet Preview",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = uiState.buildDispatchSummary(),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(14.dp),
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = onSendSmsDispatch,
              modifier = Modifier.weight(1.2f).height(50.dp).testTag("dispatch_sms_button"),
              shape = MaterialTheme.shapes.small,
            ) {
              Icon(imageVector = Icons.AutoMirrored.Filled.Chat, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text(stringResource(R.string.cta_share_gps_sms))
            }
            OutlinedButton(
              onClick = onSharePin,
              modifier = Modifier.weight(0.9f).height(50.dp).testTag("dispatch_share_button"),
              shape = MaterialTheme.shapes.small,
            ) {
              Icon(imageVector = Icons.Filled.Share, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Share")
            }
          }
          OutlinedButton(
            onClick = onCopyGps,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dispatch_copy_button"),
            shape = MaterialTheme.shapes.small,
          ) {
            Icon(imageVector = Icons.Filled.ContentCopy, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Copy Full Dispatch Packet")
          }
        }
      }
    }
  }
}
