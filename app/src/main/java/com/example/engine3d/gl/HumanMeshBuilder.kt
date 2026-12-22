package com.example.engine3d.gl

import com.example.engine3d.SignMath3D
import com.example.model.AvatarHeadStyle
import com.example.model.FacialExpression
import com.example.model.Vec3
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Stride per vertex: pos(3) + normal(3) + uv(2) + ao(1) = 9 floats = 36 bytes.
 */
class GlMesh(
    val vertexCount: Int,
    val indexCount: Int,
    val vertexBuffer: FloatBuffer,
    val indexBuffer: ShortBuffer,
) {
    companion object {
        const val FLOATS_PER_VERTEX = 9
        const val STRIDE_BYTES = FLOATS_PER_VERTEX * 4
    }
}

object HumanMeshBuilder {

    private fun gauss(x: Float, mu: Float, sigma: Float): Float {
        val d = (x - mu) / sigma
        return exp(-d * d)
    }

    private fun gauss2(x: Float, mx: Float, sx: Float, y: Float, my: Float, sy: Float): Float {
        return gauss(x, mx, sx) * gauss(y, my, sy)
    }

    private fun smoothClamp(edge0: Float, edge1: Float, x: Float): Float {
        val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    /**
     * Converts raw vertex positions (3 floats/vert) + UVs (2) + AO (1) + triangle indices
     * into a smooth vertex-normal averaged [GlMesh].
     */
    fun buildIndexedMesh(
        positions: FloatArray,
        uvs: FloatArray,
        aos: FloatArray,
        indices: ShortArray,
    ): GlMesh {
        val vCount = positions.size / 3
        val normals = FloatArray(vCount * 3)

        for (i in indices.indices step 3) {
            val i0 = indices[i].toInt() and 0xFFFF
            val i1 = indices[i + 1].toInt() and 0xFFFF
            val i2 = indices[i + 2].toInt() and 0xFFFF

            val ax = positions[i1 * 3] - positions[i0 * 3]
            val ay = positions[i1 * 3 + 1] - positions[i0 * 3 + 1]
            val az = positions[i1 * 3 + 2] - positions[i0 * 3 + 2]

            val bx = positions[i2 * 3] - positions[i0 * 3]
            val by = positions[i2 * 3 + 1] - positions[i0 * 3 + 1]
            val bz = positions[i2 * 3 + 2] - positions[i0 * 3 + 2]

            val nx = ay * bz - az * by
            val ny = az * bx - ax * bz
            val nz = ax * by - ay * bx

            normals[i0 * 3] += nx; normals[i0 * 3 + 1] += ny; normals[i0 * 3 + 2] += nz
            normals[i1 * 3] += nx; normals[i1 * 3 + 1] += ny; normals[i1 * 3 + 2] += nz
            normals[i2 * 3] += nx; normals[i2 * 3 + 1] += ny; normals[i2 * 3 + 2] += nz
        }

        val interleaved = FloatArray(vCount * GlMesh.FLOATS_PER_VERTEX)
        for (v in 0 until vCount) {
            val nx = normals[v * 3]
            val ny = normals[v * 3 + 1]
            val nz = normals[v * 3 + 2]
            val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(1e-5f)
            val base = v * GlMesh.FLOATS_PER_VERTEX
            interleaved[base + 0] = positions[v * 3]
            interleaved[base + 1] = positions[v * 3 + 1]
            interleaved[base + 2] = positions[v * 3 + 2]
            interleaved[base + 3] = nx / len
            interleaved[base + 4] = ny / len
            interleaved[base + 5] = nz / len
            interleaved[base + 6] = uvs[v * 2]
            interleaved[base + 7] = uvs[v * 2 + 1]
            interleaved[base + 8] = aos[v]
        }

        val vb = ByteBuffer.allocateDirect(interleaved.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                put(interleaved)
                position(0)
            }
        val ib = ByteBuffer.allocateDirect(indices.size * 2)
            .order(ByteOrder.nativeOrder()).asShortBuffer().apply {
                put(indices)
                position(0)
            }
        return GlMesh(vCount, indices.size, vb, ib)
    }

    /**
     * Anatomically sculpted high-resolution human head & face mesh centered at origin.
     * Supports real-time facial expression morphing (smile, question, serious, sad, O-mouth).
     */
    fun buildSculptedHeadMesh(
        expression: FacialExpression = FacialExpression.NEUTRAL,
        rings: Int = 44,
        slices: Int = 48,
    ): GlMesh {
        val vCount = (rings + 1) * (slices + 1)
        val pos = FloatArray(vCount * 3)
        val uvs = FloatArray(vCount * 2)
        val aos = FloatArray(vCount)

        val smileAmt = when (expression) {
            FacialExpression.SMILE -> 1.0f
            FacialExpression.WARM -> 0.55f
            else -> 0f
        }
        val sadAmt = if (expression == FacialExpression.SAD) 0.7f else 0f
        val mouthOpen = when (expression) {
            FacialExpression.MOUTH_O -> 1.0f
            FacialExpression.SURPRISED -> 0.85f
            FacialExpression.SMILE -> 0.30f
            else -> 0f
        }

        var idx = 0
        for (r in 0..rings) {
            val v = r.toFloat() / rings // 0=top crown, 1=bottom chin
            val phi = v * PI.toFloat()
            val sinPhi = sin(phi)
            val cosPhi = cos(phi)

            for (s in 0..slices) {
                val u = s.toFloat() / slices
                // phi=0 top; theta=0 facing +Z (front face)
                val theta = u * 2f * PI.toFloat()
                val sx = sin(theta)
                val cz = cos(theta)

                // Base anatomical skull ellipsoid (slightly fuller cranium back, narrower jaw)
                var x = sinPhi * sx * 0.081f
                var y = cosPhi * 0.114f
                var z = sinPhi * cz * 0.094f

                val frontMask = smoothClamp(0.0f, 0.45f, cz)

                // Back cranium volume (occipital bone)
                if (cz < 0f && cosPhi > -0.25f) {
                    z -= (-cz) * sinPhi * 0.014f * smoothClamp(-0.25f, 0.4f, cosPhi)
                }

                // Forehead subtle planar slope & temples
                val templePinch = gauss(cosPhi, 0.32f, 0.25f) * gauss(abs(sx), 0.78f, 0.25f) * frontMask
                x *= (1f - templePinch * 0.09f)

                // Lower face / jawline taper into smooth human chin
                if (y < 0.0f) {
                    val jawT = smoothClamp(0.0f, -0.105f, y)
                    x *= (1f - jawT * 0.36f)
                    if (cz > 0f) {
                        // Project chin forward gracefully
                        z += gauss2(x, 0f, 0.028f, y, -0.096f, 0.022f) * 0.016f
                    }
                    // Flatten under-chin gently
                    if (y < -0.098f) {
                        y = -0.098f + (y + 0.098f) * 0.42f
                    }
                }

                // Zygomatic arches (cheekbones)
                val cheekBump = gauss2(abs(x), 0.052f, 0.026f, y, -0.008f, 0.024f) * frontMask
                z += cheekBump * (0.011f + smileAmt * 0.005f)
                x += (if (x >= 0f) 1f else -1f) * cheekBump * 0.006f

                // Brow ridge subtle volume
                val browRidge = gauss2(abs(x), 0.030f, 0.028f, y, 0.034f, 0.014f) * frontMask
                z += browRidge * 0.009f

                // Eye sockets (anatomically recessed orbital cavities)
                val eyeRecess = gauss2(abs(x), 0.032f, 0.018f, y, 0.012f, 0.015f) * frontMask
                z -= eyeRecess * 0.018f

                // Sculpted 3D Nose (smooth bridge, tip, nostrils & alae)
                val noseBridge = gauss2(x, 0f, 0.011f, y, 0.002f, 0.028f) * smoothClamp(0.3f, 0.9f, cz)
                val noseTip = gauss2(x, 0f, 0.014f, y, -0.021f, 0.013f) * smoothClamp(0.5f, 0.98f, cz)
                val noseWings = gauss2(abs(x), 0.015f, 0.009f, y, -0.026f, 0.009f) * smoothClamp(0.5f, 0.98f, cz)
                val nostrilHollow = gauss2(abs(x), 0.0095f, 0.005f, y, -0.031f, 0.005f) * smoothClamp(0.5f, 0.98f, cz)
                z += noseBridge * 0.016f + noseTip * 0.025f + noseWings * 0.012f - nostrilHollow * 0.008f

                // Philtrum subtle groove beneath nose
                val philtrum = gauss2(x, 0f, 0.006f, y, -0.042f, 0.009f) * frontMask
                z -= philtrum * 0.0045f

                // Mouth seam / recessed cavity around lips (sculpted lips rendered smoothly on top)
                val mouthY = -0.056f + smileAmt * (x * x) * 1.4f - sadAmt * (x * x) * 1.0f
                val mouthWidth = 0.025f + smileAmt * 0.006f - mouthOpen * 0.007f
                val mouthLine = gauss2(x, 0f, mouthWidth, y, mouthY, 0.009f + mouthOpen * 0.009f) * frontMask
                z -= mouthLine * (0.007f + mouthOpen * 0.012f)

                // Ambient occlusion hints (eye sockets, under nose, under chin, neck join)
                var ao = 1.0f
                ao -= eyeRecess * 0.34f
                ao -= nostrilHollow * 0.45f
                ao -= mouthLine * (0.28f + mouthOpen * 0.35f)
                ao -= gauss(y, -0.034f, 0.010f) * gauss(x, 0f, 0.022f) * frontMask * 0.22f
                ao -= smoothClamp(-0.075f, -0.112f, y) * 0.24f

                pos[idx * 3] = x
                pos[idx * 3 + 1] = y
                pos[idx * 3 + 2] = z
                uvs[idx * 2] = u
                uvs[idx * 2 + 1] = v
                aos[idx] = ao.coerceIn(0.32f, 1.0f)
                idx++
            }
        }

        val indices = gridIndices(rings, slices, reverseWinding = false)
        return buildIndexedMesh(pos, uvs, aos, indices)
    }

    /**
     * Sculpted upper/lower lips mesh seated gracefully on the front face.
     */
    fun buildLipsMesh(expression: FacialExpression, isUpper: Boolean): GlMesh {
        val segsU = 22
        val segsV = 10
        val vCount = (segsV + 1) * (segsU + 1)
        val pos = FloatArray(vCount * 3)
        val uvs = FloatArray(vCount * 2)
        val aos = FloatArray(vCount)

        val smile = when (expression) {
            FacialExpression.SMILE -> 1.0f
            FacialExpression.WARM -> 0.55f
            else -> 0f
        }
        val sad = if (expression == FacialExpression.SAD) 0.7f else 0f
        val open = when (expression) {
            FacialExpression.MOUTH_O -> 0.011f
            FacialExpression.SURPRISED -> 0.0095f
            FacialExpression.SMILE -> 0.0028f
            else -> 0f
        }
        val halfW = if (expression == FacialExpression.MOUTH_O) 0.018f else 0.027f + smile * 0.005f
        val lipThick = if (isUpper) 0.0068f else 0.0080f

        var idx = 0
        for (r in 0..segsV) {
            val v = r.toFloat() / segsV
            val angle = v * 2f * PI.toFloat()
            val ca = cos(angle)
            val sa = sin(angle)

            for (s in 0..segsU) {
                val u = s.toFloat() / segsU
                val t = (u - 0.5f) * 2f // -1..1 across mouth width
                val taper = sqrt((1f - t * t * 0.94f).coerceAtLeast(0.06f))
                val x = t * halfW
                // Cupid's bow on upper lip
                val bow = if (isUpper) -gauss(abs(t), 0.18f, 0.2f) * 0.0018f + gauss(t, 0f, 0.12f) * 0.0018f else 0f
                val curveY = smile * t * t * 0.0065f - sad * t * t * 0.0055f
                val baseY = if (isUpper) -0.051f + open * 0.45f else -0.059f - open * 0.72f
                val y = baseY + curveY - bow + sa * lipThick * taper * 0.78f
                val zCurve = 0.088f - t * t * 0.014f + (if (expression == FacialExpression.MOUTH_O) 0.006f else 0f)
                val z = zCurve + ca * lipThick * taper * 0.85f

                pos[idx * 3] = x
                pos[idx * 3 + 1] = y
                pos[idx * 3 + 2] = z
                uvs[idx * 2] = u
                uvs[idx * 2 + 1] = v
                aos[idx] = if (sa * (if (isUpper) -1f else 1f) > 0.2f) 0.76f else 1.0f
                idx++
            }
        }
        return buildIndexedMesh(pos, uvs, aos, gridIndices(segsV, segsU, reverseWinding = false))
    }

    /**
     * Sculpted human volumetric hair (or studio shawl/hijab for inclusive Persian look!).
     */
    fun buildHeadCoveringMesh(style: AvatarHeadStyle): GlMesh {
        return when (style) {
            AvatarHeadStyle.SHAWL_SCARF -> buildShawlScarfMesh()
            AvatarHeadStyle.SHORT_MODERN -> buildHairMesh(wavy = false)
            AvatarHeadStyle.WAVY_CLASSIC -> buildHairMesh(wavy = true)
        }
    }

    private fun buildHairMesh(wavy: Boolean): GlMesh {
        val rings = 30
        val slices = 40
        val vCount = (rings + 1) * (slices + 1)
        val pos = FloatArray(vCount * 3)
        val uvs = FloatArray(vCount * 2)
        val aos = FloatArray(vCount)

        var idx = 0
        for (r in 0..rings) {
            val v = r.toFloat() / rings
            // Cover crown down to mid-neck behind & temples on front
            val phi = v * (PI.toFloat() * 0.78f)
            val sinPhi = sin(phi)
            val cosPhi = cos(phi)

            for (s in 0..slices) {
                val u = s.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val sx = sin(theta)
                val cz = cos(theta)

                // Hair lifts gracefully off forehead in front, covers back fully
                val isFront = smoothClamp(0.15f, 0.85f, cz)
                var rx = 0.088f
                var ry = 0.123f
                var rz = 0.104f

                if (wavy) {
                    val wave = sin(theta * 9f + cosPhi * 6f) * 0.0048f + cos(theta * 5f - v * 7f) * 0.0035f
                    rx += wave + 0.006f * (1f - isFront)
                    rz += wave + 0.007f * (1f - isFront)
                } else {
                    val sweep = sin(theta * 14f + v * 4f) * 0.0022f
                    rx += sweep
                    rz += sweep
                }

                // Styled side-parted swept front quiff volume
                val quiff = gauss2(sx, 0.25f, 0.45f, cosPhi, 0.78f, 0.24f) * isFront
                ry += quiff * (if (wavy) 0.018f else 0.013f)
                rz += quiff * 0.012f

                var x = sinPhi * sx * rx
                var y = cosPhi * ry + 0.008f
                var z = sinPhi * cz * rz - 0.005f

                // Carve clean face opening so eyes, brows, forehead & cheeks stay completely clear
                if (cz > 0.22f && y < 0.072f) {
                    val liftT = smoothClamp(0.22f, 0.72f, cz) * smoothClamp(0.072f, 0.015f, y)
                    y += liftT * 0.068f
                    z -= liftT * 0.018f
                }

                // Back nape drape length
                if (cz < -0.15f && y < 0.0f) {
                    y -= (if (wavy) 0.065f else 0.015f) * (-cz) * smoothClamp(0f, -0.06f, y)
                }

                pos[idx * 3] = x
                pos[idx * 3 + 1] = y
                pos[idx * 3 + 2] = z
                uvs[idx * 2] = u
                uvs[idx * 2 + 1] = v
                aos[idx] = (0.78f + 0.22f * cosPhi.coerceAtLeast(0f)).coerceIn(0.6f, 1.0f)
                idx++
            }
        }
        return buildIndexedMesh(pos, uvs, aos, gridIndices(rings, slices, reverseWinding = false))
    }

    /**
     * Graceful draped Persian studio headscarf / shawl framing face cleanly around cheeks & neck.
     */
    private fun buildShawlScarfMesh(): GlMesh {
        val rings = 30
        val slices = 40
        val vCount = (rings + 1) * (slices + 1)
        val pos = FloatArray(vCount * 3)
        val uvs = FloatArray(vCount * 2)
        val aos = FloatArray(vCount)

        var idx = 0
        for (r in 0..rings) {
            val v = r.toFloat() / rings
            val phi = v * PI.toFloat() * 0.92f
            val sinPhi = sin(phi)
            val cosPhi = cos(phi)

            for (s in 0..slices) {
                val u = s.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val sx = sin(theta)
                val cz = cos(theta)

                val fold = sin(theta * 6f + v * 5f) * 0.0028f
                var x = sinPhi * sx * (0.095f + fold)
                var y = cosPhi * 0.128f + 0.005f
                var z = sinPhi * cz * (0.106f + fold) - 0.006f

                // Push front opening gently back past the entire face oval
                val inFaceX = 1f - smoothClamp(0.055f, 0.090f, abs(x))
                val inFaceY = smoothClamp(-0.098f, -0.068f, y) * (1f - smoothClamp(0.056f, 0.088f, y))
                if (cz > 0.25f) {
                    val push = inFaceX * inFaceY * smoothClamp(0.25f, 0.65f, cz)
                    z -= push * 0.055f
                    x += (if (x >= 0f) 1f else -1f) * push * 0.022f
                }

                // Graceful shoulder drape near bottom
                if (v > 0.72f) {
                    val drape = (v - 0.72f) / 0.28f
                    x *= (1f + drape * 0.42f)
                    y -= drape * 0.045f
                    z -= drape * 0.015f
                }

                pos[idx * 3] = x
                pos[idx * 3 + 1] = y
                pos[idx * 3 + 2] = z
                uvs[idx * 2] = u
                uvs[idx * 2 + 1] = v
                aos[idx] = (0.82f + 0.18f * cosPhi.coerceAtLeast(0f)).coerceIn(0.62f, 1f)
                idx++
            }
        }
        return buildIndexedMesh(pos, uvs, aos, gridIndices(rings, slices, reverseWinding = false))
    }

    /**
     * Smooth anatomical sphere (used for eyeballs, eyelids, joints).
     */
    fun buildSphereMesh(radius: Float, rings: Int = 20, slices: Int = 24, uvFacingFront: Boolean = false): GlMesh {
        val vCount = (rings + 1) * (slices + 1)
        val pos = FloatArray(vCount * 3)
        val uvs = FloatArray(vCount * 2)
        val aos = FloatArray(vCount)
        var idx = 0
        for (r in 0..rings) {
            val v = r.toFloat() / rings
            val phi = v * PI.toFloat()
            val sp = sin(phi)
            val cp = cos(phi)
            for (s in 0..slices) {
                val u = s.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val x = sp * sin(theta) * radius
                val y = cp * radius
                val z = sp * cos(theta) * radius
                pos[idx * 3] = x
                pos[idx * 3 + 1] = y
                pos[idx * 3 + 2] = z
                if (uvFacingFront) {
                    if (z > 0f) {
                        // Map front (+Z) disk smoothly into UV 0..1 centered at 0.5, 0.5 for iris shader
                        uvs[idx * 2] = 0.5f + (x / (radius * 1.15f)) * 0.5f
                        uvs[idx * 2 + 1] = 0.5f + (y / (radius * 1.15f)) * 0.5f
                    } else {
                        uvs[idx * 2] = 0.05f
                        uvs[idx * 2 + 1] = 0.05f
                    }
                } else {
                    uvs[idx * 2] = u
                    uvs[idx * 2 + 1] = v
                }
                aos[idx] = 1f
                idx++
            }
        }
        return buildIndexedMesh(pos, uvs, aos, gridIndices(rings, slices, reverseWinding = false))
    }

    /**
     * Curved upper/lower eyebrow strip following brow ridge contour cleanly.
     */
    fun buildEyebrowMesh(isRight: Boolean, expression: FacialExpression): GlMesh {
        val segsU = 12
        val segsV = 5
        val side = if (isRight) 1f else -1f
        val lift = when (expression) {
            FacialExpression.QUESTION -> 0.0085f
            FacialExpression.SURPRISED -> 0.011f
            FacialExpression.SMILE, FacialExpression.WARM -> 0.003f
            FacialExpression.SERIOUS -> -0.0045f
            else -> 0f
        }
        val innerTilt = when (expression) {
            FacialExpression.SERIOUS -> -0.004f
            FacialExpression.SAD -> 0.0055f
            else -> 0f
        }
        val vCount = (segsV + 1) * (segsU + 1)
        val pos = FloatArray(vCount * 3)
        val uvs = FloatArray(vCount * 2)
        val aos = FloatArray(vCount)
        var idx = 0
        for (r in 0..segsV) {
            val v = r.toFloat() / segsV
            val vy = (v - 0.5f) * 2f
            for (s in 0..segsU) {
                val u = s.toFloat() / segsU
                val taper = sqrt((1f - (u - 0.5f) * (u - 0.5f) * 3.1f).coerceAtLeast(0.15f))
                val x = side * (0.015f + u * 0.036f)
                val arch = sin(u * PI.toFloat()) * 0.0048f
                val y = 0.030f + lift + innerTilt * (1f - u) + arch + vy * 0.0038f * taper
                val z = 0.095f - u * u * 0.016f + (1f - abs(vy)) * 0.0035f
                pos[idx * 3] = x
                pos[idx * 3 + 1] = y
                pos[idx * 3 + 2] = z
                uvs[idx * 2] = u
                uvs[idx * 2 + 1] = v
                aos[idx] = 0.9f
                idx++
            }
        }
        return buildIndexedMesh(pos, uvs, aos, gridIndices(segsV, segsU, reverseWinding = false))
    }

    /**
     * Sculpted human neck seamlessly transitioning from trapezius base into jawline.
     */
    fun buildNeckMesh(): GlMesh {
        val rings = 14
        val slices = 28
        val vCount = (rings + 1) * (slices + 1)
        val pos = FloatArray(vCount * 3)
        val uvs = FloatArray(vCount * 2)
        val aos = FloatArray(vCount)
        var idx = 0
        for (r in 0..rings) {
            val v = r.toFloat() / rings // 0=top inside jaw, 1=bottom base
            val y = 0.345f - v * 0.145f
            val flare = smoothClamp(0.45f, 1.0f, v)
            val rx = 0.052f + flare * 0.024f
            val rz = 0.054f + flare * 0.018f
            val zShift = 0.008f - v * 0.018f
            for (s in 0..slices) {
                val u = s.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val x = sin(theta) * rx
                val z = cos(theta) * rz + zShift
                pos[idx * 3] = x
                pos[idx * 3 + 1] = y
                pos[idx * 3 + 2] = z
                uvs[idx * 2] = u
                uvs[idx * 2 + 1] = v
                // Natural warm chin shadow AO on upper front neck
                val underChin = smoothClamp(0.45f, 0.0f, v) * smoothClamp(-0.1f, 0.8f, cos(theta))
                aos[idx] = (1.0f - underChin * 0.42f).coerceIn(0.48f, 1.0f)
                idx++
            }
        }
        return buildIndexedMesh(pos, uvs, aos, gridIndices(rings, slices, reverseWinding = false))
    }

    /**
     * Sculpted athletic human upper torso sweater/jacket (seamless trapezius, deltoids, pectorals, waist & fabric folds).
     */
    fun buildSculptedTorsoMesh(): GlMesh {
        val rings = 28
        val slices = 38
        val vCount = (rings + 1) * (slices + 1)
        val pos = FloatArray(vCount * 3)
        val uvs = FloatArray(vCount * 2)
        val aos = FloatArray(vCount)

        var idx = 0
        for (r in 0..rings) {
            val v = r.toFloat() / rings // 0=top collar/neck base, 1=bottom hem
            val y = 0.238f - v * 0.59f

            // Anatomical width profile (neck base -> sloped shoulders -> chest -> tapered waist -> hip hem)
            val width = when {
                v < 0.14f -> 0.088f + smoothClamp(0f, 0.14f, v) * 0.128f
                v < 0.34f -> 0.216f - smoothClamp(0.14f, 0.34f, v) * 0.032f
                v < 0.72f -> 0.184f - smoothClamp(0.34f, 0.72f, v) * 0.036f
                else -> 0.148f + smoothClamp(0.72f, 1.0f, v) * 0.014f
            }
            val depth = when {
                v < 0.15f -> 0.078f + smoothClamp(0f, 0.15f, v) * 0.036f
                v < 0.42f -> 0.114f + sin(((v - 0.15f) / 0.27f) * PI.toFloat()) * 0.014f
                else -> 0.112f - smoothClamp(0.42f, 1.0f, v) * 0.016f
            }

            for (s in 0..slices) {
                val u = s.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val sx = sin(theta)
                val cz = cos(theta)

                // Superellipse cross-section for broad realistic human shoulders/chest (not tube cylinder!)
                val pwr = 0.80f
                val sqX = (if (sx >= 0f) 1f else -1f) * abs(sx).pow(pwr)
                val sqZ = (if (cz >= 0f) 1f else -1f) * abs(cz).pow(pwr)

                var x = sqX * width
                var z = sqZ * depth

                // Subtle sculpted chest/pectoral fullness
                val pec = gauss2(abs(sx), 0.38f, 0.32f, v, 0.30f, 0.14f) * smoothClamp(0.2f, 0.9f, cz)
                z += pec * 0.016f

                // Subtle diagonal organic sweater drapery folds
                val fold = sin(theta * 5f + v * 12f) * 0.0028f * smoothClamp(0.15f, 0.7f, v)
                z += fold
                x += fold * 0.4f

                pos[idx * 3] = x
                pos[idx * 3 + 1] = y
                pos[idx * 3 + 2] = z
                uvs[idx * 2] = u
                uvs[idx * 2 + 1] = v
                // Ambient occlusion beneath collar and under arms
                val collarAO = smoothClamp(0.14f, 0.0f, v) * 0.24f
                val underArmAO = gauss2(abs(sx), 0.95f, 0.18f, v, 0.36f, 0.14f) * 0.28f
                aos[idx] = (1.0f - collarAO - underArmAO).coerceIn(0.45f, 1.0f)
                idx++
            }
        }
        return buildIndexedMesh(pos, uvs, aos, gridIndices(rings, slices, reverseWinding = false))
    }

    /**
     * Sculpted studio mock-neck / collar ring wrapping neck cleanly.
     */
    fun buildCollarMesh(): GlMesh {
        val rings = 8
        val slices = 30
        val vCount = (rings + 1) * (slices + 1)
        val pos = FloatArray(vCount * 3)
        val uvs = FloatArray(vCount * 2)
        val aos = FloatArray(vCount)
        var idx = 0
        for (r in 0..rings) {
            val v = r.toFloat() / rings
            val angle = v * PI.toFloat()
            val y = 0.252f - sin(angle) * 0.032f - v * 0.014f
            val rExpand = 0.006f + sin(angle) * 0.016f
            for (s in 0..slices) {
                val u = s.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                pos[idx * 3] = sin(theta) * (0.068f + rExpand)
                pos[idx * 3 + 1] = y
                pos[idx * 3 + 2] = cos(theta) * (0.068f + rExpand) - 0.006f
                uvs[idx * 2] = u
                uvs[idx * 2 + 1] = v
                aos[idx] = 0.78f + 0.22f * sin(angle)
                idx++
            }
        }
        return buildIndexedMesh(pos, uvs, aos, gridIndices(rings, slices, reverseWinding = false))
    }

    /**
     * Builds a smooth continuous skinned tube along a polyline of 3D joints with custom radii per point.
     * Used for seamless muscular arms AND seamless 3-segment curved human fingers (zero ugly gaps or balls!).
     */
    fun buildSkinnedTubeMesh(
        spinePoints: List<Vec3>,
        radii: List<Float>,
        radialSlices: Int = 16,
        capStart: Boolean = true,
        capEnd: Boolean = true,
        aoProfile: ((Float) -> Float)? = null,
    ): GlMesh {
        val ringCount = spinePoints.size
        val vCount = ringCount * (radialSlices + 1)
        val pos = FloatArray(vCount * 3)
        val uvs = FloatArray(vCount * 2)
        val aos = FloatArray(vCount)

        // Compute parallel-transport frames along spine so cross-sections NEVER twist!
        var prevRight = Vec3(1f, 0f, 0f)
        var prevUp = Vec3(0f, 0f, 1f)

        var idx = 0
        for (i in 0 until ringCount) {
            val pt = spinePoints[i]
            val rad = radii.getOrElse(i) { radii.last() }
            val t = i.toFloat() / max(1, ringCount - 1)

            val tangent = when {
                i == 0 -> (spinePoints[1] - pt).normalized()
                i == ringCount - 1 -> (pt - spinePoints[i - 1]).normalized()
                else -> (spinePoints[i + 1] - spinePoints[i - 1]).normalized()
            }

            if (i == 0) {
                val hint = if (abs(tangent.y) < 0.9f) Vec3(0f, 1f, 0f) else Vec3(0f, 0f, 1f)
                prevRight = tangent.cross(hint).normalized()
                prevUp = prevRight.cross(tangent).normalized()
            } else {
                // Parallel transport orthogonalization
                var rNew = prevRight - tangent * prevRight.dot(tangent)
                if (rNew.length() < 1e-4f) {
                    val hint = if (abs(tangent.y) < 0.9f) Vec3(0f, 1f, 0f) else Vec3(0f, 0f, 1f)
                    rNew = tangent.cross(hint)
                }
                prevRight = rNew.normalized()
                prevUp = prevRight.cross(tangent).normalized()
            }

            val endScale = when {
                capStart && i == 0 -> 0.15f
                capEnd && i == ringCount - 1 -> 0.18f
                else -> 1.0f
            }
            val rr = rad * endScale
            val ao = aoProfile?.invoke(t) ?: 1.0f

            for (s in 0..radialSlices) {
                val u = s.toFloat() / radialSlices
                val theta = u * 2f * PI.toFloat()
                val c = cos(theta)
                val sn = sin(theta)
                val worldPt = pt + (prevRight * (c * rr)) + (prevUp * (sn * rr))

                pos[idx * 3] = worldPt.x
                pos[idx * 3 + 1] = worldPt.y
                pos[idx * 3 + 2] = worldPt.z
                uvs[idx * 2] = u
                uvs[idx * 2 + 1] = t
                aos[idx] = ao
                idx++
            }
        }

        val indices = gridIndices(ringCount - 1, radialSlices, reverseWinding = false)
        return buildIndexedMesh(pos, uvs, aos, indices)
    }

    /**
     * Organic rounded 3D human palm mesh with thenar muscle bulge & subtle center palm hollow.
     */
    fun buildSculptedPalmMesh(isRightHand: Boolean): GlMesh {
        val rings = 14
        val slices = 18
        val vCount = (rings + 1) * (slices + 1)
        val pos = FloatArray(vCount * 3)
        val uvs = FloatArray(vCount * 2)
        val aos = FloatArray(vCount)
        val mirror = if (isRightHand) 1f else -1f

        var idx = 0
        for (r in 0..rings) {
            val v = r.toFloat() / rings
            val phi = v * PI.toFloat()
            val sp = sin(phi)
            val cp = cos(phi)
            for (s in 0..slices) {
                val u = s.toFloat() / slices
                val theta = u * 2f * PI.toFloat()
                val sx = sin(theta)
                val cz = cos(theta)

                // Soft superellipsoid palm centered at y = +0.044 above wrist
                val px = (if (sx >= 0f) 1f else -1f) * abs(sx).pow(0.75f) * sp * 0.036f
                val py = 0.044f + (if (cp >= 0f) 1f else -1f) * abs(cp).pow(0.78f) * 0.043f
                var pz = (if (cz >= 0f) 1f else -1f) * abs(cz).pow(0.72f) * sp * 0.0145f

                // Narrow gently toward wrist bottom
                val wristTaper = smoothClamp(0.042f, 0.0f, py)
                val xFinal = px * (1f - wristTaper * 0.24f)

                // Thenar eminence (thumb base muscle mound on palmar side)
                val thenar = gauss2(xFinal * mirror, -0.020f, 0.016f, py, 0.028f, 0.018f) * smoothClamp(0f, 0.8f, cz)
                pz += thenar * 0.0085f

                // Subtle palm hollow
                val hollow = gauss2(xFinal, 0f, 0.014f, py, 0.048f, 0.016f) * smoothClamp(0.2f, 0.9f, cz)
                pz -= hollow * 0.0038f

                pos[idx * 3] = xFinal
                pos[idx * 3 + 1] = py
                pos[idx * 3 + 2] = pz
                uvs[idx * 2] = u
                uvs[idx * 2 + 1] = v
                aos[idx] = (1.0f - hollow * 0.16f - wristTaper * 0.12f).coerceIn(0.65f, 1.0f)
                idx++
            }
        }
        return buildIndexedMesh(pos, uvs, aos, gridIndices(rings, slices, reverseWinding = false))
    }

    /**
     * Smooth curved 3D oval plate for glossy dorsal fingernails.
     */
    fun buildFingernailMesh(): GlMesh {
        val uSteps = 8
        val vSteps = 6
        val vCount = (vSteps + 1) * (uSteps + 1)
        val pos = FloatArray(vCount * 3)
        val uvs = FloatArray(vCount * 2)
        val aos = FloatArray(vCount)
        var idx = 0
        for (r in 0..vSteps) {
            val v = r.toFloat() / vSteps
            val ny = (v - 0.5f) * 2f
            for (s in 0..uSteps) {
                val u = s.toFloat() / uSteps
                val nx = (u - 0.5f) * 2f
                val round = sqrt((1f - ny * ny * 0.45f).coerceAtLeast(0.1f))
                pos[idx * 3] = nx * 0.0046f * round
                pos[idx * 3 + 1] = ny * 0.0062f
                pos[idx * 3 + 2] = -0.002f + (1f - nx * nx) * 0.0022f
                uvs[idx * 2] = u
                uvs[idx * 2 + 1] = v
                aos[idx] = 1f
                idx++
            }
        }
        return buildIndexedMesh(pos, uvs, aos, gridIndices(vSteps, uSteps, reverseWinding = true))
    }

    /**
     * Studio floor disc beneath signer for soft grounded shadow & radial rings.
     */
    fun buildDiscMesh(radius: Float, slices: Int = 40): GlMesh {
        val pos = FloatArray((slices + 2) * 3)
        val uvs = FloatArray((slices + 2) * 2)
        val aos = FloatArray(slices + 2)
        pos[0] = 0f; pos[1] = 0f; pos[2] = 0f
        uvs[0] = 0.5f; uvs[1] = 0.5f
        aos[0] = 1f
        for (s in 0..slices) {
            val angle = (s.toFloat() / slices) * 2f * PI.toFloat()
            val x = cos(angle) * radius
            val z = sin(angle) * radius
            val vIdx = s + 1
            pos[vIdx * 3] = x
            pos[vIdx * 3 + 1] = 0f
            pos[vIdx * 3 + 2] = z
            uvs[vIdx * 2] = 0.5f + cos(angle) * 0.5f
            uvs[vIdx * 2 + 1] = 0.5f + sin(angle) * 0.5f
            aos[vIdx] = 0.35f
        }
        val indices = ShortArray(slices * 3)
        for (s in 0 until slices) {
            indices[s * 3] = 0
            indices[s * 3 + 1] = (s + 2).toShort()
            indices[s * 3 + 2] = (s + 1).toShort()
        }
        return buildIndexedMesh(pos, uvs, aos, indices)
    }

    private fun gridIndices(rings: Int, slices: Int, reverseWinding: Boolean): ShortArray {
        val out = ShortArray(rings * slices * 6)
        var k = 0
        for (r in 0 until rings) {
            for (s in 0 until slices) {
                val a = r * (slices + 1) + s
                val b = a + slices + 1
                if (reverseWinding) {
                    out[k++] = a.toShort()
                    out[k++] = (a + 1).toShort()
                    out[k++] = b.toShort()
                    out[k++] = (a + 1).toShort()
                    out[k++] = (b + 1).toShort()
                    out[k++] = b.toShort()
                } else {
                    out[k++] = a.toShort()
                    out[k++] = b.toShort()
                    out[k++] = (a + 1).toShort()
                    out[k++] = (a + 1).toShort()
                    out[k++] = b.toShort()
                    out[k++] = (b + 1).toShort()
                }
            }
        }
        return out
    }
}
