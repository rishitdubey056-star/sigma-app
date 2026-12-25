package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.components.ArcadeButton
import com.example.ui.components.ArcadeIconButton
import com.example.ui.components.ArcadeStatPill
import com.example.ui.components.ArcadeTone
import com.example.ui.components.OpticalComponentBadge
import com.example.ui.theme.ArcaneViolet
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldVital
import com.example.ui.theme.LumenGold
import com.example.ui.theme.LumenGoldDark
import com.example.ui.theme.LumenGoldLight
import com.example.ui.theme.PanelOuterShadow
import com.example.ui.theme.PrismCyan
import com.example.ui.theme.SanctuaryCardBorder
import com.example.ui.theme.SanctuarySlate
import com.example.ui.theme.SanctuarySurface
import com.example.ui.theme.SanctuarySurfaceBottom
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian
import kotlin.math.PI
import kotlin.math.roundToInt

/**
 * Landscape Gameplay Layout styled with the chunky glossy cobalt-blue cosmic theme:
 * - Left: Full-height unobstructed 16:9 BattlefieldCanvas with crisp pill badges & floating confirm bar.
 * - Right (212dp): Beveled glossy cobalt Command Rail holding utility buttons, Gate HP & Lumen pills,
 *   2x2 Optics deck (tap OR drag onto grid), Selected/Staged aim controls, and chunky green Send Wave CTA.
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

                // Top-Left Interactive Tutorial Strip OR Endless Wave/Score Pill
                val activeStep = snapshot.activeTutorialStep
                if (activeStep != null) {
                    CompactTutorialStrip(
                        step = activeStep,
                        onSkip = onDismissTutorial,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(start = 10.dp, top = 8.dp, end = 126.dp)
                    )
                } else if (snapshot.mode == GameMode.ENDLESS) {
                    val isSurge = snapshot.waveNumber % 5 == 0
                    val shape = RoundedCornerShape(50)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(start = 10.dp, top = 8.dp)
                            .clip(shape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xEE1848A8), Color(0xEE0C2664))
                                )
                            )
                            .border(2.dp, if (isSurge) CrimsonAlert else PrismCyan, shape)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("endless_wave_chip"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "W${snapshot.waveNumber} • ${snapshot.waveTitle.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (isSurge) CrimsonAlert else PrismCyan
                        )
                        Text(
                            text = "${snapshot.score} PTS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = LumenGold
                        )
                    }
                }

                // Top-Right Map Utility Buttons (Undo / Redo / Reset Zoom)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 8.dp, end = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (viewport.zoom > 1.05f) {
                        ArcadeIconButton(
                            icon = Icons.Filled.ZoomOutMap,
                            contentDescription = "Reset Zoom",
                            tone = ArcadeTone.CYAN,
                            size = 40.dp,
                            testTag = "reset_zoom_button",
                            onClick = { viewport = viewport.copy(zoom = 1f, pan = Offset.Zero) }
                        )
                    }
                    ArcadeIconButton(
                        icon = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Undo",
                        tone = ArcadeTone.CYAN,
                        enabled = snapshot.canUndo,
                        size = 40.dp,
                        testTag = "undo_button",
                        onClick = onUndo
                    )
                    ArcadeIconButton(
                        icon = Icons.AutoMirrored.Filled.Redo,
                        contentDescription = "Redo",
                        tone = ArcadeTone.CYAN,
                        enabled = snapshot.canRedo,
                        size = 40.dp,
                        testTag = "redo_button",
                        onClick = onRedo
                    )
                }

                // Discovery Unlocked Toast (bottom-left)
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
                        val shape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier
                                .clip(shape)
                                .background(Brush.verticalGradient(listOf(Color(0xFF1D55BF), Color(0xFF0E2A6E))))
                                .border(2.dp, LumenGold, shape)
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = LumenGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Discovery: ${disc.title} (+${disc.rewardShards} Shards)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = LumenGold
                            )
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
                    val shape = RoundedCornerShape(50)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 10.dp)
                            .clip(shape)
                            .background(CrimsonAlert)
                            .border(2.dp, Color(0xFFFFCFCB), shape)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = snapshot.previewInvalidReason,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                    }
                }
            }

            // RIGHT: CHUNKY GLOSSY COBALT COMMAND RAIL (212dp)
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

    Box(
        modifier = Modifier
            .width(212.dp)
            .fillMaxHeight()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1B4EC4), SanctuarySurface, SanctuarySurfaceBottom)
                )
            )
            .border(width = 2.dp, color = SanctuaryCardBorder)
    ) {
        // Subtle glossy top rail edge accent
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(Color.White.copy(alpha = 0.12f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 9.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP UTILITY & TELEMETRY
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArcadeButton(
                        onClick = onCycleSpeed,
                        tone = ArcadeTone.GOLD,
                        height = 38.dp,
                        cornerRadius = 11.dp,
                        lipHeight = 3.dp,
                        testTag = "speed_button",
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "${if (snapshot.gameSpeed % 1f == 0f) snapshot.gameSpeed.toInt() else snapshot.gameSpeed}x",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = ArcadeTone.GOLD.textColor,
                            maxLines = 1
                        )
                    }
                    ArcadeIconButton(
                        icon = Icons.Filled.MenuBook,
                        contentDescription = "Codex",
                        onClick = onOpenCodex,
                        tone = ArcadeTone.CYAN,
                        size = 38.dp,
                        testTag = "hud_codex_button"
                    )
                    ArcadeIconButton(
                        icon = Icons.Filled.Pause,
                        contentDescription = "Pause",
                        onClick = onTogglePause,
                        tone = ArcadeTone.CYAN,
                        size = 38.dp,
                        testTag = "pause_button"
                    )
                }

                // Glossy Gate HP & Lumen counter pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    ArcadeStatPill(
                        icon = Icons.Filled.Favorite,
                        value = "${snapshot.gateHp}",
                        iconTint = if (snapshot.gateHp > snapshot.maxGateHp * 0.35f) EmeraldVital else CrimsonAlert,
                        modifier = Modifier.weight(1f)
                    )
                    ArcadeStatPill(
                        icon = Icons.Filled.Bolt,
                        value = "${snapshot.lumen}",
                        iconTint = LumenGold,
                        modifier = Modifier.weight(1f)
                    )
                }

                val waveLabel = if (snapshot.mode == GameMode.ENDLESS) {
                    "WAVE ${snapshot.waveNumber}"
                } else {
                    "WAVE ${snapshot.waveNumber}/${snapshot.totalWaves}"
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = waveLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = PrismCyan
                    )
                    Text(
                        text = "${snapshot.enemiesRemainingInWave} Left",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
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

            // Crisp glowing rail divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(PrismCyan.copy(alpha = 0.4f))
            )

            // 2. MIDDLE SECTION: 2x2 OPTICS DECK OR STAGED/SELECTED INSPECTOR
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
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

            // 3. BOTTOM PRIMARY ACTION: JUICY GREEN SEND WAVE
            if (snapshot.phase == GamePhase.PREP) {
                val holdForTut = snapshot.activeTutorialStep != null
                ArcadeButton(
                    onClick = onStartWave,
                    tone = ArcadeTone.GREEN,
                    height = 46.dp,
                    cornerRadius = 14.dp,
                    lipHeight = 4.dp,
                    testTag = "start_wave_button",
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = ArcadeTone.GREEN.textColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = if (holdForTut) {
                            "SEND WAVE"
                        } else {
                            "SEND (${snapshot.prepTimeRemaining.roundToInt()}s)"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = ArcadeTone.GREEN.textColor,
                        maxLines = 1
                    )
                }
            } else {
                val shape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(shape)
                        .background(SanctuarySlate)
                        .border(2.dp, PrismCyan.copy(alpha = 0.7f), shape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "WAVE ACTIVE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.9.sp
                        ),
                        color = PrismCyan
                    )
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
        verticalArrangement = Arrangement.spacedBy(7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TAP OR DRAG TO GRID",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp
            ),
            color = PrismCyan
        )
        val entries = OpticalComponentType.entries
        for (rowIdx in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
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

    val highlighted = isDraggingCard || isTutorialTarget
    val topColor = when {
        highlighted -> LumenGoldLight
        affordable -> Color(0xFF2B6EE8)
        else -> Color(0xFF1F386E)
    }
    val bottomColor = when {
        highlighted -> LumenGold
        affordable -> Color(0xFF153E9A)
        else -> Color(0xFF12234C)
    }
    val lipColor = if (highlighted) LumenGoldDark else PanelOuterShadow
    val rimColor = when {
        highlighted -> Color(0xFFFFF6B3)
        affordable -> SanctuaryCardBorder
        else -> Color(0xFF476399)
    }
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .height(86.dp)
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
        // 3D bottom lip
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 4.dp)
                .clip(shape)
                .background(lipColor)
        )
        // Glossy face
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 4.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(2.dp, rimColor, shape)
        ) {
            // Top shine
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .padding(horizontal = 6.dp, vertical = 3.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.2f))
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(contentAlignment = Alignment.Center) {
                    OpticalComponentBadge(type = type, size = 30.dp, tintAlpha = if (affordable) 1f else 0.35f)
                    if (!unlocked) {
                        Icon(
                            Icons.Filled.Lock,
                            contentDescription = "Locked",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = type.displayName,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = when {
                        highlighted -> Color(0xFF3E2200)
                        affordable -> TextPrimary
                        else -> TextMuted
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (highlighted) Color(0x333E2200) else SanctuarySlate.copy(alpha = 0.78f))
                        .padding(horizontal = 7.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (unlocked) "${cost}L" else "Locked",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = when {
                            !unlocked -> TextMuted
                            highlighted -> Color(0xFF3E2200)
                            affordable -> LumenGold
                            else -> CrimsonAlert
                        }
                    )
                }
            }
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

    val shape = RoundedCornerShape(18.dp)
    Box(modifier = modifier.testTag("preview_confirm_bar")) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 4.dp)
                .clip(shape)
                .background(PanelOuterShadow)
        )
        Row(
            modifier = Modifier
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xF51A4EB8), Color(0xF50C2666))))
                .border(2.dp, if (canConfirm) EmeraldVital else CrimsonAlert, shape)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = invalidReason ?: "${component.type.displayName} • ${aimAngleDeg}°",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (canConfirm) TextPrimary else CrimsonAlert,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 4.dp)
            )
            ArcadeButton(
                onClick = onCancel,
                tone = ArcadeTone.RED,
                height = 38.dp,
                cornerRadius = 11.dp,
                lipHeight = 3.dp,
                testTag = "canvas_cancel_placement_button",
                modifier = Modifier.width(88.dp)
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Cancel preview", tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(2.dp))
                Text("NO", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
            }
            if (canConfirm) {
                ArcadeButton(
                    onClick = onConfirm,
                    tone = ArcadeTone.GREEN,
                    height = 38.dp,
                    cornerRadius = 11.dp,
                    lipHeight = 3.dp,
                    testTag = "canvas_confirm_placement_button",
                    modifier = Modifier.width(106.dp)
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Confirm placement", tint = ArcadeTone.GREEN.textColor, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = "${cost}L",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ArcadeTone.GREEN.textColor
                    )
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
        staged == null -> "TAP A GREEN TILE"
        !isPreviewValid -> invalidReason ?: "INVALID TILE"
        staged.isConverged -> "CONVERGED ×${staged.incomingBeamCount} • ${aimAngleDeg}°"
        staged.incomingBeamCount > 0 -> "LIT • ${aimAngleDeg}°"
        else -> "PREVIEW • ${aimAngleDeg}°"
    }
    val statusColor = when {
        staged == null -> PrismCyan
        !isPreviewValid -> CrimsonAlert
        staged.isConverged -> LumenGold
        staged.incomingBeamCount > 0 -> EmeraldVital
        else -> LumenGold
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp)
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
                OpticalComponentBadge(type = type, size = 28.dp)
                Text(
                    text = type.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary
                )
            }
            Text(
                text = "${cost}L",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = LumenGold
            )
        }

        Text(
            text = statusText,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = statusColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (staged == null) {
                "Tap any green tile to preview."
            } else {
                "Drag tile to move • Drag ring to aim"
            },
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 2
        )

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
            ArcadeButton(
                onClick = onCancel,
                tone = ArcadeTone.RED,
                height = 42.dp,
                cornerRadius = 11.dp,
                lipHeight = 3.dp,
                testTag = "cancel_placement_button",
                modifier = Modifier.weight(0.9f)
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Cancel", tint = Color.White, modifier = Modifier.size(16.dp))
                Text("NO", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = Color.White, maxLines = 1)
            }
            ArcadeButton(
                onClick = onConfirm,
                enabled = canConfirm,
                tone = ArcadeTone.GREEN,
                height = 42.dp,
                cornerRadius = 11.dp,
                lipHeight = 3.dp,
                testTag = "confirm_placement_button",
                modifier = Modifier.weight(1.25f)
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = "Place component",
                    tint = if (canConfirm) ArcadeTone.GREEN.textColor else ArcadeTone.DISABLED.textColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = "PLACE",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (canConfirm) ArcadeTone.GREEN.textColor else ArcadeTone.DISABLED.textColor,
                    maxLines = 1
                )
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
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OpticalComponentBadge(type = component.type, size = 28.dp)
                Text(
                    text = component.type.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextPrimary
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onInspect() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "Info",
                    tint = PrismCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Text(
            text = statusText,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = statusColor
        )
        Text(
            text = "Drag golden ring to aim • Drag center to move",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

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
            ArcadeButton(
                onClick = onReclaim,
                tone = ArcadeTone.RED,
                height = 40.dp,
                cornerRadius = 11.dp,
                lipHeight = 3.dp,
                testTag = "reclaim_button",
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = "Reclaim", tint = Color.White, modifier = Modifier.size(16.dp))
                Text("+$refund", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
            }
            ArcadeButton(
                onClick = onDone,
                tone = ArcadeTone.CYAN,
                height = 40.dp,
                cornerRadius = 11.dp,
                lipHeight = 3.dp,
                modifier = Modifier.weight(1f)
            ) {
                Text("DONE", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold), color = ArcadeTone.CYAN.textColor)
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
    val shape = RoundedCornerShape(16.dp)
    Box(modifier = modifier.testTag("tutorial_coach_banner")) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .clip(shape)
                .background(PanelOuterShadow)
        )
        Row(
            modifier = Modifier
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xF51A4EB8), Color(0xF50C2664))))
                .border(2.dp, LumenGold, shape)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(LumenGold)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${step.stepIndex}/${step.totalSteps}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color(0xFF3E2200)
                )
            }
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = LumenGold
                )
                Text(
                    text = step.instruction,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    maxLines = 2
                )
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onSkip() }
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SKIP",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = PrismCyan
                )
            }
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
    ArcadeButton(
        onClick = onClick,
        enabled = enabled,
        tone = ArcadeTone.GOLD,
        height = 34.dp,
        cornerRadius = 9.dp,
        lipHeight = 2.dp,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = if (enabled) ArcadeTone.GOLD.textColor else ArcadeTone.DISABLED.textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun ThreatChip(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(SanctuarySlate)
            .border(1.5.dp, color, RoundedCornerShape(50))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = color
        )
    }
}
