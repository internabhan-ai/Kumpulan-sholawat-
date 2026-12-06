package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalMajelisColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IslamicGeometricHeaderContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val ext = LocalMajelisColors.current
    val gold = ext.goldAccent
    val startColor = ext.headerStart
    val endColor = ext.headerEnd

    Box(modifier = modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.matchParentSize()) {
            // Luxury emerald gradient backdrop
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(startColor, endColor)
                )
            )

            // Subtle Islamic 8-pointed Rub el Hizb geometric lattice
            val step = 64.dp.toPx()
            val radius = 20.dp.toPx()
            val cols = (size.width / step).toInt() + 2
            val rows = (size.height / step).toInt() + 2

            for (row in 0..rows) {
                for (col in 0..cols) {
                    val cx = col * step + if (row % 2 == 1) step / 2f else 0f
                    val cy = row * step
                    drawRubElHizb(
                        center = Offset(cx, cy),
                        radius = radius,
                        color = gold.copy(alpha = 0.11f),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }

            // Large decorative corner star motif on right
            drawRubElHizb(
                center = Offset(size.width * 0.88f, size.height * 0.42f),
                radius = 78.dp.toPx(),
                color = gold.copy(alpha = 0.16f),
                strokeWidth = 1.5.dp.toPx()
            )

            // Subtle golden arched border line along the bottom edge
            val archHeight = 14.dp.toPx()
            val bottomPath = Path().apply {
                moveTo(0f, size.height - 2.dp.toPx())
                quadraticTo(
                    size.width / 2f,
                    size.height - archHeight * 2f,
                    size.width,
                    size.height - 2.dp.toPx()
                )
            }
            drawPath(
                path = bottomPath,
                color = gold.copy(alpha = 0.55f),
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
        content()
    }
}

private fun DrawScope.drawRubElHizb(
    center: Offset,
    radius: Float,
    color: Color,
    strokeWidth: Float
) {
    val halfSide = radius * 0.72f
    for (angle in listOf(0f, 45f)) {
        rotate(degrees = angle, pivot = center) {
            val rectPath = Path().apply {
                moveTo(center.x - halfSide, center.y - halfSide)
                lineTo(center.x + halfSide, center.y - halfSide)
                lineTo(center.x + halfSide, center.y + halfSide)
                lineTo(center.x - halfSide, center.y + halfSide)
                close()
            }
            drawPath(
                path = rectPath,
                color = color,
                style = Stroke(width = strokeWidth)
            )
        }
    }
}

@Composable
fun RubElHizbNumberBadge(
    number: Int,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp
) {
    val ext = LocalMajelisColors.current
    val gold = ext.goldAccent
    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val r = this.size.minDimension / 2f * 0.88f
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val starPath = Path()
            val points = 16
            for (i in 0 until points) {
                val angleRad = Math.toRadians((i * 360.0 / points) - 90.0)
                val currR = if (i % 2 == 0) r else r * 0.74f
                val x = c.x + (currR * cos(angleRad)).toFloat()
                val y = c.y + (currR * sin(angleRad)).toFloat()
                if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
            }
            starPath.close()
            drawPath(path = starPath, color = gold.copy(alpha = 0.16f))
            drawPath(
                path = starPath,
                color = gold,
                style = Stroke(width = 1.4.dp.toPx())
            )
        }
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = primary
        )
    }
}

@Composable
fun GoldOrnamentDivider(modifier: Modifier = Modifier) {
    val gold = LocalMajelisColors.current.goldAccent
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp)
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val gap = 14.dp.toPx()

        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, gold.copy(alpha = 0.7f)),
                startX = 0f,
                endX = midX - gap
            ),
            start = Offset(0f, midY),
            end = Offset(midX - gap, midY),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(gold.copy(alpha = 0.7f), Color.Transparent),
                startX = midX + gap,
                endX = size.width
            ),
            start = Offset(midX + gap, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx()
        )

        val d = 5.dp.toPx()
        val diamond = Path().apply {
            moveTo(midX, midY - d)
            lineTo(midX + d, midY)
            lineTo(midX, midY + d)
            lineTo(midX - d, midY)
            close()
        }
        drawPath(path = diamond, color = gold)
    }
}

@Composable
fun AdminModeBanner(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalMajelisColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_mode_banner"),
        shape = RoundedCornerShape(12.dp),
        color = ext.adminBannerBg,
        border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = ext.adminBannerContent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.admin_mode_active),
                    style = MaterialTheme.typography.labelLarge,
                    color = ext.adminBannerContent
                )
            }
            TextButton(
                onClick = onLogout,
                colors = ButtonDefaults.textButtonColors(contentColor = ext.adminBannerContent),
                modifier = Modifier.testTag("admin_logout_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.admin_logout),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
