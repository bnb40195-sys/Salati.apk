package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.CityLocation
import com.example.data.services.QiblaCalculator
import com.example.ui.theme.GoldAccent
import kotlin.math.*

@Composable
fun QiblaScreen(
    currentAzimuth: Float,
    isSensorAvailable: Boolean,
    selectedCity: CityLocation,
    titleText: String = "اتجاه القبلة المشرفة",
    onBack: () -> Unit = {},
    onOpenDrawer: () -> Unit = {},
    onOpenCitySelector: () -> Unit = {},
    onStartCompass: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator }

    DisposableEffect(Unit) {
        onStartCompass()
        onDispose { }
    }

    // Calculate Qibla bearing and distance for the selected city (100% offline geodesic formula)
    val qiblaBearing = remember(selectedCity) {
        QiblaCalculator.calculateQiblaBearing(selectedCity.latitude, selectedCity.longitude).toFloat()
    }

    val distanceKm = remember(selectedCity) {
        QiblaCalculator.calculateDistanceToKaabaKm(selectedCity.latitude, selectedCity.longitude).toInt()
    }

    // Relative angle between current phone heading and Qibla direction
    val relativeAngle = (qiblaBearing - currentAzimuth + 360f) % 360f
    val isAligned = abs(relativeAngle) <= 3f || abs(relativeAngle - 360f) <= 3f

    // Vibrate when reaching alignment
    var hadAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !hadAligned) {
            hadAligned = true
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vibrator?.vibrate(100)
                }
            } catch (e: Exception) {
                // ignore
            }
        } else if (!isAligned) {
            hadAligned = false
        }
    }

    val glowColor by animateColorAsState(
        targetValue = if (isAligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
        label = "qibla_glow"
    )

    Column(
        modifier = modifier
            .testTag("qibla_screen")
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Bar matching Image 1: Back arrow on left, Hamburger drawer icon on right
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("qibla_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("qibla_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "القائمة",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            Text(
                text = titleText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            // City Button with dropdown icon
            Surface(
                onClick = onOpenCitySelector,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                border = androidx.compose.foundation.BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${selectedCity.nameAr} (${selectedCity.countryAr}) • زاوية القبلة: ${qiblaBearing.toInt()}°",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Text(
                text = "المسافة المباشرة إلى الكعبة المشرفة: $distanceKm كم",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isSensorAvailable) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                } else {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                },
                modifier = Modifier
                    .padding(top = 6.dp)
                    .testTag("qibla_auto_status_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (isSensorAvailable) Icons.Filled.Explore else Icons.Filled.Warning,
                        contentDescription = null,
                        tint = if (isSensorAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isSensorAvailable) "البوصلة نشطة تلقائياً" else "حساس البوصلة غير متوفر في الجهاز",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSensorAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Live Compass Dial Canvas
        Box(
            modifier = Modifier
                .size(280.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            // Compass Outer Dial rotating opposite to device azimuth
            val tickSecondaryColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(-currentAzimuth)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f - 10.dp.toPx()

                // Draw outer ring
                drawCircle(
                    color = glowColor,
                    radius = radius,
                    style = Stroke(width = 3.dp.toPx())
                )

                // Draw degree tick marks
                for (angle in 0 until 360 step 30) {
                    val angleRad = Math.toRadians(angle.toDouble())
                    val isCardinal = angle % 90 == 0
                    val tickLen = if (isCardinal) 14.dp.toPx() else 8.dp.toPx()
                    val startX = center.x + (radius - tickLen) * sin(angleRad).toFloat()
                    val startY = center.y - (radius - tickLen) * cos(angleRad).toFloat()
                    val endX = center.x + radius * sin(angleRad).toFloat()
                    val endY = center.y - radius * cos(angleRad).toFloat()

                    drawLine(
                        color = if (isCardinal) GoldAccent else tickSecondaryColor,
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = if (isCardinal) 3.dp.toPx() else 1.5.dp.toPx()
                    )
                }
            }

            val alignedNeedleColor = MaterialTheme.colorScheme.primary
            val unalignedNeedleColor = GoldAccent
            val oppositeNeedleColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)

            // Fixed Center Needle Pointer
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(relativeAngle)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val needleLen = size.minDimension / 2f - 24.dp.toPx()

                // Top Qibla needle (Gold/Primary)
                val topPath = Path().apply {
                    moveTo(center.x, center.y - needleLen)
                    lineTo(center.x - 12.dp.toPx(), center.y)
                    lineTo(center.x + 12.dp.toPx(), center.y)
                    close()
                }
                drawPath(
                    path = topPath,
                    color = if (isAligned) alignedNeedleColor else unalignedNeedleColor
                )

                // Bottom opposite needle
                val bottomPath = Path().apply {
                    moveTo(center.x, center.y + needleLen * 0.7f)
                    lineTo(center.x - 10.dp.toPx(), center.y)
                    lineTo(center.x + 10.dp.toPx(), center.y)
                    close()
                }
                drawPath(
                    path = bottomPath,
                    color = oppositeNeedleColor
                )

                // Center pivot circle
                drawCircle(
                    color = if (isAligned) alignedNeedleColor else unalignedNeedleColor,
                    radius = 8.dp.toPx(),
                    center = center
                )
            }

            // Center Kaaba Icon Badge
            Surface(
                shape = CircleShape,
                modifier = Modifier.size(46.dp),
                color = if (isAligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Place,
                        contentDescription = "Kaaba",
                        tint = if (isAligned) MaterialTheme.colorScheme.onPrimary else GoldAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Direction & Alignment Status Banner
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isAligned) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                else MaterialTheme.colorScheme.surface
            ),
            border = if (isAligned) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 72.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isAligned) Icons.Filled.CheckCircle else Icons.Filled.Navigation,
                        contentDescription = null,
                        tint = if (isAligned) MaterialTheme.colorScheme.primary else GoldAccent,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (isAligned) "أنت تواجه الكعبة المشرفة بدقة!" else "وجّه هاتفك حتى يتطابق السهم الذهبي مع الكعبة",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "الاتجاه الحالي للهاتف: ${currentAzimuth.toInt()}° • زاوية القبلة: ${qiblaBearing.toInt()}° • الفارق: ${relativeAngle.toInt()}°",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
