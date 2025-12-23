package com.example.custom_gps_pointer.ui.screens

import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onPointSaved: (String, String?, Double, Double) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val moscow = LatLng(55.751244, 37.618423)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(moscow, 10f)
    }

    var selectedLocation by remember { mutableStateOf<LatLng?>(null) }
    var pointName by remember { mutableStateOf("") }
    var pointAddress by remember { mutableStateOf<String?>(null) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showManualDialog by remember { mutableStateOf(false) }

    val geocoder = remember { Geocoder(context, Locale.getDefault()) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Выбор точки", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                FloatingActionButton(
                    onClick = { showManualDialog = true },
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color.White,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Ввести вручную")
                }
                
                if (selectedLocation != null) {
                    FloatingActionButton(
                        onClick = { showSaveDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Сохранить")
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                onMapLongClick = { latLng ->
                    selectedLocation = latLng
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            try {
                                val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
                                pointAddress = addresses?.firstOrNull()?.getAddressLine(0)
                            } catch (e: Exception) {
                                pointAddress = "Неизвестный адрес"
                            }
                        }
                    }
                }
            ) {
                selectedLocation?.let {
                    Marker(
                        state = MarkerState(position = it),
                        title = "Выбранная точка",
                        snippet = pointAddress
                    )
                }
            }

            // Save Dialog
            if (showSaveDialog) {
                AlertDialog(
                    onDismissRequest = { showSaveDialog = false },
                    title = { Text("Сохранить точку", color = MaterialTheme.colorScheme.primary) },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = pointName,
                                onValueChange = { pointName = it },
                                label = { Text("Название (например: Дом)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Адрес: ${pointAddress ?: "Не определен"}", style = MaterialTheme.typography.bodySmall)
                            Text("Координаты: ${String.format("%.4f", selectedLocation?.latitude)}, ${String.format("%.4f", selectedLocation?.longitude)}", style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                selectedLocation?.let {
                                    onPointSaved(pointName, pointAddress, it.latitude, it.longitude)
                                }
                                showSaveDialog = false
                                onBack()
                            },
                            enabled = pointName.isNotBlank()
                        ) {
                            Text("Сохранить")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showSaveDialog = false }) {
                            Text("Отмена")
                        }
                    }
                )
            }

            // Manual Entry Dialog
            if (showManualDialog) {
                var manualLat by remember { mutableStateOf("") }
                var manualLng by remember { mutableStateOf("") }
                var manualAddress by remember { mutableStateOf("") }
                var useAddress by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = { showManualDialog = false },
                    title = { Text("Ввод координат/адреса", color = MaterialTheme.colorScheme.primary) },
                    text = {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = !useAddress, onClick = { useAddress = false })
                                Text("Координаты")
                                Spacer(modifier = Modifier.width(16.dp))
                                RadioButton(selected = useAddress, onClick = { useAddress = true })
                                Text("Адрес")
                            }
                            
                            if (!useAddress) {
                                OutlinedTextField(
                                    value = manualLat,
                                    onValueChange = { manualLat = it },
                                    label = { Text("Широта (Lat)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = manualLng,
                                    onValueChange = { manualLng = it },
                                    label = { Text("Долгота (Lng)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            } else {
                                OutlinedTextField(
                                    value = manualAddress,
                                    onValueChange = { manualAddress = it },
                                    label = { Text("Введите адрес") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                scope.launch {
                                    if (useAddress) {
                                        withContext(Dispatchers.IO) {
                                            try {
                                                val addresses = geocoder.getFromLocationName(manualAddress, 1)
                                                val addr = addresses?.firstOrNull()
                                                if (addr != null) {
                                                    selectedLocation = LatLng(addr.latitude, addr.longitude)
                                                    pointAddress = addr.getAddressLine(0)
                                                    withContext(Dispatchers.Main) {
                                                        cameraPositionState.position = CameraPosition.fromLatLngZoom(selectedLocation!!, 15f)
                                                        showManualDialog = false
                                                    }
                                                }
                                            } catch (e: Exception) {}
                                        }
                                    } else {
                                        val lat = manualLat.toDoubleOrNull()
                                        val lng = manualLng.toDoubleOrNull()
                                        if (lat != null && lng != null) {
                                            selectedLocation = LatLng(lat, lng)
                                            cameraPositionState.position = CameraPosition.fromLatLngZoom(selectedLocation!!, 15f)
                                            showManualDialog = false
                                            // Trigger geocoding for address
                                            withContext(Dispatchers.IO) {
                                                try {
                                                    val addresses = geocoder.getFromLocation(lat, lng, 1)
                                                    pointAddress = addresses?.firstOrNull()?.getAddressLine(0)
                                                } catch (e: Exception) {
                                                    pointAddress = "Неизвестный адрес"
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        ) {
                            Text("Найти")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showManualDialog = false }) {
                            Text("Отмена")
                        }
                    }
                )
            }
        }
    }
}

