package com.example.game.simulation

import com.example.game.model.BeamColor
import com.example.game.model.Difficulty
import com.example.game.model.EnemyEntity
import com.example.game.model.EnemyType
import com.example.game.model.FloatingText
import com.example.game.model.LightRaySegment
import com.example.game.model.Particle
import com.example.game.model.ParticleKind
import com.example.game.model.RunModifiers
import com.example.game.model.UpgradeEffectId
import com.example.game.model.UpgradeOption
import com.example.game.model.UpgradeRarity
import com.example.game.model.Vec2
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin enemy movement, beam-damage resolution, wave spawner, and randomized upgrade deck.
 */
class CombatAndWaveEngine(private val random: Random = Random.Default) {

    data class ScheduledSpawn(
        val spawnAtTime: Float,
        val enemyType: EnemyType,
        val pathIndex: Int
    )

    data class CombatStepResult(
        val enemies: List<EnemyEntity>,
        val gateDamageDealt: Int,
        val lumenEarned: Int,
        val scoreEarned: Int,
        val killedCount: Int,
        val bruteKilled: Boolean,
        val flankHitOccurred: Boolean,
        val hitEvents: Int,
        val shieldBlockEvents: Int,
        val newParticles: List<Particle>,
        val newFloatingTexts: List<FloatingText>,
        val lastBreacherType: EnemyType?
    )

    private var nextFloatingTextId = 1

    fun buildWaveSchedule(
        wave: com.example.game.model.WaveDefinition,
        difficulty: Difficulty
    ): MutableList<ScheduledSpawn> {
        val schedule = mutableListOf<ScheduledSpawn>()
        for (group in wave.groups) {
            val scaledInterval = (group.intervalSeconds / difficulty.spawnRateMultiplier).coerceAtLeast(0.32f)
            for (i in 0 until group.count) {
                schedule.add(
                    ScheduledSpawn(
                        spawnAtTime = group.startDelaySeconds + i * scaledInterval,
                        enemyType = group.enemyType,
                        pathIndex = group.pathIndex
                    )
                )
            }
        }
        schedule.sortBy { it.spawnAtTime }
        return schedule
    }

    fun createEnemy(
        id: Int,
        type: EnemyType,
        pathIndex: Int,
        paths: List<List<Vec2>>,
        waveNumber: Int,
        difficulty: Difficulty,
        isEndless: Boolean
    ): EnemyEntity {
        val safePathIndex = pathIndex.coerceIn(0, (paths.size - 1).coerceAtLeast(0))
        val path = paths[safePathIndex]
        val start = path.first()
        val next = path.getOrElse(1) { start + Vec2(0f, 1f) }
        val initialDir = (next - start).normalized()

        val waveHpScale = if (isEndless) {
            1f + (waveNumber - 1) * 0.11f
        } else {
            1f + (waveNumber - 1) * 0.055f
        }
        val waveSpeedScale = 1f + ((waveNumber - 1) * 0.012f).coerceAtMost(0.22f)

        val hp = type.baseHp * waveHpScale * difficulty.hpMultiplier
        val speed = type.baseSpeed * waveSpeedScale * difficulty.speedMultiplier

        return EnemyEntity(
            id = id,
            type = type,
            pathIndex = safePathIndex,
            waypointIndex = 1,
            position = start,
            velocityDir = initialDir,
            hp = hp,
            maxHp = hp,
            speed = speed,
            rewardLumen = type.rewardLumen,
            gateDamage = type.gateDamage
        )
    }

    fun stepCombat(
        dt: Float,
        enemies: List<EnemyEntity>,
        rays: List<LightRaySegment>,
        paths: List<List<Vec2>>,
        modifiers: RunModifiers
    ): CombatStepResult {
        val updated = ArrayList<EnemyEntity>(enemies.size)
        val newParticles = ArrayList<Particle>(12)
        val newTexts = ArrayList<FloatingText>(4)

        var gateDamage = 0
        var lumenEarned = 0
        var scoreEarned = 0
        var killedCount = 0
        var bruteKilled = false
        var flankHitOccurred = false
        var hitEvents = 0
        var shieldBlockEvents = 0
        var lastBreacherType: EnemyType? = null

        for (enemy in enemies) {
            if (enemy.isDead) {
                val nextProgress = enemy.deathProgress + dt * 2.6f
                if (nextProgress < 1f) {
                    updated.add(enemy.copy(deathProgress = nextProgress))
                }
                continue
            }

            // 1. Move along path
            val path = paths.getOrElse(enemy.pathIndex) { paths.first() }
            var pos = enemy.position
            var wpIndex = enemy.waypointIndex
            var dir = enemy.velocityDir
            var remainingMove = enemy.speed * dt
            var reachedGate = false

            while (remainingMove > 0f && wpIndex < path.size) {
                val target = path[wpIndex]
                val toTarget = target - pos
                val dist = toTarget.length()
                if (dist <= remainingMove) {
                    pos = target
                    remainingMove -= dist
                    wpIndex++
                } else {
                    dir = toTarget / dist
                    pos = pos + dir * remainingMove
                    remainingMove = 0f
                }
            }

            if (wpIndex >= path.size) {
                reachedGate = true
            }

            if (reachedGate) {
                gateDamage += enemy.gateDamage
                lastBreacherType = enemy.type
                spawnBurst(
                    out = newParticles,
                    origin = pos,
                    kind = ParticleKind.GATE_IMPACT,
                    color = BeamColor.AMBER,
                    count = 10,
                    speedMin = 45f,
                    speedMax = 155f
                )
                continue
            }

            // 2. Evaluate damage from all active light rays intersecting this enemy
            var totalDamage = 0f
            var hitByAnyRay = false
            var shieldBlocked = false
            var armorDeflected = false
            var highestRayIntensity = 0f
            var hitColor = BeamColor.WHITE

            for (ray in rays) {
                val hitRadius = enemy.type.radius + ray.width * 0.55f
                val distToBeam = Vec2.distancePointToSegment(pos, ray.start, ray.end)
                if (distToBeam <= hitRadius) {
                    var rayDmg = ray.damagePerSecond * dt

                    // Shield Shade directional check
                    if (enemy.type.hasFrontShield) {
                        val facingDot = ray.direction.dot(dir)
                        if (facingDot < -0.35f) {
                            // Frontal hit partially blocked by violet shield
                            rayDmg *= 0.30f
                            shieldBlocked = true
                            shieldBlockEvents++
                        } else {
                            // Flank or rear strike!
                            rayDmg *= 1.45f
                            flankHitOccurred = true
                        }
                    }

                    // Shadow Brute armour threshold check
                    if (enemy.type.armorThreshold > 0f) {
                        val effectiveIntensity = ray.intensity + ray.color.armorPierceBonus
                        if (effectiveIntensity < enemy.type.armorThreshold) {
                            rayDmg *= 0.42f
                            armorDeflected = true
                        } else if (ray.isConverged) {
                            // Converged Focus Lens beam melts Brute armour!
                            rayDmg *= 1.40f
                        }
                    }

                    // Critical refraction roll (scaled smoothly per tick)
                    if (random.nextFloat() < modifiers.critChance * dt * 4f) {
                        rayDmg *= modifiers.critMultiplier
                    }

                    totalDamage += rayDmg
                    hitByAnyRay = true
                    if (ray.intensity > highestRayIntensity) {
                        highestRayIntensity = ray.intensity
                        hitColor = ray.color
                    }
                }
            }

            val nextHp = enemy.hp - totalDamage
            val nextHitFlash = if (hitByAnyRay && !shieldBlocked) 1f else (enemy.hitFlash - dt * 4f).coerceAtLeast(0f)
            val nextShieldFlash = if (shieldBlocked) 1f else (enemy.shieldBlockFlash - dt * 4f).coerceAtLeast(0f)
            val nextArmorFlash = if (armorDeflected) 1f else (enemy.armorDeflectFlash - dt * 4f).coerceAtLeast(0f)
            val nextBurn = if (hitByAnyRay) highestRayIntensity.coerceIn(0.2f, 2f) else (enemy.burnIntensity - dt * 3f).coerceAtLeast(0f)

            if (hitByAnyRay) {
                hitEvents++
                if (random.nextFloat() < dt * 7f) {
                    newParticles.add(
                        Particle(
                            position = pos + Vec2((random.nextFloat() - 0.5f) * 20f, (random.nextFloat() - 0.5f) * 20f),
                            velocity = Vec2((random.nextFloat() - 0.5f) * 70f, -35f - random.nextFloat() * 45f),
                            kind = if (shieldBlocked) ParticleKind.SHIELD_BLOCK else ParticleKind.SPARK,
                            beamColor = hitColor,
                            radius = if (shieldBlocked) 4.5f else 3.5f,
                            life = 0.35f,
                            maxLife = 0.35f
                        )
                    )
                }
            }

            if (nextHp <= 0f) {
                killedCount++
                if (enemy.type == EnemyType.SHADOW_BRUTE) bruteKilled = true
                val bounty = (enemy.rewardLumen * modifiers.lumenBountyMultiplier).toInt().coerceAtLeast(1)
                lumenEarned += bounty
                scoreEarned += enemy.rewardLumen * 15

                spawnBurst(
                    out = newParticles,
                    origin = pos,
                    kind = ParticleKind.SHADOW_DISSOLVE,
                    color = hitColor,
                    count = if (enemy.type == EnemyType.SHADOW_BRUTE) 14 else 9,
                    speedMin = 35f,
                    speedMax = 140f
                )
                newTexts.add(
                    FloatingText(
                        id = nextFloatingTextId++,
                        position = pos + Vec2(0f, -18f),
                        text = "+$bounty",
                        isAccent = true,
                        life = 0.85f,
                        maxLife = 0.85f
                    )
                )
                updated.add(
                    enemy.copy(
                        position = pos,
                        waypointIndex = wpIndex,
                        velocityDir = dir,
                        hp = 0f,
                        isDead = true,
                        deathProgress = 0.01f
                    )
                )
            } else {
                updated.add(
                    enemy.copy(
                        position = pos,
                        waypointIndex = wpIndex,
                        velocityDir = dir,
                        hp = nextHp,
                        hitFlash = nextHitFlash,
                        shieldBlockFlash = nextShieldFlash,
                        armorDeflectFlash = nextArmorFlash,
                        burnIntensity = nextBurn
                    )
                )
            }
        }

        return CombatStepResult(
            enemies = updated,
            gateDamageDealt = gateDamage,
            lumenEarned = lumenEarned,
            scoreEarned = scoreEarned,
            killedCount = killedCount,
            bruteKilled = bruteKilled,
            flankHitOccurred = flankHitOccurred,
            hitEvents = hitEvents,
            shieldBlockEvents = shieldBlockEvents,
            newParticles = newParticles,
            newFloatingTexts = newTexts,
            lastBreacherType = lastBreacherType
        )
    }

    fun generateUpgradeChoices(): List<UpgradeOption> {
        val allOptions = listOf(
            UpgradeOption(
                id = UpgradeEffectId.OVERCLOCKED_PHOTONS,
                title = "Overclocked Photons",
                benefitText = "+24% damage across all light beams",
                tradeoffText = "-10% maximum beam travel range",
                rarity = UpgradeRarity.COMMON
            ),
            UpgradeOption(
                id = UpgradeEffectId.SILVERED_PRECISION,
                title = "Silvered Precision",
                benefitText = "Mirrors retain 100% intensity per bounce & +12% beam range",
                tradeoffText = "No direct base damage increase",
                rarity = UpgradeRarity.COMMON
            ),
            UpgradeOption(
                id = UpgradeEffectId.BASTION_AEGIS,
                title = "Bastion Aegis",
                benefitText = "Restore +30 Gate HP & increase Max Gate HP by +20",
                tradeoffText = "Forgoes offensive optical power this wave",
                rarity = UpgradeRarity.COMMON
            ),
            UpgradeOption(
                id = UpgradeEffectId.PRISM_HARMONICS,
                title = "Prism Harmonics",
                benefitText = "+18% Prism split beam intensity for all 3 colours",
                tradeoffText = "Mirrors lose 4% more energy on long chains",
                rarity = UpgradeRarity.RARE
            ),
            UpgradeOption(
                id = UpgradeEffectId.LUMEN_HARVEST,
                title = "Lumen Harvest",
                benefitText = "+30% Lumen from defeated shadows & immediate +45 Lumen",
                tradeoffText = "Delays direct beam power scaling",
                rarity = UpgradeRarity.RARE
            ),
            UpgradeOption(
                id = UpgradeEffectId.DUAL_PHASE_SPLITTERS,
                title = "Dual-Phase Optics",
                benefitText = "+16% Splitter output intensity & 15% cheaper optical placement",
                tradeoffText = "Focus Lens bonus reduced by 8%",
                rarity = UpgradeRarity.RARE
            ),
            UpgradeOption(
                id = UpgradeEffectId.LONG_REACH_OPTICS,
                title = "Astral Collimation",
                benefitText = "+35% beam range & +14% overall beam damage",
                tradeoffText = "Lumen bounties reduced by 8%",
                rarity = UpgradeRarity.EPIC
            ),
            UpgradeOption(
                id = UpgradeEffectId.CRITICAL_REFRACTION,
                title = "Critical Refraction",
                benefitText = "+22% chance for beams to sear shadows for 2.0× critical damage",
                tradeoffText = "Base continuous damage reduced by 6%",
                rarity = UpgradeRarity.EPIC
            ),
            UpgradeOption(
                id = UpgradeEffectId.SOLAR_CONVERGENCE,
                title = "Solar Convergence",
                benefitText = "+40% Focus Lens convergence intensity & +18% beam damage",
                tradeoffText = "Prism split intensity reduced by 6%",
                rarity = UpgradeRarity.LEGENDARY
            )
        )

        // Weighted pick of 3 unique upgrades
        val pool = allOptions.toMutableList()
        val chosen = mutableListOf<UpgradeOption>()
        repeat(3) {
            if (pool.isEmpty()) return@repeat
            val weights = pool.map {
                when (it.rarity) {
                    UpgradeRarity.COMMON -> 40
                    UpgradeRarity.RARE -> 32
                    UpgradeRarity.EPIC -> 18
                    UpgradeRarity.LEGENDARY -> 10
                }
            }
            val totalWeight = weights.sum()
            var roll = random.nextInt(totalWeight)
            var pickedIndex = 0
            for (i in pool.indices) {
                roll -= weights[i]
                if (roll < 0) {
                    pickedIndex = i
                    break
                }
            }
            chosen.add(pool.removeAt(pickedIndex))
        }
        return chosen
    }

    fun applyUpgrade(current: RunModifiers, effectId: UpgradeEffectId): RunModifiers = when (effectId) {
        UpgradeEffectId.OVERCLOCKED_PHOTONS -> current.copy(
            beamDamageMultiplier = current.beamDamageMultiplier * 1.24f,
            rangeMultiplier = (current.rangeMultiplier * 0.90f).coerceAtLeast(0.75f)
        )
        UpgradeEffectId.SILVERED_PRECISION -> current.copy(
            mirrorRetention = 1.0f,
            rangeMultiplier = current.rangeMultiplier * 1.12f
        )
        UpgradeEffectId.BASTION_AEGIS -> current
        UpgradeEffectId.PRISM_HARMONICS -> current.copy(
            prismSplitRetention = (current.prismSplitRetention + 0.14f).coerceAtMost(0.95f),
            mirrorRetention = (current.mirrorRetention - 0.04f).coerceAtLeast(0.84f)
        )
        UpgradeEffectId.LUMEN_HARVEST -> current.copy(
            lumenBountyMultiplier = current.lumenBountyMultiplier * 1.30f
        )
        UpgradeEffectId.DUAL_PHASE_SPLITTERS -> current.copy(
            splitterRetention = (current.splitterRetention + 0.14f).coerceAtMost(0.96f),
            componentCostDiscount = (current.componentCostDiscount + 0.15f).coerceAtMost(0.45f),
            lensConvergenceMultiplier = (current.lensConvergenceMultiplier - 0.08f).coerceAtLeast(1.15f)
        )
        UpgradeEffectId.LONG_REACH_OPTICS -> current.copy(
            rangeMultiplier = current.rangeMultiplier * 1.35f,
            beamDamageMultiplier = current.beamDamageMultiplier * 1.14f,
            lumenBountyMultiplier = (current.lumenBountyMultiplier * 0.92f).coerceAtLeast(0.75f)
        )
        UpgradeEffectId.CRITICAL_REFRACTION -> current.copy(
            critChance = (current.critChance + 0.22f).coerceAtMost(0.65f),
            critMultiplier = 2.0f,
            beamDamageMultiplier = current.beamDamageMultiplier * 0.94f
        )
        UpgradeEffectId.SOLAR_CONVERGENCE -> current.copy(
            lensConvergenceMultiplier = current.lensConvergenceMultiplier + 0.40f,
            beamDamageMultiplier = current.beamDamageMultiplier * 1.18f,
            prismSplitRetention = (current.prismSplitRetention - 0.05f).coerceAtLeast(0.45f)
        )
    }

    private fun spawnBurst(
        out: MutableList<Particle>,
        origin: Vec2,
        kind: ParticleKind,
        color: BeamColor,
        count: Int,
        speedMin: Float,
        speedMax: Float
    ) {
        for (i in 0 until count) {
            val angle = random.nextFloat() * (2f * PI.toFloat())
            val speed = speedMin + random.nextFloat() * (speedMax - speedMin)
            val life = 0.35f + random.nextFloat() * 0.35f
            out.add(
                Particle(
                    position = origin,
                    velocity = Vec2(cos(angle) * speed, sin(angle) * speed),
                    kind = kind,
                    beamColor = color,
                    radius = 3.2f + random.nextFloat() * 3.5f,
                    life = life,
                    maxLife = life
                )
            )
        }
    }
}
