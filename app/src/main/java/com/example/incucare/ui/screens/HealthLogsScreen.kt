package com.example.incucare.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.incucare.ui.theme.AlertRed
import com.example.incucare.ui.theme.AmberOrange
import com.example.incucare.ui.theme.CyanBlue
import com.example.incucare.ui.theme.DarkBg
import com.example.incucare.ui.theme.DarkCardBg
import com.example.incucare.ui.theme.DarkCardBorder
import com.example.incucare.ui.theme.MintGreen
import com.example.incucare.ui.theme.SecondaryCardBg
import com.example.incucare.ui.theme.TextMuted
import com.example.incucare.ui.theme.TextPrimary
import com.example.incucare.ui.theme.TextSecondary

@Composable
fun HealthLogsScreen() {
    val context = LocalContext.current
    var selectedTimeFrame by remember { mutableStateOf("24h") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // 1. TOP HEADER BAR
        HeaderSection(
            onRefresh = {
                Toast.makeText(context, "Syncing Health Telemetry...", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 2. SYSTEM TELEMETRY HEALTH CARD
        SystemTelemetryHealthCard()

        Spacer(modifier = Modifier.height(16.dp))

        // 3. TELEMETRY TRENDS TIME FILTER
        TelemetryTrendsHeader(
            selectedTimeFrame = selectedTimeFrame,
            onSelectTimeFrame = { selectedTimeFrame = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 4. TEMPERATURE VARIANCE GRAPH CARD
        TempVarianceGraphCard()

        Spacer(modifier = Modifier.height(12.dp))

        // 5. RELATIVE HUMIDITY LOG GRAPH CARD
        HumidityLogGraphCard()

        Spacer(modifier = Modifier.height(16.dp))

        // 6. EVENTS & ANOMALY FEED HEADER
        EventsFeedHeader(
            onFilterClick = {
                Toast.makeText(context, "Filtering Event Feed by Severity...", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 7. ANOMALY LOG FEED CARDS LIST
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Log 1: Temp Spike Warning
            AnomalyLogCard(
                title = "Temporary Temp Spike (+0.8°C)",
                subtitle = "Internal Sensor Bay #2",
                description = "Resolved automatically by auxiliary exhaust fan activation. Chamber equalized in 6 minutes.",
                timeText = "Today, 04:15 AM",
                statusText = "Auto-Mitigated",
                statusColor = MintGreen,
                badgeText = "WARNING",
                badgeBg = AlertRed,
                badgeTextColor = Color.White,
                icon = Icons.Default.Warning,
                iconTint = AlertRed
            )

            // Log 2: Egg Turner Motor Confirmed
            AnomalyLogCard(
                title = "Egg Turner Motor Cycle Confirmed",
                subtitle = "Actuator Servo #A",
                description = "Tilt angle 45° achieved. Dual micro limit switches engaged within 4.2 seconds tolerance window.",
                timeText = "Today, 08:00 AM",
                statusText = "Cycle 42/84",
                statusColor = CyanBlue,
                badgeText = "RESOLVED / PASS",
                badgeBg = MintGreen,
                badgeTextColor = Color.Black,
                icon = Icons.Default.Autorenew,
                iconTint = MintGreen
            )

            // Log 3: Water Reservoir Low Notice
            AnomalyLogCard(
                title = "Water Reservoir Low (<20%)",
                subtitle = "Ultrasonic Float Sensor",
                description = "Depletion rate nominal. Manual demineralized water refill recommended within 12 hours.",
                timeText = "Yesterday, 11:30 PM",
                statusText = "● Awaiting Refill",
                statusColor = AmberOrange,
                badgeText = "NOTICE",
                badgeBg = AmberOrange,
                badgeTextColor = Color.Black,
                icon = Icons.Default.WaterDrop,
                iconTint = AmberOrange
            )

            // Log 4: Sensor Calibration Check
            AnomalyLogCard(
                title = "Sensor Calibration Check",
                subtitle = "Dual DHT22 & PT100 Probes",
                description = "Cross-probe variance measured at 0.08°C (Optimal boundary is <0.25°C). Drift correction idle.",
                timeText = "Yesterday, 06:00 PM",
                statusText = "✔ Calibrated",
                statusColor = CyanBlue,
                badgeText = "SYSTEM LOG",
                badgeBg = SecondaryCardBg,
                badgeTextColor = CyanBlue,
                icon = Icons.Default.Search,
                iconTint = CyanBlue
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 8. BOTTOM ACTION BUTTONS ROW
        BottomActionButtonsRow(
            onExportClick = {
                Toast.makeText(context, "Exporting Telemetry CSV Report...", Toast.LENGTH_SHORT).show()
            },
            onRunDiagnosticClick = {
                Toast.makeText(context, "Running Hardware Diagnostic Self-Test...", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun HeaderSection(onRefresh: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                com.example.incucare.ui.components.IncuCareLogo(size = 26.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Unit #01 - Brooder X",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = " - HEALTH LOGS",
                    color = MintGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MintGreen)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Connected • 2.4GHz",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SecondaryCardBg)
                    .border(1.dp, DarkCardBorder, CircleShape)
                    .clickable { onRefresh() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Sync",
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF14382F))
                    .border(1.dp, MintGreen.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = MintGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun SystemTelemetryHealthCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SYSTEM TELEMETRY HEALTH",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )

                Surface(
                    color = MintGreen,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "NOMINAL / HEALTHY",
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Large Value
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "98.2%",
                    color = TextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "STABILITY",
                    color = TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp),
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sub-metrics Side-by-Side Box
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Metric 1: 24H AVG TEMP
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = SecondaryCardBg),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Thermostat,
                                contentDescription = null,
                                tint = AmberOrange,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "24H AVG TEMP",
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "37.52",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = " °C ",
                                color = CyanBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 1.dp)
                            )
                            Text(
                                text = "±0.12°",
                                color = MintGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 1.dp)
                            )
                        }
                    }
                }

                // Metric 2: 24H AVG HUMIDITY
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = SecondaryCardBg),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WaterDrop,
                                contentDescription = null,
                                tint = CyanBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "24H AVG HUMIDITY",
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "55.4",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = " % ",
                                color = CyanBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 1.dp)
                            )
                            Text(
                                text = "Stable",
                                color = CyanBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 1.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryTrendsHeader(
    selectedTimeFrame: String,
    onSelectTimeFrame: (String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TELEMETRY TRENDS",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "Auto-updating (10s)",
                color = TextMuted,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4 Time Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("12h", "24h", "7 Days", "Full Cycle").forEach { frame ->
                val isSelected = selectedTimeFrame == frame
                Surface(
                    color = if (isSelected) SecondaryCardBg else DarkCardBg,
                    shape = RoundedCornerShape(8.dp),
                    border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, MintGreen.copy(alpha = 0.5f)) else androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectTimeFrame(frame) }
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = frame,
                            color = if (isSelected) MintGreen else TextMuted,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TempVarianceGraphCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(AmberOrange.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Thermostat,
                            contentDescription = null,
                            tint = AmberOrange,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Temperature Variance",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Safe envelope: 37.3°C – 37.7°C",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    color = SecondaryCardBg,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "LIVE 37.5°C",
                        color = MintGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Temperature Graph Canvas with Safe Envelope Band & 04:15 AM Spike Peak
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    // 1. Safe Envelope Band (Green Shaded Rectangle)
                    drawRect(
                        color = MintGreen.copy(alpha = 0.08f),
                        topLeft = Offset(0f, height * 0.4f),
                        size = Size(width, height * 0.35f)
                    )

                    // Envelope Dashed Boundary Lines
                    drawLine(
                        color = MintGreen.copy(alpha = 0.3f),
                        start = Offset(0f, height * 0.4f),
                        end = Offset(width, height * 0.4f),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                    drawLine(
                        color = MintGreen.copy(alpha = 0.3f),
                        start = Offset(0f, height * 0.75f),
                        end = Offset(width, height * 0.75f),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )

                    // 2. Temp Baseline & Spike Curve
                    val spikeX = width * 0.38f
                    val spikeY = height * 0.12f

                    // Spike vertical dashed line to bottom
                    drawLine(
                        color = Color(0xFFFF7675).copy(alpha = 0.5f),
                        start = Offset(spikeX, spikeY),
                        end = Offset(spikeX, height),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    )

                    val curvePath = Path().apply {
                        moveTo(0f, height * 0.58f)
                        lineTo(width * 0.28f, height * 0.58f)
                        cubicTo(
                            width * 0.33f, height * 0.58f,
                            width * 0.35f, spikeY,
                            spikeX, spikeY
                        )
                        cubicTo(
                            width * 0.41f, spikeY,
                            width * 0.43f, height * 0.58f,
                            width * 0.48f, height * 0.58f
                        )
                        lineTo(width, height * 0.58f)
                    }

                    drawPath(
                        path = curvePath,
                        color = MintGreen,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Peak Dot at Spike
                    drawCircle(
                        color = Color(0xFFFF7675),
                        radius = 4.dp.toPx(),
                        center = Offset(spikeX, spikeY)
                    )
                }

                // Callout Box at Spike Peak
                Surface(
                    color = Color(0xFF331A21),
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AlertRed.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(bottom = 60.dp)
                ) {
                    Text(
                        text = "⚠️ 04:15 AM Spike (+0.8°C)",
                        color = Color(0xFFFF7675),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // X-Axis Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "-24h (08:00)", color = TextMuted, fontSize = 10.sp)
                Text(text = "00:00", color = TextMuted, fontSize = 10.sp)
                Text(text = "04:15 AM", color = Color(0xFFFF7675), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(text = "06:00", color = TextMuted, fontSize = 10.sp)
                Text(text = "Now (08:00)", color = MintGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HumidityLogGraphCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(CyanBlue.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            tint = CyanBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Relative Humidity Log",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Optimal baseline: 55.0% RH",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    color = SecondaryCardBg,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "LIVE 55.4%",
                        color = CyanBlue,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Smooth Humidity Wave Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    // Baseline Dashed Line
                    drawLine(
                        color = CyanBlue.copy(alpha = 0.3f),
                        start = Offset(0f, height * 0.5f),
                        end = Offset(width, height * 0.5f),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    )

                    // Wave Curve
                    val wavePath = Path().apply {
                        moveTo(0f, height * 0.45f)
                        cubicTo(
                            width * 0.25f, height * 0.35f,
                            width * 0.45f, height * 0.55f,
                            width * 0.65f, height * 0.48f
                        )
                        cubicTo(
                            width * 0.8f, height * 0.42f,
                            width * 0.9f, height * 0.52f,
                            width, height * 0.5f
                        )
                    }

                    drawPath(
                        path = wavePath,
                        color = CyanBlue,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Reservoir Refill Point Dot
                    val dotX = width * 0.65f
                    val dotY = height * 0.48f
                    drawCircle(
                        color = AmberOrange,
                        radius = 4.dp.toPx(),
                        center = Offset(dotX, dotY)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // X-Axis Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "-24h", color = TextMuted, fontSize = 10.sp)
                Text(text = "-18h", color = TextMuted, fontSize = 10.sp)
                Text(text = "-12h", color = TextMuted, fontSize = 10.sp)
                Text(text = "Reservoir Refill", color = AmberOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(text = "Now", color = CyanBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EventsFeedHeader(onFilterClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Events & Anomaly Feed",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                color = SecondaryCardBg,
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "4 Today",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        Row(
            modifier = Modifier.clickable { onFilterClick() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Filter Severity",
                color = MintGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.FilterList,
                contentDescription = null,
                tint = MintGreen,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun AnomalyLogCard(
    title: String,
    subtitle: String,
    description: String,
    timeText: String,
    statusText: String,
    statusColor: Color,
    badgeText: String,
    badgeBg: Color,
    badgeTextColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SecondaryCardBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = title,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = subtitle,
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = badgeTextColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = description,
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = timeText,
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (statusText.contains("Auto") || statusText.contains("Calibrated")) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomActionButtonsRow(
    onExportClick: () -> Unit,
    onRunDiagnosticClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // EXPORT TELEMETRY BUTTON
        Card(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clickable { onExportClick() },
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(containerColor = SecondaryCardBg),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Export Telemetry C...",
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // RUN DIAGNOSTIC BUTTON
        Button(
            onClick = { onRunDiagnosticClick() },
            modifier = Modifier
                .weight(1.2f)
                .height(48.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MintGreen,
                contentColor = Color(0xFF0B1017)
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Autorenew,
                    contentDescription = null,
                    tint = Color(0xFF0B1017),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Run Diagnostic Self...",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, backgroundColor = 0xFF0B1017)
@Composable
fun HealthLogsPreview() {
    com.example.incucare.ui.theme.IncuCareTheme {
        HealthLogsScreen()
    }
}

