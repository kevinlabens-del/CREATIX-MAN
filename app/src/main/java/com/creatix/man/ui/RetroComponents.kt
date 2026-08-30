package com.creatix.man.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.creatix.man.ui.theme.Cyan
import com.creatix.man.ui.theme.Magenta
import com.creatix.man.ui.theme.RetroBlack
import kotlin.math.min

@Composable
fun RetroBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B1020), RetroBlack, Color(0xFF05070D)),
                ),
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val step = 28.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(Color(0x0D00E5FF), Offset(x, 0f), Offset(x, size.height), 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(Color(0x0DFF3CAC), Offset(0f, y), Offset(size.width, y), 1f)
                y += step
            }
        }
        content()
    }
}

@Composable
fun PixelFrame(
    modifier: Modifier = Modifier,
    color: Color = Cyan,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .background(Color(0xDD111727))
            .border(2.dp, color),
        content = content,
    )
}

@Composable
fun PixelStickman(
    modifier: Modifier = Modifier,
    color: Color = Cyan,
    secondaryColor: Color = Magenta,
    canvasSize: Dp = 96.dp,
) {
    Canvas(modifier.size(canvasSize)) {
        val unit = min(size.width, size.height) / 16f
        val center = size.width / 2f
        val stroke = unit * 0.8f
        drawRect(color, Offset(center - unit * 1.5f, unit), Size(unit * 3f, unit * 3f))
        drawRect(RetroBlack, Offset(center - unit * 0.8f, unit * 1.8f), Size(unit * 0.5f, unit * 0.5f))
        drawRect(RetroBlack, Offset(center + unit * 0.3f, unit * 1.8f), Size(unit * 0.5f, unit * 0.5f))
        drawLine(color, Offset(center, unit * 4f), Offset(center, unit * 10f), stroke, StrokeCap.Square)
        drawLine(color, Offset(center, unit * 5.5f), Offset(center - unit * 4f, unit * 8.5f), stroke, StrokeCap.Square)
        drawLine(color, Offset(center, unit * 5.5f), Offset(center + unit * 4f, unit * 3.8f), stroke, StrokeCap.Square)
        drawLine(color, Offset(center, unit * 10f), Offset(center - unit * 3f, unit * 15f), stroke, StrokeCap.Square)
        drawLine(color, Offset(center, unit * 10f), Offset(center + unit * 3f, unit * 15f), stroke, StrokeCap.Square)
        drawCircle(secondaryColor, unit * 0.9f, Offset(center + unit * 4f, unit * 3.8f), style = Stroke(stroke / 2f))
    }
}
