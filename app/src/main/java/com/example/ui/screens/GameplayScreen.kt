package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.model.EnemyType
import com.example.game.model.GameMode
import com.example.game.model.GamePhase
import com.example.game.model.GameSnapshot
import com.example.game.model.OpticalComponentType
import com.example.game.model.PlacedComponent
import com.example.game.model.TutorialStep
import com.example.game.model.UpgradeOption
import com.example.game.model.Vec2
import com.example.ui.canvas.BattlefieldCanvas
import com.example.ui.canvas.BattlefieldViewport
import com.example.ui.components.OpticalComponentBadge
import com.example.ui.theme.ArcaneViolet
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.LumenGold
import com.example.ui.theme.PrismCyan
import com.example.ui.theme.SanctuaryCardBorder
import com.example.ui.theme.SanctuarySurface
import com.example.ui.theme.SanctuarySurfaceElevated
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian
import kotlin.math.PI
import kotlin.math.roundToInt

/**
 * Landscape Gameplay Layout:
 * - Left (~78%): Full-height unobstructed 16:9 BattlefieldCanvas with clean minimal tutorial strip.
 * - Right (204dp): Solid matte Command Rail holding telemetry, 2x2 Optics grid (tap OR drag),
 *   Selected Optic angle fine-tuning, and the Send Wave button.
 */
@Composable
fun GameplayScreen(
    snapshot: GameSnapshot,
    effectiveCost: (OpticalComponentType) -> Int,
    refundValue: (OpticalComponentType) -> Int,
    isTileValid: (Vec2) -> Boolean,
    onSelectPlacementType: (OpticalComponentType?) -> Unit,
    onUpdateDragPreview: (OpticalComponentType, Vec2, Boolean) -> Unit,
    onFinishDockDrag: (Vec2) -> Unit,
    onConfirmStaged: () -> Unit,
    onCancelPlacement: () -> Unit,
    onSelectComponent: (Int?) -> Unit,
    onBeginMoveComponent: (Int) -> Unit,
    onMoveComponentTo: (Int, Vec2) -> Unit,
    onEndMoveComponent: () -> Unit,
    onAimComponentToward: (Int?, Vec2) -> Unit,
    onNudgeAngleDeg: (Int?, Float) -> Unit,
    onReclaimSelected: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onStartWave: () -> Unit,
    onSelectUpgrade: (UpgradeOption) -> Unit,
    onTogglePause: () -> Unit,
    onCycleSpeed: () -> Unit,
    onDismissTutorial: () -> Unit,
    onOpenCodex: () -> Unit,
    onOpenUpgrades: () -> Unit,
    onRestart: (Boolean) -> Unit,
    onNextStage: () -> Unit,
    onReturnMenu: () -> Unit
) {
    var viewport by remember { mutableStateOf(BattlefieldViewport()) }
    var canvasCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var inspectedType by remember { mutableStateOf<OpticalComponentType?>(null) }

    BackHandler {
        when {
            inspectedType != null -> inspectedType = null
            snapshot.placingType != null -> onCancelPlacement()
            snapshot.selectedComponentId != null -> onSelectComponent(null)
            else -> onTogglePause()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidObsidian)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .displayCutoutPadding()
        ) {
            // LEFT: WIDE FULL-HEIGHT 16:9 BATTLEFIELD
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                BattlefieldCanvas(
                    snapshot = snapshot,
                    viewport = viewport,
                    isTileValid = isTileValid,
                    onViewportChanged = { viewport = it },
                    onCanvasPositioned = { canvasCoords = it },
                    onSelectComponent = onSelectComponent,
                    onFinishPreviewDrag = onFinishDockDrag,
                    onDragPreviewAt = onUpdateDragPreview,
                    onBeginMoveComponent = onBeginMoveComponent,
                    onMoveComponentTo = onMoveComponentTo,
                    onEndMoveComponent = onEndMoveComponent,
                    onAimComponentToward = onAimComponentToward,
                    modifier = Modifier.fillMaxSize()
                )

                // Minimal Top-Left Interactive Tutorial Strip or Endless Wave/Score Badge
                val activeStep = snapshot.activeTutorialStep
                if (activeStep != null) {
                    CompactTutorialStrip(
                        step = activeStep,
                        onSkip = onDismissTutorial,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(start = 10.dp, top = 8.dp, end = 120.dp)
                    )
                } else if (snapshot.mode == GameMode.ENDLESS) {
                    val isSurge = snapshot.waveNumber % 5 == 0
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SanctuarySurface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, if (isSurge) CrimsonAlert else PrismCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(start = 10.dp, top = 8.dp)
                            .testTag("endless_wave_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "W${snapshot.waveNumber} • ${snapshot.waveTitle.uppercase()}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSurge) CrimsonAlert else PrismCyan
                            )
                            Text(
                                text = "${snapshot.score} PTS",
                                style = MaterialTheme.typography.labelSmall,
                                color = LumenGold
                            )
                        }
                    }
                }

                // Subtle Top-Right Map Utility Controls (Undo / Redo / Reset Zoom)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 8.dp, end = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (viewport.zoom > 1.05f) {
                        MapIconButton(
                            icon = Icons.Filled.ZoomOutMap,
                            contentDescription = "Reset Zoom",
                            enabled = true,
                            testTag = "reset_zoom_button",
                            onClick = { viewport = viewport.copy(zoom = 1f, pan = Offset.Zero) }
                        )
                    }
                    MapIconButton(
                        icon = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Undo",
                        enabled = snapshot.canUndo,
                        testTag = "undo_button",
                        onClick = onUndo
                    )
                    MapIconButton(
                        icon = Icons.AutoMirrored.Filled.Redo,
                        contentDescription = "Redo",
                        enabled = snapshot.canRedo,
                        testTag = "redo_button",
                        onClick = onRedo
                    )
                }

                // Discovery Unlocked Toast (bottom-left of map)
                androidx.compose.animation.AnimatedVisibility(
                    visible = snapshot.latestDiscovery != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .navigationBarsPadding()
                        .padding(start = 10.dp, bottom = 10.dp)
                ) {
                    snapshot.latestDiscovery?.let { disc ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SanctuarySurface,
                            border = BorderStroke(1.dp, LumenGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = LumenGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Discovery: ${disc.title} (+${disc.rewardShards} Shards)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LumenGold
                                )
                            }
                        }
                    }
                }

                // Floating Preview Confirmation / Invalid Placement Bar (bottom-center of battlefield)
                val stagedPreview = snapshot.stagedComponent
                if (stagedPreview != null && !snapshot.isDraggingComponent && snapshot.placingType != null) {
                    val cost = effectiveCost(stagedPreview.type)
                    val canConfirm = snapshot.isPreviewValid && snapshot.lumen >= cost
                    PreviewConfirmBar(
                        component = stagedPreview,
                        cost = cost,
                        canConfirm = canConfirm,
                        invalidReason = snapshot.previewInvalidReason,
                        onConfirm = onConfirmStaged,
                        onCancel = onCancelPlacement,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 10.dp)
                    )
                } else if (snapshot.previewInvalidReason != null && (snapshot.placingType != null || snapshot.isDraggingComponent)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = CrimsonAlert,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 10.dp)
                    ) {
                        Text(
                            text = snapshot.previewInvalidReason,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = VoidObsidian,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // RIGHT: SOLID MATTE COMMAND RAIL (206dp)
            RightCommandRail(
                snapshot = snapshot,
                effectiveCost = effectiveCost,
                refundValue = refundValue,
                canvasCoordsProvider = { canvasCoords },
                viewportProvider = { viewport },
                onCycleSpeed = onCycleSpeed,
                onOpenCodex = onOpenCodex,
                onTogglePause = onTogglePause,
                onSelectPlacementType = onSelectPlacementType,
                onConfirmStaged = onConfirmStaged,
                onCancelPlacement = onCancelPlacement,
                onDragPreview = onUpdateDragPreview,
                onDragRelease = onFinishDockDrag,
                onLongPressInspect = { inspectedType = it },
                onNudgeAngleDeg = onNudgeAngleDeg,
                onReclaimSelected = onReclaimSelected,
                onCloseInspector = { onSelectComponent(null) },
                onStartWave = onStartWave
            )
        }

        // Modal Overlays
        if (snapshot.phase == GamePhase.UPGRADE_CHOICE && snapshot.pendingUpgrades.isNotEmpty()) {
            UpgradeChoiceOverlay(
                options = snapshot.pendingUpgrades,
                onSelect = onSelectUpgrade
            )
        }

        if (snapshot.isPaused && snapshot.phase != GamePhase.VICTORY && snapshot.phase != GamePhase.DEFEAT) {
            PauseOverlay(
                snapshot = snapshot,
                onResume = onTogglePause,
                onOpenCodex = onOpenCodex,
                onReplayTutorial = { onRestart(true) },
                onRestart = { onRestart(false) },
                onReturnMenu = onReturnMenu
            )
        }

        if (snapshot.phase == GamePhase.VICTORY) {
            VictoryOverlay(
                snapshot = snapshot,
                onNextStage = onNextStage,
                onOpenUpgrades = onOpenUpgrades,
                onReplay = { onRestart(false) },
                onReturnMenu = onReturnMenu
            )
        }

        if (snapshot.phase == GamePhase.DEFEAT) {
            DefeatOverlay(
                snapshot = snapshot,
                onRetry = { onRestart(false) },
                onOpenUpgrades = onOpenUpgrades,
                onReturnMenu = onReturnMenu
            )
        }

        inspectedType?.let { type ->
            ComponentInfoOverlay(
                type = type,
                cost = effectiveCost(type),
                onDismiss = { inspectedType = null }
            )
        }
    }
}

@Composable
private fun RightCommandRail(
    snapshot: GameSnapshot,
    effectiveCost: (OpticalComponentType) -> Int,
    refundValue: (OpticalComponentType) -> Int,
    canvasCoordsProvider: () -> LayoutCoordinates?,
    viewportProvider: () -> BattlefieldViewport,
    onCycleSpeed: () -> Unit,
    onOpenCodex: () -> Unit,
    onTogglePause: () -> Unit,
    onSelectPlacementType: (OpticalComponentType?) -> Unit,
    onConfirmStaged: () -> Unit,
    onCancelPlacement: () -> Unit,
    onDragPreview: (OpticalComponentType, Vec2, Boolean) -> Unit,
    onDragRelease: (Vec2) -> Unit,
    onLongPressInspect: (OpticalComponentType) -> Unit,
    onNudgeAngleDeg: (Int?, Float) -> Unit,
    onReclaimSelected: () -> Unit,
    onCloseInspector: () -> Unit,
    onStartWave: () -> Unit
) {
    val selectedComp = snapshot.components.firstOrNull { it.id == snapshot.selectedComponentId }

    Surface(
        color = SanctuarySurface,
        border = BorderStroke(1.dp, SanctuaryCardBorder),
        modifier = Modifier
            .width(206.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP TELEMETRY & UTILITY ROW
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    RailUtilityBtn(
                        text = "${if (snapshot.gameSpeed % 1f == 0f) snapshot.gameSpeed.toInt() else snapshot.gameSpeed}x",
                        accent = LumenGold,
                        testTag = "speed_button",
                        modifier = Modifier.weight(1f),
                        onClick = onCycleSpeed
                    )
                    RailIconBtn(
                        icon = Icons.Filled.MenuBook,
                        contentDescription = "Codex",
                        accent = PrismCyan,
                        testTag = "hud_codex_button",
                        modifier = Modifier.weight(1f),
                        onClick = onOpenCodex
                    )
                    RailIconBtn(
                        icon = Icons.Filled.Pause,
                        contentDescription = "Pause",
                        accent = TextPrimary,
                        testTag = "pause_button",
                        modifier = Modifier.weight(1f),
                        onClick = onTogglePause
                    )
                }

                // Telemetry Stats Row (Gate HP / Lumen / Wave)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    TelemetryBox(
                        icon = Icons.Filled.Favorite,
                        value = "${snapshot.gateHp}",
                        accent = if (snapshot.gateHp > snapshot.maxGateHp * 0.35f) EmeraldVital else CrimsonAlert,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryBox(
                        icon = Icons.Filled.Bolt,
                        value = "${snapshot.lumen}",
                        accent = LumenGold,
                        modifier = Modifier.weight(1f)
                    )
                }

                val waveLabel = if (snapshot.mode == GameMode.ENDLESS) {
                    "WAVE ${snapshot.waveNumber}"
                } else {
                    "WAVE ${snapshot.waveNumber}/${snapshot.totalWaves}"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(waveLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = PrismCyan)
                    Text("${snapshot.enemiesRemainingInWave} Left", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                if (snapshot.currentWaveComposition.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        snapshot.currentWaveComposition[EnemyType.SHADOW_RUNNER]?.takeIf { it > 0 }?.let { count ->
                            ThreatChip("R$count", CrimsonAlert)
                        }
                        snapshot.currentWaveComposition[EnemyType.SHADOW_BRUTE]?.takeIf { it > 0 }?.let { count ->
                            ThreatChip("B$count", SolarAmber)
                        }
                        snapshot.currentWaveComposition[EnemyType.SHIELD_SHADE]?.takeIf { it > 0 }?.let { count ->
                            ThreatChip("S$count", ArcaneViolet)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        if (snapshot.waveOffersUpgrade) {
                            ThreatChip("+UPG", LumenGold)
                        }
                    }
                }
            }

            HorizontalDivider(color = SanctuaryCardBorder)

            // 2. MIDDLE SECTION: OPTICS 2x2 GRID OR SELECTED INSPECTOR
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    snapshot.placingType != null -> {
                        val pType = snapshot.placingType
                        val cost = effectiveCost(pType)
                        PlacingModePanel(
                            type = pType,
                            cost = cost,
                            staged = snapshot.stagedComponent,
                            isPreviewValid = snapshot.isPreviewValid,
                            invalidReason = snapshot.previewInvalidReason,
                            canAfford = snapshot.lumen >= cost,
                            onNudgeDeg = { deg -> onNudgeAngleDeg(null, deg) },
                            onConfirm = onConfirmStaged,
                            onCancel = onCancelPlacement
                        )
                    }

                    selectedComp != null -> {
                        SelectedOpticPanel(
                            component = selectedComp,
                            refund = refundValue(selectedComp.type),
                            onNudgeDeg = { deg -> onNudgeAngleDeg(selectedComp.id, deg) },
                            onInspect = { onLongPressInspect(selectedComp.type) },
                            onReclaim = onReclaimSelected,
                            onDone = onCloseInspector
                        )
                    }

                    else -> {
                        OpticsGridDeck(
                            snapshot = snapshot,
                            effectiveCost = effectiveCost,
                            canvasCoordsProvider = canvasCoordsProvider,
                            viewportProvider = viewportProvider,
                            onTapSelectType = onSelectPlacementType,
                            onDragPreview = onDragPreview,
                            onDragRelease = onDragRelease,
                            onLongPressInspect = onLongPressInspect
                        )
                    }
                }
            }

            // 3. BOTTOM PRIMARY ACTION: SEND WAVE
            if (snapshot.phase == GamePhase.PREP) {
                val holdForTut = snapshot.activeTutorialStep != null
                Button(
                    onClick = onStartWave,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LumenGold,
                        contentColor = VoidObsidian
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("start_wave_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (holdForTut) {
                            "SEND WAVE"
                        } else {
                            "SEND (${snapshot.prepTimeRemaining.roundToInt()}s)"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SanctuarySurfaceElevated,
                    border = BorderStroke(1.dp, SanctuaryCardBorder),
                    modifier = Modifier.fillMaxWidth().height(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "WAVE IN PROGRESS",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrismCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OpticsGridDeck(
    snapshot: GameSnapshot,
    effectiveCost: (OpticalComponentType) -> Int,
    canvasCoordsProvider: () -> LayoutCoordinates?,
    viewportProvider: () -> BattlefieldViewport,
    onTapSelectType: (OpticalComponentType) -> Unit,
    onDragPreview: (OpticalComponentType, Vec2, Boolean) -> Unit,
    onDragRelease: (Vec2) -> Unit,
    onLongPressInspect: (OpticalComponentType) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "TAP OR DRAG TO GRID",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        val entries = OpticalComponentType.entries
        for (rowIdx in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (colIdx in 0 until 2) {
                    val type = entries[rowIdx * 2 + colIdx]
                    OpticGridCard(
                        type = type,
                        unlocked = type in snapshot.unlockedComponents,
                        cost = effectiveCost(type),
                        affordable = type in snapshot.unlockedComponents && snapshot.lumen >= effectiveCost(type),
                        isTutorialTarget = snapshot.activeTutorialStep?.targetComponent == type,
                        canvasCoordsProvider = canvasCoordsProvider,
                        viewportProvider = viewportProvider,
                        onTap = { onTapSelectType(type) },
                        onDragPreview = onDragPreview,
                        onDragRelease = onDragRelease,
                        onLongPress = { onLongPressInspect(type) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun OpticGridCard(
    type: OpticalComponentType,
    unlocked: Boolean,
    cost: Int,
    affordable: Boolean,
    isTutorialTarget: Boolean,
    canvasCoordsProvider: () -> LayoutCoordinates?,
    viewportProvider: () -> BattlefieldViewport,
    onTap: () -> Unit,
    onDragPreview: (OpticalComponentType, Vec2, Boolean) -> Unit,
    onDragRelease: (Vec2) -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    var cardCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var isDraggingCard by remember { mutableStateOf(false) }

    val border = when {
        isDraggingCard -> LumenGold
        isTutorialTarget -> LumenGold
        affordable -> SanctuaryCardBorder
        else -> SanctuaryCardBorder.copy(alpha = 0.35f)
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = when {
            isDraggingCard -> LumenGold.copy(alpha = 0.22f)
            isTutorialTarget -> LumenGold.copy(alpha = 0.14f)
            else -> SanctuarySurfaceElevated
        },
        border = BorderStroke(if (isTutorialTarget || isDraggingCard) 1.8.dp else 1.dp, border),
        modifier = modifier
            .height(82.dp)
            .onGloballyPositioned { cardCoords = it }
            .testTag("dock_card_${type.name.lowercase()}")
            .combinedClickable(
                enabled = unlocked,
                onClick = { if (affordable) onTap() },
                onLongClick = onLongPress
            )
            .pointerInput(type, unlocked, affordable) {
                if (!unlocked || !affordable) return@pointerInput
                var lastWorld = Vec2(800f, 450f)
                val thumbLiftPx = 36.dp.toPx()
                detectDragGestures(
                    onDragStart = { local ->
                        isDraggingCard = true
                        val cardRoot = cardCoords?.positionInRoot() ?: Offset.Zero
                        val canvasRoot = canvasCoordsProvider()?.positionInRoot() ?: Offset.Zero
                        val inCanvas = Offset(
                            x = cardRoot.x + local.x - canvasRoot.x,
                            y = cardRoot.y + local.y - canvasRoot.y - thumbLiftPx
                        )
                        lastWorld = viewportProvider().screenToWorld(inCanvas)
                        onDragPreview(type, lastWorld, true)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val cardRoot = cardCoords?.positionInRoot() ?: Offset.Zero
                        val canvasRoot = canvasCoordsProvider()?.positionInRoot() ?: Offset.Zero
                        val inCanvas = Offset(
                            x = cardRoot.x + change.position.x - canvasRoot.x,
                            y = cardRoot.y + change.position.y - canvasRoot.y - thumbLiftPx
                        )
                        lastWorld = viewportProvider().screenToWorld(inCanvas)
                        onDragPreview(type, lastWorld, true)
                    },
                    onDragEnd = {
                        isDraggingCard = false
                        onDragRelease(lastWorld)
                    },
                    onDragCancel = {
                        isDraggingCard = false
                        onDragRelease(Vec2(-500f, -500f))
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                OpticalComponentBadge(type = type, size = 30.dp, tintAlpha = if (affordable) 1f else 0.3f)
                if (!unlocked) {
                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = TextMuted, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = type.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = if (affordable) TextPrimary else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (unlocked) "${cost}L" else "Locked",
                style = MaterialTheme.typography.labelSmall,
                color = when {
                    !unlocked -> TextMuted
                    affordable -> LumenGold
                    else -> CrimsonAlert
                }
            )
        }
    }
}

@Composable
private fun PreviewConfirmBar(
    component: PlacedComponent,
    cost: Int,
    canConfirm: Boolean,
    invalidReason: String?,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aimAngleDeg = component.lastOutgoingDir?.angleRad()?.let {
        ((it * 180f / PI.toFloat()).roundToInt() + 360) % 360
    } ?: (((component.angleRad * 180f / PI.toFloat()).roundToInt() + 360) % 360)

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = SanctuarySurface.copy(alpha = 0.96f),
        border = BorderStroke(1.2.dp, if (canConfirm) EmeraldVital else CrimsonAlert),
        modifier = modifier.testTag("preview_confirm_bar")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = invalidReason ?: "${component.type.displayName} • ${aimAngleDeg}°",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (canConfirm) TextPrimary else CrimsonAlert,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 4.dp)
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = SanctuarySurfaceElevated,
                border = BorderStroke(1.dp, SanctuaryCardBorder),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(40.dp)
                    .testTag("canvas_cancel_placement_button")
                    .clickable { onCancel() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Cancel preview", tint = TextPrimary, modifier = Modifier.size(16.dp))
                    Text("Cancel", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                }
            }
            if (canConfirm) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = EmeraldVital,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(40.dp)
                        .testTag("canvas_confirm_placement_button")
                        .clickable { onConfirm() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = "Confirm placement", tint = VoidObsidian, modifier = Modifier.size(17.dp))
                        Text(
                            text = "Place ${cost}L",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = VoidObsidian
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlacingModePanel(
    type: OpticalComponentType,
    cost: Int,
    staged: PlacedComponent?,
    isPreviewValid: Boolean,
    invalidReason: String?,
    canAfford: Boolean,
    onNudgeDeg: (Float) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    val aimAngleDeg = staged?.let { comp ->
        comp.lastOutgoingDir?.angleRad()?.let {
            ((it * 180f / PI.toFloat()).roundToInt() + 360) % 360
        } ?: (((comp.angleRad * 180f / PI.toFloat()).roundToInt() + 360) % 360)
    }
    val canConfirm = staged != null && isPreviewValid && canAfford

    val statusText = when {
        staged == null -> "SELECT A GREEN TILE"
        !isPreviewValid -> invalidReason ?: "INVALID TILE"
        staged.isConverged -> "CONVERGED ×${staged.incomingBeamCount} • ${aimAngleDeg}°"
        staged.incomingBeamCount > 0 -> "LIT • ${aimAngleDeg}°"
        else -> "PREVIEW • ${aimAngleDeg}°"
    }
    val statusColor = when {
        staged == null -> TextMuted
        !isPreviewValid -> CrimsonAlert
        staged.isConverged -> LumenGold
        staged.incomingBeamCount > 0 -> EmeraldVital
        else -> LumenGold
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OpticalComponentBadge(type = type, size = 26.dp)
                Text(type.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            Text("${cost}L", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = LumenGold)
        }

        Text(
            text = statusText,
            style = MaterialTheme.typography.labelSmall,
            color = statusColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (staged == null) {
                "Tap any green tile to preview."
            } else {
                "Drag tile to move • Drag handle to aim"
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 2
        )

        // Fine-tune rotation controls for the staged preview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val nudgeEnabled = staged != null && isPreviewValid
            NudgeBtn("-15°", Modifier.weight(1f), enabled = nudgeEnabled) { onNudgeDeg(-15f) }
            NudgeBtn("-3°", Modifier.weight(1f), enabled = nudgeEnabled) { onNudgeDeg(-3f) }
            NudgeBtn("+3°", Modifier.weight(1f), enabled = nudgeEnabled) { onNudgeDeg(3f) }
            NudgeBtn("+15°", Modifier.weight(1f), enabled = nudgeEnabled) { onNudgeDeg(15f) }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = SanctuarySurfaceElevated,
                border = BorderStroke(1.dp, SanctuaryCardBorder),
                modifier = Modifier
                    .weight(0.85f)
                    .minimumInteractiveComponentSize()
                    .height(44.dp)
                    .testTag("cancel_placement_button")
                    .clickable { onCancel() }
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Cancel", tint = TextPrimary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("Cancel", style = MaterialTheme.typography.labelMedium, color = TextPrimary, maxLines = 1)
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (canConfirm) EmeraldVital else SanctuarySurfaceElevated,
                border = BorderStroke(1.dp, if (canConfirm) EmeraldVital else SanctuaryCardBorder.copy(alpha = 0.45f)),
                modifier = Modifier
                    .weight(1.25f)
                    .minimumInteractiveComponentSize()
                    .height(44.dp)
                    .testTag("confirm_placement_button")
                    .clickable(enabled = canConfirm) { onConfirm() }
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Place component",
                        tint = if (canConfirm) VoidObsidian else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "Place",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (canConfirm) VoidObsidian else TextMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedOpticPanel(
    component: PlacedComponent,
    refund: Int,
    onNudgeDeg: (Float) -> Unit,
    onInspect: () -> Unit,
    onReclaim: () -> Unit,
    onDone: () -> Unit
) {
    val aimAngleDeg = component.lastOutgoingDir?.angleRad()?.let {
        ((it * 180f / PI.toFloat()).roundToInt() + 360) % 360
    } ?: (((component.angleRad * 180f / PI.toFloat()).roundToInt() + 360) % 360)

    val statusText = when {
        component.isConverged -> "CONVERGED ×${component.incomingBeamCount}"
        component.incomingBeamCount > 0 -> "LIT • ${aimAngleDeg}°"
        else -> "UNLIT • MOVE TO BEAM"
    }
    val statusColor = when {
        component.isConverged -> LumenGold
        component.incomingBeamCount > 0 -> EmeraldVital
        else -> TextMuted
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OpticalComponentBadge(type = component.type, size = 26.dp)
                Text(component.type.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            }
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "Info",
                tint = PrismCyan,
                modifier = Modifier.size(18.dp).clickable { onInspect() }
            )
        }

        Text(statusText, style = MaterialTheme.typography.labelSmall, color = statusColor)
        Text(
            text = "Drag brass ring to aim • Drag center to move",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        // Fine-tune rotation buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            NudgeBtn("-15°", Modifier.weight(1f)) { onNudgeDeg(-15f) }
            NudgeBtn("-3°", Modifier.weight(1f)) { onNudgeDeg(-3f) }
            NudgeBtn("+3°", Modifier.weight(1f)) { onNudgeDeg(3f) }
            NudgeBtn("+15°", Modifier.weight(1f)) { onNudgeDeg(15f) }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = CrimsonAlert.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, CrimsonAlert),
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .testTag("reclaim_button")
                    .clickable { onReclaim() }
            ) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Reclaim", tint = CrimsonAlert, modifier = Modifier.size(15.dp))
                    Text("+$refund", style = MaterialTheme.typography.labelSmall, color = CrimsonAlert)
                }
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = SanctuarySurfaceElevated,
                border = BorderStroke(1.dp, SanctuaryCardBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clickable { onDone() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("Done", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun CompactTutorialStrip(
    step: TutorialStep,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = SanctuarySurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, LumenGold),
        modifier = modifier.testTag("tutorial_coach_banner")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = LumenGold
            ) {
                Text(
                    text = "${step.stepIndex}/${step.totalSteps}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = VoidObsidian,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(step.title, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                Text(step.instruction, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
            }
            Text(
                text = "SKIP",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .clickable { onSkip() }
            )
        }
    }
}

@Composable
private fun NudgeBtn(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(5.dp),
        color = SanctuarySurfaceElevated.copy(alpha = if (enabled) 1f else 0.45f),
        border = BorderStroke(1.dp, if (enabled) SanctuaryCardBorder else SanctuaryCardBorder.copy(alpha = 0.35f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(34.dp)
            .clickable(enabled = enabled) { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = if (enabled) LumenGold else TextMuted)
        }
    }
}

@Composable
private fun TelemetryBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = SanctuarySurfaceElevated,
        border = BorderStroke(1.dp, SanctuaryCardBorder),
        modifier = modifier.height(32.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(value, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
        }
    }
}

@Composable
private fun RailUtilityBtn(
    text: String,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = SanctuarySurfaceElevated,
        border = BorderStroke(1.dp, SanctuaryCardBorder),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(36.dp)
            .testTag(testTag)
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelMedium, color = accent)
        }
    }
}

@Composable
private fun RailIconBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = SanctuarySurfaceElevated,
        border = BorderStroke(1.dp, SanctuaryCardBorder),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(36.dp)
            .testTag(testTag)
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = accent, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun MapIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = SanctuarySurface.copy(alpha = if (enabled) 0.92f else 0.45f),
        border = BorderStroke(1.dp, if (enabled) SanctuaryCardBorder else SanctuaryCardBorder.copy(alpha = 0.35f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(38.dp)
            .testTag(testTag)
            .clickable(enabled = enabled) { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = if (enabled) TextPrimary else TextMuted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ThreatChip(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = color,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
        )
    }
}
