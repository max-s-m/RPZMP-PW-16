package com.example.pw16.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw16.viewmodel.GpsMapViewModel

@Composable
fun GpsLevel1(vm: GpsMapViewModel = viewModel()) {
    val objects by vm.filteredObjects.collectAsState()
    val userLoc by vm.userLocation.collectAsState()
    val gpsMsg by vm.gpsStatusMessage.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        vm.onPermissionResult(granted)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Базовий GPS: маркери об'єктів і позиція користувача", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    permissionLauncher.launch(
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                    )
                },
                modifier = Modifier.weight(1f)
            ) { Text("Отримати GPS") }
            OutlinedButton(
                onClick = { vm.setSimulatedPositionNearSubstation() },
                modifier = Modifier.weight(1f)
            ) { Text("Тест-позиція") }
        }
        Text(gpsMsg, style = MaterialTheme.typography.bodySmall)
        GpsSubstationMap(
            objects = objects,
            userLocation = userLoc,
            selectedId = null,
            showInfoWindow = false,
            onMarkerClick = {}
        )
        Text("Синя точка — користувач, зелені маркери — об'єкти підстанції.", style = MaterialTheme.typography.bodySmall)
    }
}