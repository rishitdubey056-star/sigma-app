package com.example.game.simulation

import com.example.game.model.CampaignStage
import com.example.game.model.Difficulty
import com.example.game.model.DiscoveryId
import com.example.game.model.EnemyEntity
import com.example.game.model.EnemyType
import com.example.game.model.FloatingText
import com.example.game.model.GameMode
import com.example.game.model.GamePhase
import com.example.game.model.GameSnapshot
import com.example.game.model.LightRaySegment
import com.example.game.model.OpticalComponentType
import com.example.game.model.Particle
import com.example.game.model.ParticleKind
import com.example.game.model.PermanentUpgradeType
import com.example.game.model.PlacedComponent
import com.example.game.model.RunModifiers
import com.example.game.model.TutorialCondition
import com.example.game.model.TutorialStep
import com.example.game.model.UpgradeEffectId
import com.example.game.model.UpgradeOption
import com.example.game.model.Vec2
import com.example.game.model.WaveDefinition
import com.example.game.model.WorldConfig
import kotlin.math.PI
import kotlin.math.abs

/**
 * Pure Kotlin core game orchestrator for Lumen Bastion.
 *
 * Manages:
 * - Grid-snapped precision placement with staged preview, drag-from-menu, and confirm/cancel
 * - Real-time touch-delta rotation with live optical ray recalculation
 * - Undo/Redo history stack
 * - Interactive gameplay-verified tutorial coach
 * - Wave lifecycle, enemy spawning, combat, upgrades, discoveries, and victory/defeat
 */
class GameEngine(
    private val lightEngine: LightSimulationEngine = LightSimulationEngine(),
    private val combatEngine: CombatAndWaveEngine = CombatAndWaveEngine(),
    private val onSoundEvent: (GameSoundEvent) -> Unit = {},
    private val onDiscoveryUnlocked: (DiscoveryId) -> Unit = {}
) {

    enum class GameSoundEvent {
        PLACE_COMPONENT,
        ROTATE_TICK,
        PRISM_SPLIT,
        LENS_CONVERGE,
        ENEMY_DEFEAT,
        WAVE_START,
        WAVE_CLEAR,
        GATE_HIT,
        UPGRADE_PICKED,
        DISCOVERY,
        VICTORY,
        DEFEAT,
        INVALID_ACTION
    }

    private data class UndoState(
        val components: List<PlacedComponent>,
        val lumen: Int
    )

    private var stage: CampaignStage = CampaignDefinitions.getStage(1)
    private var mode: GameMode = GameMode.CAMPAIGN
    private var difficulty: Difficulty = Difficulty.NORMAL
    private var phase: GamePhase = GamePhase.PREP

    private var gateHp: Int = 100
    private var maxGateHp: Int = 100
    private var gateHitFlash: Float = 0f
    private var lumen: Int = 80
    private var score: Int = 0
    private var waveIndex: Int = 0
    private var currentWave: WaveDefinition = stage.waves.first()
    private var prepTimeRemaining: Float = 15f
    private var waveElapsed: Float = 0f
    private var pendingSpawns: MutableList<CombatAndWaveEngine.ScheduledSpawn> = mutableListOf()

    private var components: MutableList<PlacedComponent> = mutableListOf()
    private var nextComponentId: Int = 1
    private var nextEnemyId: Int = 1
    private var rays: List<LightRaySegment> = emptyList()
    private var enemies: MutableList<EnemyEntity> = mutableListOf()
    private var particles: MutableList<Particle> = mutableListOf()
    private var floatingTexts: MutableList<FloatingText> = mutableListOf()

    private var selectedComponentId: Int? = null
    private var placingType: OpticalComponentType? = null
    private var stagedComponent: PlacedComponent? = null
    private var previewPosition: Vec2? = null
    private var isPreviewValid: Boolean = false
    private var previewInvalidReason: String? = null
    private var isDraggingComponent: Boolean = false

    private var modifiers: RunModifiers = RunModifiers()
    private var pendingUpgrades: List<UpgradeOption> = emptyList()
    private var chosenUpgrades: MutableList<UpgradeOption> = mutableListOf()

    private val undoStack = ArrayDeque<UndoState>()
    private val redoStack = ArrayDeque<UndoState>()

    private var gameSpeed: Float = 1f
    private var isPaused: Boolean = false
    private var enemiesDefeated: Int = 0
    private var activeConvergedLenses: Int = 0
    private var lastBreacherType: EnemyType? = null

    private var tutorialStepIndex: Int = 0
    private var tutorialDismissed: Boolean = false
    private var tutorialEnabled: Boolean = true

    private var knownDiscoveries: MutableSet<DiscoveryId> = mutableSetOf()
    private var latestDiscovery: DiscoveryId? = null
    private var discoveryToastTimer: Float = 0f

    private var earnedShards: Int = 0
    private var earnedCores: Int = 0
    private var earnedStars: Int = 0
    private var simTimeSeconds: Float = 0f
    private var lastRotateSoundAngleDeg: Int = -999

    private var hadPrismBefore = false
    private var hadConvergenceBefore = false

    companion object {
        private const val MAX_PARTICLES = 120
        private const val MAX_UNDO = 20
        private const val PREP_DURATION_SECONDS = 16f
    }

    fun startSession(
        gameMode: GameMode,
        stageNumber: Int,
        difficulty: Difficulty,
        permanentLevels: Map<PermanentUpgradeType, Int> = emptyMap(),
        existingDiscoveries: Set<DiscoveryId> = emptySet(),
        showTutorial: Boolean = true
    ): GameSnapshot {
        this.mode = gameMode
        this.difficulty = difficulty
        this.stage = if (gameMode == GameMode.ENDLESS) {
            CampaignDefinitions.createEndlessStage()
        } else {
            CampaignDefinitions.getStage(stageNumber)
        }

        val beamLv = permanentLevels[PermanentUpgradeType.BEAM_POWER] ?: 0
        val lumenLv = permanentLevels[PermanentUpgradeType.STARTING_LUMEN] ?: 0
        val gateLv = permanentLevels[PermanentUpgradeType.GATE_FORTITUDE] ?: 0
        val prismLv = permanentLevels[PermanentUpgradeType.PRISM_EFFICIENCY] ?: 0
        val lensLv = permanentLevels[PermanentUpgradeType.LENS_SYNERGY] ?: 0

        modifiers = RunModifiers(
            beamDamageMultiplier = 1.0f + beamLv * 0.10f,
            prismSplitRetention = 0.58f + prismLv * 0.06f,
            splitterRetention = 0.68f + prismLv * 0.05f,
            lensConvergenceMultiplier = 1.45f + lensLv * 0.12f
        )

        maxGateHp = stage.baseGateHp + gateLv * 25
        gateHp = maxGateHp
        gateHitFlash = 0f
        lumen = (stage.startingLumen + difficulty.startingLumenBonus + lumenLv * 20).coerceAtLeast(50)
        score = 0
        waveIndex = 0
        currentWave = if (mode == GameMode.ENDLESS) {
            CampaignDefinitions.generateEndlessWave(1)
        } else {
            stage.waves.first()
        }
        phase = GamePhase.PREP
        prepTimeRemaining = PREP_DURATION_SECONDS
        waveElapsed = 0f
        pendingSpawns.clear()

        components.clear()
        nextComponentId = 1
        nextEnemyId = 1
        enemies.clear()
        particles.clear()
        floatingTexts.clear()
        selectedComponentId = null
        placingType = null
        stagedComponent = null
        previewPosition = null
        isPreviewValid = false
        previewInvalidReason = null
        isDraggingComponent = false
        pendingUpgrades = emptyList()
        chosenUpgrades.clear()
        undoStack.clear()
        redoStack.clear()

        gameSpeed = 1f
        isPaused = false
        enemiesDefeated = 0
        activeConvergedLenses = 0
        lastBreacherType = null

        tutorialStepIndex = 0
        tutorialEnabled = showTutorial && stage.tutorialSteps.isNotEmpty()
        tutorialDismissed = !tutorialEnabled

        knownDiscoveries = existingDiscoveries.toMutableSet()
        latestDiscovery = null
        discoveryToastTimer = 0f

        earnedShards = 0
        earnedCores = 0
        earnedStars = 0
        simTimeSeconds = 0f
        hadPrismBefore = false
        hadConvergenceBefore = false

        recomputeLightSimulation(triggerFeedback = false)
        return snapshot()
    }

    fun effectiveCost(type: OpticalComponentType): Int =
        (type.cost * (1f - modifiers.componentCostDiscount)).toInt().coerceAtLeast(10)

    fun refundValue(type: OpticalComponentType): Int =
        (effectiveCost(type) * WorldConfig.REFUND_RATIO).toInt().coerceAtLeast(5)

    // =========================================================================
    // PRECISION GRID PLACEMENT & DRAG-FROM-MENU INTERACTION LAYER
    // =========================================================================

    fun selectPlacementType(type: OpticalComponentType?): GameSnapshot {
        if (type == null) {
            cancelPlacement()
            return snapshot()
        }
        if (type !in stage.unlockedComponents) return snapshot()
        if (lumen < effectiveCost(type)) {
            onSoundEvent(GameSoundEvent.INVALID_ACTION)
            return snapshot()
        }
        selectedComponentId = null
        placingType = type
        stagedComponent = null
        previewPosition = null
        isPreviewValid = false
        previewInvalidReason = null
        recomputeLightSimulation(triggerFeedback = false)
        return snapshot()
    }

    /**
     * Called continuously while dragging a component card from the bottom dock over the battlefield,
     * OR when tapping/dragging on the grid to stage a component cleanly before committing.
     */
    fun updateDragPlacementPreview(
        type: OpticalComponentType,
        worldPos: Vec2,
        isDragging: Boolean
    ): GameSnapshot {
        if (type !in stage.unlockedComponents) return snapshot()
        selectedComponentId = null
        placingType = type
        isDraggingComponent = isDragging

        val snapped = WorldConfig.snapToGrid(worldPos)
        val cost = effectiveCost(type)
        val validation = validatePlacement(snapped, ignoreComponentId = -1)
        val affordable = lumen >= cost
        previewPosition = snapped
        isPreviewValid = validation.first && affordable
        previewInvalidReason = when {
            !validation.first -> validation.second
            !affordable -> "Not enough Lumen ($cost needed)"
            else -> null
        }

        val defaultAngle = suggestedInitialAngle(type, snapped)
        stagedComponent = PlacedComponent(
            id = -999,
            type = type,
            position = snapped,
            angleRad = stagedComponent?.takeIf { it.type == type }?.angleRad ?: defaultAngle
        )
        recomputeLightSimulation(triggerFeedback = false)
        return snapshot()
    }

    /**
     * Releases a drag from the command rail or canvas onto the grid:
     * - If dropped outside the playable grid, cancels cleanly with zero Lumen spent.
     * - If dropped over a playable grid tile (valid or invalid), keeps a staged preview so the
     *   player can inspect live beams, rotate via the dedicated brass handle, reposition, or confirm.
     */
    fun finishDockDrag(worldPos: Vec2): GameSnapshot {
        isDraggingComponent = false
        val type = placingType ?: return snapshot()
        if (!WorldConfig.isInsidePlayableGrid(worldPos)) {
            cancelPlacement()
            return snapshot()
        }
        val snappedSnapshot = updateDragPlacementPreview(type, worldPos, isDragging = false)
        if (!snappedSnapshot.isPreviewValid) {
            onSoundEvent(GameSoundEvent.INVALID_ACTION)
        }
        return snappedSnapshot
    }

    /**
     * Direct 1-tap placement on any valid grid socket: validates grid bounds, road clearance,
     * obstacles, and Lumen cost, places immediately, auto-selects so the player can aim right away,
     * and pushes an Undo checkpoint so misclicks are effortlessly reversible.
     */
    fun placeAtGridImmediate(type: OpticalComponentType, rawWorldPos: Vec2): GameSnapshot {
        if (type !in stage.unlockedComponents) return snapshot()
        val snapped = WorldConfig.snapToGrid(rawWorldPos)
        val cost = effectiveCost(type)
        val validation = validatePlacement(snapped, ignoreComponentId = -1)
        if (!validation.first || lumen < cost) {
            previewPosition = snapped
            isPreviewValid = false
            previewInvalidReason = if (lumen < cost) "Not enough Lumen ($cost needed)" else validation.second
            stagedComponent = null
            onSoundEvent(GameSoundEvent.INVALID_ACTION)
            recomputeLightSimulation(triggerFeedback = false)
            return snapshot()
        }

        pushUndoState()
        lumen -= cost
        val initialAngle = stagedComponent?.takeIf { it.type == type }?.angleRad
            ?: suggestedInitialAngle(type, snapped)
        val placed = PlacedComponent(
            id = nextComponentId++,
            type = type,
            position = snapped,
            angleRad = initialAngle
        )
        components.add(placed)
        selectedComponentId = placed.id
        placingType = null
        stagedComponent = null
        previewPosition = null
        isPreviewValid = false
        previewInvalidReason = null
        isDraggingComponent = false

        onSoundEvent(GameSoundEvent.PLACE_COMPONENT)
        recomputeLightSimulation(triggerFeedback = true)
        evaluateTutorialProgress()
        return snapshot()
    }

    /**
     * Intuitive Direct-Aim solver:
     * - Supports BOTH placed components (`componentId != null`) and staged preview ghosts (`componentId == null`).
     * - For Mirrors currently lit by a beam: solves the exact physical mirror normal `n = normalize(desiredOut - inDir)`
     *   so the reflected beam points DIRECTLY at [targetWorldPos] while the mirror physically rotates by the exact half-angle!
     * - For unlit Mirrors, Prisms, Focus Lenses, and Splitters: points directly toward [targetWorldPos].
     */
    fun aimComponentToward(componentId: Int?, targetWorldPos: Vec2, applyMagneticSnap: Boolean = true): GameSnapshot {
        val staged = stagedComponent
        val targetingStaged = staged != null && (componentId == null || componentId == staged.id)

        val comp = if (targetingStaged) {
            staged
        } else {
            val idx = components.indexOfFirst { it.id == componentId }
            if (idx < 0) return snapshot()
            components[idx]
        }

        val toTarget = targetWorldPos - comp.position
        if (toTarget.lengthSq() < 16f) return snapshot()

        val rawDesiredOut = toTarget.normalized()
        val desiredAngle = if (applyMagneticSnap) {
            applyOptionalSnap(rawDesiredOut.angleRad(), snap = true)
        } else {
            Vec2.normalizeAngle(rawDesiredOut.angleRad())
        }
        val desiredOutDir = Vec2.fromAngle(desiredAngle)

        val solvedAngleRad = if (comp.type == OpticalComponentType.MIRROR && comp.lastIncomingDir != null) {
            val inDir = comp.lastIncomingDir.normalized()
            val diff = desiredOutDir - inDir
            if (diff.lengthSq() > 0.01f) {
                Vec2.normalizeAngle(diff.normalized().angleRad())
            } else {
                // Desired direction equals incoming direction (nearly grazing mirror) — keep tangent smooth
                Vec2.normalizeAngle(inDir.angleRad() + (PI / 2.0).toFloat())
            }
        } else {
            desiredAngle
        }

        if (targetingStaged) {
            stagedComponent = comp.copy(angleRad = solvedAngleRad)
            maybePlayRotateTick(desiredAngle)
            recomputeLightSimulation(triggerFeedback = false)
            return snapshot()
        }

        val idx = components.indexOfFirst { it.id == comp.id }
        if (idx < 0) return snapshot()
        components[idx] = comp.copy(angleRad = solvedAngleRad)
        maybePlayRotateTick(desiredAngle)
        recomputeLightSimulation(triggerFeedback = true)
        evaluateTutorialProgress()
        return snapshot()
    }

    /** Confirms the currently staged grid component, deducting Lumen and committing to undo history. */
    fun confirmStagedPlacement(): GameSnapshot {
        val staged = stagedComponent ?: return snapshot()
        val type = staged.type
        val cost = effectiveCost(type)
        val validation = validatePlacement(staged.position, ignoreComponentId = -1)
        if (!validation.first || lumen < cost) {
            isPreviewValid = false
            previewInvalidReason = if (!validation.first) validation.second else "Not enough Lumen ($cost needed)"
            onSoundEvent(GameSoundEvent.INVALID_ACTION)
            return snapshot()
        }

        pushUndoState()
        lumen -= cost
        val placed = PlacedComponent(
            id = nextComponentId++,
            type = type,
            position = staged.position,
            angleRad = staged.angleRad
        )
        components.add(placed)
        selectedComponentId = placed.id
        placingType = null
        stagedComponent = null
        previewPosition = null
        isPreviewValid = false
        previewInvalidReason = null
        isDraggingComponent = false

        onSoundEvent(GameSoundEvent.PLACE_COMPONENT)
        recomputeLightSimulation(triggerFeedback = true)
        evaluateTutorialProgress()
        return snapshot()
    }

    fun cancelPlacement(): GameSnapshot {
        placingType = null
        stagedComponent = null
        previewPosition = null
        isPreviewValid = false
        previewInvalidReason = null
        isDraggingComponent = false
        recomputeLightSimulation(triggerFeedback = false)
        return snapshot()
    }

    fun selectComponent(componentId: Int?): GameSnapshot {
        if (componentId != null) {
            cancelPlacement()
        }
        selectedComponentId = componentId
        return snapshot()
    }

    /**
     * Moves an existing placed component smoothly to the nearest valid grid cell and immediately
     * updates the optical simulation!
     */
    fun beginMoveComponent(componentId: Int) {
        if (components.any { it.id == componentId }) {
            pushUndoState()
            isDraggingComponent = true
            selectedComponentId = componentId
        }
    }

    fun moveComponentToGrid(componentId: Int, rawWorldPos: Vec2): GameSnapshot {
        val idx = components.indexOfFirst { it.id == componentId }
        if (idx < 0) return snapshot()
        val snapped = WorldConfig.snapToGrid(rawWorldPos)
        val validation = validatePlacement(snapped, ignoreComponentId = componentId)
        previewPosition = snapped
        isPreviewValid = validation.first
        previewInvalidReason = validation.second
        if (validation.first && components[idx].position != snapped) {
            components[idx] = components[idx].copy(position = snapped)
            recomputeLightSimulation(triggerFeedback = true)
            evaluateTutorialProgress()
        }
        return snapshot()
    }

    fun endMoveComponent(): GameSnapshot {
        isDraggingComponent = false
        previewPosition = null
        previewInvalidReason = null
        return snapshot()
    }

    /**
     * Rotates either the currently staged preview component OR a placed component using touch-delta angle
     * changes, with soft magnetic snapping every 15° (within ±2.2°) for precision optical alignment.
     */
    fun rotateByDelta(componentId: Int?, deltaRad: Float, applyMagneticSnap: Boolean = true): GameSnapshot {
        val staged = stagedComponent
        if (componentId == null && staged != null) {
            val nextAngle = applyOptionalSnap(staged.angleRad + deltaRad, applyMagneticSnap)
            stagedComponent = staged.copy(angleRad = nextAngle)
            maybePlayRotateTick(nextAngle)
            recomputeLightSimulation(triggerFeedback = false)
            return snapshot()
        }

        val targetId = componentId ?: selectedComponentId ?: return snapshot()
        val idx = components.indexOfFirst { it.id == targetId }
        if (idx < 0) return snapshot()

        val current = components[idx]
        val nextAngle = applyOptionalSnap(current.angleRad + deltaRad, applyMagneticSnap)
        components[idx] = current.copy(angleRad = nextAngle)
        maybePlayRotateTick(nextAngle)
        recomputeLightSimulation(triggerFeedback = true)
        evaluateTutorialProgress()
        return snapshot()
    }

    /** Sets an exact angle (used by fine-tune nudge buttons -5°/-1°/+1°/+5° or tests). */
    fun nudgeAngleDegrees(componentId: Int?, deltaDegrees: Float): GameSnapshot {
        val deltaRad = (deltaDegrees * PI / 180.0).toFloat()
        return rotateByDelta(componentId, deltaRad, applyMagneticSnap = false)
    }

    fun setComponentAngle(componentId: Int, angleRad: Float): GameSnapshot {
        val idx = components.indexOfFirst { it.id == componentId }
        if (idx < 0) return snapshot()
        components[idx] = components[idx].copy(angleRad = Vec2.normalizeAngle(angleRad))
        recomputeLightSimulation(triggerFeedback = true)
        evaluateTutorialProgress()
        return snapshot()
    }

    fun reclaimSelectedComponent(): GameSnapshot {
        val id = selectedComponentId ?: return snapshot()
        val idx = components.indexOfFirst { it.id == id }
        if (idx < 0) return snapshot()
        pushUndoState()
        val removed = components.removeAt(idx)
        lumen += refundValue(removed.type)
        selectedComponentId = null
        onSoundEvent(GameSoundEvent.PLACE_COMPONENT)
        recomputeLightSimulation(triggerFeedback = false)
        return snapshot()
    }

    fun undo(): GameSnapshot {
        if (undoStack.isEmpty()) return snapshot()
        redoStack.addLast(UndoState(components.toList(), lumen))
        val prev = undoStack.removeLast()
        components = prev.components.toMutableList()
        lumen = prev.lumen
        if (selectedComponentId != null && components.none { it.id == selectedComponentId }) {
            selectedComponentId = null
        }
        recomputeLightSimulation(triggerFeedback = false)
        return snapshot()
    }

    fun redo(): GameSnapshot {
        if (redoStack.isEmpty()) return snapshot()
        undoStack.addLast(UndoState(components.toList(), lumen))
        val next = redoStack.removeLast()
        components = next.components.toMutableList()
        lumen = next.lumen
        recomputeLightSimulation(triggerFeedback = false)
        return snapshot()
    }

    // =========================================================================
    // WAVE CONTROL, UPGRADES, PAUSE & SIMULATION TICK
    // =========================================================================

    fun startWaveNow(): GameSnapshot {
        if (phase != GamePhase.PREP) return snapshot()
        cancelPlacement()
        phase = GamePhase.COMBAT
        waveElapsed = 0f
        pendingSpawns = combatEngine.buildWaveSchedule(currentWave, difficulty)
        onSoundEvent(GameSoundEvent.WAVE_START)
        evaluateTutorialProgress(waveJustStarted = true)
        return snapshot()
    }

    fun selectUpgrade(option: UpgradeOption): GameSnapshot {
        if (phase != GamePhase.UPGRADE_CHOICE) return snapshot()
        modifiers = combatEngine.applyUpgrade(modifiers, option.id)
        chosenUpgrades.add(option)
        when (option.id) {
            UpgradeEffectId.BASTION_AEGIS -> {
                maxGateHp += 20
                gateHp = (gateHp + 30).coerceAtMost(maxGateHp)
            }
            UpgradeEffectId.LUMEN_HARVEST -> {
                lumen += 45
            }
            else -> Unit
        }
        pendingUpgrades = emptyList()
        onSoundEvent(GameSoundEvent.UPGRADE_PICKED)
        advanceToNextWavePrep()
        recomputeLightSimulation(triggerFeedback = false)
        evaluateTutorialProgress(upgradeJustClaimed = true)
        return snapshot()
    }

    fun togglePause(forcePause: Boolean? = null): GameSnapshot {
        isPaused = forcePause ?: !isPaused
        return snapshot()
    }

    fun cycleGameSpeed(): GameSnapshot {
        gameSpeed = when {
            gameSpeed < 1.25f -> 1.5f
            gameSpeed < 1.75f -> 2.0f
            else -> 1.0f
        }
        return snapshot()
    }

    fun dismissTutorial(): GameSnapshot {
        tutorialDismissed = true
        return snapshot()
    }

    fun step(rawDtSeconds: Float): GameSnapshot {
        val clampedDt = rawDtSeconds.coerceIn(0f, 0.05f)
        if (isPaused || phase == GamePhase.VICTORY || phase == GamePhase.DEFEAT || phase == GamePhase.UPGRADE_CHOICE) {
            return snapshot()
        }

        val dt = clampedDt * gameSpeed
        simTimeSeconds += dt
        gateHitFlash = (gateHitFlash - dt * 2.5f).coerceAtLeast(0f)

        if (discoveryToastTimer > 0f) {
            discoveryToastTimer -= clampedDt
            if (discoveryToastTimer <= 0f) latestDiscovery = null
        }

        // Prep countdown (paused while player is still learning an active tutorial placement step!)
        if (phase == GamePhase.PREP) {
            val activeTut = currentActiveTutorialStep()
            val holdPrepForTutorial = activeTut != null && activeTut.condition != TutorialCondition.CLAIM_UPGRADE
            if (!holdPrepForTutorial) {
                prepTimeRemaining -= dt
                if (prepTimeRemaining <= 0f) {
                    startWaveNow()
                }
            }
        }

        // Combat tick
        if (phase == GamePhase.COMBAT) {
            waveElapsed += dt
            while (pendingSpawns.isNotEmpty() && pendingSpawns.first().spawnAtTime <= waveElapsed) {
                val next = pendingSpawns.removeAt(0)
                enemies.add(
                    combatEngine.createEnemy(
                        id = nextEnemyId++,
                        type = next.enemyType,
                        pathIndex = next.pathIndex,
                        paths = stage.paths,
                        waveNumber = currentWave.waveNumber,
                        difficulty = difficulty,
                        isEndless = mode == GameMode.ENDLESS
                    )
                )
            }

            // Recompute rays with current enemy shield positions
            recomputeLightSimulation(triggerFeedback = false)

            val combatResult = combatEngine.stepCombat(
                dt = dt,
                enemies = enemies,
                rays = rays,
                paths = stage.paths,
                modifiers = modifiers
            )
            enemies = combatResult.enemies.toMutableList()
            lumen += combatResult.lumenEarned
            score += combatResult.scoreEarned
            enemiesDefeated += combatResult.killedCount

            if (combatResult.killedCount > 0) {
                onSoundEvent(GameSoundEvent.ENEMY_DEFEAT)
            }
            if (combatResult.bruteKilled) {
                unlockDiscovery(DiscoveryId.BRUTE_BREAKER)
            }
            if (combatResult.flankHitOccurred) {
                unlockDiscovery(DiscoveryId.FLANK_STRIKE)
            }
            if (combatResult.gateDamageDealt > 0) {
                gateHp = (gateHp - combatResult.gateDamageDealt).coerceAtLeast(0)
                gateHitFlash = 1f
                lastBreacherType = combatResult.lastBreacherType
                onSoundEvent(GameSoundEvent.GATE_HIT)
            }

            appendParticles(combatResult.newParticles)
            floatingTexts.addAll(combatResult.newFloatingTexts)

            // Check Defeat
            if (gateHp <= 0) {
                phase = GamePhase.DEFEAT
                computeEndRewards(victory = false)
                onSoundEvent(GameSoundEvent.DEFEAT)
                return snapshot()
            }

            // Check Wave Clear
            val aliveEnemies = enemies.count { !it.isDead }
            if (pendingSpawns.isEmpty() && aliveEnemies == 0) {
                onWaveCleared()
            }
        }

        // Update particles & floating texts
        stepVisualEffects(dt)

        return snapshot()
    }

    // =========================================================================
    // VALIDATION, SIMULATION & HELPERS
    // =========================================================================

    fun validatePlacement(snappedPos: Vec2, ignoreComponentId: Int): Pair<Boolean, String?> {
        if (!WorldConfig.isInsidePlayableGrid(snappedPos)) {
            return false to "Outside sanctuary build grid"
        }
        if (snappedPos.distanceTo(stage.gatePosition) < WorldConfig.GATE_EXCLUSION_RADIUS) {
            return false to "Too close to Bastion Gate"
        }
        for (src in stage.lightSources) {
            if (snappedPos.distanceTo(src.position) < WorldConfig.SOURCE_EXCLUSION_RADIUS) {
                return false to "Cannot block a Light Source"
            }
        }
        for (obs in stage.obstacles) {
            if (snappedPos.distanceTo(obs.position) < obs.radius + WorldConfig.COMPONENT_RADIUS * 0.85f) {
                return false to "Blocked by stone pillar"
            }
        }
        for (comp in components) {
            if (comp.id == ignoreComponentId) continue
            if (snappedPos.distanceTo(comp.position) < WorldConfig.COMPONENT_MIN_SPACING) {
                return false to "Tile already occupied"
            }
        }
        for (path in stage.paths) {
            for (i in 0 until path.size - 1) {
                val d = Vec2.distancePointToSegment(snappedPos, path[i], path[i + 1])
                if (d < WorldConfig.PATH_EXCLUSION_RADIUS) {
                    return false to "Cannot place directly on shadow lane"
                }
            }
        }
        return true to null
    }

    private fun recomputeLightSimulation(triggerFeedback: Boolean) {
        val simComponents = if (stagedComponent != null && isPreviewValid) {
            components + stagedComponent!!
        } else {
            components
        }
        val result = lightEngine.simulate(
            sources = stage.lightSources,
            components = simComponents,
            obstacles = stage.obstacles,
            enemies = enemies,
            modifiers = modifiers
        )
        rays = result.segments
        // Apply updated energy metadata back to committed components
        val updatedById = result.updatedComponents.associateBy { it.id }
        for (i in components.indices) {
            updatedById[components[i].id]?.let { components[i] = it }
        }
        stagedComponent?.let { staged ->
            updatedById[staged.id]?.let { stagedComponent = it }
        }
        activeConvergedLenses = components.count { it.isConverged }

        if (triggerFeedback) {
            if (result.hasMirrorReflection) unlockDiscovery(DiscoveryId.FIRST_REFLECTION)
            if (result.hasPrismSplit) {
                unlockDiscovery(DiscoveryId.PRISM_DISPERSION)
                if (!hadPrismBefore) {
                    onSoundEvent(GameSoundEvent.PRISM_SPLIT)
                    hadPrismBefore = true
                }
            }
            if (result.hasLensConvergence) {
                unlockDiscovery(DiscoveryId.LENS_CONVERGENCE)
                if (!hadConvergenceBefore) {
                    onSoundEvent(GameSoundEvent.LENS_CONVERGE)
                    hadConvergenceBefore = true
                }
            }
            if (result.hasSplitterFork) unlockDiscovery(DiscoveryId.DUAL_SPLIT)
        }
    }

    private fun onWaveCleared() {
        lumen += currentWave.clearRewardLumen
        score += currentWave.waveNumber * 120
        onSoundEvent(GameSoundEvent.WAVE_CLEAR)

        val isFinalCampaignWave = mode == GameMode.CAMPAIGN && waveIndex >= stage.waves.lastIndex
        if (isFinalCampaignWave) {
            phase = GamePhase.VICTORY
            computeEndRewards(victory = true)
            if (stage.stageNumber == CampaignDefinitions.stages.size) {
                unlockDiscovery(DiscoveryId.BASTION_DEFENDER)
            }
            onSoundEvent(GameSoundEvent.VICTORY)
            return
        }

        if (currentWave.offersUpgradeAfterClear) {
            pendingUpgrades = combatEngine.generateUpgradeChoices()
            phase = GamePhase.UPGRADE_CHOICE
        } else {
            advanceToNextWavePrep()
        }
    }

    private fun advanceToNextWavePrep() {
        waveIndex++
        currentWave = if (mode == GameMode.ENDLESS) {
            CampaignDefinitions.generateEndlessWave(waveIndex + 1)
        } else {
            stage.waves[waveIndex.coerceAtMost(stage.waves.lastIndex)]
        }
        phase = GamePhase.PREP
        prepTimeRemaining = PREP_DURATION_SECONDS
        waveElapsed = 0f
    }

    private fun computeEndRewards(victory: Boolean) {
        if (victory) {
            val hpRatio = gateHp.toFloat() / maxGateHp.coerceAtLeast(1)
            earnedStars = when {
                hpRatio >= 0.85f -> 3
                hpRatio >= 0.45f -> 2
                else -> 1
            }
            earnedShards = (stage.rewardShards * difficulty.rewardMultiplier * (0.85f + earnedStars * 0.1f)).toInt()
            earnedCores = stage.rewardCores + if (difficulty == Difficulty.HARD && earnedStars == 3) 1 else 0
        } else {
            earnedStars = 0
            // Consolation Light Shards so player always makes meaningful progress!
            earnedShards = if (mode == GameMode.ENDLESS) {
                ((waveIndex + 1) * 18 + enemiesDefeated).coerceAtLeast(15)
            } else {
                ((waveIndex + 1) * 12 + enemiesDefeated).coerceAtLeast(10)
            }
            earnedCores = if (mode == GameMode.ENDLESS && waveIndex >= 2) (waveIndex + 1) / 3 else 0
        }
    }

    private fun evaluateTutorialProgress(
        waveJustStarted: Boolean = false,
        upgradeJustClaimed: Boolean = false
    ) {
        val step = currentActiveTutorialStep() ?: return
        val completed = when (step.condition) {
            TutorialCondition.SELECT_MIRROR ->
                placingType == OpticalComponentType.MIRROR || components.any { it.type == OpticalComponentType.MIRROR }
            TutorialCondition.PLACE_MIRROR_IN_BEAM ->
                components.any { it.type == OpticalComponentType.MIRROR && it.incomingBeamCount > 0 }
            TutorialCondition.AIM_BEAM_ON_PATH ->
                isAnyReflectedRayCrossingAnyPath()
            TutorialCondition.START_FIRST_WAVE ->
                waveJustStarted || phase == GamePhase.COMBAT
            TutorialCondition.PLACE_PRISM_IN_BEAM ->
                components.any { it.type == OpticalComponentType.PRISM && it.incomingBeamCount > 0 }
            TutorialCondition.CONVERGE_LENS_BEAMS ->
                components.any { it.type == OpticalComponentType.FOCUS_LENS && it.isConverged }
            TutorialCondition.PLACE_SPLITTER_IN_BEAM ->
                components.any { it.type == OpticalComponentType.SPLITTER && it.incomingBeamCount > 0 }
            TutorialCondition.CLAIM_UPGRADE ->
                upgradeJustClaimed || chosenUpgrades.isNotEmpty()
        }
        if (completed) {
            tutorialStepIndex++
            // Check if subsequent step is already satisfied!
            if (tutorialStepIndex < stage.tutorialSteps.size) {
                evaluateTutorialProgress(waveJustStarted, upgradeJustClaimed)
            }
        }
    }

    private fun isAnyReflectedRayCrossingAnyPath(): Boolean {
        val reflectedRays = rays.filter { it.depth >= 1 }
        if (reflectedRays.isEmpty()) return false
        for (ray in reflectedRays) {
            for (path in stage.paths) {
                for (i in 0 until path.size - 1) {
                    val a = path[i]
                    val b = path[i + 1]
                    // Sample midpoint & segment intersection
                    val t = Vec2.intersectRaySegment(ray.start, ray.direction, a, b, minT = 1f)
                    val rayLen = ray.start.distanceTo(ray.end)
                    if (t != null && t <= rayLen) return true
                    val mid = (a + b) * 0.5f
                    if (Vec2.distancePointToSegment(mid, ray.start, ray.end) < 42f) return true
                }
            }
        }
        return false
    }

    private fun currentActiveTutorialStep(): TutorialStep? {
        if (!tutorialEnabled || tutorialDismissed) return null
        return stage.tutorialSteps.getOrNull(tutorialStepIndex)
    }

    private fun unlockDiscovery(id: DiscoveryId) {
        if (knownDiscoveries.add(id)) {
            latestDiscovery = id
            discoveryToastTimer = 3.8f
            onSoundEvent(GameSoundEvent.DISCOVERY)
            onDiscoveryUnlocked(id)
        }
    }

    private fun pushUndoState() {
        undoStack.addLast(UndoState(components.toList(), lumen))
        if (undoStack.size > MAX_UNDO) undoStack.removeFirst()
        redoStack.clear()
    }

    private fun suggestedInitialAngle(type: OpticalComponentType, pos: Vec2): Float = when (type) {
        // Default 45° mirror turns a vertical North beam cleanly East toward the Gate!
        OpticalComponentType.MIRROR -> (45.0 * PI / 180.0).toFloat()
        OpticalComponentType.PRISM -> 0f
        OpticalComponentType.FOCUS_LENS -> 0f
        OpticalComponentType.SPLITTER -> if (pos.y > WorldConfig.HEIGHT * 0.5f) {
            (315.0 * PI / 180.0).toFloat()
        } else {
            (45.0 * PI / 180.0).toFloat()
        }
    }

    private fun applyOptionalSnap(rawAngleRad: Float, snap: Boolean): Float {
        val norm = Vec2.normalizeAngle(rawAngleRad)
        if (!snap) return norm
        val deg = norm * 180f / PI.toFloat()
        val nearest15 = kotlin.math.round(deg / 15f) * 15f
        return if (abs(deg - nearest15) <= 2.2f) {
            Vec2.normalizeAngle((nearest15 * PI / 180.0).toFloat())
        } else {
            norm
        }
    }

    private fun maybePlayRotateTick(angleRad: Float) {
        val degBucket = ((angleRad * 180f / PI.toFloat()) / 15f).toInt()
        if (degBucket != lastRotateSoundAngleDeg) {
            lastRotateSoundAngleDeg = degBucket
            onSoundEvent(GameSoundEvent.ROTATE_TICK)
        }
    }

    private fun appendParticles(incoming: List<Particle>) {
        if (incoming.isEmpty()) return
        particles.addAll(incoming)
        while (particles.size > MAX_PARTICLES) {
            particles.removeAt(0)
        }
    }

    private fun stepVisualEffects(dt: Float) {
        val pIt = particles.listIterator()
        while (pIt.hasNext()) {
            val p = pIt.next()
            val nextLife = p.life - dt
            if (nextLife <= 0f) {
                pIt.remove()
            } else {
                pIt.set(
                    p.copy(
                        position = p.position + p.velocity * dt,
                        velocity = p.velocity * 0.94f,
                        life = nextLife
                    )
                )
            }
        }

        val tIt = floatingTexts.listIterator()
        while (tIt.hasNext()) {
            val t = tIt.next()
            val nextLife = t.life - dt
            if (nextLife <= 0f) {
                tIt.remove()
            } else {
                tIt.set(
                    t.copy(
                        position = t.position + Vec2(0f, -32f * dt),
                        life = nextLife
                    )
                )
            }
        }
    }

    private fun buildDefeatTip(): String = when (lastBreacherType) {
        EnemyType.SHADOW_BRUTE ->
            "Shadow Brutes shrug off weak beams! Route 2+ rays into a Focus Lens to unleash a Converged Gold beam that melts their armour."
        EnemyType.SHIELD_SHADE ->
            "Shield Shades block frontal light with violet barriers! Place a Splitter and Mirror to strike them from the side or rear."
        EnemyType.SHADOW_RUNNER ->
            "Shadow Runners swarm quickly! Aim beams lengthwise along straight corridors or use a Prism to cover wide lanes with 3 rays."
        null ->
            "Reclaim unused optics for an 80% Lumen refund and spend Light Shards in Sanctuary Upgrades between runs!"
    }

    fun snapshot(): GameSnapshot {
        val aliveInField = enemies.count { !it.isDead }
        val remaining = if (phase == GamePhase.COMBAT) pendingSpawns.size + aliveInField else currentWave.groups.sumOf { it.count }
        return GameSnapshot(
            mode = mode,
            stageNumber = stage.stageNumber,
            stageTitle = stage.title,
            stageObjective = stage.objectiveSummary,
            difficulty = difficulty,
            phase = phase,
            gateHp = gateHp,
            maxGateHp = maxGateHp,
            gateHitFlash = gateHitFlash,
            lumen = lumen,
            score = score,
            waveNumber = currentWave.waveNumber,
            totalWaves = if (mode == GameMode.ENDLESS) 0 else stage.waves.size,
            waveTitle = currentWave.title,
            currentWaveComposition = currentWave.groups
                .groupBy { it.enemyType }
                .mapValues { (_, list) -> list.sumOf { it.count } },
            waveOffersUpgrade = currentWave.offersUpgradeAfterClear,
            prepTimeRemaining = prepTimeRemaining,
            enemiesRemainingInWave = remaining,
            unlockedComponents = stage.unlockedComponents,
            lightSources = stage.lightSources,
            gatePosition = stage.gatePosition,
            paths = stage.paths,
            obstacles = stage.obstacles,
            components = components.toList(),
            rays = rays,
            enemies = enemies.toList(),
            particles = particles.toList(),
            floatingTexts = floatingTexts.toList(),
            selectedComponentId = selectedComponentId,
            placingType = placingType,
            stagedComponent = stagedComponent,
            previewPosition = previewPosition,
            isPreviewValid = isPreviewValid,
            previewInvalidReason = previewInvalidReason,
            isDraggingComponent = isDraggingComponent,
            activeTutorialStep = currentActiveTutorialStep(),
            tutorialDismissed = tutorialDismissed,
            pendingUpgrades = pendingUpgrades,
            chosenUpgrades = chosenUpgrades.toList(),
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty(),
            gameSpeed = gameSpeed,
            isPaused = isPaused,
            enemiesDefeated = enemiesDefeated,
            activeConvergedLenses = activeConvergedLenses,
            latestDiscovery = latestDiscovery,
            defeatTip = buildDefeatTip(),
            earnedShards = earnedShards,
            earnedCores = earnedCores,
            earnedStars = earnedStars,
            simTimeSeconds = simTimeSeconds
        )
    }
}
