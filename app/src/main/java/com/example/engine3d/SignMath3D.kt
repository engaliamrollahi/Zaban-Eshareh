package com.example.engine3d

import com.example.model.HandPose
import com.example.model.SignKeyframe
import com.example.model.Vec3
import com.example.model.lerpAngle
import com.example.model.lerpFloat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class ProjectedPoint(
    val sx: Float,
    val sy: Float,
    val depth: Float,
    val scale: Float,
)

object SignMath3D {
    private const val DEG_TO_RAD = (PI / 180.0).toFloat()

    fun rotateX(v: Vec3, deg: Float): Vec3 {
        val r = deg * DEG_TO_RAD
        val c = cos(r)
        val s = sin(r)
        return Vec3(v.x, v.y * c - v.z * s, v.y * s + v.z * c)
    }

    fun rotateY(v: Vec3, deg: Float): Vec3 {
        val r = deg * DEG_TO_RAD
        val c = cos(r)
        val s = sin(r)
        return Vec3(v.x * c + v.z * s, v.y, -v.x * s + v.z * c)
    }

    fun rotateZ(v: Vec3, deg: Float): Vec3 {
        val r = deg * DEG_TO_RAD
        val c = cos(r)
        val s = sin(r)
        return Vec3(v.x * c - v.y * s, v.x * s + v.y * c, v.z)
    }

    fun rotateEuler(v: Vec3, pitchDeg: Float, yawDeg: Float, rollDeg: Float): Vec3 {
        // Apply roll (Z), pitch (X), yaw (Y)
        return rotateY(rotateX(rotateZ(v, rollDeg), pitchDeg), yawDeg)
    }

    /**
     * C2-continuous quintic smootherstep easing for zero-jerk natural human hand motion.
     */
    fun smoothStep(t: Float): Float {
        val c = t.coerceIn(0f, 1f)
        return c * c * c * (c * (c * 6f - 15f) + 10f)
    }

    /**
     * Uniform Catmull-Rom spline interpolation producing curved, organic wrist arcs between keyframes.
     */
    fun catmullRom(p0: Vec3, p1: Vec3, p2: Vec3, p3: Vec3, t: Float): Vec3 {
        val t2 = t * t
        val t3 = t2 * t
        val x = 0.5f * ((2f * p1.x) + (-p0.x + p2.x) * t +
            (2f * p0.x - 5f * p1.x + 4f * p2.x - p3.x) * t2 +
            (-p0.x + 3f * p1.x - 3f * p2.x + p3.x) * t3)
        val y = 0.5f * ((2f * p1.y) + (-p0.y + p2.y) * t +
            (2f * p0.y - 5f * p1.y + 4f * p2.y - p3.y) * t2 +
            (-p0.y + 3f * p1.y - 3f * p2.y + p3.y) * t3)
        val z = 0.5f * ((2f * p1.z) + (-p0.z + p2.z) * t +
            (2f * p0.z - 5f * p1.z + 4f * p2.z - p3.z) * t2 +
            (-p0.z + 3f * p1.z - 3f * p2.z + p3.z) * t3)
        return Vec3(x, y, z)
    }

    /**
     * Projects a 3D point in signer space into viewport screen pixels with orbital camera rotation.
     */
    fun project(
        worldPoint: Vec3,
        yawDeg: Float,
        pitchDeg: Float,
        zoom: Float,
        focusY: Float,
        viewportW: Float,
        viewportH: Float,
    ): ProjectedPoint {
        val shifted = Vec3(worldPoint.x, worldPoint.y - focusY, worldPoint.z)
        val rotated = rotateX(rotateY(shifted, yawDeg), pitchDeg)

        val cameraDist = 2.05f
        val zFromCam = (cameraDist - rotated.z).coerceAtLeast(0.35f)
        val focal = minOf(viewportW, viewportH) * 1.18f * zoom
        val perspective = focal / zFromCam

        return ProjectedPoint(
            sx = viewportW * 0.5f + rotated.x * perspective,
            sy = viewportH * 0.5f - rotated.y * perspective,
            depth = rotated.z,
            scale = perspective,
        )
    }

    /**
     * Transforms a directional vector (e.g., light or surface normal) into camera view space.
     */
    fun toCameraSpaceNormal(v: Vec3, yawDeg: Float, pitchDeg: Float): Vec3 {
        return rotateX(rotateY(v, yawDeg), pitchDeg).normalized()
    }

    /**
     * Two-bone analytical inverse kinematics (IK) solver returning the elbow joint in 3D space.
     * Uses a natural outward & downward pole hint so elbows bend anatomically.
     */
    fun solveElbowIK(
        shoulder: Vec3,
        wrist: Vec3,
        upperLen: Float,
        lowerLen: Float,
        isRightArm: Boolean,
    ): Vec3 {
        val toWrist = wrist - shoulder
        val rawDist = toWrist.length()
        val maxReach = (upperLen + lowerLen) * 0.992f
        val minReach = kotlin.math.abs(upperLen - lowerLen) + 0.02f
        val dist = rawDist.coerceIn(minReach, maxReach)

        val dir = if (rawDist > 1e-4f) toWrist / rawDist else Vec3(0f, -1f, 0f)
        val cosAngle = ((upperLen * upperLen + dist * dist - lowerLen * lowerLen) / (2f * upperLen * dist))
            .coerceIn(-1f, 1f)
        val sinAngle = sqrt((1f - cosAngle * cosAngle).coerceAtLeast(0f))

        // Outward-downward anatomical pole vector
        val pole = Vec3(
            x = if (isRightArm) 0.95f else -0.95f,
            y = -0.58f,
            z = -0.22f,
        ).normalized()

        // Orthogonalize pole against dir
        var bendDir = pole - dir * pole.dot(dir)
        if (bendDir.length() < 1e-4f) {
            bendDir = Vec3(if (isRightArm) 1f else -1f, 0f, 0f)
        } else {
            bendDir = bendDir.normalized()
        }

        return shoulder + dir * (upperLen * cosAngle) + bendDir * (upperLen * sinAngle)
    }

    /**
     * Interpolates a [SignKeyframe] smoothly at normalized progress [t] in 0f..1f using
     * Catmull-Rom wrist arcs and C2 quintic easing for lifelike unhurried signing.
     */
    fun sampleKeyframes(keyframes: List<SignKeyframe>, t: Float): SignKeyframe {
        if (keyframes.isEmpty()) {
            return SignKeyframe(
                progress = 0f,
                rightHand = HandPose.RestRight,
                leftHand = HandPose.RestLeft,
            )
        }
        val clamped = t.coerceIn(0f, 1f)
        val sorted = keyframes.sortedBy { it.progress }
        if (clamped <= sorted.first().progress) return sorted.first()
        if (clamped >= sorted.last().progress) return sorted.last()

        for (i in 0 until sorted.lastIndex) {
            val a = sorted[i]
            val b = sorted[i + 1]
            if (clamped in a.progress..b.progress) {
                val span = (b.progress - a.progress).coerceAtLeast(1e-4f)
                val easedT = smoothStep((clamped - a.progress) / span)
                val prev = sorted.getOrElse(i - 1) { a }
                val next = sorted.getOrElse(i + 2) { b }

                val rHand = HandPose.lerp(a.rightHand, b.rightHand, easedT).copy(
                    wrist = catmullRom(prev.rightHand.wrist, a.rightHand.wrist, b.rightHand.wrist, next.rightHand.wrist, easedT),
                )
                val lHand = HandPose.lerp(a.leftHand, b.leftHand, easedT).copy(
                    wrist = catmullRom(prev.leftHand.wrist, a.leftHand.wrist, b.leftHand.wrist, next.leftHand.wrist, easedT),
                )

                return SignKeyframe(
                    progress = clamped,
                    rightHand = rHand,
                    leftHand = lHand,
                    headPitch = lerpAngle(a.headPitch, b.headPitch, easedT),
                    headYaw = lerpAngle(a.headYaw, b.headYaw, easedT),
                    headRoll = lerpAngle(a.headRoll, b.headRoll, easedT),
                    torsoPitch = lerpFloat(a.torsoPitch, b.torsoPitch, easedT),
                    torsoYaw = lerpFloat(a.torsoYaw, b.torsoYaw, easedT),
                    expression = if (easedT < 0.5f) a.expression else b.expression,
                )
            }
        }
        return sorted.last()
    }
}
