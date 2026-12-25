package com.example.game.simulation

import com.example.game.model.BeamColor
import com.example.game.model.EnemyEntity
import com.example.game.model.LightRaySegment
import com.example.game.model.LightSource
import com.example.game.model.Obstacle
import com.example.game.model.OpticalComponentType
import com.example.game.model.PlacedComponent
import com.example.game.model.RunModifiers
import com.example.game.model.Vec2
import com.example.game.model.WorldConfig
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max

/**
 * Deterministic 2D optical ray propagation engine.
 *
 * Guarantees:
 * - Strict reflection physics (angle of incidence = angle of reflection) for Mirrors.
 * - Chromatic 3-way dispersion (Cyan / Amber / Violet) for Prisms.
 * - Multi-beam energy aggregation & Converged Gold super-beam emission for Focus Lenses.
 * - Balanced 2-way trajectory splitting for Splitters.
 * - Hard caps on bounce depth, total segments, and minimum intensity to prevent infinite loops.
 */
class LightSimulationEngine {

    companion object {
        const val MAX_RAY_DEPTH = 14
        const val MAX_TOTAL_SEGMENTS = 96
        const val MIN_INTENSITY = 0.14f
        const val BASE_DPS = 48f
        private const val PRISM_SPREAD_RAD = (28.0 * PI / 180.0).toFloat()
        private const val SPLITTER_SPREAD_RAD = (45.0 * PI / 180.0).toFloat()
        private const val RAY_OFFSET_EPS = 3.5f
    }

    data class SimulationResult(
        val segments: List<LightRaySegment>,
        val updatedComponents: List<PlacedComponent>,
        val hasMirrorReflection: Boolean,
        val hasPrismSplit: Boolean,
        val hasLensConvergence: Boolean,
        val hasSplitterFork: Boolean
    )

    private data class PendingRay(
        val origin: Vec2,
        val direction: Vec2,
        val color: BeamColor,
        val intensity: Float,
        val remainingRange: Float,
        val depth: Int,
        val ignoreComponentId: Int = -1,
        val isConverged: Boolean = false
    )

    private data class LensAccumulator(
        var beamCount: Int = 0,
        var totalIntensity: Float = 0f,
        var maxDepth: Int = 0,
        var hasChromatic: Boolean = false
    )

    private sealed class HitTarget {
        data class ComponentHit(
            val t: Float,
            val component: PlacedComponent,
            val surfaceNormal: Vec2
        ) : HitTarget()

        data class ObstacleHit(val t: Float) : HitTarget()
        data class ShieldHit(val t: Float, val enemy: EnemyEntity) : HitTarget()
        data class BoundaryHit(val t: Float) : HitTarget()
    }

    fun simulate(
        sources: List<LightSource>,
        components: List<PlacedComponent>,
        obstacles: List<Obstacle>,
        enemies: List<EnemyEntity>,
        modifiers: RunModifiers
    ): SimulationResult {
        val segments = ArrayList<LightRaySegment>(32)
        val queue = ArrayDeque<PendingRay>(32)
        val lensInputs = HashMap<Int, LensAccumulator>()
        val componentEnergyCount = HashMap<Int, Int>()
        val componentEnergySum = HashMap<Int, Float>()
        val componentIncomingDir = HashMap<Int, Vec2>()
        val componentOutgoingDir = HashMap<Int, Vec2>()

        var hasMirrorReflection = false
        var hasPrismSplit = false
        var hasLensConvergence = false
        var hasSplitterFork = false

        // Seed initial rays from all active light sources
        for (source in sources) {
            queue.addLast(
                PendingRay(
                    origin = source.position,
                    direction = Vec2.fromAngle(source.angleRad).normalized(),
                    color = source.color,
                    intensity = source.baseIntensity,
                    remainingRange = source.maxRange * modifiers.rangeMultiplier,
                    depth = 0
                )
            )
        }

        // Pass 1: Propagate all source, mirror, prism, and splitter rays; collect rays arriving at Focus Lenses
        fun processQueue(isLensPass: Boolean) {
            while (queue.isNotEmpty() && segments.size < MAX_TOTAL_SEGMENTS) {
                val ray = queue.removeFirst()
                if (ray.depth > MAX_RAY_DEPTH || ray.intensity < MIN_INTENSITY || ray.remainingRange <= 4f) {
                    continue
                }

                val hit = findNearestHit(
                    ray = ray,
                    components = components,
                    obstacles = obstacles,
                    enemies = enemies
                )

                val hitT = when (hit) {
                    is HitTarget.ComponentHit -> hit.t
                    is HitTarget.ObstacleHit -> hit.t
                    is HitTarget.ShieldHit -> hit.t
                    is HitTarget.BoundaryHit -> hit.t
                }.coerceAtMost(ray.remainingRange)

                val endPoint = ray.origin + ray.direction * hitT
                val effectiveDps =
                    BASE_DPS * ray.intensity * ray.color.damageMultiplier * modifiers.beamDamageMultiplier
                val beamWidth = (6f + ray.intensity * 6.5f).coerceIn(5.5f, 22f)

                segments.add(
                    LightRaySegment(
                        start = ray.origin,
                        end = endPoint,
                        direction = ray.direction,
                        color = ray.color,
                        intensity = ray.intensity,
                        damagePerSecond = effectiveDps,
                        width = beamWidth,
                        depth = ray.depth,
                        isConverged = ray.isConverged
                    )
                )

                val nextRange = ray.remainingRange - hitT
                if (nextRange <= 8f || ray.depth >= MAX_RAY_DEPTH) continue

                if (hit is HitTarget.ComponentHit && hit.t <= ray.remainingRange + 0.5f) {
                    val comp = hit.component
                    componentEnergyCount[comp.id] = (componentEnergyCount[comp.id] ?: 0) + 1
                    componentEnergySum[comp.id] = (componentEnergySum[comp.id] ?: 0f) + ray.intensity
                    if (!componentIncomingDir.containsKey(comp.id)) {
                        componentIncomingDir[comp.id] = ray.direction
                    }

                    when (comp.type) {
                        OpticalComponentType.MIRROR -> {
                            hasMirrorReflection = true
                            val reflectedDir = ray.direction.reflected(hit.surfaceNormal)
                            if (!componentOutgoingDir.containsKey(comp.id)) {
                                componentOutgoingDir[comp.id] = reflectedDir
                            }
                            val nextIntensity = ray.intensity * modifiers.mirrorRetention
                            if (nextIntensity >= MIN_INTENSITY) {
                                queue.addLast(
                                    PendingRay(
                                        origin = endPoint + reflectedDir * RAY_OFFSET_EPS,
                                        direction = reflectedDir,
                                        color = ray.color,
                                        intensity = nextIntensity,
                                        remainingRange = nextRange,
                                        depth = ray.depth + 1,
                                        ignoreComponentId = comp.id,
                                        isConverged = ray.isConverged
                                    )
                                )
                            }
                        }

                        OpticalComponentType.PRISM -> {
                            hasPrismSplit = true
                            val splitIntensity = ray.intensity * modifiers.prismSplitRetention
                            if (splitIntensity >= MIN_INTENSITY) {
                                val outAngles = listOf(
                                    Pair(comp.angleRad - PRISM_SPREAD_RAD, BeamColor.CYAN),
                                    Pair(comp.angleRad, BeamColor.AMBER),
                                    Pair(comp.angleRad + PRISM_SPREAD_RAD, BeamColor.VIOLET)
                                )
                                for ((angle, beamColor) in outAngles) {
                                    val dir = Vec2.fromAngle(angle).normalized()
                                    queue.addLast(
                                        PendingRay(
                                            origin = comp.position + dir * (comp.radius * 0.65f),
                                            direction = dir,
                                            color = beamColor,
                                            intensity = splitIntensity,
                                            remainingRange = max(nextRange, 900f * modifiers.rangeMultiplier),
                                            depth = ray.depth + 1,
                                            ignoreComponentId = comp.id,
                                            isConverged = false
                                        )
                                    )
                                }
                            }
                        }

                        OpticalComponentType.SPLITTER -> {
                            hasSplitterFork = true
                            val splitIntensity = ray.intensity * modifiers.splitterRetention
                            if (splitIntensity >= MIN_INTENSITY) {
                                val dirA = Vec2.fromAngle(comp.angleRad - SPLITTER_SPREAD_RAD).normalized()
                                val dirB = Vec2.fromAngle(comp.angleRad + SPLITTER_SPREAD_RAD).normalized()
                                for (dir in listOf(dirA, dirB)) {
                                    queue.addLast(
                                        PendingRay(
                                            origin = comp.position + dir * (comp.radius * 0.65f),
                                            direction = dir,
                                            color = ray.color,
                                            intensity = splitIntensity,
                                            remainingRange = max(nextRange, 900f * modifiers.rangeMultiplier),
                                            depth = ray.depth + 1,
                                            ignoreComponentId = comp.id,
                                            isConverged = ray.isConverged
                                        )
                                    )
                                }
                            }
                        }

                        OpticalComponentType.FOCUS_LENS -> {
                            if (!isLensPass) {
                                val acc = lensInputs.getOrPut(comp.id) { LensAccumulator() }
                                acc.beamCount += 1
                                acc.totalIntensity += ray.intensity
                                acc.maxDepth = max(acc.maxDepth, ray.depth)
                                if (ray.color != BeamColor.WHITE) acc.hasChromatic = true
                            }
                        }
                    }
                }
            }
        }

        // Run Pass 1
        processQueue(isLensPass = false)

        // Pass 2: Emit aggregated Focused beams from every energized Focus Lens
        for (comp in components) {
            if (comp.type != OpticalComponentType.FOCUS_LENS) continue
            val acc = lensInputs[comp.id] ?: continue
            if (acc.beamCount <= 0) continue

            val isTrueConvergence = acc.beamCount >= 2
            if (isTrueConvergence) {
                hasLensConvergence = true
            }

            // Single beam receives a modest 18% focal boost; 2+ beams unlock full Convergence Synergy!
            val synergyBonus = if (isTrueConvergence) {
                modifiers.lensConvergenceMultiplier + (if (acc.hasChromatic) 0.12f else 0f)
            } else {
                1.18f
            }
            val outputIntensity = (acc.totalIntensity * synergyBonus).coerceAtMost(4.5f)
            val outDir = Vec2.fromAngle(comp.angleRad).normalized()
            val outColor = if (isTrueConvergence) BeamColor.FOCUSED_GOLD else BeamColor.AMBER

            queue.addLast(
                PendingRay(
                    origin = comp.position + outDir * (comp.radius * 0.72f),
                    direction = outDir,
                    color = outColor,
                    intensity = outputIntensity,
                    remainingRange = 1350f * modifiers.rangeMultiplier,
                    depth = (acc.maxDepth + 1).coerceAtMost(MAX_RAY_DEPTH - 2),
                    ignoreComponentId = comp.id,
                    isConverged = isTrueConvergence
                )
            )
        }

        // Run Pass 2 so focused beams can bounce off mirrors or splitters downstream!
        processQueue(isLensPass = true)

        val updatedComponents = components.map { comp ->
            val count = componentEnergyCount[comp.id] ?: 0
            val sum = componentEnergySum[comp.id] ?: 0f
            val converged = comp.type == OpticalComponentType.FOCUS_LENS && count >= 2
            val outDir = componentOutgoingDir[comp.id] ?: Vec2.fromAngle(comp.angleRad)
            comp.copy(
                incomingBeamCount = count,
                incomingIntensity = sum,
                isConverged = converged,
                lastIncomingDir = componentIncomingDir[comp.id],
                lastOutgoingDir = if (count > 0) outDir else null
            )
        }

        return SimulationResult(
            segments = segments,
            updatedComponents = updatedComponents,
            hasMirrorReflection = hasMirrorReflection,
            hasPrismSplit = hasPrismSplit,
            hasLensConvergence = hasLensConvergence,
            hasSplitterFork = hasSplitterFork
        )
    }

    private fun findNearestHit(
        ray: PendingRay,
        components: List<PlacedComponent>,
        obstacles: List<Obstacle>,
        enemies: List<EnemyEntity>
    ): HitTarget {
        var nearestT = intersectWorldBoundary(ray.origin, ray.direction)
        var bestHit: HitTarget = HitTarget.BoundaryHit(nearestT)

        // 1. Check obstacles (stone pillars)
        for (obs in obstacles) {
            val t = Vec2.intersectRayCircle(ray.origin, ray.direction, obs.position, obs.radius, minT = 2f)
            if (t != null && t < nearestT) {
                nearestT = t
                bestHit = HitTarget.ObstacleHit(t)
            }
        }

        // 2. Check Shield Shade directional shields (frontal rays get absorbed/blocked by the shield!)
        for (enemy in enemies) {
            if (enemy.isDead || !enemy.type.hasFrontShield) continue
            val t = Vec2.intersectRayCircle(
                ray.origin,
                ray.direction,
                enemy.position,
                enemy.type.radius + 5f,
                minT = 2f
            )
            if (t != null && t < nearestT) {
                // If ray travels roughly opposite to enemy's forward facing direction, it strikes the front shield
                val facingDot = ray.direction.dot(enemy.velocityDir)
                if (facingDot < -0.30f) {
                    nearestT = t
                    bestHit = HitTarget.ShieldHit(t, enemy)
                }
            }
        }

        // 3. Check optical components
        for (comp in components) {
            if (comp.id == ray.ignoreComponentId) continue
            when (comp.type) {
                OpticalComponentType.MIRROR -> {
                    // Mirror reflective blade runs perpendicular to angleRad (so angleRad is the mirror's aiming normal!)
                    val normal = Vec2.fromAngle(comp.angleRad).normalized()
                    val tangent = Vec2(-normal.y, normal.x)
                    val a = comp.position - tangent * WorldConfig.MIRROR_HALF_LENGTH
                    val b = comp.position + tangent * WorldConfig.MIRROR_HALF_LENGTH
                    val t = Vec2.intersectRaySegment(ray.origin, ray.direction, a, b, minT = 2f)
                    if (t != null && t < nearestT) {
                        // Flip normal toward incoming ray so both sides of the crystal mirror reflect predictably
                        val effectiveNormal = if (ray.direction.dot(normal) > 0f) -normal else normal
                        nearestT = t
                        bestHit = HitTarget.ComponentHit(t, comp, effectiveNormal)
                    }
                }

                OpticalComponentType.PRISM,
                OpticalComponentType.FOCUS_LENS,
                OpticalComponentType.SPLITTER -> {
                    val t = Vec2.intersectRayCircle(
                        ray.origin,
                        ray.direction,
                        comp.position,
                        comp.radius * 0.85f,
                        minT = 2f
                    )
                    if (t != null && t < nearestT) {
                        val hitPos = ray.origin + ray.direction * t
                        val normal = (hitPos - comp.position).normalized()
                        nearestT = t
                        bestHit = HitTarget.ComponentHit(t, comp, normal)
                    }
                }
            }
        }

        return bestHit
    }

    private fun intersectWorldBoundary(origin: Vec2, dir: Vec2): Float {
        var bestT = Float.MAX_VALUE
        if (abs(dir.x) > 1e-5f) {
            val tLeft = (0f - origin.x) / dir.x
            if (tLeft > 1f && tLeft < bestT) bestT = tLeft
            val tRight = (WorldConfig.WIDTH - origin.x) / dir.x
            if (tRight > 1f && tRight < bestT) bestT = tRight
        }
        if (abs(dir.y) > 1e-5f) {
            val tTop = (0f - origin.y) / dir.y
            if (tTop > 1f && tTop < bestT) bestT = tTop
            val tBottom = (WorldConfig.HEIGHT - origin.y) / dir.y
            if (tBottom > 1f && tBottom < bestT) bestT = tBottom
        }
        return if (bestT == Float.MAX_VALUE) 1600f else bestT
    }
}
