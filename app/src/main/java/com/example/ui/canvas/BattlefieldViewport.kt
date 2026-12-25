package com.example.ui.canvas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.example.game.model.Vec2
import com.example.game.model.WorldConfig
import kotlin.math.min

/**
 * Pure coordinate transformation between world units (1000 x 1400) and Canvas pixels,
 * supporting pinch-zoom and camera panning cleanly across phones, foldables, and tablets.
 */
data class BattlefieldViewport(
    val canvasSize: Size = Size(1f, 1f),
    val zoom: Float = 1f,
    val pan: Offset = Offset.Zero
) {
    val baseScale: Float
        get() = min(canvasSize.width / WorldConfig.WIDTH, canvasSize.height / WorldConfig.HEIGHT)

    val scale: Float
        get() = baseScale * zoom

    val originOffset: Offset
        get() {
            val worldPixelW = WorldConfig.WIDTH * scale
            val worldPixelH = WorldConfig.HEIGHT * scale
            val centerX = (canvasSize.width - worldPixelW) * 0.5f + pan.x
            val centerY = (canvasSize.height - worldPixelH) * 0.5f + pan.y
            return Offset(centerX, centerY)
        }

    fun worldToScreen(world: Vec2): Offset {
        val o = originOffset
        return Offset(o.x + world.x * scale, o.y + world.y * scale)
    }

    fun screenToWorld(screen: Offset): Vec2 {
        val o = originOffset
        val s = scale.coerceAtLeast(0.0001f)
        return Vec2((screen.x - o.x) / s, (screen.y - o.y) / s)
    }

    fun worldDistToScreen(worldDist: Float): Float = worldDist * scale

    fun clampPan(newPan: Offset, newZoom: Float): Offset {
        val s = baseScale * newZoom
        val worldW = WorldConfig.WIDTH * s
        val worldH = WorldConfig.HEIGHT * s
        val maxPanX = ((worldW - canvasSize.width) * 0.5f).coerceAtLeast(0f) + 48f
        val maxPanY = ((worldH - canvasSize.height) * 0.5f).coerceAtLeast(0f) + 48f
        return Offset(
            x = newPan.x.coerceIn(-maxPanX, maxPanX),
            y = newPan.y.coerceIn(-maxPanY, maxPanY)
        )
    }
}
