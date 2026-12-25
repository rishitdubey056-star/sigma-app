package com.example.game.model

/**
 * Pure Kotlin domain models for Lumen Bastion.
 * Zero dependency on Android UI or Compose rendering.
 */

object WorldConfig {
    const val WIDTH = 1600f
    const val HEIGHT = 900f
    const val GRID_CELL_SIZE = 100f
    const val GRID_COLS = 16
    const val GRID_ROWS = 9
    const val MIN_PLAYABLE_COL = 1
    const val MAX_PLAYABLE_COL = 14
    const val MIN_PLAYABLE_ROW = 1
    const val MAX_PLAYABLE_ROW = 7
    const val PATH_EXCLUSION_RADIUS = 56f
    const val COMPONENT_MIN_SPACING = 84f
    const val SOURCE_EXCLUSION_RADIUS = 72f
    const val GATE_EXCLUSION_RADIUS = 92f
    const val COMPONENT_RADIUS = 36f
    const val MIRROR_HALF_LENGTH = 44f
    const val REFUND_RATIO = 0.8f

    fun snapToGrid(pos: Vec2): Vec2 {
        val col = (pos.x / GRID_CELL_SIZE).toInt().coerceIn(MIN_PLAYABLE_COL, MAX_PLAYABLE_COL)
        val row = (pos.y / GRID_CELL_SIZE).toInt().coerceIn(MIN_PLAYABLE_ROW, MAX_PLAYABLE_ROW)
        return cellCenter(col, row)
    }

    fun cellCenter(col: Int, row: Int): Vec2 =
        Vec2(col * GRID_CELL_SIZE + GRID_CELL_SIZE * 0.5f, row * GRID_CELL_SIZE + GRID_CELL_SIZE * 0.5f)

    fun toGridCell(pos: Vec2): Pair<Int, Int> {
        val col = (pos.x / GRID_CELL_SIZE).toInt().coerceIn(0, GRID_COLS - 1)
        val row = (pos.y / GRID_CELL_SIZE).toInt().coerceIn(0, GRID_ROWS - 1)
        return col to row
    }

    fun isInsidePlayableGrid(pos: Vec2): Boolean {
        val col = (pos.x / GRID_CELL_SIZE).toInt()
        val row = (pos.y / GRID_CELL_SIZE).toInt()
        return col in MIN_PLAYABLE_COL..MAX_PLAYABLE_COL && row in MIN_PLAYABLE_ROW..MAX_PLAYABLE_ROW
    }
}

enum class BeamColor(
    val displayName: String,
    val damageMultiplier: Float,
    val armorPierceBonus: Float
) {
    WHITE("Pure White", 1.0f, 0f),
    CYAN("Cyan Spectrum", 1.12f, 0.08f),
    AMBER("Solar Amber", 1.18f, 0.15f),
    VIOLET("Arcane Violet", 1.15f, 0.12f),
    FOCUSED_GOLD("Converged Gold", 1.42f, 0.45f)
}

enum class OpticalComponentType(
    val displayName: String,
    val shortSummary: String,
    val detailedDescription: String,
    val placementTip: String,
    val cost: Int,
    val radius: Float = WorldConfig.COMPONENT_RADIUS
) {
    MIRROR(
        displayName = "Mirror",
        shortSummary = "Reflects beams 360°",
        detailedDescription = "A precision silvered glass reflector. Incoming light bounces off at an equal angle of incidence and reflection. Drag its golden dial to aim beams down enemy lanes.",
        placementTip = "Place directly inside an active light beam, then rotate to sweep along the shadow path.",
        cost = 25
    ),
    PRISM(
        displayName = "Prism",
        shortSummary = "Splits into 3 colours",
        detailedDescription = "A faceted quartz prism that disperses incoming light into three vivid chromatic rays: Cyan, Solar Amber, and Arcane Violet — ideal for sweeping wide areas and swarms.",
        placementTip = "Aim the triangular apex toward the corridor to bathe enemies in overlapping chromatic beams.",
        cost = 45
    ),
    FOCUS_LENS(
        displayName = "Focus Lens",
        shortSummary = "Combines & boosts",
        detailedDescription = "A twin-crystal optical collector. Absorbs one or more incoming beams and fires a single supercharged Converged Gold beam. Feeding 2+ beams triggers a massive +45% Convergence bonus that shatters Shadow Brute armour.",
        placementTip = "Route two rays (from two sources or a prism/splitter) into the lens, then aim it down the main choke point.",
        cost = 60
    ),
    SPLITTER(
        displayName = "Splitter",
        shortSummary = "Dual 2-way beams",
        detailedDescription = "A half-silvered obsidian crystal that forks an incoming beam into two balanced 90°-separated rays. Essential for covering split paths or flanking Shield Shades from behind.",
        placementTip = "Place near lane junctions or use with a Mirror to send one beam behind shielded enemies.",
        cost = 50
    )
}

data class PlacedComponent(
    val id: Int,
    val type: OpticalComponentType,
    val position: Vec2,
    val angleRad: Float,
    val level: Int = 1,
    val incomingBeamCount: Int = 0,
    val incomingIntensity: Float = 0f,
    val isConverged: Boolean = false,
    val lastIncomingDir: Vec2? = null,
    val lastOutgoingDir: Vec2? = null
) {
    val radius: Float get() = type.radius
}

data class LightSource(
    val id: String,
    val position: Vec2,
    val angleRad: Float,
    val color: BeamColor = BeamColor.WHITE,
    val baseIntensity: Float = 1.0f,
    val maxRange: Float = 1650f
)

data class Obstacle(
    val id: String,
    val position: Vec2,
    val radius: Float
)

data class LightRaySegment(
    val start: Vec2,
    val end: Vec2,
    val direction: Vec2,
    val color: BeamColor,
    val intensity: Float,
    val damagePerSecond: Float,
    val width: Float,
    val depth: Int,
    val isConverged: Boolean = false
)

enum class EnemyType(
    val displayName: String,
    val roleSummary: String,
    val counterStrategy: String,
    val baseHp: Float,
    val baseSpeed: Float,
    val armorThreshold: Float,
    val hasFrontShield: Boolean,
    val radius: Float,
    val rewardLumen: Int,
    val gateDamage: Int
) {
    SHADOW_RUNNER(
        displayName = "Shadow Runner",
        roleSummary = "Fast, fragile swarm creature that rushes the Gate in packs.",
        counterStrategy = "Use Mirrors along straight corridors or a Prism to cover wide lanes with 3 rays at once.",
        baseHp = 48f,
        baseSpeed = 104f,
        armorThreshold = 0f,
        hasFrontShield = false,
        radius = 20f,
        rewardLumen = 10,
        gateDamage = 10
    ),
    SHADOW_BRUTE(
        displayName = "Shadow Brute",
        roleSummary = "Heavily armoured hulk that shrugs off weak single beams (75% reduction below threshold).",
        counterStrategy = "Combine 2+ beams inside a Focus Lens to unleash a high-intensity Converged Gold beam that melts its armour.",
        baseHp = 195f,
        baseSpeed = 52f,
        armorThreshold = 1.15f,
        hasFrontShield = false,
        radius = 30f,
        rewardLumen = 24,
        gateDamage = 22
    ),
    SHIELD_SHADE(
        displayName = "Shield Shade",
        roleSummary = "Projects a directional violet barrier ahead that blocks 85% of frontal light.",
        counterStrategy = "Use a Splitter and Mirrors to strike from the flank or rear, dealing 135% bonus flank damage.",
        baseHp = 128f,
        baseSpeed = 72f,
        armorThreshold = 0f,
        hasFrontShield = true,
        radius = 25f,
        rewardLumen = 18,
        gateDamage = 15
    )
}

data class EnemyEntity(
    val id: Int,
    val type: EnemyType,
    val pathIndex: Int,
    val waypointIndex: Int,
    val position: Vec2,
    val velocityDir: Vec2,
    val hp: Float,
    val maxHp: Float,
    val speed: Float,
    val rewardLumen: Int,
    val gateDamage: Int,
    val hitFlash: Float = 0f,
    val shieldBlockFlash: Float = 0f,
    val armorDeflectFlash: Float = 0f,
    val burnIntensity: Float = 0f,
    val isDead: Boolean = false,
    val deathProgress: Float = 0f,
    val reachedGate: Boolean = false
)

enum class ParticleKind {
    SPARK,
    PRISM_SHIMMER,
    SHADOW_DISSOLVE,
    SHIELD_BLOCK,
    GATE_IMPACT,
    CONVERGENCE_RING
}

data class Particle(
    val position: Vec2,
    val velocity: Vec2,
    val kind: ParticleKind,
    val beamColor: BeamColor = BeamColor.WHITE,
    val radius: Float,
    val life: Float,
    val maxLife: Float
)

data class FloatingText(
    val id: Int,
    val position: Vec2,
    val text: String,
    val isAccent: Boolean = false,
    val isWarning: Boolean = false,
    val life: Float,
    val maxLife: Float
)

enum class Difficulty(
    val displayName: String,
    val hpMultiplier: Float,
    val speedMultiplier: Float,
    val spawnRateMultiplier: Float,
    val startingLumenBonus: Int,
    val rewardMultiplier: Float
) {
    EASY("Easy", 0.80f, 0.90f, 0.88f, 35, 0.9f),
    NORMAL("Normal", 1.0f, 1.0f, 1.0f, 0, 1.0f),
    HARD("Hard", 1.32f, 1.12f, 1.18f, -15, 1.35f)
}

enum class GameMode {
    CAMPAIGN,
    ENDLESS
}

enum class GamePhase {
    PREP,
    COMBAT,
    UPGRADE_CHOICE,
    VICTORY,
    DEFEAT
}

enum class UpgradeRarity(val label: String) {
    COMMON("Common"),
    RARE("Rare"),
    EPIC("Epic"),
    LEGENDARY("Legendary")
}

enum class UpgradeEffectId {
    OVERCLOCKED_PHOTONS,
    PRISM_HARMONICS,
    SOLAR_CONVERGENCE,
    SILVERED_PRECISION,
    LONG_REACH_OPTICS,
    BASTION_AEGIS,
    LUMEN_HARVEST,
    CRITICAL_REFRACTION,
    DUAL_PHASE_SPLITTERS
}

data class UpgradeOption(
    val id: UpgradeEffectId,
    val title: String,
    val benefitText: String,
    val tradeoffText: String,
    val rarity: UpgradeRarity
)

data class RunModifiers(
    val beamDamageMultiplier: Float = 1.0f,
    val mirrorRetention: Float = 0.95f,
    val prismSplitRetention: Float = 0.58f,
    val lensConvergenceMultiplier: Float = 1.45f,
    val splitterRetention: Float = 0.68f,
    val rangeMultiplier: Float = 1.0f,
    val critChance: Float = 0.05f,
    val critMultiplier: Float = 1.65f,
    val lumenBountyMultiplier: Float = 1.0f,
    val componentCostDiscount: Float = 0f
)

enum class PermanentUpgradeType(
    val displayName: String,
    val description: String,
    val maxLevel: Int,
    val baseShardCost: Int,
    val stepBonusLabel: String
) {
    BEAM_POWER(
        displayName = "Radiant Core",
        description = "Increases base damage of every light beam across all modes.",
        maxLevel = 5,
        baseShardCost = 40,
        stepBonusLabel = "+10% Beam Damage / Lv"
    ),
    STARTING_LUMEN(
        displayName = "Sanctuary Reserve",
        description = "Begin each battle with extra Lumen to deploy optical setups early.",
        maxLevel = 5,
        baseShardCost = 35,
        stepBonusLabel = "+20 Starting Lumen / Lv"
    ),
    GATE_FORTITUDE(
        displayName = "Bastion Ward",
        description = "Reinforces the Bastion Gate with additional max integrity.",
        maxLevel = 5,
        baseShardCost = 35,
        stepBonusLabel = "+25 Max Gate HP / Lv"
    ),
    PRISM_EFFICIENCY(
        displayName = "Chromatic Polish",
        description = "Reduces energy loss when refracting through Prisms and Splitters.",
        maxLevel = 5,
        baseShardCost = 50,
        stepBonusLabel = "+6% Split Intensity / Lv"
    ),
    LENS_SYNERGY(
        displayName = "Focal Resonance",
        description = "Amplifies Focus Lens convergence damage against armoured shadows.",
        maxLevel = 5,
        baseShardCost = 55,
        stepBonusLabel = "+12% Lens Convergence / Lv"
    );

    fun costForNextLevel(currentLevel: Int): Int =
        baseShardCost + currentLevel * (baseShardCost / 2 + 15)
}

enum class DiscoveryId(
    val title: String,
    val description: String,
    val rewardShards: Int
) {
    FIRST_REFLECTION(
        title = "Law of Reflection",
        description = "Successfully redirect a light source using a Mirror.",
        rewardShards = 15
    ),
    PRISM_DISPERSION(
        title = "Chromatic Dispersion",
        description = "Split a beam into Cyan, Amber, and Violet rays using a Prism.",
        rewardShards = 20
    ),
    LENS_CONVERGENCE(
        title = "Solar Convergence",
        description = "Combine 2 or more beams inside a Focus Lens to ignite a Converged Gold super-beam.",
        rewardShards = 30
    ),
    DUAL_SPLIT(
        title = "Bifurcated Path",
        description = "Fork a beam into two trajectories using a Splitter.",
        rewardShards = 20
    ),
    BRUTE_BREAKER(
        title = "Armour Shatter",
        description = "Defeat a heavily armoured Shadow Brute.",
        rewardShards = 25
    ),
    FLANK_STRIKE(
        title = "Shadow Flanker",
        description = "Strike a Shield Shade from its unprotected flank or rear.",
        rewardShards = 25
    ),
    BASTION_DEFENDER(
        title = "Forgotten Garden Cleared",
        description = "Complete Stage 5 (10-Wave Bastion Gauntlet) in Campaign.",
        rewardShards = 60
    )
}

data class WaveSpawnGroup(
    val enemyType: EnemyType,
    val count: Int,
    val intervalSeconds: Float,
    val pathIndex: Int = 0,
    val startDelaySeconds: Float = 0f
)

data class WaveDefinition(
    val waveNumber: Int,
    val title: String,
    val groups: List<WaveSpawnGroup>,
    val clearRewardLumen: Int,
    val offersUpgradeAfterClear: Boolean = false
)

enum class TutorialCondition {
    SELECT_MIRROR,
    PLACE_MIRROR_IN_BEAM,
    AIM_BEAM_ON_PATH,
    START_FIRST_WAVE,
    PLACE_PRISM_IN_BEAM,
    CONVERGE_LENS_BEAMS,
    PLACE_SPLITTER_IN_BEAM,
    CLAIM_UPGRADE
}

data class TutorialStep(
    val id: String,
    val stepIndex: Int,
    val totalSteps: Int,
    val title: String,
    val instruction: String,
    val condition: TutorialCondition,
    val targetComponent: OpticalComponentType? = null,
    val highlightWorldPos: Vec2? = null,
    val hintAngleDegrees: Int? = null
)

data class CampaignStage(
    val stageNumber: Int,
    val title: String,
    val subtitle: String,
    val teachesLabel: String,
    val objectiveSummary: String,
    val unlockedComponents: List<OpticalComponentType>,
    val startingLumen: Int,
    val baseGateHp: Int,
    val gatePosition: Vec2,
    val lightSources: List<LightSource>,
    val paths: List<List<Vec2>>,
    val obstacles: List<Obstacle>,
    val waves: List<WaveDefinition>,
    val tutorialSteps: List<TutorialStep>,
    val rewardShards: Int,
    val rewardCores: Int
)

data class GameSnapshot(
    val mode: GameMode,
    val stageNumber: Int,
    val stageTitle: String,
    val stageObjective: String,
    val difficulty: Difficulty,
    val phase: GamePhase,
    val gateHp: Int,
    val maxGateHp: Int,
    val gateHitFlash: Float,
    val lumen: Int,
    val score: Int,
    val waveNumber: Int,
    val totalWaves: Int,
    val waveTitle: String,
    val currentWaveComposition: Map<EnemyType, Int> = emptyMap(),
    val waveOffersUpgrade: Boolean = false,
    val prepTimeRemaining: Float,
    val enemiesRemainingInWave: Int,
    val unlockedComponents: List<OpticalComponentType>,
    val lightSources: List<LightSource>,
    val gatePosition: Vec2,
    val paths: List<List<Vec2>>,
    val obstacles: List<Obstacle>,
    val components: List<PlacedComponent>,
    val rays: List<LightRaySegment>,
    val enemies: List<EnemyEntity>,
    val particles: List<Particle>,
    val floatingTexts: List<FloatingText>,
    val selectedComponentId: Int?,
    val placingType: OpticalComponentType?,
    val stagedComponent: PlacedComponent?,
    val previewPosition: Vec2?,
    val isPreviewValid: Boolean,
    val previewInvalidReason: String?,
    val isDraggingComponent: Boolean,
    val activeTutorialStep: TutorialStep?,
    val tutorialDismissed: Boolean,
    val pendingUpgrades: List<UpgradeOption>,
    val chosenUpgrades: List<UpgradeOption>,
    val canUndo: Boolean,
    val canRedo: Boolean,
    val gameSpeed: Float,
    val isPaused: Boolean,
    val enemiesDefeated: Int,
    val activeConvergedLenses: Int,
    val latestDiscovery: DiscoveryId?,
    val defeatTip: String,
    val earnedShards: Int,
    val earnedCores: Int,
    val earnedStars: Int,
    val simTimeSeconds: Float
)
