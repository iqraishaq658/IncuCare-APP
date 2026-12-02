package com.example.incucare.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.incucare.ui.theme.TextMuted

@Composable
fun SparklineGraph(
    lineColor: Color,
    modifier: Modifier = Modifier,
    points: List<Float> = listOf(0.4f, 0.35f, 0.42f, 0.38f, 0.5f, 0.48f, 0.55f, 0.52f, 0.6f)
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
        ) {
            if (points.isEmpty()) return@Canvas

            val width = size.width
            val height = size.height
            val stepX = width / (points.size - 1)

            val path = Path().apply {
                val startX = 0f
                val startY = height * (1f - points[0])
                moveTo(startX, startY)

                for (i in 0 until points.size - 1) {
                    val p1X = i * stepX
                    val p1Y = height * (1f - points[i])
                    val p2X = (i + 1) * stepX
                    val p2Y = height * (1f - points[i + 1])

                    val controlX1 = p1X + stepX / 2f
                    val controlY1 = p1Y
                    val controlX2 = p1X + stepX / 2f
                    val controlY2 = p2Y

                    cubicTo(controlX1, controlY1, controlX2, controlY2, p2X, p2Y)
                }
            }

            // Draw smooth curve
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Draw endpoint dot
            val lastX = width
            val lastY = height * (1f - points.last())
            drawCircle(
                color = lineColor,
                radius = 3.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(lastX, lastY)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "-2h",
                color = TextMuted,
                fontSize = 10.sp
            )
            Text(
                text = "Now",
                color = TextMuted,
                fontSize = 10.sp
            )
        }
    }
}
