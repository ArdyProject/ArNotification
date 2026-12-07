package com.arnotif.proultramax16.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.arnotif.proultramax16.ui.theme.ObsidianCanvas
import com.arnotif.proultramax16.ui.theme.SignalAmber
import com.arnotif.proultramax16.ui.theme.VaultSurface
import com.arnotif.proultramax16.ui.theme.WarmCream

@Composable
fun ArLogo(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Base rounded vault badge
        drawRoundRect(
            color = VaultSurface,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.26f, w * 0.26f)
        )

        // Chronos outer amber radar arc
        drawArc(
            color = SignalAmber,
            startAngle = 205f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(w * 0.17f, h * 0.14f),
            size = Size(w * 0.66f, h * 0.66f),
            style = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
        )

        // Vault Bell silhouette
        val bellPath = Path().apply {
            moveTo(w * 0.50f, h * 0.25f)
            cubicTo(w * 0.36f, h * 0.25f, w * 0.29f, h * 0.35f, w * 0.29f, h * 0.47f)
            lineTo(w * 0.29f, h * 0.60f)
            lineTo(w * 0.22f, h * 0.68f)
            lineTo(w * 0.78f, h * 0.68f)
            lineTo(w * 0.71f, h * 0.60f)
            lineTo(w * 0.71f, h * 0.47f)
            cubicTo(w * 0.71f, h * 0.35f, w * 0.64f, h * 0.25f, w * 0.50f, h * 0.25f)
            close()
        }
        drawPath(path = bellPath, color = WarmCream)

        // Core precision triangle cutout
        val corePath = Path().apply {
            moveTo(w * 0.50f, h * 0.39f)
            lineTo(w * 0.59f, h * 0.55f)
            lineTo(w * 0.41f, h * 0.55f)
            close()
        }
        drawPath(path = corePath, color = ObsidianCanvas)

        // Amber clapper dot
        drawCircle(
            color = SignalAmber,
            radius = w * 0.075f,
            center = Offset(w * 0.50f, h * 0.77f)
        )
    }
}
