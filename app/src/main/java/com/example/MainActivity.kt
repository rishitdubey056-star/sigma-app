package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.screens.CodexScreen
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.UpgradesScreen
import com.example.ui.theme.LumenBastionTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            LumenBastionTheme {
                LumenBastionApp(viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPaused()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumed()
    }
}

@Composable
fun LumenBastionApp(viewModel: GameViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val progress by viewModel.progressState.collectAsStateWithLifecycle()
    val snapshot by viewModel.gameSnapshot.collectAsStateWithLifecycle()

    when (currentScreen) {
        AppScreen.MAIN_MENU -> {
            MainMenuScreen(
                progress = progress,
                onPlayCampaignStage = { stageNum -> viewModel.startCampaignStage(stageNum) },
                onPlayEndless = { viewModel.startEndlessMode() },
                onOpenCodex = { viewModel.openScreen(AppScreen.CODEX) },
                onOpenUpgrades = { viewModel.openScreen(AppScreen.UPGRADES) },
                onOpenSettings = { viewModel.openScreen(AppScreen.SETTINGS) },
                onSelectDifficulty = { viewModel.setDifficulty(it) }
            )
        }

        AppScreen.GAMEPLAY -> {
            GameplayScreen(
                snapshot = snapshot,
                effectiveCost = { viewModel.effectiveCost(it) },
                refundValue = { viewModel.refundValue(it) },
                isTileValid = { viewModel.isTileValidForPlacement(it) },
                onSelectPlacementType = { viewModel.selectPlacementType(it) },
                onUpdateDragPreview = { type, pos, dragging ->
                    viewModel.updateDragPlacementPreview(type, pos, dragging)
                },
                onFinishDockDrag = { viewModel.finishDockDrag(it) },
                onConfirmStaged = { viewModel.confirmStagedPlacement() },
                onCancelPlacement = { viewModel.cancelPlacement() },
                onSelectComponent = { viewModel.selectComponent(it) },
                onBeginMoveComponent = { viewModel.beginMoveComponent(it) },
                onMoveComponentTo = { id, pos -> viewModel.moveComponentToGrid(id, pos) },
                onEndMoveComponent = { viewModel.endMoveComponent() },
                onAimComponentToward = { id, targetPos -> viewModel.aimComponentToward(id, targetPos) },
                onNudgeAngleDeg = { id, deg -> viewModel.nudgeAngleDegrees(id, deg) },
                onReclaimSelected = { viewModel.reclaimSelectedComponent() },
                onUndo = { viewModel.undo() },
                onRedo = { viewModel.redo() },
                onStartWave = { viewModel.startWaveNow() },
                onSelectUpgrade = { viewModel.selectUpgrade(it) },
                onTogglePause = { viewModel.togglePause() },
                onCycleSpeed = { viewModel.cycleGameSpeed() },
                onDismissTutorial = { viewModel.dismissTutorial() },
                onOpenCodex = { viewModel.openScreen(AppScreen.CODEX) },
                onOpenUpgrades = { viewModel.openScreen(AppScreen.UPGRADES) },
                onRestart = { forceTut -> viewModel.restartCurrentSession(forceTut) },
                onNextStage = {
                    val maxStage = com.example.game.simulation.CampaignDefinitions.stages.size
                    viewModel.startCampaignStage((snapshot.stageNumber + 1).coerceAtMost(maxStage))
                },
                onReturnMenu = { viewModel.returnToMainMenu() }
            )
        }

        AppScreen.CODEX -> {
            CodexScreen(
                progress = progress,
                onBack = { viewModel.closeCodex() }
            )
        }

        AppScreen.UPGRADES -> {
            UpgradesScreen(
                progress = progress,
                onPurchaseUpgrade = { viewModel.purchasePermanentUpgrade(it) },
                onBack = { viewModel.returnToMainMenu() }
            )
        }

        AppScreen.SETTINGS -> {
            SettingsScreen(
                progress = progress,
                onUpdateVolumes = { sfx, music -> viewModel.updateAudioVolumes(sfx, music) },
                onToggleReplayTutorial = { viewModel.setReplayTutorialNextRun(it) },
                onResetSave = { viewModel.resetLocalSave() },
                onBack = { viewModel.returnToMainMenu() }
            )
        }
    }
}
