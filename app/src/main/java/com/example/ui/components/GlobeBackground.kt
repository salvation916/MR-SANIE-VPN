package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.GoldPrimary

@Composable
fun GlobeWireframeBackground(
    modifier: Modifier = Modifier,
    wireframeColor: Color = GoldPrimary.copy(alpha = 0.18f)
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val centerX = width / 2f
        val centerY = height * 0.52f
        val radius = width * 0.72f

        val stroke = Stroke(width = 1.2f)

        // Outer Globe Circle
        drawCircle(
            color = wireframeColor,
            radius = radius,
            center = Offset(centerX, centerY),
            style = stroke
        )

        // Equator and Horizontal Latitude ellipses
        val latFractions = listOf(-0.65f, -0.45f, -0.25f, 0f, 0.25f, 0.45f, 0.65f)
        for (lat in latFractions) {
            val yOffset = lat * radius * 0.85f
            val hRadius = radius * kotlin.math.sqrt((1f - (lat * lat)).coerceAtLeast(0.01f))
            drawOval(
                color = wireframeColor,
                topLeft = Offset(centerX - hRadius, centerY + yOffset - (radius * 0.18f)),
                size = Size(hRadius * 2f, radius * 0.36f),
                style = stroke
            )
        }

        // Longitude curved arcs
        val longFractions = listOf(-0.75f, -0.5f, -0.25f, 0f, 0.25f, 0.5f, 0.75f)
        for (lon in longFractions) {
            val vWidth = radius * kotlin.math.abs(lon).coerceAtLeast(0.05f) * 2f
            drawOval(
                color = wireframeColor,
                topLeft = Offset(centerX - (vWidth / 2f) + (lon * radius * 0.35f), centerY - radius),
                size = Size(vWidth, radius * 2f),
                style = stroke
            )
        }

        // Stylized continent contour curve (Africa / South Africa outline)
        val continentPath = Path().apply {
            moveTo(centerX - 40f, centerY - 60f)
            cubicTo(centerX - 10f, centerY - 100f, centerX + 50f, centerY - 80f, centerX + 90f, centerY - 40f)
            cubicTo(centerX + 110f, centerY, centerX + 80f, centerY + 80f, centerX + 40f, centerY + 140f)
            cubicTo(centerX + 10f, centerY + 180f, centerX - 10f, centerY + 175f, centerX - 25f, centerY + 130f)
            cubicTo(centerX - 60f, centerY + 90f, centerX - 90f, centerY + 30f, centerX - 70f, centerY - 20f)
            close()
        }
        drawPath(
            path = continentPath,
            color = wireframeColor.copy(alpha = 0.22f),
            style = Stroke(width = 1.5f)
        )
    }
}
