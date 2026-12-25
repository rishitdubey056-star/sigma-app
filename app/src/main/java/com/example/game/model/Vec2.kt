package com.example.game.model

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Lightweight 2D vector and geometry math utilities for deterministic optical simulation.
 * Pure Kotlin — zero Android/Compose dependencies.
 */
data class Vec2(val x: Float, val y: Float) {

    operator fun plus(other: Vec2): Vec2 = Vec2(x + other.x, y + other.y)
    operator fun minus(other: Vec2): Vec2 = Vec2(x - other.x, y - other.y)
    operator fun times(scalar: Float): Vec2 = Vec2(x * scalar, y * scalar)
    operator fun div(scalar: Float): Vec2 = Vec2(x / scalar, y / scalar)
    operator fun unaryMinus(): Vec2 = Vec2(-x, -y)

    fun length(): Float = hypot(x, y)
    fun lengthSq(): Float = x * x + y * y

    fun normalized(): Vec2 {
        val len = length()
        return if (len > 1e-6f) Vec2(x / len, y / len) else Vec2(1f, 0f)
    }

    fun dot(other: Vec2): Float = x * other.x + y * other.y
    fun cross(other: Vec2): Float = x * other.y - y * other.x

    fun angleRad(): Float = atan2(y, x)

    fun rotated(radians: Float): Vec2 {
        val c = cos(radians)
        val s = sin(radians)
        return Vec2(x * c - y * s, x * s + y * c)
    }

    fun distanceTo(other: Vec2): Float = hypot(x - other.x, y - other.y)
    fun distanceSqTo(other: Vec2): Float {
        val dx = x - other.x
        val dy = y - other.y
        return dx * dx + dy * dy
    }

    /** Reflects this incoming direction vector across a unit normal [normal]. */
    fun reflected(normal: Vec2): Vec2 {
        val n = normal.normalized()
        val d = 2f * dot(n)
        return Vec2(x - d * n.x, y - d * n.y).normalized()
    }

    companion object {
        val ZERO = Vec2(0f, 0f)

        fun fromAngle(radians: Float): Vec2 = Vec2(cos(radians), sin(radians))

        fun normalizeAngle(radians: Float): Float {
            var a = radians % (2f * PI.toFloat())
            if (a < 0f) a += 2f * PI.toFloat()
            return a
        }

        /**
         * Returns the ray parameter t >= minT where ray (origin + t * dir) intersects circle (center, radius),
         * or null if no intersection exists.
         */
        fun intersectRayCircle(
            origin: Vec2,
            dir: Vec2,
            center: Vec2,
            radius: Float,
            minT: Float = 2f
        ): Float? {
            val ocX = origin.x - center.x
            val ocY = origin.y - center.y
            val b = 2f * (ocX * dir.x + ocY * dir.y)
            val c = ocX * ocX + ocY * ocY - radius * radius
            val disc = b * b - 4f * c
            if (disc < 0f) return null
            val sqrtDisc = sqrt(disc)
            val t1 = (-b - sqrtDisc) * 0.5f
            if (t1 >= minT) return t1
            val t2 = (-b + sqrtDisc) * 0.5f
            if (t2 >= minT) return t2
            return null
        }

        /**
         * Returns the ray parameter t >= minT where ray (origin + t * dir) intersects line segment [a, b],
         * or null if parallel or outside segment.
         */
        fun intersectRaySegment(
            origin: Vec2,
            dir: Vec2,
            a: Vec2,
            b: Vec2,
            minT: Float = 2f
        ): Float? {
            val v1 = origin - a
            val v2 = b - a
            val v3 = Vec2(-dir.y, dir.x)
            val dot = v2.dot(v3)
            if (kotlin.math.abs(dot) < 1e-5f) return null
            val t1 = v2.cross(v1) / dot
            val t2 = v1.dot(v3) / dot
            return if (t1 >= minT && t2 in 0f..1f) t1 else null
        }

        /** Shortest distance from point [p] to line segment [a, b]. */
        fun distancePointToSegment(p: Vec2, a: Vec2, b: Vec2): Float {
            val ab = b - a
            val lenSq = ab.lengthSq()
            if (lenSq < 1e-6f) return p.distanceTo(a)
            val t = ((p - a).dot(ab) / lenSq).coerceIn(0f, 1f)
            val proj = Vec2(a.x + t * ab.x, a.y + t * ab.y)
            return p.distanceTo(proj)
        }
    }
}
