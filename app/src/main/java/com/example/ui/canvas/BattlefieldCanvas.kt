package com.example.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import com.example.game.model.BeamColor
import com.example.game.model.EnemyEntity
import com.example.game.model.EnemyType
import com.example.game.model.GameSnapshot
import com.example.game.model.LightRaySegment
import com.example.game.model.LightSource
import com.example.game.model.Obstacle
import com.example.game.model.OpticalComponentType
import com.example.game.model.Particle
import com.example.game.model.ParticleKind
import com.example.game.model.PlacedComponent
import com.example.game.model.Vec2
import com.example.game.model.WorldConfig
import com.example.ui.theme.ArcaneViolet
import com.example.ui.theme.BeamAmberGlow
import com.example.ui.theme.BeamCyanGlow
import com.example.ui.theme.BeamPrismaticGold
import com.example.ui.theme.BeamVioletGlow
import com.example.ui.theme.BeamWhiteCore
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.LumenGold
import com.example.ui.theme.MapFloorBase
import com.example.ui.theme.MapGridHairline
import com.example.ui.theme.MapSocketFill
import com.example.ui.theme.MapSocketValid
import com.example.ui.theme.MapTileFill
import com.example.ui.theme.MapTrackEdge
import com.example.ui.theme.MapTrackRecess
import com.example.ui.theme.PrismCyan
import com.example.ui.theme.SanctuaryCardBorder
import com.example.ui.theme.SanctuarySurface
import com.example.ui.theme.VoidObsidian
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

const val AIM_RING_RADIUS_WORLD = 104f
private const val AIM_RING_INNER_HIT = 54f
private const val AIM_RING_OUTER_HIT = 165f
private const val AIM_HANDLE_KNOB_HIT = 66f
private const val AIM_RING_BAND_HIT = 24f
private const val COMPONENT_CENTER_HIT = 52f
private const val MOVE_DRAG_SLOP_WORLD = 28f

private enum class CanvasGestureMode {
    NONE,
    AIM_STAGED,
    AIM_SELECTED,
    MOVE_PLACED_COMPONENT,
    PLACE_ON_GRID,
    PAN_ZOOM_CAMERA
}

/**
 * Clean, flat matte architectural 2D battlefield renderer and direct-aim touch controller.
 * - Zero muddy AI-generated backdrops or neon purple/cyan gradients.
 * - Drag-and-drop or tap staging onto clearly lit valid grid sockets before confirming.
 * - Dedicated brass rotation/aim handle for both staged previews and placed optics.
 */
@Composable
fun BattlefieldCanvas(
    snapshot: GameSnapshot,
    viewport: BattlefieldViewport,
    isTileValid: (Vec2) -> Boolean,
    onViewportChanged: (BattlefieldViewport) -> Unit,
    onCanvasPositioned: (LayoutCoordinates) -> Unit,
    onSelectComponent: (Int?) -> Unit,
    onFinishPreviewDrag: (Vec2) -> Unit,
    onDragPreviewAt: (OpticalComponentType, Vec2, Boolean) -> Unit,
    onBeginMoveComponent: (Int) -> Unit,
    onMoveComponentTo: (Int, Vec2) -> Unit,
    onEndMoveComponent: () -> Unit,
    onAimComponentToward: (Int?, Vec2) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestSnapshot by rememberUpdatedState(snapshot)
    val latestViewport by rememberUpdatedState(viewport)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidObsidian)
            .onGloballyPositioned { coords ->
                onCanvasPositioned(coords)
                val sz = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
                if (sz != latestViewport.canvasSize && sz.width > 0f && sz.height > 0f) {
                    onViewportChanged(latestViewport.copy(canvasSize = sz))
                }
            }
            .testTag("battlefield_canvas")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val snap = latestSnapshot
                    val vp = latestViewport
                    val downWorld = vp.screenToWorld(down.position)

                    var gestureMode = CanvasGestureMode.NONE
                    var activeCompId: Int? = null
                    var moveBegun = false
                    var movedTotalPx = 0f
                    var lastWorld = downWorld
                    val downScreen = down.position

                    // 1. If a valid staged preview exists, prioritize its dedicated brass rotation knob
                    //    or orbit band so players can accurately aim the preview beam before confirming!
                    val staged = snap.stagedComponent
                    if (staged != null && snap.isPreviewValid && !snap.isDraggingComponent) {
                        val dist = downWorld.distanceTo(staged.position)
                        val outDir = staged.lastOutgoingDir ?: Vec2.fromAngle(staged.angleRad)
                        val handlePos = staged.position + outDir * AIM_RING_RADIUS_WORLD
                        val nearHandle = downWorld.distanceTo(handlePos) <= AIM_HANDLE_KNOB_HIT
                        val onOrbitBand = kotlin.math.abs(dist - AIM_RING_RADIUS_WORLD) <= AIM_RING_BAND_HIT
                        if (nearHandle) {
                            gestureMode = CanvasGestureMode.AIM_STAGED
                            onAimComponentToward(null, downWorld)
                            down.consume()
                        } else if (onOrbitBand && dist > COMPONENT_CENTER_HIT) {
                            // Wait for slight drag before committing orbit-band aim so a clean tap on an adjacent tile still moves the preview
                            gestureMode = CanvasGestureMode.PLACE_ON_GRID
                            down.consume()
                        }
                    }

                    // 2. If actively placing an optic (tapped in rail or dragging ghost),
                    //    tap or drag on the grid previews live beams and holds preview on release!
                    if (gestureMode == CanvasGestureMode.NONE && snap.placingType != null) {
                        gestureMode = CanvasGestureMode.PLACE_ON_GRID
                        onDragPreviewAt(snap.placingType, downWorld, true)
                        down.consume()
                    }

                    // 3. If a placed component is selected, check its generous outer Aim Ring!
                    if (gestureMode == CanvasGestureMode.NONE && snap.selectedComponentId != null) {
                        val selected = snap.components.firstOrNull { it.id == snap.selectedComponentId }
                        if (selected != null) {
                            val dist = downWorld.distanceTo(selected.position)
                            val outDir = selected.lastOutgoingDir ?: Vec2.fromAngle(selected.angleRad)
                            val handlePos = selected.position + outDir * AIM_RING_RADIUS_WORLD
                            val nearHandle = downWorld.distanceTo(handlePos) <= AIM_HANDLE_KNOB_HIT + 6f
                            val onAimRing = dist in AIM_RING_INNER_HIT..AIM_RING_OUTER_HIT

                            // Ensure we don't accidentally steal a tap meant for a different adjacent component
                            val tappedOtherComp = snap.components.any {
                                it.id != selected.id && it.position.distanceTo(downWorld) <= COMPONENT_CENTER_HIT
                            }
                            if ((nearHandle || onAimRing) && !tappedOtherComp) {
                                gestureMode = CanvasGestureMode.AIM_SELECTED
                                activeCompId = selected.id
                                onAimComponentToward(selected.id, downWorld)
                                down.consume()
                            }
                        }
                    }

                    // 3. Check tapping/moving any placed component center
                    if (gestureMode == CanvasGestureMode.NONE) {
                        val hitComp = snap.components.minByOrNull { it.position.distanceTo(downWorld) }
                            ?.takeIf { it.position.distanceTo(downWorld) <= COMPONENT_CENTER_HIT }
                        if (hitComp != null) {
                            gestureMode = CanvasGestureMode.MOVE_PLACED_COMPONENT
                            activeCompId = hitComp.id
                            onSelectComponent(hitComp.id)
                            down.consume()
                        }
                    }

                    // 4. Otherwise camera pan/zoom or background deselect
                    if (gestureMode == CanvasGestureMode.NONE) {
                        gestureMode = CanvasGestureMode.PAN_ZOOM_CAMERA
                    }

                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) break

                        // Multi-touch pinch-zoom
                        if (pressed.size >= 2) {
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val curVp = latestViewport
                            val nextZoom = (curVp.zoom * zoomChange).coerceIn(1f, 2.0f)
                            val nextPan = curVp.clampPan(curVp.pan + panChange, nextZoom)
                            onViewportChanged(curVp.copy(zoom = nextZoom, pan = nextPan))
                            pressed.forEach { if (it.positionChanged()) it.consume() }
                            gestureMode = CanvasGestureMode.PAN_ZOOM_CAMERA
                            movedTotalPx += 20f
                            continue
                        }

                        val change = pressed.first()
                        val currentScreen = change.position
                        movedTotalPx += hypot(
                            currentScreen.x - change.previousPosition.x,
                            currentScreen.y - change.previousPosition.y
                        )
                        val curVp = latestViewport
                        val currentWorld = curVp.screenToWorld(currentScreen)
                        lastWorld = currentWorld

                        when (gestureMode) {
                            CanvasGestureMode.AIM_STAGED -> {
                                if (change.positionChanged()) {
                                    onAimComponentToward(null, currentWorld)
                                    change.consume()
                                }
                            }

                            CanvasGestureMode.AIM_SELECTED -> {
                                val id = activeCompId
                                if (id != null && change.positionChanged()) {
                                    onAimComponentToward(id, currentWorld)
                                    change.consume()
                                }
                            }

                            CanvasGestureMode.PLACE_ON_GRID -> {
                                val pType = latestSnapshot.placingType
                                if (pType != null && change.positionChanged()) {
                                    onDragPreviewAt(pType, currentWorld, true)
                                    change.consume()
                                }
                            }

                            CanvasGestureMode.MOVE_PLACED_COMPONENT -> {
                                val id = activeCompId
                                if (id != null && change.positionChanged()) {
                                    val worldDelta = currentWorld.distanceTo(curVp.screenToWorld(downScreen))
                                    if (!moveBegun && worldDelta >= MOVE_DRAG_SLOP_WORLD) {
                                        moveBegun = true
                                        onBeginMoveComponent(id)
                                    }
                                    if (moveBegun) {
                                        onMoveComponentTo(id, currentWorld)
                                    }
                                    change.consume()
                                }
                            }

                            CanvasGestureMode.PAN_ZOOM_CAMERA -> {
                                if (curVp.zoom > 1.01f && change.positionChanged()) {
                                    val delta = currentScreen - change.previousPosition
                                    val nextPan = curVp.clampPan(curVp.pan + delta, curVp.zoom)
                                    onViewportChanged(curVp.copy(pan = nextPan))
                                    change.consume()
                                }
                            }

                            CanvasGestureMode.NONE -> Unit
                        }
                    }

                    // Pointer release
                    when (gestureMode) {
                        CanvasGestureMode.PLACE_ON_GRID -> {
                            val pType = latestSnapshot.placingType
                            if (pType != null) {
                                onFinishPreviewDrag(lastWorld)
                            }
                        }

                        CanvasGestureMode.MOVE_PLACED_COMPONENT -> {
                            if (moveBegun) onEndMoveComponent()
                        }

                        CanvasGestureMode.PAN_ZOOM_CAMERA -> {
                            if (movedTotalPx < 12f && latestSnapshot.placingType == null) {
                                onSelectComponent(null)
                            }
                        }

                        else -> Unit
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val vp = viewport.copy(canvasSize = size)

            // 1. Matte Architectural Stone Courtyard & Buildable Grid Sockets
            drawArchitecturalBoard(vp, snapshot, isTileValid)

            // 2. Recessed Shadow Road Trench & Subtle Chalk Chevrons
            drawShadowRoads(vp, snapshot)

            // 3. Carved Stone Obstacles
            for (obs in snapshot.obstacles) {
                drawObstacle(vp, obs)
            }

            // 4. Bastion Gate (East side)
            drawBastionGate(vp, snapshot)

            // 5. Light Emitters
            for (src in snapshot.lightSources) {
                drawLightSource(vp, src)
            }

            // 6. Clean Laser-Sharp Optical Beams
            for (ray in snapshot.rays) {
                drawLightRay(vp, ray, snapshot.simTimeSeconds)
            }

            // 7. Crisp Tutorial Target Socket Indicator
            snapshot.activeTutorialStep?.highlightWorldPos?.let { targetPos ->
                drawTutorialTarget(vp, targetPos, snapshot.simTimeSeconds)
            }

            // 8. Placed Optical Components
            for (comp in snapshot.components) {
                drawOpticalComponent(
                    vp = vp,
                    component = comp,
                    isSelected = comp.id == snapshot.selectedComponentId,
                    isGhost = false,
                    isValid = true
                )
            }

            // 9. Active Drag Preview Ghost
            snapshot.stagedComponent?.let { staged ->
                drawOpticalComponent(
                    vp = vp,
                    component = staged,
                    isSelected = true,
                    isGhost = true,
                    isValid = snapshot.isPreviewValid
                )
            }

            // 10. Direct-Aim Brass Ring & Handle (for both valid Staged Preview & Selected placed optic!)
            val stagedForHandle = snapshot.stagedComponent?.takeIf { snapshot.isPreviewValid && !snapshot.isDraggingComponent }
            val selected = snapshot.components.firstOrNull { it.id == snapshot.selectedComponentId }
            when {
                stagedForHandle != null -> drawDirectAimHandle(vp, stagedForHandle, isPreview = true)
                selected != null && snapshot.placingType == null -> drawDirectAimHandle(vp, selected, isPreview = false)
            }

            // 11. Sharp Silhouette Shadow Enemies
            for (enemy in snapshot.enemies) {
                drawEnemy(vp, enemy)
            }

            // 12. Crisp Minimal Impact Particles
            for (p in snapshot.particles) {
                drawParticle(vp, p)
            }
        }
    }
}

private fun DrawScope.drawArchitecturalBoard(
    vp: BattlefieldViewport,
    snapshot: GameSnapshot,
    isTileValid: (Vec2) -> Boolean
) {
    val boardTL = vp.worldToScreen(Vec2(0f, 0f))
    val boardW = vp.worldDistToScreen(WorldConfig.WIDTH)
    val boardH = vp.worldDistToScreen(WorldConfig.HEIGHT)

    // Matte slate courtyard slab
    drawRect(color = MapFloorBase, topLeft = boardTL, size = Size(boardW, boardH))
    drawRect(
        color = SanctuaryCardBorder,
        topLeft = boardTL,
        size = Size(boardW, boardH),
        style = Stroke(width = 2f)
    )

    // Draw individual matte stone tiles inside playable 14x7 area
    val showBuildSockets = snapshot.placingType != null || snapshot.isDraggingComponent
    val cellPx = vp.worldDistToScreen(WorldConfig.GRID_CELL_SIZE)
    val inset = (cellPx * 0.06f).coerceAtLeast(1.5f)

    for (col in WorldConfig.MIN_PLAYABLE_COL..WorldConfig.MAX_PLAYABLE_COL) {
        for (row in WorldConfig.MIN_PLAYABLE_ROW..WorldConfig.MAX_PLAYABLE_ROW) {
            val center = WorldConfig.cellCenter(col, row)
            val tl = vp.worldToScreen(
                Vec2(col * WorldConfig.GRID_CELL_SIZE, row * WorldConfig.GRID_CELL_SIZE)
            )
            val valid = if (showBuildSockets) isTileValid(center) else false

            val tileColor = when {
                showBuildSockets && valid -> MapSocketValid
                (col + row) % 2 == 0 -> MapTileFill
                else -> MapSocketFill
            }
            drawRoundRect(
                color = tileColor,
                topLeft = Offset(tl.x + inset, tl.y + inset),
                size = Size(cellPx - inset * 2f, cellPx - inset * 2f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = if (showBuildSockets && valid) EmeraldVital.copy(alpha = 0.52f) else MapGridHairline,
                topLeft = Offset(tl.x + inset, tl.y + inset),
                size = Size(cellPx - inset * 2f, cellPx - inset * 2f),
                cornerRadius = CornerRadius(4f, 4f),
                style = Stroke(width = if (showBuildSockets && valid) 1.6f else 1f)
            )

            // Subtle center cross-dot on valid buildable tiles when placing
            if (showBuildSockets && valid) {
                val cPx = vp.worldToScreen(center)
                drawCircle(color = EmeraldVital.copy(alpha = 0.55f), radius = 3f, center = cPx)
            }
        }
    }

    // Highlight currently hovered/staged tile with dashed outline and crisp registration brackets
    snapshot.previewPosition?.let { snapPos ->
        val half = WorldConfig.GRID_CELL_SIZE * 0.5f
        val tl = vp.worldToScreen(Vec2(snapPos.x - half, snapPos.y - half))
        val c = if (snapshot.isPreviewValid) EmeraldVital else CrimsonAlert
        drawRoundRect(
            color = c.copy(alpha = if (snapshot.stagedComponent != null) 0.18f else 0.24f),
            topLeft = tl,
            size = Size(cellPx, cellPx),
            cornerRadius = CornerRadius(5f, 5f)
        )
        drawRoundRect(
            color = c,
            topLeft = tl,
            size = Size(cellPx, cellPx),
            cornerRadius = CornerRadius(5f, 5f),
            style = Stroke(
                width = 2.6f,
                pathEffect = if (snapshot.stagedComponent != null && !snapshot.isDraggingComponent) {
                    PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                } else {
                    null
                }
            )
        )
        // Architectural corner registration ticks
        val tick = (cellPx * 0.22f).coerceIn(10f, 22f)
        val br = Offset(tl.x + cellPx, tl.y + cellPx)
        val bracketColor = if (snapshot.isPreviewValid) LumenGold else CrimsonAlert
        val bw = 3.5f
        // Top-left
        drawLine(bracketColor, Offset(tl.x - 2f, tl.y - 2f), Offset(tl.x + tick, tl.y - 2f), bw)
        drawLine(bracketColor, Offset(tl.x - 2f, tl.y - 2f), Offset(tl.x - 2f, tl.y + tick), bw)
        // Top-right
        drawLine(bracketColor, Offset(br.x + 2f, tl.y - 2f), Offset(br.x - tick, tl.y - 2f), bw)
        drawLine(bracketColor, Offset(br.x + 2f, tl.y - 2f), Offset(br.x + 2f, tl.y + tick), bw)
        // Bottom-left
        drawLine(bracketColor, Offset(tl.x - 2f, br.y + 2f), Offset(tl.x + tick, br.y + 2f), bw)
        drawLine(bracketColor, Offset(tl.x - 2f, br.y + 2f), Offset(tl.x - 2f, br.y - tick), bw)
        // Bottom-right
        drawLine(bracketColor, Offset(br.x + 2f, br.y + 2f), Offset(br.x - tick, br.y + 2f), bw)
        drawLine(bracketColor, Offset(br.x + 2f, br.y + 2f), Offset(br.x + 2f, br.y - tick), bw)
    }
}

private fun DrawScope.drawShadowRoads(vp: BattlefieldViewport, snapshot: GameSnapshot) {
    val laneWidth = vp.worldDistToScreen(72f)
    val dashOffset = (snapshot.simTimeSeconds * 30f) % 44f

    for (waypoints in snapshot.paths) {
        if (waypoints.size < 2) continue
        val path = Path().apply {
            val first = vp.worldToScreen(waypoints.first())
            moveTo(first.x, first.y)
            for (i in 1 until waypoints.size) {
                val pt = vp.worldToScreen(waypoints[i])
                lineTo(pt.x, pt.y)
            }
        }

        // Crisp border curb
        drawPath(
            path = path,
            color = MapTrackEdge,
            style = Stroke(width = laneWidth + 5f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
        )
        // Flat deep matte road trench
        drawPath(
            path = path,
            color = MapTrackRecess,
            style = Stroke(width = laneWidth, cap = StrokeCap.Square, join = StrokeJoin.Miter)
        )
        // Subtle directional chalk dashes showing march direction Left -> Right
        drawPath(
            path = path,
            color = Color(0xFF4760B0),
            style = Stroke(
                width = vp.worldDistToScreen(3.5f),
                cap = StrokeCap.Butt,
                join = StrokeJoin.Miter,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 28f), -dashOffset)
            )
        )

        // Entry Breach Marker on West wall
        val entry = vp.worldToScreen(waypoints.first())
        val r = vp.worldDistToScreen(24f)
        drawRect(
            color = CrimsonAlert.copy(alpha = 0.22f),
            topLeft = Offset(entry.x - r, entry.y - r),
            size = Size(r * 2f, r * 2f)
        )
        drawRect(
            color = CrimsonAlert,
            topLeft = Offset(entry.x - r, entry.y - r),
            size = Size(r * 2f, r * 2f),
            style = Stroke(width = 2.5f)
        )
    }
}

private fun DrawScope.drawObstacle(vp: BattlefieldViewport, obs: Obstacle) {
    val c = vp.worldToScreen(obs.position)
    val r = vp.worldDistToScreen(obs.radius)
    // Sharp square architectural monolith (blocks light cleanly)
    drawRect(
        color = Color(0xFF060A24),
        topLeft = Offset(c.x - r + 4f, c.y - r + 4f),
        size = Size(r * 2f, r * 2f)
    )
    drawRect(
        color = Color(0xFF213778),
        topLeft = Offset(c.x - r, c.y - r),
        size = Size(r * 2f, r * 2f)
    )
    drawRect(
        color = Color(0xFF4AD4FF),
        topLeft = Offset(c.x - r, c.y - r),
        size = Size(r * 2f, r * 2f),
        style = Stroke(width = 2f)
    )
    // Inner diagonal cross engraving
    drawLine(Color(0xFF3554A8), Offset(c.x - r * 0.6f, c.y - r * 0.6f), Offset(c.x + r * 0.6f, c.y + r * 0.6f), 1.5f)
    drawLine(Color(0xFF3554A8), Offset(c.x + r * 0.6f, c.y - r * 0.6f), Offset(c.x - r * 0.6f, c.y + r * 0.6f), 1.5f)
}

private fun DrawScope.drawBastionGate(vp: BattlefieldViewport, snapshot: GameSnapshot) {
    val c = vp.worldToScreen(snapshot.gatePosition)
    val r = vp.worldDistToScreen(54f)
    val hpFrac = (snapshot.gateHp.toFloat() / snapshot.maxGateHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    val rimColor = if (snapshot.gateHitFlash > 0.1f) CrimsonAlert else LumenGold

    // Crisp architectural octagonal sanctuary gate
    drawRect(
        color = SanctuarySurface,
        topLeft = Offset(c.x - r, c.y - r),
        size = Size(r * 2f, r * 2f)
    )
    drawRect(
        color = rimColor,
        topLeft = Offset(c.x - r, c.y - r),
        size = Size(r * 2f, r * 2f),
        style = Stroke(width = 3.5f)
    )

    // Inner brass diamond core
    val diamond = Path().apply {
        moveTo(c.x, c.y - r * 0.62f)
        lineTo(c.x + r * 0.62f, c.y)
        lineTo(c.x, c.y + r * 0.62f)
        lineTo(c.x - r * 0.62f, c.y)
        close()
    }
    drawPath(diamond, color = if (snapshot.gateHitFlash > 0.1f) CrimsonAlert else LumenGold.copy(alpha = 0.28f))
    drawPath(diamond, color = BeamWhiteCore, style = Stroke(width = 2.5f))

    // Clean flat HP bar directly above the gate
    val barW = r * 2.1f
    val barH = 8f
    val barTL = Offset(c.x - barW * 0.5f, c.y - r - 16f)
    drawRect(color = MapTrackRecess, topLeft = barTL, size = Size(barW, barH))
    drawRect(
        color = when {
            hpFrac > 0.55f -> EmeraldVital
            hpFrac > 0.25f -> LumenGold
            else -> CrimsonAlert
        },
        topLeft = barTL,
        size = Size(barW * hpFrac, barH)
    )
    drawRect(color = SanctuaryCardBorder, topLeft = barTL, size = Size(barW, barH), style = Stroke(1.2f))
}

private fun DrawScope.drawLightSource(vp: BattlefieldViewport, source: LightSource) {
    val c = vp.worldToScreen(source.position)
    val r = vp.worldDistToScreen(30f)

    rotate(degrees = (source.angleRad * 180f / PI.toFloat()), pivot = c) {
        // Matte brass emitter housing
        drawRect(
            color = Color(0xFF173170),
            topLeft = Offset(c.x - r, c.y - r * 0.85f),
            size = Size(r * 1.8f, r * 1.7f)
        )
        drawRect(
            color = LumenGold,
            topLeft = Offset(c.x - r, c.y - r * 0.85f),
            size = Size(r * 1.8f, r * 1.7f),
            style = Stroke(width = 2.8f)
        )
        // Emitter lens aperture
        drawRect(
            color = BeamWhiteCore,
            topLeft = Offset(c.x + r * 0.65f, c.y - r * 0.36f),
            size = Size(r * 0.42f, r * 0.72f)
        )
    }
}

private fun DrawScope.drawLightRay(vp: BattlefieldViewport, ray: LightRaySegment, timeSec: Float) {
    val start = vp.worldToScreen(ray.start)
    val end = vp.worldToScreen(ray.end)
    val color = beamGlowColor(ray.color)
    val baseW = vp.worldDistToScreen(ray.width).coerceIn(4f, 18f)

    // Restrained crisp outer halo (no blurry neon smog!)
    drawLine(
        color = color.copy(alpha = if (ray.isConverged) 0.26f else 0.18f),
        start = start,
        end = end,
        strokeWidth = baseW * 2.1f,
        cap = StrokeCap.Round
    )
    // Solid beam body
    drawLine(
        color = color.copy(alpha = 0.88f),
        start = start,
        end = end,
        strokeWidth = baseW,
        cap = StrokeCap.Round
    )
    // Razor-sharp incandescent core
    drawLine(
        color = BeamWhiteCore,
        start = start,
        end = end,
        strokeWidth = (baseW * 0.38f).coerceAtLeast(2f),
        cap = StrokeCap.Round
    )

    // Subtle crisp direction ticks flowing along beam
    val segLen = hypot(end.x - start.x, end.y - start.y)
    if (segLen > 40f) {
        val spacing = 96f
        val offset = (timeSec * (if (ray.isConverged) 220f else 150f)) % spacing
        val ux = (end.x - start.x) / segLen
        val uy = (end.y - start.y) / segLen
        var d = offset
        while (d < segLen - 8f) {
            drawCircle(
                color = BeamWhiteCore,
                radius = (baseW * 0.28f).coerceIn(2f, 4.5f),
                center = Offset(start.x + ux * d, start.y + uy * d)
            )
            d += spacing
        }
    }
}

private fun DrawScope.drawOpticalComponent(
    vp: BattlefieldViewport,
    component: PlacedComponent,
    isSelected: Boolean,
    isGhost: Boolean,
    isValid: Boolean
) {
    val c = vp.worldToScreen(component.position)
    val r = vp.worldDistToScreen(component.radius)
    val alpha = if (isGhost) 0.72f else 1f
    val isLit = component.incomingBeamCount > 0
    val deg = component.angleRad * 180f / PI.toFloat()

    // Crisp flat pedestal base
    val ringColor = when {
        !isValid -> CrimsonAlert
        isSelected -> LumenGold
        component.isConverged -> BeamPrismaticGold
        isLit -> BeamWhiteCore.copy(alpha = 0.75f)
        else -> SanctuaryCardBorder
    }

    drawCircle(color = Color(0xFF0B1C4A).copy(alpha = alpha), radius = r * 1.02f, center = c)
    drawCircle(
        color = ringColor.copy(alpha = alpha),
        radius = r * 1.02f,
        center = c,
        style = Stroke(width = if (isSelected) 3f else 1.8f)
    )

    rotate(degrees = deg, pivot = c) {
        when (component.type) {
            OpticalComponentType.MIRROR -> {
                val bladeHalf = vp.worldDistToScreen(WorldConfig.MIRROR_HALF_LENGTH)
                // Brass frame backing
                drawLine(
                    color = LumenGold.copy(alpha = alpha),
                    start = Offset(c.x - 4f, c.y - bladeHalf),
                    end = Offset(c.x - 4f, c.y + bladeHalf),
                    strokeWidth = 7f,
                    cap = StrokeCap.Butt
                )
                // Mirror reflective silvered face
                drawLine(
                    color = (if (isLit) BeamWhiteCore else Color(0xFFCDD5E0)).copy(alpha = alpha),
                    start = Offset(c.x + 2f, c.y - bladeHalf),
                    end = Offset(c.x + 2f, c.y + bladeHalf),
                    strokeWidth = 4.5f,
                    cap = StrokeCap.Butt
                )
            }

            OpticalComponentType.PRISM -> {
                val tri = Path().apply {
                    moveTo(c.x + r * 0.88f, c.y)
                    lineTo(c.x - r * 0.68f, c.y - r * 0.78f)
                    lineTo(c.x - r * 0.68f, c.y + r * 0.78f)
                    close()
                }
                drawPath(tri, color = Color(0xFF18367D).copy(alpha = alpha))
                drawPath(tri, color = BeamWhiteCore.copy(alpha = alpha), style = Stroke(width = 2.6f, join = StrokeJoin.Miter))
                drawCircle(BeamCyanGlow, 3.5f, Offset(c.x + r * 0.32f, c.y - r * 0.28f))
                drawCircle(BeamAmberGlow, 3.5f, Offset(c.x + r * 0.52f, c.y))
                drawCircle(BeamVioletGlow, 3.5f, Offset(c.x + r * 0.32f, c.y + r * 0.28f))
            }

            OpticalComponentType.FOCUS_LENS -> {
                drawArc(
                    color = LumenGold.copy(alpha = alpha),
                    startAngle = -72f,
                    sweepAngle = 144f,
                    useCenter = false,
                    topLeft = Offset(c.x - r * 0.74f, c.y - r * 0.80f),
                    size = Size(r * 1.48f, r * 1.60f),
                    style = Stroke(width = 5.5f, cap = StrokeCap.Butt)
                )
                drawCircle(
                    color = if (component.isConverged) BeamPrismaticGold else LumenGold,
                    radius = r * (if (component.isConverged) 0.42f else 0.28f),
                    center = c
                )
            }

            OpticalComponentType.SPLITTER -> {
                val diamond = Path().apply {
                    moveTo(c.x + r * 0.76f, c.y)
                    lineTo(c.x, c.y - r * 0.76f)
                    lineTo(c.x - r * 0.76f, c.y)
                    lineTo(c.x, c.y + r * 0.76f)
                    close()
                }
                drawPath(diamond, color = Color(0xFF153478).copy(alpha = alpha))
                drawPath(diamond, color = PrismCyan.copy(alpha = alpha), style = Stroke(width = 2.6f))
                drawLine(BeamWhiteCore.copy(alpha = alpha), c, Offset(c.x + r * 0.72f, c.y - r * 0.72f), 3f)
                drawLine(BeamWhiteCore.copy(alpha = alpha), c, Offset(c.x + r * 0.72f, c.y + r * 0.72f), 3f)
                drawCircle(LumenGold, r * 0.2f, c)
            }
        }
    }
}

private fun DrawScope.drawDirectAimHandle(
    vp: BattlefieldViewport,
    comp: PlacedComponent,
    isPreview: Boolean
) {
    val center = vp.worldToScreen(comp.position)
    val orbitR = vp.worldDistToScreen(AIM_RING_RADIUS_WORLD)
    // Position the Aim Handle directly on the ACTUAL outgoing beam direction for Mirrors,
    // or facing direction for Prism/Lens/Splitter!
    val aimDir = comp.lastOutgoingDir ?: Vec2.fromAngle(comp.angleRad)
    val handlePos = vp.worldToScreen(comp.position + aimDir * AIM_RING_RADIUS_WORLD)
    val knobR = vp.worldDistToScreen(if (isPreview) 24f else 22f).coerceIn(17f, 30f)
    val accent = if (isPreview) EmeraldVital else LumenGold

    // Clean dashed aiming orbit
    drawCircle(
        color = accent.copy(alpha = if (isPreview) 0.65f else 0.55f),
        radius = orbitR,
        center = center,
        style = Stroke(
            width = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
    )

    // 15° azimuth precision ticks
    for (i in 0 until 24) {
        val a = (i * 15.0 * PI / 180.0).toFloat()
        val inner = orbitR - (if (i % 6 == 0) 8f else 4f)
        drawLine(
            color = LumenGold.copy(alpha = if (i % 6 == 0) 0.72f else 0.28f),
            start = Offset(center.x + cos(a) * inner, center.y + sin(a) * inner),
            end = Offset(center.x + cos(a) * (orbitR + 2f), center.y + sin(a) * (orbitR + 2f)),
            strokeWidth = if (i % 6 == 0) 2f else 1f
        )
    }

    // Crisp aim pointer line from component to handle
    drawLine(
        color = LumenGold,
        start = center,
        end = handlePos,
        strokeWidth = 2.5f
    )

    // Outer subtle rotation-ring cue around knob
    drawCircle(
        color = accent.copy(alpha = 0.26f),
        radius = knobR + 6f,
        center = handlePos
    )
    // Tactile flat-shaded brass Aim Handle knob
    drawCircle(color = SanctuarySurface, radius = knobR, center = handlePos)
    drawCircle(color = LumenGold, radius = knobR, center = handlePos, style = Stroke(width = 3.2f))
    // Minimal directional rotation chevron marks on the handle perimeter
    drawArc(
        color = accent,
        startAngle = -55f,
        sweepAngle = 110f,
        useCenter = false,
        topLeft = Offset(handlePos.x - knobR * 0.64f, handlePos.y - knobR * 0.64f),
        size = Size(knobR * 1.28f, knobR * 1.28f),
        style = Stroke(width = 2.2f, cap = StrokeCap.Butt)
    )
    drawCircle(color = BeamWhiteCore, radius = knobR * 0.28f, center = handlePos)
}

private fun DrawScope.drawTutorialTarget(vp: BattlefieldViewport, targetPos: Vec2, timeSec: Float) {
    val c = vp.worldToScreen(targetPos)
    val half = vp.worldDistToScreen(WorldConfig.GRID_CELL_SIZE * 0.46f)
    val pulse = 0.65f + 0.35f * sin(timeSec * 5f)

    drawRoundRect(
        color = LumenGold.copy(alpha = 0.16f * pulse),
        topLeft = Offset(c.x - half, c.y - half),
        size = Size(half * 2f, half * 2f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = LumenGold.copy(alpha = 0.92f),
        topLeft = Offset(c.x - half, c.y - half),
        size = Size(half * 2f, half * 2f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(width = 3f)
    )
}

private fun DrawScope.drawEnemy(vp: BattlefieldViewport, enemy: EnemyEntity) {
    val c = vp.worldToScreen(enemy.position)
    val r = vp.worldDistToScreen(enemy.type.radius)
    val scaleFactor = if (enemy.isDead) (1f - enemy.deathProgress).coerceAtLeast(0f) else 1f
    val alpha = if (enemy.isDead) (1f - enemy.deathProgress).coerceAtLeast(0f) else 1f
    if (alpha <= 0.02f) return

    val effectiveR = r * scaleFactor
    val facingDeg = enemy.velocityDir.angleRad() * 180f / PI.toFloat()

    rotate(degrees = facingDeg, pivot = c) {
        when (enemy.type) {
            EnemyType.SHADOW_RUNNER -> {
                val body = Path().apply {
                    moveTo(c.x + effectiveR * 1.2f, c.y)
                    lineTo(c.x - effectiveR * 0.85f, c.y - effectiveR * 0.78f)
                    lineTo(c.x - effectiveR * 0.4f, c.y)
                    lineTo(c.x - effectiveR * 0.85f, c.y + effectiveR * 0.78f)
                    close()
                }
                drawPath(body, color = Color(0xFF1F161A).copy(alpha = alpha))
                drawPath(
                    body,
                    color = (if (enemy.hitFlash > 0.2f) BeamWhiteCore else CrimsonAlert).copy(alpha = alpha),
                    style = Stroke(width = 2.6f, join = StrokeJoin.Miter)
                )
            }

            EnemyType.SHADOW_BRUTE -> {
                val hex = Path().apply {
                    for (i in 0 until 6) {
                        val a = (i * 60.0 * PI / 180.0).toFloat()
                        val px = c.x + cos(a) * effectiveR
                        val py = c.y + sin(a) * effectiveR
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                val rim = when {
                    enemy.armorDeflectFlash > 0.2f -> Color(0xFFB4BDC9)
                    enemy.hitFlash > 0.2f -> BeamPrismaticGold
                    else -> Color(0xFFE07A5F)
                }
                drawPath(hex, color = Color(0xFF231918).copy(alpha = alpha))
                drawPath(hex, color = rim.copy(alpha = alpha), style = Stroke(width = 4f))
                drawCircle(color = Color(0xFFE07A5F).copy(alpha = alpha), radius = effectiveR * 0.28f, center = c)
            }

            EnemyType.SHIELD_SHADE -> {
                drawCircle(color = Color(0xFF1D1A26).copy(alpha = alpha), radius = effectiveR * 0.82f, center = c)
                drawCircle(
                    color = (if (enemy.hitFlash > 0.2f) BeamWhiteCore else ArcaneViolet).copy(alpha = alpha),
                    radius = effectiveR * 0.82f,
                    center = c,
                    style = Stroke(width = 2.5f)
                )
                // Crisp frontal directional barrier arc
                val shieldR = effectiveR * 1.28f
                val shieldColor = if (enemy.shieldBlockFlash > 0.15f) BeamWhiteCore else ArcaneViolet
                drawArc(
                    color = shieldColor.copy(alpha = alpha),
                    startAngle = -60f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(c.x - shieldR, c.y - shieldR),
                    size = Size(shieldR * 2f, shieldR * 2f),
                    style = Stroke(width = 5.5f, cap = StrokeCap.Butt)
                )
            }
        }
    }

    if (!enemy.isDead && enemy.hp < enemy.maxHp) {
        val barW = effectiveR * 2f
        val barH = 5f
        val topLeft = Offset(c.x - barW * 0.5f, c.y - effectiveR - 11f)
        val frac = (enemy.hp / enemy.maxHp.coerceAtLeast(1f)).coerceIn(0f, 1f)
        drawRect(color = MapTrackRecess, topLeft = topLeft, size = Size(barW, barH))
        drawRect(
            color = if (frac > 0.4f) EmeraldVital else CrimsonAlert,
            topLeft = topLeft,
            size = Size(barW * frac, barH)
        )
    }
}

private fun DrawScope.drawParticle(vp: BattlefieldViewport, p: Particle) {
    val c = vp.worldToScreen(p.position)
    val alpha = (p.life / p.maxLife.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
    val color = when (p.kind) {
        ParticleKind.SHIELD_BLOCK -> ArcaneViolet
        ParticleKind.GATE_IMPACT -> CrimsonAlert
        else -> beamGlowColor(p.beamColor)
    }
    drawRect(
        color = color.copy(alpha = alpha * 0.9f),
        topLeft = Offset(c.x - 3f, c.y - 3f),
        size = Size(6f, 6f)
    )
}

fun beamGlowColor(color: BeamColor): Color = when (color) {
    BeamColor.WHITE -> Color(0xFFE6E4DC)
    BeamColor.CYAN -> BeamCyanGlow
    BeamColor.AMBER -> BeamAmberGlow
    BeamColor.VIOLET -> BeamVioletGlow
    BeamColor.FOCUSED_GOLD -> BeamPrismaticGold
}
