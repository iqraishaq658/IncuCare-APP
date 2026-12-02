package com.example.incucare.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.incucare.ui.components.CircularGauge
import com.example.incucare.ui.components.SparklineGraph
import com.example.incucare.ui.theme.AlertRed
import com.example.incucare.ui.theme.AmberOrange
import com.example.incucare.ui.theme.BadgeActiveBg
import com.example.incucare.ui.theme.BadgeOffBg
import com.example.incucare.ui.theme.BadgeOnBg
import com.example.incucare.ui.theme.BadgeStandbyBg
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
fun DashboardScreen(
    onNavigateToCandling: () -> Unit = {},
    onNavigateToControls: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedPreset by remember { mutableStateOf("Chicken") }
    var isCandleCheckActive by remember { mutableStateOf(false) }
    var isEmergencyVentActive by remember { mutableStateOf(false) }
    var syncTimer by remember { mutableStateOf(4) }

    // Dynamic values based on selected preset
    val targetTemp = when (selectedPreset) {
        "Duck" -> "37.2°C"
        "Quail" -> "37.7°C"
        else -> "37.5°C"
    }
    val targetHumidity = when (selectedPreset) {
        "Duck" -> "65%"
        "Quail" -> "50%"
        else -> "55%"
    }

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
                Toast.makeText(context, "Syncing live telemetry...", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 2. ACTIVE INCUBATION PHASE CARD
        ActiveIncubationCard(selectedPreset = selectedPreset)

        Spacer(modifier = Modifier.height(16.dp))

        // 3. BIOLOGICAL TARGETS PRESETS
        BiologicalTargetsSection(
            selectedPreset = selectedPreset,
            onPresetSelected = { preset ->
                selectedPreset = preset
                Toast.makeText(context, "Preset changed to $preset", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 4. ENVIRONMENTAL METRICS (TEMP & RH LEVEL)
        EnvironmentalMetricsSection(
            targetTemp = targetTemp,
            targetHumidity = targetHumidity
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 5. ENVIRONMENTAL ACTUATORS (2x2 GRID)
        EnvironmentalActuatorsSection(
            isEmergencyVentActive = isEmergencyVentActive
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 6. TACTICAL CONTROLS
        TacticalControlsSection(
            isCandleCheckActive = isCandleCheckActive,
            isEmergencyVentActive = isEmergencyVentActive,
            onCandleCheckClick = {
                isCandleCheckActive = !isCandleCheckActive
                if (isCandleCheckActive) {
                    Toast.makeText(context, "Inspection Lamp ON (5000K)", Toast.LENGTH_SHORT).show()
                    onNavigateToCandling()
                } else {
                    Toast.makeText(context, "Inspection Lamp OFF", Toast.LENGTH_SHORT).show()
                }
            },
            onEmergencyVentClick = {
                isEmergencyVentActive = !isEmergencyVentActive
                val status = if (isEmergencyVentActive) "ACTIVE (Flushing CO2)" else "STANDBY"
                Toast.makeText(context, "Emergency Vent $status", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 7. FOOTER SENSOR STATUS
        FooterSensorStatus(syncSeconds = syncTimer)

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
                // Shield Logo Icon
                com.example.incucare.ui.components.IncuCareLogo(size = 26.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Unit #01 - Brooder X",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = " - DASHBOARD",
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
private fun ActiveIncubationCard(selectedPreset: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MintGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ACTIVE INCUBATION PHASE",
                        color = MintGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Hatch Window",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "14d remaining",
                        color = AmberOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Specimen Title
            Text(
                text = "Silkie $selectedPreset #A3",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Gauge & Day Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularGauge(
                    percentage = 0.33f,
                    size = 60.dp,
                    strokeWidth = 5.dp
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "Day 7",
                                color = TextPrimary,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = " / 21",
                                color = TextMuted,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                        Text(
                            text = "Stage 2: Organogenesis",
                            color = MintGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { 0.33f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape),
                        color = MintGreen,
                        trackColor = Color(0xFF1E2D3F),
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Set: Mar 02",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "Lockdown: Day 18",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BiologicalTargetsSection(
    selectedPreset: String,
    onPresetSelected: (String) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BIOLOGICAL TARGETS",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { }
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MintGreen,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Custom Spec",
                    color = MintGreen,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PresetCard(
                name = "Chicken",
                tempHumidity = "37.5°C • 55%",
                icon = Icons.Default.Egg,
                isSelected = selectedPreset == "Chicken",
                modifier = Modifier.weight(1f),
                onClick = { onPresetSelected("Chicken") }
            )
            PresetCard(
                name = "Duck",
                tempHumidity = "37.2°C • 65%",
                icon = Icons.Default.WaterDrop,
                isSelected = selectedPreset == "Duck",
                modifier = Modifier.weight(1f),
                onClick = { onPresetSelected("Duck") }
            )
            PresetCard(
                name = "Quail",
                tempHumidity = "37.7°C • 50%",
                icon = Icons.Default.Egg,
                isSelected = selectedPreset == "Quail",
                modifier = Modifier.weight(1f),
                onClick = { onPresetSelected("Quail") }
            )
        }
    }
}

@Composable
private fun PresetCard(
    name: String,
    tempHumidity: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val containerColor by animateColorAsState(
        if (isSelected) MintGreen else DarkCardBg,
        label = "presetBg"
    )
    val contentColor = if (isSelected) Color(0xFF0B1017) else TextPrimary
    val subtitleColor = if (isSelected) Color(0xFF152A22) else TextSecondary

    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = name,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = name,
                    color = contentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tempHumidity,
                color = subtitleColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun EnvironmentalMetricsSection(
    targetTemp: String,
    targetHumidity: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Temperature Metric Card
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Thermostat,
                            contentDescription = "TEMP",
                            tint = AmberOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "TEMP",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = Color(0xFF14382F),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "Optimal",
                            color = MintGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "37.6",
                        color = TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = " °C",
                        color = CyanBlue,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row {
                    Text(
                        text = "Target: $targetTemp ",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "(+0.1)",
                        color = MintGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                SparklineGraph(
                    lineColor = MintGreen,
                    points = listOf(0.3f, 0.4f, 0.35f, 0.48f, 0.52f, 0.45f, 0.5f, 0.55f)
                )
            }
        }

        // Relative Humidity Metric Card
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = DarkCardBg),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = "RH LEVEL",
                            tint = CyanBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "RH LEVEL",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        color = Color(0xFF132B3A),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "Normal",
                            color = CyanBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "56.2",
                        color = TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = " %",
                        color = CyanBlue,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row {
                    Text(
                        text = "Target: $targetHumidity ",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "(±3%)",
                        color = CyanBlue,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                SparklineGraph(
                    lineColor = CyanBlue,
                    points = listOf(0.5f, 0.45f, 0.48f, 0.42f, 0.55f, 0.52f, 0.6f, 0.58f)
                )
            }
        }
    }
}

@Composable
private fun EnvironmentalActuatorsSection(
    isEmergencyVentActive: Boolean
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ENVIRONMENTAL ACTUATORS",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "All Loops Controlled",
                color = CyanBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2x2 Grid of Actuator Cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Card 1: Heating Element
                ActuatorCard(
                    modifier = Modifier.weight(1f),
                    title = "Heating Element",
                    statusText = "Duty Cycle",
                    statusValue = "85% PWR",
                    statusColor = AmberOrange,
                    badgeText = "ACTIVE",
                    badgeBg = BadgeActiveBg,
                    badgeTextColor = Color.Black,
                    icon = Icons.Default.LocalFireDepartment,
                    iconTint = AmberOrange
                )

                // Card 2: Circulation Fan
                ActuatorCard(
                    modifier = Modifier.weight(1f),
                    title = "Circulation Fan",
                    statusText = "Flow Speed",
                    statusValue = if (isEmergencyVentActive) "1800 RPM" else "1200 RPM",
                    statusColor = CyanBlue,
                    badgeText = if (isEmergencyVentActive) "MAX" else "ON",
                    badgeBg = BadgeOnBg,
                    badgeTextColor = Color.Black,
                    icon = Icons.Default.Air,
                    iconTint = MintGreen
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Card 3: Turner Cradle
                ActuatorCard(
                    modifier = Modifier.weight(1f),
                    title = "Turner Cradle",
                    statusText = "Next Roll",
                    statusValue = "in 38m",
                    statusColor = TextPrimary,
                    badgeText = "STANDBY",
                    badgeBg = BadgeStandbyBg,
                    badgeTextColor = TextPrimary,
                    icon = Icons.Default.Autorenew,
                    iconTint = TextSecondary
                )

                // Card 4: Mist Generator
                ActuatorCard(
                    modifier = Modifier.weight(1f),
                    title = "Mist Generator",
                    statusText = "Vapor Bed",
                    statusValue = "Stable (56%)",
                    statusColor = CyanBlue,
                    badgeText = "OFF",
                    badgeBg = BadgeOffBg,
                    badgeTextColor = TextMuted,
                    icon = Icons.Default.WaterDrop,
                    iconTint = TextMuted
                )
            }
        }
    }
}

@Composable
private fun ActuatorCard(
    title: String,
    statusText: String,
    statusValue: String,
    statusColor: Color,
    badgeText: String,
    badgeBg: Color,
    badgeTextColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(SecondaryCardBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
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
                text = title,
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = statusText,
                    color = TextMuted,
                    fontSize = 10.sp
                )
                Text(
                    text = statusValue,
                    color = statusColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun TacticalControlsSection(
    isCandleCheckActive: Boolean,
    isEmergencyVentActive: Boolean,
    onCandleCheckClick: () -> Unit,
    onEmergencyVentClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "⚡ Tactical Controls",
                        color = MintGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Manual Override Ready",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Candle Check Button Card
                TacticalButtonCard(
                    modifier = Modifier.weight(1f),
                    title = "Candle Check",
                    subtitle = if (isCandleCheckActive) "LAMP ACTIVE" else "5000K inspection lamp",
                    icon = Icons.Default.Lightbulb,
                    iconBgColor = if (isCandleCheckActive) MintGreen else Color(0xFF14382F),
                    iconTint = if (isCandleCheckActive) Color.Black else MintGreen,
                    isActive = isCandleCheckActive,
                    onClick = onCandleCheckClick
                )

                // Emergency Vent Button Card
                TacticalButtonCard(
                    modifier = Modifier.weight(1f),
                    title = "Emergency Vent",
                    subtitle = if (isEmergencyVentActive) "FLUSHING CO2" else "Flush stale CO2 air",
                    icon = Icons.Default.Air,
                    iconBgColor = if (isEmergencyVentActive) AlertRed else Color(0xFF381A1A),
                    iconTint = if (isEmergencyVentActive) Color.White else AlertRed,
                    isActive = isEmergencyVentActive,
                    onClick = onEmergencyVentClick
                )
            }
        }
    }
}

@Composable
private fun TacticalButtonCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBgColor: Color,
    iconTint: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) SecondaryCardBg else SecondaryCardBg.copy(alpha = 0.6f)
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isActive) MintGreen.copy(alpha = 0.5f) else DarkCardBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                color = if (isActive) MintGreen else TextMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun FooterSensorStatus(syncSeconds: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(MintGreen)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Sensor Array: Dual NDIR calibrated",
                color = TextMuted,
                fontSize = 11.sp
            )
        }

        Text(
            text = "Next sync: 0${syncSeconds}s",
            color = TextMuted,
            fontSize = 11.sp
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, backgroundColor = 0xFF0B1017)
@Composable
fun DashboardPreview() {
    com.example.incucare.ui.theme.IncuCareTheme {
        DashboardScreen()
    }
}

