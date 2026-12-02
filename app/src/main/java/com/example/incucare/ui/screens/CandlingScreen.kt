package com.example.incucare.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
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
fun CandlingScreen() {
    val context = LocalContext.current
    var isHighBeamOn by remember { mutableStateOf(true) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var showReferenceSamples by remember { mutableStateOf(false) }

    // Live Candling Stats
    var confidenceScore by remember { mutableStateOf("96.8%") }
    var fertileCount by remember { mutableStateOf(21) }
    var infertileCount by remember { mutableStateOf(2) }
    var flaggedCount by remember { mutableStateOf(1) }
    var totalScanned by remember { mutableStateOf(24) }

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
                Toast.makeText(context, "Syncing Candling Vision AI...", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 2. SCANNER / CAMERA VIEWFINDER CONTAINER CARD
        ScannerViewfinderCard(
            isHighBeamOn = isHighBeamOn,
            isAnalyzing = isAnalyzing,
            onToggleHighBeam = {
                isHighBeamOn = !isHighBeamOn
                val status = if (isHighBeamOn) "HIGH BEAM ON" else "SPECTRA NORMAL"
                Toast.makeText(context, "Spectra Optics: $status", Toast.LENGTH_SHORT).show()
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 3. ACTION BUTTONS ROW (UPLOAD & CAPTURE)
        ActionButtonsRow(
            isAnalyzing = isAnalyzing,
            onUploadClick = {
                isAnalyzing = true
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    isAnalyzing = false
                    confidenceScore = "98.2%"
                    Toast.makeText(context, "Image uploaded & scanned successfully!", Toast.LENGTH_SHORT).show()
                }, 1200)
            },
            onCaptureClick = {
                isAnalyzing = true
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    isAnalyzing = false
                    confidenceScore = "96.8%"
                    Toast.makeText(context, "Embryo scan complete: Fertile Detected", Toast.LENGTH_SHORT).show()
                }, 1500)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 4. FERTILE EMBRYO RESULT CARD
        EmbryoResultCard(
            confidenceScore = confidenceScore,
            showReferenceSamples = showReferenceSamples,
            onToggleReferenceSamples = { showReferenceSamples = !showReferenceSamples }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 5. BATCH FERTILITY INDEX CARD
        BatchFertilityIndexCard(
            totalScanned = totalScanned,
            fertileCount = fertileCount,
            infertileCount = infertileCount,
            flaggedCount = flaggedCount
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 6. LOG EGG TO HISTORY BUTTON
        LogEggHistoryButton(
            onLogClick = {
                Toast.makeText(context, "Egg #07 logged to health history DB!", Toast.LENGTH_SHORT).show()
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
                    text = " - AI CANDLING",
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
private fun ScannerViewfinderCard(
    isHighBeamOn: Boolean,
    isAnalyzing: Boolean,
    onToggleHighBeam: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Scanner Top Row Bar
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
                        text = "SPECTRA OPTIC 450NM",
                        color = MintGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }

                Surface(
                    color = if (isHighBeamOn) SecondaryCardBg else DarkBg,
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder),
                    modifier = Modifier.clickable { onToggleHighBeam() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚡ HIGH BEAM",
                            color = if (isHighBeamOn) AmberOrange else TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Central Viewfinder Image Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF070B11)),
                contentAlignment = Alignment.Center
            ) {
                if (isAnalyzing) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = MintGreen,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Scanning Bio-Optical Vascular Network...",
                            color = MintGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Neural Model BioScan #8842",
                            color = TextMuted,
                            fontSize = 10.sp
                        )
                    }
                } else {
                    // Custom Canvas Drawing of Illumined Candling Egg with Vascular Veins!
                    CandlingEggCanvas(isHighBeamOn = isHighBeamOn)

                    // Overlay Center Reticle Box
                    Surface(
                        color = Color(0xCC0D141F),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MintGreen.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CropFree,
                                contentDescription = null,
                                tint = MintGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Align egg centered in candling beam",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scanner Bottom Row Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "NODE: ",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "TRAY 02 • SLOT #07",
                        color = MintGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "TEMP: ",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "37.6°C",
                        color = AmberOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CandlingEggCanvas(isHighBeamOn: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val eggWidth = size.width * 0.52f
        val eggHeight = size.height * 0.72f

        // 1. Back Glow Light
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFB020).copy(alpha = if (isHighBeamOn) 0.8f * pulseAlpha else 0.5f),
                    Color(0xFFFF6B00).copy(alpha = 0.4f),
                    Color.Transparent
                ),
                center = center,
                radius = eggHeight * 0.8f
            ),
            center = center,
            radius = eggHeight * 0.8f
        )

        // 2. Egg Shell Outer Shape (Rounded Egg path)
        val eggPath = Path().apply {
            moveTo(center.x, center.y - eggHeight / 2f)
            cubicTo(
                center.x + eggWidth / 1.8f, center.y - eggHeight / 2f,
                center.x + eggWidth / 2f, center.y + eggHeight / 3f,
                center.x, center.y + eggHeight / 2f
            )
            cubicTo(
                center.x - eggWidth / 2f, center.y + eggHeight / 3f,
                center.x - eggWidth / 1.8f, center.y - eggHeight / 2f,
                center.x, center.y - eggHeight / 2f
            )
        }

        // Clip to Egg Shape & Draw Internal Embryonic Vein Pattern
        drawPath(
            path = eggPath,
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFD166),
                    Color(0xFFE76F51),
                    Color(0xFF9A031E),
                    Color(0xFF260309)
                ),
                center = center,
                radius = eggWidth * 0.75f
            )
        )

        // Embryo Dark Eye Node
        drawCircle(
            color = Color(0xFF1F0008),
            radius = 16.dp.toPx(),
            center = Offset(center.x + 10.dp.toPx(), center.y - 10.dp.toPx())
        )

        // Red Micro-Vascular Vein Lines (Spreading radial branches)
        val veinColor = Color(0xFFD90429).copy(alpha = 0.85f)
        val veinStroke = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)

        // Branch 1
        val vein1 = Path().apply {
            moveTo(center.x + 10.dp.toPx(), center.y - 10.dp.toPx())
            cubicTo(
                center.x + 40.dp.toPx(), center.y - 30.dp.toPx(),
                center.x + 60.dp.toPx(), center.y - 10.dp.toPx(),
                center.x + 80.dp.toPx(), center.y + 20.dp.toPx()
            )
        }
        drawPath(vein1, veinColor, style = veinStroke)

        // Branch 2
        val vein2 = Path().apply {
            moveTo(center.x + 10.dp.toPx(), center.y - 10.dp.toPx())
            cubicTo(
                center.x - 30.dp.toPx(), center.y - 40.dp.toPx(),
                center.x - 60.dp.toPx(), center.y - 20.dp.toPx(),
                center.x - 70.dp.toPx(), center.y + 30.dp.toPx()
            )
        }
        drawPath(vein2, veinColor, style = veinStroke)

        // Branch 3
        val vein3 = Path().apply {
            moveTo(center.x + 10.dp.toPx(), center.y - 10.dp.toPx())
            cubicTo(
                center.x + 20.dp.toPx(), center.y + 30.dp.toPx(),
                center.x - 10.dp.toPx(), center.y + 60.dp.toPx(),
                center.x + 30.dp.toPx(), center.y + 80.dp.toPx()
            )
        }
        drawPath(vein3, veinColor, style = veinStroke)

        // Outer Egg Shell Rim Highlight
        drawPath(
            path = eggPath,
            color = Color(0xFFFFE082).copy(alpha = 0.4f),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

@Composable
private fun ActionButtonsRow(
    isAnalyzing: Boolean,
    onUploadClick: () -> Unit,
    onCaptureClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // UPLOAD BUTTON (Dark Secondary Card)
        Card(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clickable(enabled = !isAnalyzing) { onUploadClick() },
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
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "UPLOAD",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }

        // CAPTURE & ANALYZE BUTTON (Mint Green Primary)
        Button(
            onClick = { onCaptureClick() },
            enabled = !isAnalyzing,
            modifier = Modifier
                .weight(1.4f)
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
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFF0B1017),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CAPTURE & ANALYZE",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
private fun EmbryoResultCard(
    confidenceScore: String,
    showReferenceSamples: Boolean,
    onToggleReferenceSamples: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Result Top Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    color = MintGreen,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "FERTILE EMBRYO DETECTED",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = confidenceScore,
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "CONFIDENCE",
                        color = TextMuted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Automated Bio-Optical Neural Scan #8842",
                color = TextSecondary,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Stage Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "BIO-MARKER STAGE",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "CYCLE DAY 07 / 21",
                    color = CyanBlue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Day 7 Viable Embryo",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Prominent embryonic heart node detected with radial micro-vascular vascularization. Active dark spot motion confirms viable embryonic cardiovascular perfusion.",
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Meter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Vascular Integrity Index",
                    color = TextMuted,
                    fontSize = 11.sp
                )
                Text(
                    text = "Optimal Density",
                    color = MintGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { 0.92f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = MintGreen,
                trackColor = SecondaryCardBg,
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Accordion Dropdown Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleReferenceSamples() },
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = SecondaryCardBg),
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
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = CyanBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "FERTILE VS INFERTILE REFERENCE SAMPLES",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    AnimatedVisibility(visible = showReferenceSamples) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            Text(
                                text = "• Fertile: Clear Spiderweb vascular network with central dark eye spot node.",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• Clear/Infertile: Light passes fully through egg with uniform yolk without blood ring.",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchFertilityIndexCard(
    totalScanned: Int,
    fertileCount: Int,
    infertileCount: Int,
    flaggedCount: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.GridOn,
                        contentDescription = null,
                        tint = MintGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Batch Fertility Index",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "BATCH #A4-BROODER-X",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2x2 Grid of Stat Boxes
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Box 1: TOTAL SCANNED
                    StatBox(
                        modifier = Modifier.weight(1f),
                        title = "TOTAL SCANNED",
                        valueMain = "$totalScanned",
                        valueUnit = " Eggs",
                        subtitle = "100% of tray scanned",
                        subtitleColor = CyanBlue
                    )

                    // Box 2: VIABLE FERTILE
                    StatBox(
                        modifier = Modifier.weight(1f),
                        title = "VIABLE FERTILE",
                        valueMain = "$fertileCount",
                        valueUnit = " (87.5%)",
                        valueColor = MintGreen,
                        subtitle = "Optimal hatch trajectory",
                        subtitleColor = MintGreen
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Box 3: CLEAR / INFERTILE
                    StatBox(
                        modifier = Modifier.weight(1f),
                        title = "CLEAR / INFERTILE",
                        titleDotColor = TextMuted,
                        valueMain = "$infertileCount",
                        valueUnit = " 8.3%",
                        subtitle = "Discarded & removed",
                        subtitleColor = TextMuted
                    )

                    // Box 4: EARLY QUITTER
                    StatBox(
                        modifier = Modifier.weight(1f),
                        title = "EARLY QUITTER",
                        titleDotColor = Color(0xFFFF7675),
                        valueMain = "$flaggedCount",
                        valueUnit = " 4.2%",
                        subtitle = "Flagged for re-check",
                        subtitleColor = AmberOrange
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Segmented Horizontal Progress Bar
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
            ) {
                val totalWidth = size.width
                val fertileWidth = totalWidth * (21f / 24f)
                val clearWidth = totalWidth * (2f / 24f)
                val flaggedWidth = totalWidth * (1f / 24f)

                // Fertile Segment (Mint Green)
                drawRect(
                    color = Color(0xFF00E6A5),
                    topLeft = Offset(0f, 0f),
                    size = Size(fertileWidth, size.height)
                )

                // Clear Segment (Grey)
                drawRect(
                    color = Color(0xFF4A5A6E),
                    topLeft = Offset(fertileWidth + 2.dp.toPx(), 0f),
                    size = Size(clearWidth, size.height)
                )

                // Flagged Segment (Pink/Coral)
                drawRect(
                    color = Color(0xFFFF7675),
                    topLeft = Offset(fertileWidth + clearWidth + 4.dp.toPx(), 0f),
                    size = Size(flaggedWidth, size.height)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Legend Under Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendItem("Fertile (21)", MintGreen)
                LegendItem("Clear (2)", TextMuted)
                LegendItem("Flagged (1)", Color(0xFFFF7675))
            }
        }
    }
}

@Composable
private fun StatBox(
    title: String,
    valueMain: String,
    valueUnit: String,
    subtitle: String,
    subtitleColor: Color,
    modifier: Modifier = Modifier,
    titleDotColor: Color? = null,
    valueColor: Color = TextPrimary
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SecondaryCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                if (titleDotColor != null) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(titleDotColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = valueMain,
                    color = valueColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = valueUnit,
                    color = TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                color = subtitleColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = TextMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun LogEggHistoryButton(onLogClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onLogClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkCardBg),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = null,
                    tint = CyanBlue,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "LOG EGG #07 TO HEALTH HISTORY",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            // Bottom Green Accent Line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(MintGreen)
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, backgroundColor = 0xFF0B1017)
@Composable
fun CandlingPreview() {
    com.example.incucare.ui.theme.IncuCareTheme {
        CandlingScreen()
    }
}

