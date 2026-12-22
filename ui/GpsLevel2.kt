package com.example.pw16.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw16.viewmodel.GpsMapViewModel

@Composable
fun GpsLevel2(vm: GpsMapViewModel = viewModel()) {
    val objects by vm.filteredObjects.collectAsState()
    val userLoc by vm.userLocation.collectAsState()
    val selectedId by vm.selectedObjectId.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(selectedId) {
        val index = objects.indexOfFirst { it.id == selectedId }
        if (index >= 0) listState.animateScrollToItem(index)
    }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Середній GPS: InfoWindow + синхронізація списку", style = MaterialTheme.typography.titleMedium)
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
                        Text("${obj.id}. ${obj.name}", style = MaterialTheme.typography.titleSmall)
                        Text("${obj.type.label} • Відстань: ${vm.distanceKmTo(obj, userLoc)}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}