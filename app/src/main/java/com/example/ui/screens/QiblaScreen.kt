package com.example.ui.screens

import com.example.ui.cityLabel

import android.Manifest
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.AnisApplication
import com.example.R
import com.example.ui.components.AnisCard
import com.example.ui.components.AnisIconBadge
import com.example.ui.components.AnisTopBar
import com.example.ui.theme.AnisThemeTokens
import com.example.ui.theme.mihrabPanel
import com.example.ui.theme.MihrabOctagon
import com.example.ui.viewmodel.MainViewModel
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.ui.res.stringResource

@Composable
fun QiblaScreen(
    app: AnisApplication,
    mainVm: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val settings by mainVm.settings.collectAsStateWithLifecycle()

    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_HIGH) }
    var sensorsAvailable by remember { mutableStateOf(true) }

    val qiblaBearing = remember(settings.latitude, settings.longitude) {
        app.prayerRepo.calculateQiblaBearing(settings.latitude, settings.longitude).toFloat()
    }
    val distanceKm = remember(settings.latitude, settings.longitude) {
        app.prayerRepo.calculateDistanceToMakkahKm(settings.latitude, settings.longitude)
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) mainVm.detectLocationAndRefresh(context)
    }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotationSensor == null && (accel == null || magnet == null)) {
            sensorsAvailable = false
        }

        val lastAccel = FloatArray(3)
        val lastMagnet = FloatArray(3)
        var hasAccel = false
        var hasMagnet = false
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        deviceAzimuth = (deg + 360f) % 360f
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, lastAccel, 0, 3)
                        hasAccel = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, lastMagnet, 0, 3)
                        hasMagnet = true
                    }
                }
                if (rotationSensor == null && hasAccel && hasMagnet) {
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMagnet)) {
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        deviceAzimuth = (deg + 360f) % 360f
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                sensorAccuracy = accuracy
            }
        }

        if (rotationSensor != null) {
            sm.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accel?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magnet?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        onDispose {
            sm.unregisterListener(listener)
        }
    }

    val diffRaw = ((qiblaBearing - deviceAzimuth) + 540f) % 360f - 180f
    val isAligned = sensorsAvailable && abs(diffRaw) <= 6f
    val animatedNeedleRotation by animateFloatAsState(
        targetValue = qiblaBearing - deviceAzimuth,
        animationSpec = spring(stiffness = 200f),
        label = "qibla_needle"
    )
    val animatedDialRotation by animateFloatAsState(
        targetValue = -deviceAzimuth,
        animationSpec = spring(stiffness = 200f),
        label = "compass_dial"
    )

    val tokens = AnisThemeTokens.colors
    val goldColor = tokens.gold
    val emeraldColor = MaterialTheme.colorScheme.secondary
    val panelColor = mihrabPanel(1f)
    val ringColor = tokens.glassBorderBottom

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        AnisTopBar(
            title = "اتجاه القبلة",
            subtitle = if (distanceKm >= 5.0) {
                stringResource(R.string.qibla_distance, cityLabel(settings.cityName, settings.cityEn), distanceKm.roundToInt())
            } else {
                cityLabel(settings.cityName, settings.cityEn)
            },
            onBack = onBack,
            actions = {
                OutlinedButton(
                    onClick = { locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, goldColor.copy(alpha = 0.52f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = tokens.glassFillTop,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = goldColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تحديث الموقع", fontWeight = FontWeight.SemiBold)
                }
            }
        )

        if (!sensorsAvailable) {
            AnisCard(
                borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.50f),
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AnisIconBadge(icon = Icons.Rounded.Warning, accentColor = MaterialTheme.colorScheme.error, size = 40.dp)
                    Text(
                        text = stringResource(R.string.qibla_no_sensor, qiblaBearing.roundToInt()),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else if (sensorAccuracy == SensorManager.SENSOR_STATUS_UNRELIABLE || sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW) {
            AnisCard(
                borderColor = goldColor.copy(alpha = 0.45f),
                contentPadding = PaddingValues(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.qibla_calibrate),
                    style = MaterialTheme.typography.bodyMedium,
                    color = goldColor
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = tokens.glassFillTop,
                border = BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            if (isAligned) emeraldColor.copy(alpha = 0.8f) else tokens.glassBorderTop,
                            if (isAligned) goldColor.copy(alpha = 0.7f) else tokens.glassBorderBottom
                        )
                    )
                ),
                modifier = Modifier.size(306.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    // مِحراب watermark behind the compass: the same eight-point motif as the rest of the app.
                    MihrabOctagon(
                        modifier = Modifier.size(300.dp),
                        color = goldColor.copy(alpha = 0.12f)
                    )
                    Canvas(modifier = Modifier.size(288.dp)) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Outer compass ring
                        drawCircle(
                            color = if (isAligned) emeraldColor else ringColor,
                            radius = radius - 8.dp.toPx(),
                            center = center,
                            style = Stroke(width = if (isAligned) 5.dp.toPx() else 2.dp.toPx())
                        )

                        // Rotating dial ticks
                        rotate(degrees = animatedDialRotation, pivot = center) {
                            for (deg in 0 until 360 step 15) {
                                val isCardinal = deg % 90 == 0
                                val tickLen = if (isCardinal) 18.dp.toPx() else 9.dp.toPx()
                                rotate(degrees = deg.toFloat(), pivot = center) {
                                    drawLine(
                                        color = if (deg == 0) goldColor else ringColor,
                                        start = Offset(center.x, 12.dp.toPx()),
                                        end = Offset(center.x, 12.dp.toPx() + tickLen),
                                        strokeWidth = if (isCardinal) 3.dp.toPx() else 1.5.dp.toPx()
                                    )
                                }
                            }
                        }

                        // Qibla pointer needle toward Kaaba
                        rotate(degrees = animatedNeedleRotation, pivot = center) {
                            val needlePath = Path().apply {
                                moveTo(center.x, center.y - radius + 34.dp.toPx())
                                lineTo(center.x - 14.dp.toPx(), center.y)
                                lineTo(center.x + 14.dp.toPx(), center.y)
                                close()
                            }
                            drawPath(needlePath, color = if (isAligned) emeraldColor else goldColor)

                            // Kaaba emblem at needle tip
                            drawRect(
                                color = panelColor,
                                topLeft = Offset(center.x - 10.dp.toPx(), center.y - radius + 16.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(20.dp.toPx(), 20.dp.toPx())
                            )
                            drawRect(
                                color = goldColor,
                                topLeft = Offset(center.x - 10.dp.toPx(), center.y - radius + 16.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(20.dp.toPx(), 20.dp.toPx()),
                                style = Stroke(width = 1.2.dp.toPx())
                            )
                            drawLine(
                                color = goldColor,
                                start = Offset(center.x - 10.dp.toPx(), center.y - radius + 22.dp.toPx()),
                                end = Offset(center.x + 10.dp.toPx(), center.y - radius + 22.dp.toPx()),
                                strokeWidth = 2.5.dp.toPx()
                            )
                        }

                        drawCircle(color = goldColor, radius = 8.dp.toPx(), center = center)
                    }
                }
            }
        }

        AnisCard(
            borderColor = (if (isAligned) emeraldColor else goldColor).copy(alpha = 0.48f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnisIconBadge(
                    iconRes = R.drawable.ic_home_qibla,
                    accentColor = if (isAligned) emeraldColor else goldColor,
                    size = 44.dp
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isAligned) "أنت متجه نحو القبلة المشرفة" else stringResource(R.string.qibla_bearing, qiblaBearing.roundToInt()),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isAligned) emeraldColor else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.qibla_device_heading, deviceAzimuth.roundToInt()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
