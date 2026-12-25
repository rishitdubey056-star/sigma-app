package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.model.EnemyType
import com.example.game.model.OpticalComponentType
import com.example.ui.theme.ArcaneViolet
import com.example.ui.theme.BeamAmberGlow
import com.example.ui.theme.BeamCyanGlow
import com.example.ui.theme.BeamPrismaticGold
import com.example.ui.theme.BeamVioletGlow
import com.example.ui.theme.BeamWhiteCore
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.LumenGold
import com.example.ui.theme.PrismCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom stylized Canvas emblems for the 4 optical components used across the dock and Codex.
 */
@Composable
fun OpticalComponentBadge(
    type: OpticalComponentType,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    tintAlpha: Float = 1f
) {
    Canvas(modifier = modifier.size(size)) {
        val c = center
        val r = this.size.minDimension * 0.42f
        when (type) {
            OpticalComponentType.MIRROR -> {
                // Incoming & reflected preview rays
                drawLine(
                    color = BeamWhiteCore.copy(alpha = 0.55f * tintAlpha),
                    start = Offset(c.x - r, c.y - r * 0.55f),
                    end = c,
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = PrismCyan.copy(alpha = 0.85f * tintAlpha),
                    start = c,
                    end = Offset(c.x + r, c.y - r * 0.55f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
                // Brass backing & silvered mirror blade
                drawLine(
                    color = LumenGold.copy(alpha = tintAlpha),
                    start = Offset(c.x - r * 0.78f, c.y + r * 0.55f),
                    end = Offset(c.x + r * 0.78f, c.y + r * 0.15f),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = BeamWhiteCore.copy(alpha = tintAlpha),
                    start = Offset(c.x - r * 0.75f, c.y + r * 0.42f),
                    end = Offset(c.x + r * 0.75f, c.y + r * 0.02f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }

            OpticalComponentType.PRISM -> {
                val tri = Path().apply {
                    moveTo(c.x, c.y - r * 0.92f)
                    lineTo(c.x + r * 0.88f, c.y + r * 0.72f)
                    lineTo(c.x - r * 0.88f, c.y + r * 0.72f)
                    close()
                }
                drawPath(
                    path = tri,
                    color = Color(0xFF232B38).copy(alpha = tintAlpha)
                )
                drawPath(
                    path = tri,
                    color = BeamWhiteCore.copy(alpha = 0.95f * tintAlpha),
                    style = Stroke(width = 2.6f, join = StrokeJoin.Miter)
                )
                // 3 rainbow dispersion rays exiting right
                drawLine(BeamCyanGlow.copy(alpha = tintAlpha), Offset(c.x + r * 0.3f, c.y - r * 0.1f), Offset(c.x + r * 1.1f, c.y - r * 0.45f), 2.4f, StrokeCap.Butt)
                drawLine(BeamAmberGlow.copy(alpha = tintAlpha), Offset(c.x + r * 0.4f, c.y + r * 0.12f), Offset(c.x + r * 1.1f, c.y + r * 0.12f), 2.4f, StrokeCap.Butt)
                drawLine(BeamVioletGlow.copy(alpha = tintAlpha), Offset(c.x + r * 0.35f, c.y + r * 0.34f), Offset(c.x + r * 1.1f, c.y + r * 0.65f), 2.4f, StrokeCap.Butt)
            }

            OpticalComponentType.FOCUS_LENS -> {
                drawArc(
                    color = LumenGold.copy(alpha = tintAlpha),
                    startAngle = -75f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(c.x - r * 0.85f, c.y - r * 0.85f),
                    size = Size(r * 1.6f, r * 1.7f),
                    style = Stroke(width = 4.5f, cap = StrokeCap.Butt)
                )
                drawCircle(
                    color = BeamPrismaticGold.copy(alpha = tintAlpha),
                    radius = r * 0.34f,
                    center = c
                )
                drawLine(
                    color = BeamPrismaticGold.copy(alpha = tintAlpha),
                    start = Offset(c.x + r * 0.3f, c.y),
                    end = Offset(c.x + r * 1.1f, c.y),
                    strokeWidth = 4.5f,
                    cap = StrokeCap.Butt
                )
            }

            OpticalComponentType.SPLITTER -> {
                val diamond = Path().apply {
                    moveTo(c.x, c.y - r * 0.82f)
                    lineTo(c.x + r * 0.82f, c.y)
                    lineTo(c.x, c.y + r * 0.82f)
                    lineTo(c.x - r * 0.82f, c.y)
                    close()
                }
                drawPath(diamond, color = Color(0xFF1F2B36).copy(alpha = tintAlpha))
                drawPath(diamond, color = PrismCyan.copy(alpha = tintAlpha), style = Stroke(width = 2.6f))
                drawLine(BeamWhiteCore.copy(alpha = tintAlpha), c, Offset(c.x + r, c.y - r * 0.85f), 2.6f, StrokeCap.Butt)
                drawLine(BeamWhiteCore.copy(alpha = tintAlpha), c, Offset(c.x + r, c.y + r * 0.85f), 2.6f, StrokeCap.Butt)
            }
        }
    }
}

/**
 * Illustrated Codex diagram visualizing exact optical behaviour for each component!
 */
@Composable
fun OpticalPhysicsDiagram(
    type: OpticalComponentType,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val mid = Offset(w * 0.48f, h * 0.52f)

        // Flat matte charcoal diagram backdrop
        drawRect(color = Color(0xFF14171D))
        val step = 28f
        var x = step
        while (x < w) {
            drawLine(Color(0xFF222730), Offset(x, 0f), Offset(x, h), 1f)
            x += step
        }
        var y = step
        while (y < h) {
            drawLine(Color(0xFF222730), Offset(0f, y), Offset(w, y), 1f)
            y += step
        }

        when (type) {
            OpticalComponentType.MIRROR -> {
                val src = Offset(w * 0.10f, h * 0.25f)
                val out = Offset(w * 0.88f, h * 0.25f)
                // Incoming ray
                drawLine(PrismCyan.copy(alpha = 0.35f), src, mid, 12f, StrokeCap.Round)
                drawLine(BeamWhiteCore, src, mid, 4f, StrokeCap.Round)
                // Reflected ray
                drawLine(PrismCyan.copy(alpha = 0.45f), mid, out, 12f, StrokeCap.Round)
                drawLine(BeamWhiteCore, mid, out, 4f, StrokeCap.Round)
                // Normal reference line
                drawLine(LumenGold.copy(alpha = 0.45f), mid, Offset(mid.x, h * 0.16f), 2f)
                // Mirror blade
                drawLine(LumenGold, Offset(mid.x - 42f, mid.y + 5f), Offset(mid.x + 42f, mid.y + 5f), 8f, StrokeCap.Round)
                drawLine(BeamWhiteCore, Offset(mid.x - 40f, mid.y), Offset(mid.x + 40f, mid.y), 4f, StrokeCap.Round)
            }

            OpticalComponentType.PRISM -> {
                val src = Offset(w * 0.08f, mid.y)
                drawLine(BeamWhiteCore.copy(alpha = 0.3f), src, mid, 12f, StrokeCap.Round)
                drawLine(BeamWhiteCore, src, mid, 4.5f, StrokeCap.Round)

                val outTop = Offset(w * 0.92f, h * 0.18f)
                val outMid = Offset(w * 0.92f, mid.y)
                val outBot = Offset(w * 0.92f, h * 0.86f)
                drawLine(BeamCyanGlow.copy(alpha = 0.4f), mid, outTop, 11f, StrokeCap.Round)
                drawLine(BeamCyanGlow, mid, outTop, 4f, StrokeCap.Round)
                drawLine(BeamAmberGlow.copy(alpha = 0.4f), mid, outMid, 11f, StrokeCap.Round)
                drawLine(BeamAmberGlow, mid, outMid, 4f, StrokeCap.Round)
                drawLine(BeamVioletGlow.copy(alpha = 0.4f), mid, outBot, 11f, StrokeCap.Round)
                drawLine(BeamVioletGlow, mid, outBot, 4f, StrokeCap.Round)

                val tri = Path().apply {
                    moveTo(mid.x + 28f, mid.y)
                    lineTo(mid.x - 22f, mid.y - 28f)
                    lineTo(mid.x - 22f, mid.y + 28f)
                    close()
                }
                drawPath(tri, Color(0xFF1A2A4A))
                drawPath(tri, BeamWhiteCore, style = Stroke(3f, join = StrokeJoin.Round))
            }

            OpticalComponentType.FOCUS_LENS -> {
                val src1 = Offset(w * 0.08f, h * 0.22f)
                val src2 = Offset(w * 0.08f, h * 0.82f)
                val out = Offset(w * 0.94f, mid.y)
                // Two input beams
                drawLine(PrismCyan.copy(alpha = 0.35f), src1, mid, 9f, StrokeCap.Round)
                drawLine(BeamWhiteCore, src1, mid, 3.5f, StrokeCap.Round)
                drawLine(PrismCyan.copy(alpha = 0.35f), src2, mid, 9f, StrokeCap.Round)
                drawLine(BeamWhiteCore, src2, mid, 3.5f, StrokeCap.Round)
                // Supercharged Converged Gold output beam
                drawLine(BeamPrismaticGold.copy(alpha = 0.42f), mid, out, 22f, StrokeCap.Round)
                drawLine(BeamPrismaticGold, mid, out, 10f, StrokeCap.Round)
                drawLine(BeamWhiteCore, mid, out, 4.5f, StrokeCap.Round)
                // Lens arc & glowing focal orb
                drawArc(
                    color = LumenGold,
                    startAngle = -75f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(mid.x - 28f, mid.y - 30f),
                    size = Size(56f, 60f),
                    style = Stroke(5.5f, cap = StrokeCap.Round)
                )
                drawCircle(BeamPrismaticGold, radius = 12f, center = mid)
            }

            OpticalComponentType.SPLITTER -> {
                val src = Offset(w * 0.08f, mid.y)
                val out1 = Offset(w * 0.86f, h * 0.16f)
                val out2 = Offset(w * 0.86f, h * 0.88f)
                drawLine(PrismCyan.copy(alpha = 0.35f), src, mid, 11f, StrokeCap.Round)
                drawLine(BeamWhiteCore, src, mid, 4f, StrokeCap.Round)
                drawLine(PrismCyan.copy(alpha = 0.40f), mid, out1, 10f, StrokeCap.Round)
                drawLine(BeamWhiteCore, mid, out1, 3.5f, StrokeCap.Round)
                drawLine(PrismCyan.copy(alpha = 0.40f), mid, out2, 10f, StrokeCap.Round)
                drawLine(BeamWhiteCore, mid, out2, 3.5f, StrokeCap.Round)
                val diamond = Path().apply {
                    moveTo(mid.x, mid.y - 24f)
                    lineTo(mid.x + 24f, mid.y)
                    lineTo(mid.x, mid.y + 24f)
                    lineTo(mid.x - 24f, mid.y)
                    close()
                }
                drawPath(diamond, Color(0xFF15394E))
                drawPath(diamond, PrismCyan, style = Stroke(3f))
            }
        }
    }
}

/**
 * Illustrated Codex diagram for each shadow creature showing silhouette & counter weakness!
 */
@Composable
fun EnemyTacticalDiagram(
    type: EnemyType,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w * 0.50f, h * 0.52f)
        drawRect(color = Color(0xFF090F1E))

        when (type) {
            EnemyType.SHADOW_RUNNER -> {
                // Wide Prism 3-beam sweep over agile runner silhouette
                drawLine(BeamCyanGlow.copy(alpha = 0.5f), Offset(12f, h * 0.25f), Offset(w - 12f, h * 0.35f), 5f)
                drawLine(BeamAmberGlow.copy(alpha = 0.5f), Offset(12f, h * 0.52f), Offset(w - 12f, h * 0.52f), 5f)
                drawLine(BeamVioletGlow.copy(alpha = 0.5f), Offset(12f, h * 0.78f), Offset(w - 12f, h * 0.68f), 5f)

                val body = Path().apply {
                    moveTo(c.x + 24f, c.y)
                    lineTo(c.x - 18f, c.y - 18f)
                    lineTo(c.x - 8f, c.y)
                    lineTo(c.x - 18f, c.y + 18f)
                    close()
                }
                drawPath(body, Color(0xFF170B26))
                drawPath(body, CrimsonAlert, style = Stroke(3f, join = StrokeJoin.Round))
                drawCircle(CrimsonAlert, 3.5f, Offset(c.x + 8f, c.y - 4f))
                drawCircle(CrimsonAlert, 3.5f, Offset(c.x + 8f, c.y + 4f))
            }

            EnemyType.SHADOW_BRUTE -> {
                // Converged gold super-beam piercing heavy armor
                drawLine(BeamPrismaticGold.copy(alpha = 0.45f), Offset(12f, c.y), Offset(w - 12f, c.y), 18f, StrokeCap.Round)
                drawLine(BeamWhiteCore, Offset(12f, c.y), Offset(w - 12f, c.y), 4.5f, StrokeCap.Round)

                val hex = Path().apply {
                    for (i in 0 until 6) {
                        val a = (i * 60.0 * PI / 180.0).toFloat()
                        val px = c.x + cos(a) * 26f
                        val py = c.y + sin(a) * 26f
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(hex, Color(0xFF1A1026))
                drawPath(hex, Color(0xFFFF7A59), style = Stroke(4.5f))
                drawCircle(Color(0xFFFF6B4A), 7f, c)
            }

            EnemyType.SHIELD_SHADE -> {
                // Blocked frontal ray (red/dim on right) + strong flanking ray hitting exposed back (left)!
                drawLine(CrimsonAlert.copy(alpha = 0.45f), Offset(w - 14f, c.y), Offset(c.x + 28f, c.y), 4f, StrokeCap.Round)
                drawLine(PrismCyan.copy(alpha = 0.55f), Offset(14f, c.y), Offset(c.x - 16f, c.y), 11f, StrokeCap.Round)
                drawLine(BeamWhiteCore, Offset(14f, c.y), Offset(c.x - 16f, c.y), 4f, StrokeCap.Round)

                drawCircle(Color(0xFF140D29), 20f, c)
                drawCircle(ArcaneViolet, 20f, c, style = Stroke(2.8f))
                // Violet frontal shield arc facing right
                drawArc(
                    color = ArcaneViolet,
                    startAngle = -60f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(c.x - 28f, c.y - 28f),
                    size = Size(56f, 56f),
                    style = Stroke(6.5f, cap = StrokeCap.Round)
                )
            }
        }
    }
}
