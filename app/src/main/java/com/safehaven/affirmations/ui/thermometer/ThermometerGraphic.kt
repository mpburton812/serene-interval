package com.safehaven.affirmations.ui.thermometer

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.safehaven.affirmations.domain.thermometer.ThermometerLiquid
import com.safehaven.affirmations.domain.thermometer.ThermometerRules

fun thermometerMercuryColor(liquid: ThermometerLiquid): Color = when (liquid) {
    ThermometerLiquid.RED -> Color(0xFFD32F2F)
    ThermometerLiquid.BLUE -> Color(0xFF1565C0)
}

@Composable
fun ThermometerGraphic(
    score: Int?,
    liquid: ThermometerLiquid,
    modifier: Modifier = Modifier,
) {
    val fill = if (score == null) Color(0xFFB0BEC5) else thermometerMercuryColor(liquid)
    Canvas(
        modifier = modifier
            .width(96.dp)
            .height(160.dp),
    ) {
        // Glass stays centered in the left 56.dp so ticks and labels sit in the right gutter.
        val glassSpan = 56.dp.toPx()
        val stemWidth = glassSpan * 0.34f
        val bulbRadius = glassSpan * 0.38f
        val stemLeft = (glassSpan - stemWidth) / 2f
        val stemTop = size.height * 0.06f
        val stemBottom = size.height - bulbRadius * 1.35f
        val bulbCenter = Offset(glassSpan / 2f, size.height - bulbRadius * 0.95f)

        drawRoundRect(
            color = Color.White.copy(alpha = 0.85f),
            topLeft = Offset(stemLeft, stemTop),
            size = Size(stemWidth, stemBottom - stemTop),
            cornerRadius = CornerRadius(stemWidth / 2f, stemWidth / 2f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = bulbRadius,
            center = bulbCenter,
        )

        val fraction = (score ?: 0) / ThermometerRules.MAX_SCORE.toFloat()
        val mercuryTop = stemBottom - (stemBottom - stemTop - stemWidth) * fraction
        if (score != null) {
            drawRoundRect(
                color = fill,
                topLeft = Offset(stemLeft + stemWidth * 0.22f, mercuryTop),
                size = Size(stemWidth * 0.56f, (stemBottom - mercuryTop).coerceAtLeast(0f)),
                cornerRadius = CornerRadius(stemWidth / 4f, stemWidth / 4f),
            )
            drawCircle(
                color = fill,
                radius = bulbRadius * 0.72f,
                center = bulbCenter,
            )
        } else {
            drawCircle(
                color = Color(0xFFCFD8DC),
                radius = bulbRadius * 0.72f,
                center = bulbCenter,
            )
        }

        val labelPaint = Paint().apply {
            isAntiAlias = true
            color = Color(0xFF546E7A).toArgb()
            textSize = 10.dp.toPx()
            textAlign = Paint.Align.LEFT
        }
        val native = drawContext.canvas.nativeCanvas
        val tickStart = stemLeft + stemWidth + 3.dp.toPx()
        val tickLength = 8.dp.toPx()
        val labelX = tickStart + tickLength + 2.dp.toPx()
        listOf(0, 25, 50, 75, 100).forEach { tick ->
            val y = stemBottom - (stemBottom - stemTop - stemWidth) *
                (tick / ThermometerRules.MAX_SCORE.toFloat())
            drawLine(
                color = Color(0xFF78909C),
                start = Offset(tickStart, y),
                end = Offset(tickStart + tickLength, y),
                strokeWidth = 1.5.dp.toPx(),
            )
            native.drawText(
                tick.toString(),
                labelX,
                y + labelPaint.textSize / 3f,
                labelPaint,
            )
        }
    }
}
