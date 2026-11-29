package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CityLocation
import com.example.ui.components.IslamicTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
    city: CityLocation,
    qiblaBearing: Double,
    distanceKm: Double,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current

    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetSensor = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sm == null || (rotationSensor == null && (accelSensor == null || magnetSensor == null))) {
            hasSensor = false
            onDispose { }
        } else {
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            val rotMatrix = FloatArray(9)
            val orientation = FloatArray(3)

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                            SensorManager.getOrientation(rotMatrix, orientation)
                            val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
                            deviceAzimuth = deg
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            if (SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                                SensorManager.getOrientation(rotMatrix, orientation)
                                val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
                                deviceAzimuth = deg
                            }
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        }
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            if (rotationSensor != null) {
                sm.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            } else {
                sm.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
                sm.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_UI)
            }

            onDispose {
                sm.unregisterListener(listener)
            }
        }
    }

    val needleRotation by animateFloatAsState(
        targetValue = (qiblaBearing.toFloat() - deviceAzimuth),
        label = "qibla_needle"
    )
    val dialRotation by animateFloatAsState(
        targetValue = -deviceAzimuth,
        label = "compass_dial"
    )

    val diff = abs(((qiblaBearing - deviceAzimuth + 540.0) % 360.0) - 180.0)
    val isAligned = hasSensor && diff <= 5.0

    val compassCd = stringResource(R.string.cd_qibla_compass)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        IslamicTopBar(
            title = strings.qiblaDirection,
            subtitle = city.nameAr,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isAligned) EmeraldDeep else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = if (isAligned) strings.qiblaAligned else strings.qiblaTurnHint,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (isAligned) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            // Custom Canvas Compass Dial + Qibla Needle + Kaaba Indicator
            Box(
                modifier = Modifier
                    .size(290.dp)
                    .semantics { contentDescription = compassCd },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = size.minDimension * 0.44f

                    drawCircle(
                        color = ObsidianBlack,
                        radius = radius + 16f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = if (isAligned) GoldBright else GoldPrimary,
                        radius = radius + 16f,
                        center = Offset(cx, cy),
                        style = Stroke(width = if (isAligned) 8f else 5f)
                    )

                    // Rotate tick marks with device North
                    rotate(dialRotation, pivot = Offset(cx, cy)) {
                        for (deg in 0 until 360 step 15) {
                            val rad = (deg - 90) * PI / 180.0
                            val inner = if (deg % 90 == 0) radius * 0.78f else radius * 0.88f
                            val outer = radius * 0.96f
                            drawLine(
                                color = if (deg == 0) Color.Red else GoldPrimary.copy(alpha = 0.65f),
                                start = Offset(cx + (inner * cos(rad)).toFloat(), cy + (inner * sin(rad)).toFloat()),
                                end = Offset(cx + (outer * cos(rad)).toFloat(), cy + (outer * sin(rad)).toFloat()),
                                strokeWidth = if (deg % 90 == 0) 5f else 2f
                            )
                        }
                    }

                    // Rotate Qibla Pointer toward Kaaba
                    rotate(needleRotation, pivot = Offset(cx, cy)) {
                        val arrowPath = Path().apply {
                            moveTo(cx, cy - radius * 0.75f)
                            lineTo(cx - 18f, cy + 16f)
                            lineTo(cx, cy)
                            lineTo(cx + 18f, cy + 16f)
                            close()
                        }
                        drawPath(arrowPath, color = if (isAligned) GoldBright else GoldPrimary)

                        // Kaaba miniature emblem at tip
                        val kSize = 26f
                        drawRect(
                            color = ObsidianBlack,
                            topLeft = Offset(cx - kSize / 2f, cy - radius * 0.88f),
                            size = Size(kSize, kSize)
                        )
                        drawRect(
                            color = GoldBright,
                            topLeft = Offset(cx - kSize / 2f, cy - radius * 0.88f),
                            size = Size(kSize, kSize),
                            style = Stroke(width = 3f)
                        )
                        drawLine(
                            color = GoldBright,
                            start = Offset(cx - kSize / 2f, cy - radius * 0.88f + 7f),
                            end = Offset(cx + kSize / 2f, cy - radius * 0.88f + 7f),
                            strokeWidth = 3f
                        )
                    }

                    drawCircle(color = EmeraldDeep, radius = 14f, center = Offset(cx, cy))
                    drawCircle(color = GoldBright, radius = 14f, center = Offset(cx, cy), style = Stroke(3f))
                }
            }

            if (!hasSensor) {
                Text(
                    text = strings.noSensorFallback,
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            // Bearing & Distance Summary Card
            Card(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(strings.qiblaAngle, fontFamily = CairoFontFamily, fontSize = 12.sp, color = GoldBright)
                        Text(
                            text = "${qiblaBearing.roundToInt()}°",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = PureWhite
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(strings.distanceToMecca, fontFamily = CairoFontFamily, fontSize = 12.sp, color = GoldBright)
                        Text(
                            text = "${distanceKm.roundToInt()} كم",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = PureWhite
                        )
                    }
                }
            }
        }
    }
}
