package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sanitizer
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDamage
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AtlantaHubConfig
import com.example.model.EmergencyType
import com.example.model.GpsLockState
import com.example.model.RestorationService
import com.example.ui.theme.LocalBrandStatusColors
import java.util.Locale

@Composable
fun EmergencyHeroHeader(modifier: Modifier = Modifier) {
  val brandColors = LocalBrandStatusColors.current
  val pulseTransition = rememberInfiniteTransition(label = "dispatch_pulse")
  val pulseAlpha by
    pulseTransition.animateFloat(
      initialValue = 1f,
      targetValue = 0.35f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 900),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_alpha",
    )

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
  ) {
    Box(modifier = Modifier.fillMaxWidth().height(196.dp)) {
      Image(
        painter = painterResource(id = R.drawable.img_emergency_hero),
        contentDescription = stringResource(R.string.cd_hero_banner),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    brandColors.heroNavy.copy(alpha = 0.45f),
                    brandColors.heroNavy.copy(alpha = 0.88f),
                    brandColors.heroNavy.copy(alpha = 0.96f),
                  )
              )
            )
      )

      Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          color = brandColors.activeEmeraldContainer.copy(alpha = 0.95f),
          shape = RoundedCornerShape(50),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.size(8.dp)
                  .alpha(pulseAlpha)
                  .clip(CircleShape)
                  .background(brandColors.activeEmerald)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.status_24_7_active),
              style = MaterialTheme.typography.labelSmall,
              color = brandColors.onActiveEmeraldContainer,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(R.string.brand_full_name),
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = stringResource(R.string.status_call_only_notice),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.84f),
          )
        }
      }
    }
  }
}

@Composable
fun OneTapCallCtaButton(
  onCallClick: () -> Unit,
  modifier: Modifier = Modifier,
  tag: String = "primary_call_button",
) {
  val brandColors = LocalBrandStatusColors.current
  Button(
    onClick = onCallClick,
    modifier = modifier.fillMaxWidth().height(76.dp).testTag(tag),
    shape = MaterialTheme.shapes.medium,
    colors =
      ButtonDefaults.buttonColors(
        containerColor = brandColors.urgentCall,
        contentColor = brandColors.onUrgentCall,
      ),
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp, pressedElevation = 2.dp),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
  ) {
    Surface(
      shape = CircleShape,
      color = Color.White.copy(alpha = 0.18f),
      modifier = Modifier.size(46.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Filled.Call,
          contentDescription = stringResource(R.string.cd_call_icon),
          tint = Color.White,
          modifier = Modifier.size(24.dp),
        )
      }
    }
    Spacer(modifier = Modifier.width(16.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = stringResource(R.string.cta_call_now),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
      )
      Text(
        text = stringResource(R.string.cta_call_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = 0.92f),
      )
    }
  }
}

@Composable
fun GpsTelemetryCard(
  gpsState: GpsLockState,
  onRequestLocation: () -> Unit,
  onOpenSettings: () -> Unit,
  onSendSmsDispatch: () -> Unit,
  onSharePin: () -> Unit,
  onCopyGps: () -> Unit,
  onOpenInMaps: (Double, Double) -> Unit,
  modifier: Modifier = Modifier,
  showMapButton: Boolean = true,
) {
  val brandColors = LocalBrandStatusColors.current

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      when (gpsState) {
        is GpsLockState.PermissionRequired -> {
          GpsHeaderRow(
            icon = {
              Icon(
                imageVector = Icons.Filled.MyLocation,
                contentDescription = stringResource(R.string.cd_gps_icon),
                tint = MaterialTheme.colorScheme.primary,
              )
            },
            badgeText = stringResource(R.string.gps_permission_needed),
            badgeContainer = MaterialTheme.colorScheme.primaryContainer,
            badgeContent = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Text(
            text = stringResource(R.string.gps_permission_rationale),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = onRequestLocation,
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("lock_gps_button"),
            shape = MaterialTheme.shapes.small,
          ) {
            Icon(imageVector = Icons.Filled.GpsFixed, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.cta_locate_me))
          }
        }

        is GpsLockState.PermissionDenied -> {
          GpsHeaderRow(
            icon = {
              Icon(
                imageVector = Icons.Filled.LocationOff,
                contentDescription = stringResource(R.string.cd_gps_icon),
                tint = brandColors.warningAmber,
              )
            },
            badgeText = "LOCATION DISABLED",
            badgeContainer = brandColors.warningAmberContainer,
            badgeContent = brandColors.onWarningAmberContainer,
          )
          Text(
            text = stringResource(R.string.gps_denied_warning),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (gpsState.permanentlyDenied) {
              Button(
                onClick = onOpenSettings,
                modifier = Modifier.weight(1f).height(48.dp).testTag("open_location_settings_button"),
                shape = MaterialTheme.shapes.small,
              ) {
                Icon(imageVector = Icons.Filled.Settings, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Settings")
              }
            } else {
              Button(
                onClick = onRequestLocation,
                modifier = Modifier.weight(1f).height(48.dp).testTag("retry_gps_permission_button"),
                shape = MaterialTheme.shapes.small,
              ) {
                Icon(imageVector = Icons.Filled.GpsFixed, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.cta_locate_me))
              }
            }
          }
        }

        is GpsLockState.Acquiring -> {
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(28.dp),
              strokeWidth = 3.dp,
              color = MaterialTheme.colorScheme.primary,
            )
            Column {
              Text(
                text = stringResource(R.string.gps_locating_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Pinpointing street address & coordinates for dispatch",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        is GpsLockState.Locked -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Surface(
              color = brandColors.activeEmeraldContainer,
              shape = RoundedCornerShape(50),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Filled.GpsFixed,
                  contentDescription = stringResource(R.string.cd_gps_icon),
                  tint = brandColors.onActiveEmeraldContainer,
                  modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.gps_locked_label),
                  style = MaterialTheme.typography.labelSmall,
                  color = brandColors.onActiveEmeraldContainer,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
            IconButton(
              onClick = onRequestLocation,
              modifier = Modifier.size(48.dp).testTag("refresh_gps_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = stringResource(R.string.cta_refresh_gps),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (!gpsState.streetAddress.isNullOrBlank()) {
              Text(
                text = gpsState.streetAddress,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Text(
              text = "${gpsState.formattedCoords}  •  ±${gpsState.accuracyMeters.toInt()}m accuracy",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text =
                String.format(
                  Locale.US,
                  "%.1f mi from Atlanta HQ  •  %s",
                  gpsState.distanceMilesFromHub,
                  gpsState.estimatedArrivalWindow,
                ),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Button(
              onClick = onSendSmsDispatch,
              modifier = Modifier.weight(1.35f).height(48.dp).testTag("text_gps_button"),
              shape = MaterialTheme.shapes.small,
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = stringResource(R.string.cd_sms_icon),
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.cta_share_gps_sms),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            FilledTonalButton(
              onClick = onSharePin,
              modifier = Modifier.weight(1f).height(48.dp).testTag("share_pin_button"),
              shape = MaterialTheme.shapes.small,
            ) {
              Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = stringResource(R.string.cd_share_icon),
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = stringResource(R.string.cta_share_pin), maxLines = 1)
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onCopyGps,
              modifier = Modifier.weight(1f).height(48.dp).testTag("copy_gps_button"),
              shape = MaterialTheme.shapes.small,
            ) {
              Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_icon),
                modifier = Modifier.size(17.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = stringResource(R.string.cta_copy_gps), maxLines = 1)
            }
            if (showMapButton) {
              OutlinedButton(
                onClick = { onOpenInMaps(gpsState.latitude, gpsState.longitude) },
                modifier = Modifier.weight(1f).height(48.dp).testTag("open_maps_button"),
                shape = MaterialTheme.shapes.small,
              ) {
                Icon(
                  imageVector = Icons.Filled.Map,
                  contentDescription = null,
                  modifier = Modifier.size(17.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.cta_open_maps), maxLines = 1)
              }
            }
          }
        }

        is GpsLockState.Error -> {
          GpsHeaderRow(
            icon = {
              Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = stringResource(R.string.cd_warning_icon),
                tint = brandColors.warningAmber,
              )
            },
            badgeText = "GPS SIGNAL UNAVAILABLE",
            badgeContainer = brandColors.warningAmberContainer,
            badgeContent = brandColors.onWarningAmberContainer,
          )
          Text(
            text = gpsState.message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = onRequestLocation,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("retry_gps_error_button"),
            shape = MaterialTheme.shapes.small,
          ) {
            Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Retry GPS Lock")
          }
        }
      }
    }
  }
}

@Composable
private fun GpsHeaderRow(
  icon: @Composable () -> Unit,
  badgeText: String,
  badgeContainer: Color,
  badgeContent: Color,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    icon()
    Surface(color = badgeContainer, shape = RoundedCornerShape(50)) {
      Text(
        text = badgeText,
        style = MaterialTheme.typography.labelSmall,
        color = badgeContent,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      )
    }
  }
}

@Composable
fun UrgentHazardAlertBanner(
  isPowerNearWater: Boolean,
  selectedEmergency: EmergencyType,
  modifier: Modifier = Modifier,
) {
  val brandColors = LocalBrandStatusColors.current
  val showBanner = isPowerNearWater || selectedEmergency == EmergencyType.SEWAGE_BACKUP

  AnimatedVisibility(
    visible = showBanner,
    enter = fadeIn() + expandVertically(),
    exit = fadeOut() + shrinkVertically(),
    modifier = modifier,
  ) {
    Card(
      modifier = Modifier.fillMaxWidth(),
      shape = MaterialTheme.shapes.medium,
      colors = CardDefaults.cardColors(containerColor = brandColors.urgentBanner),
      border = BorderStroke(1.dp, brandColors.urgentCall.copy(alpha = 0.5f)),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
      ) {
        Icon(
          imageVector = Icons.Filled.Warning,
          contentDescription = stringResource(R.string.cd_warning_icon),
          tint = brandColors.urgentCall,
          modifier = Modifier.size(24.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text =
              if (isPowerNearWater) "ELECTRICAL HAZARD ALERT"
              else "CATEGORY 3 CONTAMINATION WARNING",
            style = MaterialTheme.typography.labelLarge,
            color = brandColors.onUrgentBanner,
          )
          Text(
            text =
              if (isPowerNearWater)
                "Stay out of standing water near outlets or appliances. Shut off your main breaker only if dry to reach, and tell dispatch immediately on the call."
              else
                "Avoid direct contact with sewage backup water. Keep people and pets clear until our certified sanitization crew arrives.",
            style = MaterialTheme.typography.bodySmall,
            color = brandColors.onUrgentBanner.copy(alpha = 0.92f),
          )
        }
      }
    }
  }
}

@Composable
fun PersistentCallBar(
  onCallClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val brandColors = LocalBrandStatusColors.current
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = brandColors.heroNavy,
    tonalElevation = 4.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Icon(
          imageVector = Icons.Filled.Shield,
          contentDescription = stringResource(R.string.cd_shield_icon),
          tint = brandColors.activeEmerald,
          modifier = Modifier.size(20.dp),
        )
        Column {
          Text(
            text = "24/7 Atlanta Emergency Line",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
          )
          Text(
            text = stringResource(R.string.dispatch_phone_display),
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.8f),
          )
        }
      }
      Button(
        onClick = onCallClick,
        shape = RoundedCornerShape(50),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = brandColors.urgentCall,
            contentColor = Color.White,
          ),
        modifier = Modifier.height(48.dp).testTag("sticky_call_button"),
      ) {
        Icon(
          imageVector = Icons.Filled.Call,
          contentDescription = stringResource(R.string.cd_call_icon),
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Call Now")
      }
    }
  }
}

@Composable
fun ServiceDirectoryCard(
  service: RestorationService,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val icon =
    when (service.id) {
      "water_damage" -> Icons.Filled.WaterDamage
      "water_extraction" -> Icons.Filled.WaterDrop
      "flood_cleanup" -> Icons.Filled.CleaningServices
      "mold_remediation" -> Icons.Filled.Shield
      "sewage_cleanup" -> Icons.Filled.Sanitizer
      else -> Icons.Filled.Thunderstorm
    }

  Card(
    modifier =
      modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag("service_card_${service.id}"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(46.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp),
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = service.badge,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
        Text(
          text = service.title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = service.description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Icon(
        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
        contentDescription = "Open ${service.title} page in browser",
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
fun OfficialWebsiteFooter(
  onWebsiteClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier =
      modifier
        .fillMaxWidth()
        .clickable(onClick = onWebsiteClick)
        .testTag("website_footer_card"),
    shape = MaterialTheme.shapes.medium,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
      ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Filled.Language,
        contentDescription = stringResource(R.string.cd_website_icon),
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(24.dp),
      )
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = stringResource(R.string.footer_official_site_label),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = AtlantaHubConfig.WEBSITE_URL,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "24/7 Atlanta Emergency Dispatch • ${AtlantaHubConfig.PHONE_DISPLAY}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
        contentDescription = stringResource(R.string.cta_visit_website),
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}
