package com.example.pw16.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw16.model.OperationalState
import com.example.pw16.model.StationObjectType
import com.example.pw16.viewmodel.GpsMapViewModel

/**
 * Просунутий рівень: GPS (LocationManager + обробка дозволів), інтерактивна мапа з InfoWindow,
 * фокусування на вибраному об'єкті та багаторівнева фільтрація/сортування списку.
 */
@Composable
fun GpsLevel3(vm: GpsMapViewModel = viewModel()) {
    val objects by vm.filteredObjects.collectAsState()
    val userLoc by vm.userLocation.collectAsState()
    val gpsMsg by vm.gpsStatusMessage.collectAsState()
    val selectedId by vm.selectedObjectId.collectAsState()
    val typeFilter by vm.typeFilter.collectAsState()
    val stateFilter by vm.stateFilter.collectAsState()
    val sortDesc by vm.sortByPowerDesc.collectAsState()

    val listState = rememberLazyListState()

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { res ->
        val ok = res[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                res[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        vm.onPermissionResult(ok)
    }

    LaunchedEffect(selectedId, objects) {
        val idx = objects.indexOfFirst { it.id == selectedId }
        if (idx >= 0) listState.animateScrollToItem(idx)
    }

    Box(modifier = Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Просунутий GPS + Мапа + Фільтри", style = MaterialTheme.typography.titleMedium)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = {
                        launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Оновити GPS") }
                OutlinedButton(
                    onClick = { vm.setSimulatedPositionNearSubstation() },
                    modifier = Modifier.weight(1f)
                ) { Text("Тест GPS") }
                OutlinedButton(onClick = { vm.toggleSortOrder() }) {
                    Text(if (sortDesc) "↓ МВт" else "↑ МВт")
                }
            }

            Text(gpsMsg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)

            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = typeFilter == null, onClick = { vm.setTypeFilter(null) }, label = { Text("Усі типи") })
                StationObjectType.entries.forEach { t ->
                    FilterChip(selected = typeFilter == t, onClick = { vm.setTypeFilter(t) }, label = { Text(t.label) })
                }
            }

            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = stateFilter == null, onClick = { vm.setStateFilter(null) }, label = { Text("Усі стани") })
                OperationalState.entries.forEach { st ->
                    FilterChip(selected = stateFilter == st, onClick = { vm.setStateFilter(st) }, label = { Text(st.label) })
                }
            }

            GpsSubstationMap(
                objects = objects,
                userLocation = userLoc,
                selectedId = selectedId,
                showInfoWindow = true,
                onMarkerClick = { vm.selectObject(it.id) }
            )

            LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                items(objects, key = { it.id }) { obj ->
                    val isSelected = obj.id == selectedId
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { vm.selectObject(obj.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${obj.id}. ${obj.name}", style = MaterialTheme.typography.titleSmall)
                                Text("${obj.powerMw} МВт", style = MaterialTheme.typography.titleSmall)
                            }
                            Text(
                                "${obj.type.label} • ${obj.state.label} • До вас: ${vm.distanceKmTo(obj, userLoc)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}