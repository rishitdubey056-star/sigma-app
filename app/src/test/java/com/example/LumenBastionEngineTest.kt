package com.example

import com.example.game.model.BeamColor
import com.example.game.model.Difficulty
import com.example.game.model.GameMode
import com.example.game.model.GamePhase
import com.example.game.model.LightSource
import com.example.game.model.OpticalComponentType
import com.example.game.model.PlacedComponent
import com.example.game.model.RunModifiers
import com.example.game.model.TutorialCondition
import com.example.game.model.Vec2
import com.example.game.model.WorldConfig
import com.example.game.simulation.GameEngine
import com.example.game.simulation.LightSimulationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class LumenBastionEngineTest {

    private fun deg(d: Float): Float = (d * PI / 180.0).toFloat()

    @Test
    fun `mirror reflects incoming ray by exact law of reflection`() {
        val sim = LightSimulationEngine()
        val source = LightSource("s1", Vec2(100f, 400f), deg(0f))
        val mirror = PlacedComponent(
            id = 1,
            type = OpticalComponentType.MIRROR,
            position = Vec2(400f, 400f),
            angleRad = deg(135f)
        )
        val result = sim.simulate(listOf(source), listOf(mirror), emptyList(), emptyList(), RunModifiers())

        assertTrue("Expected reflection to occur", result.hasMirrorReflection)
        assertEquals(2, result.segments.size)
        val reflected = result.segments[1]
        assertEquals(0f, reflected.direction.x, 0.05f)
        assertEquals(1f, reflected.direction.y, 0.05f)
    }

    @Test
    fun `prism splits white beam into cyan amber and violet rays`() {
        val sim = LightSimulationEngine()
        val source = LightSource("s1", Vec2(100f, 450f), deg(0f))
        val prism = PlacedComponent(1, OpticalComponentType.PRISM, Vec2(450f, 450f), deg(0f))

        val result = sim.simulate(listOf(source), listOf(prism), emptyList(), emptyList(), RunModifiers())

        assertTrue(result.hasPrismSplit)
        assertEquals(4, result.segments.size)
        val outColors = result.segments.drop(1).map { it.color }.toSet()
        assertEquals(setOf(BeamColor.CYAN, BeamColor.AMBER, BeamColor.VIOLET), outColors)
    }

    @Test
    fun `focus lens combines two incoming beams into converged gold super beam`() {
        val sim = LightSimulationEngine()
        val srcNorth = LightSource("sn", Vec2(550f, 75f), deg(90f), baseIntensity = 1.0f)
        val srcSouth = LightSource("ss", Vec2(550f, 825f), deg(270f), baseIntensity = 1.0f)
        val lens = PlacedComponent(1, OpticalComponentType.FOCUS_LENS, Vec2(550f, 450f), deg(0f))

        val result = sim.simulate(listOf(srcNorth, srcSouth), listOf(lens), emptyList(), emptyList(), RunModifiers())

        assertTrue("Expected 2-beam lens convergence", result.hasLensConvergence)
        val convergedBeam = result.segments.firstOrNull { it.isConverged }
        assertNotNull(convergedBeam)
        assertEquals(BeamColor.FOCUSED_GOLD, convergedBeam!!.color)
        assertTrue("Converged beam intensity should exceed 2.5", convergedBeam.intensity > 2.5f)
    }

    @Test
    fun `splitter divides incoming beam into two balanced trajectories`() {
        val sim = LightSimulationEngine()
        val src = LightSource("s1", Vec2(100f, 450f), deg(0f))
        val splitter = PlacedComponent(1, OpticalComponentType.SPLITTER, Vec2(450f, 450f), deg(0f))

        val result = sim.simulate(listOf(src), listOf(splitter), emptyList(), emptyList(), RunModifiers())

        assertTrue(result.hasSplitterFork)
        assertEquals(3, result.segments.size)
    }

    @Test
    fun `facing mirrors never cause infinite reflection loop`() {
        val sim = LightSimulationEngine()
        val src = LightSource("s1", Vec2(600f, 450f), deg(0f), maxRange = 50000f)
        val mRight = PlacedComponent(1, OpticalComponentType.MIRROR, Vec2(900f, 450f), deg(180f))
        val mLeft = PlacedComponent(2, OpticalComponentType.MIRROR, Vec2(300f, 450f), deg(0f))

        val result = sim.simulate(
            listOf(src),
            listOf(mRight, mLeft),
            emptyList(),
            emptyList(),
            RunModifiers(mirrorRetention = 1.0f, rangeMultiplier = 5.0f)
        )

        assertTrue(result.segments.size <= LightSimulationEngine.MAX_TOTAL_SEGMENTS)
        assertTrue(result.segments.all { it.depth <= LightSimulationEngine.MAX_RAY_DEPTH })
    }

    @Test
    fun `landscape direct placement, direct-aim mirror solver, undo redo, and tutorial progression work`() {
        val engine = GameEngine()
        val initial = engine.startSession(GameMode.CAMPAIGN, stageNumber = 1, difficulty = Difficulty.NORMAL, showTutorial = true)

        assertEquals(TutorialCondition.PLACE_MIRROR_IN_BEAM, initial.activeTutorialStep?.condition)

        // Outside playable 16x9 grid fails validation
        assertFalse(engine.validatePlacement(Vec2(15f, 15f), -1).first)

        // Directly on Stage 1 straight road (450, 450) fails validation
        assertFalse(engine.validatePlacement(Vec2(450f, 450f), -1).first)

        // 1-tap direct placement onto highlighted socket (450, 250) inside North emitter beam
        val placed = engine.placeAtGridImmediate(OpticalComponentType.MIRROR, Vec2(442f, 258f))
        assertEquals(1, placed.components.size)
        assertEquals(WorldConfig.cellCenter(4, 2), placed.components.first().position)
        assertEquals(initial.lumen - OpticalComponentType.MIRROR.cost, placed.lumen)
        assertTrue(placed.canUndo)

        // Direct-Aim solver: point the mirror directly at the road target (1050, 450)!
        val mirrorId = placed.components.first().id
        val aimed = engine.aimComponentToward(mirrorId, Vec2(1050f, 450f), applyMagneticSnap = false)
        assertTrue(aimed.rays.size >= 2)
        val reflectedDir = aimed.rays[1].direction
        val expectedDir = (Vec2(1050f, 450f) - WorldConfig.cellCenter(4, 2)).normalized()
        assertEquals(expectedDir.x, reflectedDir.x, 0.04f)
        assertEquals(expectedDir.y, reflectedDir.y, 0.04f)
        assertEquals(TutorialCondition.START_FIRST_WAVE, aimed.activeTutorialStep?.condition)

        // Undo & Redo
        val undone = engine.undo()
        assertEquals(0, undone.components.size)
        assertEquals(initial.lumen, undone.lumen)
        val redone = engine.redo()
        assertEquals(1, redone.components.size)
    }

    @Test
    fun `full landscape combat damages enemies, advances wave, offers upgrades, and handles defeat`() {
        val engine = GameEngine()
        engine.startSession(GameMode.CAMPAIGN, stageNumber = 1, difficulty = Difficulty.EASY, showTutorial = false)

        // Place mirror at (450, 250) and direct-aim straight along the East road (1150, 450)
        val placed = engine.placeAtGridImmediate(OpticalComponentType.MIRROR, WorldConfig.cellCenter(4, 2))
        engine.aimComponentToward(placed.components.first().id, Vec2(1150f, 450f), applyMagneticSnap = false)

        engine.startWaveNow()
        var snap = engine.snapshot()
        var steps = 0
        while (snap.phase == GamePhase.COMBAT && steps < 2800) {
            snap = engine.step(0.03f)
            steps++
        }

        assertTrue("Expected enemies to take damage or be defeated", snap.enemiesDefeated > 0 || snap.gateHp < snap.maxGateHp)

        if (snap.phase == GamePhase.UPGRADE_CHOICE) {
            assertEquals(3, snap.pendingUpgrades.size)
            val afterUpgrade = engine.selectUpgrade(snap.pendingUpgrades.first())
            assertEquals(GamePhase.PREP, afterUpgrade.phase)
            assertEquals(2, afterUpgrade.waveNumber)
        }

        // Verify Defeat condition when undefended on Stage 6 Hard (twin lanes with Brutes & Runners)
        val undefended = GameEngine()
        undefended.startSession(GameMode.CAMPAIGN, stageNumber = 6, difficulty = Difficulty.HARD, showTutorial = false)
        undefended.startWaveNow()
        var dSnap = undefended.snapshot()
        var guard = 0
        while (dSnap.phase != GamePhase.DEFEAT && guard < 6000) {
            if (dSnap.phase == GamePhase.PREP) undefended.startWaveNow()
            if (dSnap.phase == GamePhase.UPGRADE_CHOICE) undefended.selectUpgrade(dSnap.pendingUpgrades.first())
            dSnap = undefended.step(0.04f)
            guard++
        }
        assertEquals(
            "Expected DEFEAT undefended: gateHp=${dSnap.gateHp}/${dSnap.maxGateHp} wave=${dSnap.waveNumber} killed=${dSnap.enemiesDefeated} rays=${dSnap.rays.size}",
            GamePhase.DEFEAT,
            dSnap.phase
        )
        assertEquals(0, dSnap.gateHp)
    }

    @Test
    fun `drag preview stages before confirming, aims live beam via handle, cancels cleanly, and blocks invalid drops`() {
        val engine = GameEngine()
        val initial = engine.startSession(GameMode.CAMPAIGN, stageNumber = 1, difficulty = Difficulty.NORMAL, showTutorial = true)

        // Start dragging Mirror from rail to valid tile (450, 250) inside North emitter beam
        engine.updateDragPlacementPreview(OpticalComponentType.MIRROR, Vec2(452f, 246f), isDragging = true)
        val staged = engine.finishDockDrag(Vec2(452f, 246f))

        // Must NOT deduct Lumen or commit into placed components yet
        assertEquals(0, staged.components.size)
        assertEquals(initial.lumen, staged.lumen)
        assertNotNull(staged.stagedComponent)
        assertTrue(staged.isPreviewValid)
        assertFalse(staged.isDraggingComponent)
        assertEquals(WorldConfig.cellCenter(4, 2), staged.stagedComponent?.position)
        assertTrue("Staged mirror should be lit live by beam", staged.stagedComponent!!.incomingBeamCount > 0)

        // Aim the staged preview via the dedicated rotation handle (componentId = null) toward the road target
        val aimedPreview = engine.aimComponentToward(null, Vec2(1050f, 450f), applyMagneticSnap = false)
        assertEquals(0, aimedPreview.components.size)
        assertEquals(initial.lumen, aimedPreview.lumen)
        assertTrue("Reflected preview ray should simulate live", aimedPreview.rays.size >= 2)
        val previewDir = aimedPreview.rays[1].direction
        val expectedDir = (Vec2(1050f, 450f) - WorldConfig.cellCenter(4, 2)).normalized()
        assertEquals(expectedDir.x, previewDir.x, 0.04f)
        assertEquals(expectedDir.y, previewDir.y, 0.04f)

        // Dragging onto the straight road marks preview invalid and confirm must refuse to spend Lumen
        val invalidDrop = engine.finishDockDrag(Vec2(450f, 450f))
        assertFalse(invalidDrop.isPreviewValid)
        assertNotNull(invalidDrop.previewInvalidReason)
        val refusedConfirm = engine.confirmStagedPlacement()
        assertEquals(0, refusedConfirm.components.size)
        assertEquals(initial.lumen, refusedConfirm.lumen)

        // Move back to valid tile, re-aim, and confirm
        engine.finishDockDrag(Vec2(450f, 250f))
        engine.aimComponentToward(null, Vec2(1050f, 450f), applyMagneticSnap = false)
        val confirmed = engine.confirmStagedPlacement()
        assertEquals(1, confirmed.components.size)
        assertEquals(initial.lumen - OpticalComponentType.MIRROR.cost, confirmed.lumen)
        assertEquals(confirmed.components.first().id, confirmed.selectedComponentId)
        assertEquals(null, confirmed.stagedComponent)

        // Dropping outside playable grid cancels cleanly with zero Lumen spent
        val afterConfirmLumen = confirmed.lumen
        engine.updateDragPlacementPreview(OpticalComponentType.MIRROR, Vec2(550f, 250f), isDragging = true)
        val cancelledOutside = engine.finishDockDrag(Vec2(-100f, 250f))
        assertEquals(null, cancelledOutside.placingType)
        assertEquals(null, cancelledOutside.stagedComponent)
        assertEquals(afterConfirmLumen, cancelledOutside.lumen)

        // Explicit cancel discards valid preview without spending Lumen
        engine.updateDragPlacementPreview(OpticalComponentType.MIRROR, Vec2(550f, 250f), isDragging = false)
        val cancelled = engine.cancelPlacement()
        assertEquals(null, cancelled.stagedComponent)
        assertEquals(afterConfirmLumen, cancelled.lumen)
    }

    @Test
    fun `endless sanctum has 3 aligned emitters, valid fusion sockets, rotating waves, and surge pacing`() {
        val engine = GameEngine()
        val start = engine.startSession(GameMode.ENDLESS, stageNumber = 0, difficulty = Difficulty.NORMAL, showTutorial = false)

        assertEquals(3, start.lightSources.size)
        assertTrue("Endless should unlock all optical components", start.unlockedComponents.size == OpticalComponentType.entries.size)
        assertTrue("West/North intersection (5,4) must be valid", engine.validatePlacement(WorldConfig.cellCenter(5, 4), -1).first)
        assertTrue("West/South intersection (9,4) must be valid", engine.validatePlacement(WorldConfig.cellCenter(9, 4), -1).first)

        // Placing a Focus Lens at (5,4) fuses West + North beams immediately!
        val fused = engine.placeAtGridImmediate(OpticalComponentType.FOCUS_LENS, WorldConfig.cellCenter(5, 4))
        assertTrue("Focus Lens at (5,4) should converge 2 beams", fused.components.first().isConverged)
        assertTrue("Wave 1 should populate enemy composition", fused.currentWaveComposition.isNotEmpty())

        // Verify dynamic wave archetypes, surge waves, and upgrade cadence
        val w1 = com.example.game.simulation.CampaignDefinitions.generateEndlessWave(1)
        val w2 = com.example.game.simulation.CampaignDefinitions.generateEndlessWave(2)
        val w3 = com.example.game.simulation.CampaignDefinitions.generateEndlessWave(3)
        val w5 = com.example.game.simulation.CampaignDefinitions.generateEndlessWave(5)

        assertTrue("Wave 2 should offer upgrade", w2.offersUpgradeAfterClear)
        assertTrue("Wave 5 surge should offer upgrade", w5.offersUpgradeAfterClear)
        assertEquals("Eclipse Surge", w5.title)
        assertTrue("Surge wave bonus Lumen should exceed normal waves", w5.clearRewardLumen > w3.clearRewardLumen)
        assertTrue("Wave titles should vary dynamically", setOf(w1.title, w2.title, w3.title, w5.title).size == 4)
    }

    @Test
    fun `campaign has 12 valid progressive stages and single mirror clears Stage 1 Wave 1 cleanly`() {
        val stages = com.example.game.simulation.CampaignDefinitions.stages
        assertEquals(12, stages.size)
        assertEquals(12, com.example.game.simulation.CampaignDefinitions.TOTAL_CAMPAIGN_STAGES)
        stages.forEachIndexed { idx, stage ->
            assertEquals(idx + 1, stage.stageNumber)
            assertTrue("Stage ${stage.stageNumber} must have emitters", stage.lightSources.isNotEmpty())
            assertTrue("Stage ${stage.stageNumber} must have paths", stage.paths.isNotEmpty())
            assertTrue("Stage ${stage.stageNumber} must have waves", stage.waves.isNotEmpty())
            assertTrue("Stage ${stage.stageNumber} should grant generous Lumen", stage.startingLumen >= 90)
        }

        // Single aimed mirror on Stage 1 clears Wave 1 with zero Gate damage
        val engine = GameEngine()
        engine.startSession(GameMode.CAMPAIGN, stageNumber = 1, difficulty = Difficulty.NORMAL, showTutorial = false)
        val placed = engine.placeAtGridImmediate(OpticalComponentType.MIRROR, WorldConfig.cellCenter(4, 2))
        engine.aimComponentToward(placed.components.first().id, Vec2(1050f, 450f), applyMagneticSnap = false)
        engine.startWaveNow()
        var snap = engine.snapshot()
        var guard = 0
        while (snap.phase == GamePhase.COMBAT && guard < 1800) {
            snap = engine.step(0.03f)
            guard++
        }
        assertTrue("Single mirror should survive Wave 1 unscathed", snap.gateHp == snap.maxGateHp)
        assertTrue("Expected Wave 1 runners defeated", snap.enemiesDefeated >= 4)
    }
}
