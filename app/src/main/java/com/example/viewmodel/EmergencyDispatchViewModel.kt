package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.location.LocationClient
import com.example.model.EmergencyDispatchUiState
import com.example.model.EmergencyType
import com.example.model.GpsLockState
import com.example.model.WaterDepth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EmergencyDispatchViewModel(application: Application) : AndroidViewModel(application) {

  private val locationClient = LocationClient(application.applicationContext)

  private val _uiState = MutableStateFlow(EmergencyDispatchUiState())
  val uiState: StateFlow<EmergencyDispatchUiState> = _uiState.asStateFlow()

  init {
    refreshGpsIfPermitted()
  }

  fun refreshGpsIfPermitted() {
    if (locationClient.hasLocationPermission()) {
      acquireGpsLocation()
    } else {
      _uiState.update { state ->
        if (state.gpsState is GpsLockState.PermissionDenied) state
        else state.copy(gpsState = GpsLockState.PermissionRequired)
      }
    }
  }

  fun onPermissionResult(granted: Boolean, shouldShowRationale: Boolean) {
    if (granted) {
      acquireGpsLocation()
    } else {
      _uiState.update {
        it.copy(gpsState = GpsLockState.PermissionDenied(permanentlyDenied = !shouldShowRationale))
      }
    }
  }

  fun acquireGpsLocation() {
    viewModelScope.launch {
      _uiState.update { it.copy(gpsState = GpsLockState.Acquiring) }
      val result = locationClient.acquireCurrentGpsLock()
      _uiState.update { it.copy(gpsState = result) }
    }
  }

  fun selectEmergency(type: EmergencyType) {
    _uiState.update { it.copy(selectedEmergency = type) }
  }

  fun setWaterShutOff(shutOff: Boolean?) {
    _uiState.update { it.copy(isWaterShutOff = shutOff) }
  }

  fun togglePowerNearWater(hazard: Boolean) {
    _uiState.update { it.copy(isPowerNearWater = hazard) }
  }

  fun selectWaterDepth(depth: WaterDepth) {
    _uiState.update { it.copy(waterDepth = depth) }
  }

  fun toggleSafetyStep(stepId: String) {
    _uiState.update { state ->
      state.copy(
        safetyChecklist =
          state.safetyChecklist.map { step ->
            if (step.id == stepId) step.copy(isChecked = !step.isChecked) else step
          }
      )
    }
  }
}
