package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LumenDatabase
import com.example.data.PlayerProgressState
import com.example.data.ProgressionRepository
import com.example.game.audio.SoundEngine
import com.example.game.model.Difficulty
import com.example.game.model.DiscoveryId
import com.example.game.model.GameMode
import com.example.game.model.GamePhase
import com.example.game.model.GameSnapshot
import com.example.game.model.OpticalComponentType
import com.example.game.model.PermanentUpgradeType
import com.example.game.model.UpgradeOption
import com.example.game.model.Vec2
import com.example.game.simulation.GameEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppScreen {
    MAIN_MENU,
    GAMEPLAY,
    CODEX,
    UPGRADES,
    SETTINGS
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val database = LumenDatabase.getInstance(application)
    private val repository = ProgressionRepository(database.gameDao())
    private val soundEngine = SoundEngine()

    private val engine = GameEngine(
        onSoundEvent = { event -> soundEngine.playEvent(event) },
        onDiscoveryUnlocked = { id ->
            viewModelScope.launch { repository.recordDiscovery(id) }
        }
    )

    val progressState: StateFlow<PlayerProgressState> = repository.progressFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlayerProgressState()
        )

    private val _currentScreen = MutableStateFlow(AppScreen.MAIN_MENU)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _returnScreenFromCodex = MutableStateFlow(AppScreen.MAIN_MENU)

    private val _gameSnapshot = MutableStateFlow(
        engine.startSession(
            gameMode = GameMode.CAMPAIGN,
            stageNumber = 1,
            difficulty = Difficulty.NORMAL
        )
    )
    val gameSnapshot: StateFlow<GameSnapshot> = _gameSnapshot.asStateFlow()

    private var simLoopJob: Job? = null
    private var endOfRunRecorded = false

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
        viewModelScope.launch {
            progressState.collect { prog ->
                soundEngine.updateVolumes(prog.sfxVolume, prog.musicVolume)
            }
        }
    }

    // =========================================================================
    // NAVIGATION
    // =========================================================================

    fun openScreen(screen: AppScreen) {
        if (screen == AppScreen.CODEX) {
            _returnScreenFromCodex.value = _currentScreen.value
            if (_currentScreen.value == AppScreen.GAMEPLAY) {
                _gameSnapshot.value = engine.togglePause(forcePause = true)
            }
        }
        _currentScreen.value = screen
    }

    fun closeCodex() {
        val back = _returnScreenFromCodex.value
        _currentScreen.value = back
    }

    fun returnToMainMenu() {
        stopSimulationLoop()
        _currentScreen.value = AppScreen.MAIN_MENU
    }

    // =========================================================================
    // GAME SESSION LIFECYCLE
    // =========================================================================

    fun startCampaignStage(stageNumber: Int, forceTutorial: Boolean = false) {
        val prog = progressState.value
        val showTutorial = forceTutorial ||
            prog.replayTutorialNextRun ||
            stageNumber > prog.highestStageCleared ||
            (stageNumber == 1 && !prog.tutorialCompleted)

        endOfRunRecorded = false
        _gameSnapshot.value = engine.startSession(
            gameMode = GameMode.CAMPAIGN,
            stageNumber = stageNumber.coerceIn(1, 5),
            difficulty = prog.selectedDifficulty,
            permanentLevels = prog.permanentUpgrades,
            existingDiscoveries = prog.unlockedDiscoveries,
            showTutorial = showTutorial
        )
        _currentScreen.value = AppScreen.GAMEPLAY
        startSimulationLoop()
    }

    fun startEndlessMode() {
        val prog = progressState.value
        endOfRunRecorded = false
        _gameSnapshot.value = engine.startSession(
            gameMode = GameMode.ENDLESS,
            stageNumber = 0,
            difficulty = prog.selectedDifficulty,
            permanentLevels = prog.permanentUpgrades,
            existingDiscoveries = prog.unlockedDiscoveries,
            showTutorial = false
        )
        _currentScreen.value = AppScreen.GAMEPLAY
        startSimulationLoop()
    }

    fun restartCurrentSession(forceTutorial: Boolean = false) {
        val snap = _gameSnapshot.value
        if (snap.mode == GameMode.ENDLESS) {
            startEndlessMode()
        } else {
            startCampaignStage(snap.stageNumber, forceTutorial = forceTutorial)
        }
    }

    fun onAppPaused() {
        soundEngine.pauseAmbientMusic()
        if (_currentScreen.value == AppScreen.GAMEPLAY && !_gameSnapshot.value.isPaused) {
            _gameSnapshot.value = engine.togglePause(forcePause = true)
        }
    }

    fun onAppResumed() {
        val prog = progressState.value
        soundEngine.updateVolumes(prog.sfxVolume, prog.musicVolume)
    }

    // =========================================================================
    // INTERACTION LAYER ACTIONS (IMMEDIATE SIMULATION UPDATES)
    // =========================================================================

    fun effectiveCost(type: OpticalComponentType): Int = engine.effectiveCost(type)
    fun refundValue(type: OpticalComponentType): Int = engine.refundValue(type)
    fun isTileValidForPlacement(pos: Vec2): Boolean = engine.validatePlacement(pos, -1).first

    fun selectPlacementType(type: OpticalComponentType?) {
        _gameSnapshot.value = engine.selectPlacementType(type)
    }

    fun placeAtGridImmediate(type: OpticalComponentType, worldPos: Vec2) {
        _gameSnapshot.value = engine.placeAtGridImmediate(type, worldPos)
    }

    fun aimComponentToward(componentId: Int?, targetWorldPos: Vec2) {
        _gameSnapshot.value = engine.aimComponentToward(componentId, targetWorldPos, applyMagneticSnap = true)
    }

    fun updateDragPlacementPreview(type: OpticalComponentType, worldPos: Vec2, isDragging: Boolean) {
        _gameSnapshot.value = engine.updateDragPlacementPreview(type, worldPos, isDragging)
    }

    fun finishDockDrag(worldPos: Vec2) {
        _gameSnapshot.value = engine.finishDockDrag(worldPos)
    }

    fun confirmStagedPlacement() {
        _gameSnapshot.value = engine.confirmStagedPlacement()
    }

    fun cancelPlacement() {
        _gameSnapshot.value = engine.cancelPlacement()
    }

    fun selectComponent(componentId: Int?) {
        _gameSnapshot.value = engine.selectComponent(componentId)
    }

    fun beginMoveComponent(componentId: Int) {
        engine.beginMoveComponent(componentId)
        _gameSnapshot.value = engine.snapshot()
    }

    fun moveComponentToGrid(componentId: Int, worldPos: Vec2) {
        _gameSnapshot.value = engine.moveComponentToGrid(componentId, worldPos)
    }

    fun endMoveComponent() {
        _gameSnapshot.value = engine.endMoveComponent()
    }

    fun rotateByDelta(componentId: Int?, deltaRad: Float) {
        _gameSnapshot.value = engine.rotateByDelta(componentId, deltaRad, applyMagneticSnap = true)
    }

    fun nudgeAngleDegrees(componentId: Int?, deltaDegrees: Float) {
        _gameSnapshot.value = engine.nudgeAngleDegrees(componentId, deltaDegrees)
    }

    fun reclaimSelectedComponent() {
        _gameSnapshot.value = engine.reclaimSelectedComponent()
    }

    fun undo() {
        _gameSnapshot.value = engine.undo()
    }

    fun redo() {
        _gameSnapshot.value = engine.redo()
    }

    fun startWaveNow() {
        _gameSnapshot.value = engine.startWaveNow()
    }

    fun selectUpgrade(option: UpgradeOption) {
        _gameSnapshot.value = engine.selectUpgrade(option)
    }

    fun togglePause(forcePause: Boolean? = null) {
        _gameSnapshot.value = engine.togglePause(forcePause)
    }

    fun cycleGameSpeed() {
        _gameSnapshot.value = engine.cycleGameSpeed()
    }

    fun dismissTutorial() {
        _gameSnapshot.value = engine.dismissTutorial()
    }

    // =========================================================================
    // PERSISTENT PROGRESSION & SETTINGS
    // =========================================================================

    fun setDifficulty(difficulty: Difficulty) {
        viewModelScope.launch { repository.updateDifficulty(difficulty) }
    }

    fun purchasePermanentUpgrade(type: PermanentUpgradeType) {
        viewModelScope.launch {
            val bought = repository.purchasePermanentUpgrade(type)
            if (bought) soundEngine.playEvent(GameEngine.GameSoundEvent.UPGRADE_PICKED)
        }
    }

    fun updateAudioVolumes(sfx: Float, music: Float) {
        soundEngine.updateVolumes(sfx, music)
        viewModelScope.launch { repository.updateAudioVolumes(sfx, music) }
    }

    fun setReplayTutorialNextRun(enabled: Boolean) {
        viewModelScope.launch { repository.setReplayTutorialNextRun(enabled) }
    }

    fun resetLocalSave() {
        viewModelScope.launch { repository.resetAllProgress() }
    }

    // =========================================================================
    // 60 FPS SIMULATION LOOP
    // =========================================================================

    private fun startSimulationLoop() {
        stopSimulationLoop()
        simLoopJob = viewModelScope.launch {
            var lastTimeNs = System.nanoTime()
            while (isActive) {
                delay(16L) // ~60 FPS target
                val nowNs = System.nanoTime()
                val dt = ((nowNs - lastTimeNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastTimeNs = nowNs

                val next = engine.step(dt)
                _gameSnapshot.value = next

                if (!endOfRunRecorded && (next.phase == GamePhase.VICTORY || next.phase == GamePhase.DEFEAT)) {
                    endOfRunRecorded = true
                    persistRunOutcome(next)
                }
            }
        }
    }

    private fun persistRunOutcome(snap: GameSnapshot) {
        viewModelScope.launch {
            if (snap.phase == GamePhase.VICTORY && snap.mode == GameMode.CAMPAIGN) {
                repository.recordCampaignVictory(
                    stageNumber = snap.stageNumber,
                    stars = snap.earnedStars,
                    score = snap.score,
                    difficulty = snap.difficulty,
                    shardsEarned = snap.earnedShards,
                    coresEarned = snap.earnedCores
                )
            } else {
                repository.recordRunDefeatOrEndless(
                    isEndless = snap.mode == GameMode.ENDLESS,
                    waveReached = snap.waveNumber,
                    score = snap.score,
                    shardsEarned = snap.earnedShards,
                    coresEarned = snap.earnedCores
                )
            }
        }
    }

    private fun stopSimulationLoop() {
        simLoopJob?.cancel()
        simLoopJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopSimulationLoop()
        soundEngine.release()
    }
}
