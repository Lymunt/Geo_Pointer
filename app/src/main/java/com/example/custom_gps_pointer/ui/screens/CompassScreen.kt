package com.example.custom_gps_pointer.ui.screens

import android.annotation.SuppressLint
import android.location.Location
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.custom_gps_pointer.data.GeoPoint
import com.example.custom_gps_pointer.ui.viewmodel.CompassViewModel
import com.example.custom_gps_pointer.ui.viewmodel.GeoPointViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("MissingPermission")
@Composable
fun CompassScreen(
    pointId: Int,
    geoViewModel: GeoPointViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val compassViewModel: CompassViewModel = viewModel()
    var targetPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var currentLocation by remember { mutableStateOf<Location?>(null) }
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val azimuth by compassViewModel.azimuth.collectAsState()
    val hasSensor by compassViewModel.hasRotationSensor.collectAsState()

    LaunchedEffect(pointId) {
        targetPoint = geoViewModel.getGeoPointById(pointId)
    }

    DisposableEffect(Unit) {
        compassViewModel.startListening()
        onDispose {
            compassViewModel.stopListening()
        }
    }

    // Refresh location periodically
    LaunchedEffect(Unit) {
        while (true) {
            try {
                fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            currentLocation = location
                        }
                    }
                    .addOnFailureListener {
                        // Логирование ошибки (Stability & Reliability)
                    }
            } catch (e: Exception) {
                // Обработка исключений
            }
            delay(2000) // Увеличиваем интервал для экономии батареи (Efficiency)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(targetPoint?.name ?: "Компас", fontWeight = FontWeight.Bold) },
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
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (targetPoint != null && currentLocation != null) {
                if (!hasSensor) {
                    Text(
                        text = "Внимание: Датчик вращения не найден. Компас может работать некорректно.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(16.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                
                val targetLocation = Location("").apply {
                    latitude = targetPoint!!.latitude
                    longitude = targetPoint!!.longitude
                }
                
                val bearing = currentLocation!!.bearingTo(targetLocation)
                val distance = currentLocation!!.distanceTo(targetLocation)
                val arrowDirection = bearing - azimuth

                Card(
                    modifier = Modifier.padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (distance < 1000) "${distance.toInt()} м" else "${String.format("%.2f", distance / 1000)} км",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "до цели",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))

                CompassArrow(direction = arrowDirection)
                
                Spacer(modifier = Modifier.height(48.dp))
                
                Text(
                    text = targetPoint!!.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = targetPoint!!.address ?: "Координаты: ${targetPoint!!.latitude}, ${targetPoint!!.longitude}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.padding(horizontal = 32.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            } else {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Определение местоположения...", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun CompassArrow(direction: Float) {
    val animatedDirection by animateFloatAsState(targetValue = direction)
    val primaryColor = MaterialTheme.colorScheme.primary
    
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(260.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.1f), Color.Transparent)
                )
            )
    ) {
        // Outer ring
        Canvas(modifier = Modifier.size(240.dp)) {
            drawCircle(
                color = primaryColor.copy(alpha = 0.2f),
                style = Stroke(width = 2.dp.toPx())
            )
        }
        
        // Arrow
        Canvas(modifier = Modifier.size(180.dp)) {
            rotate(degrees = animatedDirection) {
                val path = Path().apply {
                    // Top triangle (Green)
                    moveTo(size.width / 2, 0f)
                    lineTo(size.width * 0.4f, size.height / 2)
                    lineTo(size.width * 0.6f, size.height / 2)
                    close()
                }
                drawPath(path = path, color = primaryColor)
                
                val bottomPath = Path().apply {
                    // Bottom triangle (White/Grey)
                    moveTo(size.width / 2, size.height)
                    lineTo(size.width * 0.4f, size.height / 2)
                    lineTo(size.width * 0.6f, size.height / 2)
                    close()
                }
                drawPath(path = bottomPath, color = Color.LightGray)
            }
        }
    }
}

