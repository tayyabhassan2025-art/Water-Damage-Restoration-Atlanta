package com.example

import android.Manifest
import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.AtlantaHubConfig
import com.example.ui.components.PersistentCallBar
import com.example.ui.screens.EmergencyHomeScreen
import com.example.ui.screens.GpsDispatchScreen
import com.example.ui.screens.SafetyAndHubScreen
import com.example.ui.theme.WaterRestoreTheme
import com.example.util.EmergencyIntents
import com.example.viewmodel.EmergencyDispatchViewModel
import kotlinx.coroutines.launch

const val ROUTE_EMERGENCY = "emergency"
const val ROUTE_DISPATCH = "dispatch"
const val ROUTE_SAFETY = "safety"

private data class TopLevelDestination(
  val route: String,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val TopDestinations =
  listOf(
    TopLevelDestination(
      route = ROUTE_EMERGENCY,
      labelRes = R.string.nav_emergency,
      selectedIcon = Icons.Filled.Call,
      unselectedIcon = Icons.Outlined.Call,
      testTag = "nav_emergency",
    ),
    TopLevelDestination(
      route = ROUTE_DISPATCH,
      labelRes = R.string.nav_gps_dispatch,
      selectedIcon = Icons.Filled.GpsFixed,
      unselectedIcon = Icons.Outlined.GpsFixed,
      testTag = "nav_gps_dispatch",
    ),
    TopLevelDestination(
      route = ROUTE_SAFETY,
      labelRes = R.string.nav_safety_hub,
      selectedIcon = Icons.Filled.Shield,
      unselectedIcon = Icons.Outlined.Shield,
      testTag = "nav_safety_hub",
    ),
  )

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      WaterRestoreTheme {
        WaterRestoreApp()
      }
    }
  }
}

@Composable
fun WaterRestoreApp(
  viewModel: EmergencyDispatchViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val clipboardManager = LocalClipboardManager.current
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val navController = rememberNavController()
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_EMERGENCY

  val locationPermissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
      val granted =
        permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
          permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
      val activity = context as? Activity
      val shouldShowRationale =
        activity != null &&
          (ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.ACCESS_FINE_LOCATION,
          ) ||
            ActivityCompat.shouldShowRequestPermissionRationale(
              activity,
              Manifest.permission.ACCESS_COARSE_LOCATION,
            ))
      viewModel.onPermissionResult(granted = granted, shouldShowRationale = shouldShowRationale)
    }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshGpsIfPermitted()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  fun showMessage(msg: String) {
    scope.launch { snackbarHostState.showSnackbar(msg) }
  }

  val requestGpsLock: () -> Unit = {
    locationPermissionLauncher.launch(
      arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
      )
    )
  }

  val callDispatch: () -> Unit = {
    val err = EmergencyIntents.dialDispatch(context)
    if (err != null) showMessage(err)
  }

  val sendSmsDispatch: () -> Unit = {
    val err = EmergencyIntents.sendGpsSms(context, uiState.buildDispatchSummary())
    if (err != null) showMessage(err)
  }

  val sharePin: () -> Unit = {
    EmergencyIntents.shareDispatchPacket(context, uiState.buildDispatchSummary())
  }

  val copyGps: () -> Unit = {
    clipboardManager.setText(AnnotatedString(uiState.buildDispatchSummary()))
    showMessage(context.getString(R.string.msg_gps_copied))
  }

  val openMapsPin: (Double, Double) -> Unit = { lat, lng ->
    val err = EmergencyIntents.openInMaps(context, lat, lng, "Emergency Water Damage Location")
    if (err != null) showMessage(err)
  }

  val openHubInMaps: () -> Unit = {
    val err =
      EmergencyIntents.openInMaps(
        context,
        AtlantaHubConfig.HUB_LAT,
        AtlantaHubConfig.HUB_LNG,
        "Water Damage Restore Atlanta",
      )
    if (err != null) showMessage(err)
  }

  val openWebsite: () -> Unit = {
    val err = EmergencyIntents.openWebsite(context)
    if (err != null) showMessage(err)
  }

  val navigateTopLevel: (String) -> Unit = { route ->
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.statusBars,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useNavRail) {
          Column(modifier = Modifier.fillMaxWidth()) {
            if (currentRoute == ROUTE_DISPATCH) {
              PersistentCallBar(onCallClick = callDispatch)
            }
            NavigationBar(
              windowInsets = WindowInsets.navigationBars,
            ) {
              TopDestinations.forEach { dest ->
                val selected = currentRoute == dest.route
                NavigationBarItem(
                  selected = selected,
                  onClick = { navigateTopLevel(dest.route) },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = stringResource(dest.labelRes),
                    )
                  },
                  label = { Text(stringResource(dest.labelRes)) },
                  modifier = Modifier.testTag(dest.testTag),
                )
              }
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useNavRail) {
          NavigationRail(
            modifier =
              Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets.navigationBars),
          ) {
            TopDestinations.forEach { dest ->
              val selected = currentRoute == dest.route
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTopLevel(dest.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = { Text(stringResource(dest.labelRes)) },
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }

        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .let { mod ->
                if (useNavRail) mod.windowInsetsPadding(WindowInsets.navigationBars) else mod
              },
          contentAlignment = Alignment.TopCenter,
        ) {
          Column(modifier = Modifier.widthIn(max = 760.dp).fillMaxSize()) {
            if (useNavRail && currentRoute == ROUTE_DISPATCH) {
              PersistentCallBar(onCallClick = callDispatch)
            }
            NavHost(
              navController = navController,
              startDestination = ROUTE_EMERGENCY,
              modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
              composable(ROUTE_EMERGENCY) {
                EmergencyHomeScreen(
                  uiState = uiState,
                  onCallNow = callDispatch,
                  onRequestLocation = requestGpsLock,
                  onOpenSettings = { EmergencyIntents.openAppLocationSettings(context) },
                  onSendSmsDispatch = sendSmsDispatch,
                  onSharePin = sharePin,
                  onCopyGps = copyGps,
                  onOpenInMaps = openMapsPin,
                  onSelectEmergency = viewModel::selectEmergency,
                  onNavigateToDispatchKit = { navigateTopLevel(ROUTE_DISPATCH) },
                  onOpenServicePage = { service ->
                    val err = EmergencyIntents.openUrl(context, service.serviceUrl)
                    if (err != null) showMessage(err)
                  },
                  onOpenWebsite = openWebsite,
                )
              }
              composable(ROUTE_DISPATCH) {
                GpsDispatchScreen(
                  uiState = uiState,
                  onRequestLocation = requestGpsLock,
                  onOpenSettings = { EmergencyIntents.openAppLocationSettings(context) },
                  onSendSmsDispatch = sendSmsDispatch,
                  onSharePin = sharePin,
                  onCopyGps = copyGps,
                  onOpenInMaps = openMapsPin,
                  onSelectEmergency = viewModel::selectEmergency,
                  onSetWaterShutOff = viewModel::setWaterShutOff,
                  onTogglePowerNearWater = viewModel::togglePowerNearWater,
                  onSelectWaterDepth = viewModel::selectWaterDepth,
                )
              }
              composable(ROUTE_SAFETY) {
                SafetyAndHubScreen(
                  uiState = uiState,
                  onToggleSafetyStep = viewModel::toggleSafetyStep,
                  onCallNow = callDispatch,
                  onOpenHubInMaps = openHubInMaps,
                  onOpenWebsite = openWebsite,
                )
              }
            }
          }
        }
      }
    }
  }
}
