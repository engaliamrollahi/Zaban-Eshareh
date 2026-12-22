package com.example.engine3d.gl

import android.opengl.GLES20
import android.util.Log

object SignGlShaders {
    private const val TAG = "SignGlShaders"

    const val HUMAN_VERTEX_SHADER = """
        uniform mat4 uMvpMatrix;
        uniform mat4 uModelMatrix;
        attribute vec3 aPosition;
        attribute vec3 aNormal;
        attribute vec2 aTexCoord;
        attribute float aAo;

        varying vec3 vWorldPos;
        varying vec3 vNormal;
        varying vec2 vTexCoord;
        varying float vAo;

        void main() {
            vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
            vWorldPos = worldPos.xyz;
            mat3 normalMat = mat3(uModelMatrix[0].xyz, uModelMatrix[1].xyz, uModelMatrix[2].xyz);
            vNormal = normalMat * aNormal;
            vTexCoord = aTexCoord;
            vAo = aAo;
            gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
        }
    """

    const val HUMAN_FRAGMENT_SHADER = """
        precision highp float;

        uniform vec3 uBaseColor;
        uniform vec3 uShadowColor;
        uniform vec3 uSssColor;
        uniform vec3 uCameraPos;
        uniform vec3 uKeyLightDir;
        uniform vec3 uKeyLightColor;
        uniform vec3 uFillLightDir;
        uniform vec3 uFillLightColor;
        uniform vec3 uRimLightDir;
        uniform vec3 uRimLightColor;
        uniform vec3 uAmbientColor;
        uniform int uMaterialType; // 0=skin, 1=hair, 2=fabric, 3=eye, 4=lips, 5=nail, 6=trim
        uniform float uHighQuality;
        uniform vec3 uHeadCenter;
        uniform vec3 uEyeGaze;
        uniform vec3 uIrisInner;
        uniform vec3 uIrisOuter;

        varying vec3 vWorldPos;
        varying vec3 vNormal;
        varying vec2 vTexCoord;
        varying float vAo;

        // Smooth procedural hash for organic micro-detail (no external texture needed)
        float hash21(vec2 p) {
            p = fract(p * vec2(123.34, 456.21));
            p += dot(p, p + 45.32);
            return fract(p.x * p.y);
        }

        float valueNoise(vec2 p) {
            vec2 i = floor(p);
            vec2 f = fract(p);
            f = f * f * (3.0 - 2.0 * f);
            float a = hash21(i);
            float b = hash21(i + vec2(1.0, 0.0));
            float c = hash21(i + vec2(0.0, 1.0));
            float d = hash21(i + vec2(1.0, 1.0));
            return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
        }

        vec3 acesToneMap(vec3 x) {
            float a = 2.51;
            float b = 0.03;
            float c = 2.43;
            float d = 0.59;
            float e = 0.14;
            return clamp((x * (a * x + b)) / (x * (c * x + d) + e), 0.0, 1.0);
        }

        void main() {
            vec3 N = normalize(vNormal + vec3(0.0, 0.0001, 0.0));
            if (!gl_FrontFacing) {
                N = -N;
            }
            vec3 V = normalize(uCameraPos - vWorldPos + vec3(0.0, 0.0, 0.0001));
            vec3 Lkey = normalize(uKeyLightDir);
            vec3 Lfill = normalize(uFillLightDir);
            vec3 Lrim = normalize(uRimLightDir);

            vec3 albedo = uBaseColor;
            float ao = clamp(vAo, 0.25, 1.0);

            // Subtle procedural micro-normal perturbation for lifelike realism
            if (uHighQuality > 0.5) {
                if (uMaterialType == 0) {
                    // Subtle human skin micro-pore variation & warm forehead/cheek flush
                    float pore = valueNoise(vWorldPos.xy * 185.0 + vWorldPos.z * 90.0) - 0.5;
                    N = normalize(N + vec3(pore * 0.035, pore * 0.030, 0.0));
                    albedo *= (0.985 + pore * 0.03);
                    // Gentle natural cheek blush and nose warmth relative to head center
                    float dy = vWorldPos.y - uHeadCenter.y;
                    float dx = abs(vWorldPos.x - uHeadCenter.x);
                    if (vWorldPos.z > uHeadCenter.z + 0.03 && dy > -0.075 && dy < 0.025) {
                        float cx = (dx - 0.044) / 0.025;
                        float cy = (dy + 0.022) / 0.022;
                        float cheek = exp(-(cx * cx) - (cy * cy));
                        float nxT = dx / 0.015;
                        float nyT = (dy + 0.026) / 0.016;
                        float noseTip = exp(-(nxT * nxT) - (nyT * nyT));
                        albedo = mix(albedo, uSssColor, clamp(cheek * 0.26 + noseTip * 0.18, 0.0, 0.35));
                    }
                    // Soft stubble/chin warm occlusion shadow on lower face
                    float chinZone = smoothstep(0.04, -0.05, dy) * smoothstep(uHeadCenter.z, uHeadCenter.z + 0.08, vWorldPos.z);
                    ao *= mix(1.0, 0.94, chinZone * 0.45);
                } else if (uMaterialType == 1) {
                    // Hair strand directional grooves
                    float strand = sin(vTexCoord.x * 180.0 + valueNoise(vTexCoord * 28.0) * 6.0);
                    float fineStrand = valueNoise(vec2(vTexCoord.x * 120.0, vTexCoord.y * 18.0));
                    albedo *= (0.82 + fineStrand * 0.34 + strand * 0.06);
                    N = normalize(N + vec3(strand * 0.04, 0.0, 0.0));
                } else if (uMaterialType == 2) {
                    // Tailored knit sweater / studio shawl micro-weave
                    float weaveA = sin(vWorldPos.x * 260.0) * sin(vWorldPos.y * 260.0);
                    float weaveB = valueNoise(vWorldPos.xy * 55.0 + vWorldPos.z * 40.0) - 0.5;
                    albedo *= (0.94 + weaveA * 0.03 + weaveB * 0.07);
                    N = normalize(N + vec3(weaveA * 0.04, weaveB * 0.05, 0.0));
                }
            }

            // Convert sRGB uniform albedo to approximate linear space for accurate PBR lighting
            vec3 linAlbedo = pow(max(albedo, vec3(0.001)), vec3(2.2));
            vec3 linShadow = pow(max(uShadowColor, vec3(0.001)), vec3(2.2));
            vec3 linSss = pow(max(uSssColor, vec3(0.001)), vec3(2.2));

            // Special crisp procedural eyeball shading (sclera + radial hazel iris + pupil + corneal glint)
            if (uMaterialType == 3) {
                vec2 ec = (vTexCoord - vec2(0.5, 0.5)) * 2.0 - uEyeGaze.xy * 0.14;
                float r = length(ec);
                vec3 sclera = pow(vec3(0.95, 0.94, 0.93), vec3(2.2));
                // Subtle warm eyelid shadow over upper eye & corners
                float lidShadow = smoothstep(0.0, 0.72, ec.y) * 0.38;
                float cornerAO = smoothstep(0.45, 0.95, r) * 0.32;
                vec3 eyeCol = sclera * (1.0 - lidShadow - cornerAO);
                if (r < 0.44) {
                    float angle = atan(ec.y, ec.x + 0.00001);
                    float fiber = 0.5 + 0.5 * sin(angle * 28.0 + sin(r * 24.0) * 1.4);
                    vec3 irisOuter = pow(max(uIrisOuter, vec3(0.001)), vec3(2.2));
                    vec3 irisInner = pow(max(uIrisInner, vec3(0.001)), vec3(2.2));
                    vec3 iris = mix(irisInner, irisOuter, smoothstep(0.16, 0.42, r));
                    iris *= (0.78 + fiber * 0.44);
                    // Crisp dark limbal ring
                    float limbal = smoothstep(0.36, 0.44, r);
                    iris = mix(iris, vec3(0.015, 0.012, 0.012), limbal * 0.85);
                    eyeCol = mix(iris, eyeCol, smoothstep(0.42, 0.45, r));
                }
                if (r < 0.19) {
                    eyeCol = mix(vec3(0.008, 0.008, 0.010), eyeCol, smoothstep(0.17, 0.195, r));
                }
                vec3 Heye = normalize(Lkey + V);
                float corneaSpec = pow(max(dot(N, Heye), 0.0001), 140.0);
                // Secondary softbox reflection
                float fillSpec = pow(max(dot(N, normalize(Lfill + V)), 0.0001), 64.0) * 0.28;
                vec3 finalEye = eyeCol * (0.45 + 0.72 * max(dot(N, Lkey), 0.0)) + vec3(1.15) * corneaSpec + uFillLightColor * fillSpec;
                finalEye = pow(max(acesToneMap(finalEye), vec3(0.0001)), vec3(1.0 / 2.2));
                gl_FragColor = vec4(finalEye, 1.0);
                return;
            }

            float NdotLkey = dot(N, Lkey);
            float NdotLfill = max(dot(N, Lfill), 0.0);
            float NdotV = max(dot(N, V), 0.0);
            float fresnel = pow(max(1.0 - NdotV, 0.0001), 3.2);

            vec3 lit = vec3(0.0);

            if (uMaterialType == 0 || uMaterialType == 4) {
                // Pre-integrated wrap Subsurface Scattering for lifelike human skin & lips
                float wrap = 0.36;
                float diffKey = clamp((NdotLkey + wrap) / (1.0 + wrap), 0.0, 1.0);
                float sssD = (NdotLkey + 0.08) / 0.34;
                float sssBand = exp(-(sssD * sssD)) * (uMaterialType == 4 ? 0.55 : 0.42);
                vec3 diffuseTerm = mix(linShadow, linAlbedo, diffKey) + linSss * sssBand * 0.48;
                lit += diffuseTerm * uKeyLightColor * (1.08 * ao);

                // Dual-lobe specular for oily micro-surface skin vs moist lips
                vec3 H = normalize(Lkey + V);
                float NdotH = max(dot(N, H), 0.0001);
                float broadSpec = pow(NdotH, uMaterialType == 4 ? 22.0 : 14.0) * (uMaterialType == 4 ? 0.35 : 0.12);
                float crispSpec = pow(NdotH, uMaterialType == 4 ? 76.0 : 48.0) * (uMaterialType == 4 ? 0.42 : 0.14);
                lit += uKeyLightColor * (broadSpec + crispSpec) * smoothstep(-0.1, 0.3, NdotLkey);

                // Cool fill bounce light & grazing Fresnel rim
                lit += linAlbedo * uFillLightColor * (NdotLfill * 0.42 + 0.08) * ao;
                float rimFactor = fresnel * smoothstep(-0.2, 0.75, dot(N, Lrim) * 0.65 + 0.55);
                lit += mix(uRimLightColor, linSss, 0.25) * rimFactor * (uMaterialType == 4 ? 0.35 : 0.55);
            } else if (uMaterialType == 1) {
                // Anisotropic studio sheen for silky human hair
                float diffKey = clamp((NdotLkey + 0.25) / 1.25, 0.0, 1.0);
                lit += linAlbedo * uKeyLightColor * (diffKey * 0.85 * ao);
                vec3 T = normalize(vec3(0.0, 1.0, 0.0) - N * dot(vec3(0.0, 1.0, 0.0), N) + vec3(0.001, 0.0, 0.0));
                vec3 H = normalize(Lkey + V);
                float TdotH = dot(T, H);
                float aniso = pow(max(sqrt(max(1.0 - TdotH * TdotH, 0.0)), 0.0001), 26.0);
                vec3 H2 = normalize(Lrim + V);
                float TdotH2 = dot(T, H2);
                float anisoRim = pow(max(sqrt(max(1.0 - TdotH2 * TdotH2, 0.0)), 0.0001), 18.0);
                lit += uKeyLightColor * aniso * 0.28 * max(NdotLkey + 0.3, 0.0);
                lit += uRimLightColor * (anisoRim * 0.38 + fresnel * 0.45);
                lit += linAlbedo * uFillLightColor * (NdotLfill * 0.26);
            } else if (uMaterialType == 2) {
                // Soft knit fabric with velvet grazing sheen
                float diffKey = clamp((NdotLkey + 0.20) / 1.20, 0.0, 1.0);
                lit += mix(linShadow, linAlbedo, diffKey) * uKeyLightColor * (0.98 * ao);
                lit += linAlbedo * uFillLightColor * (NdotLfill * 0.36 + 0.06) * ao;
                float velvetSheen = pow(max(1.0 - NdotV, 0.0001), 2.4) * 0.28;
                lit += mix(linAlbedo * 1.4, uRimLightColor, 0.42) * velvetSheen;
                lit += uRimLightColor * fresnel * 0.36;
            } else if (uMaterialType == 5) {
                // Glossy keratin fingernails
                float diffKey = max(NdotLkey, 0.0);
                vec3 H = normalize(Lkey + V);
                float nailSpec = pow(max(dot(N, H), 0.0001), 82.0) * 0.65;
                lit += linAlbedo * (uKeyLightColor * diffKey + uFillLightColor * NdotLfill * 0.35);
                lit += uKeyLightColor * nailSpec;
            } else {
                // Satin metallic accent piping
                float diffKey = max(NdotLkey, 0.0);
                vec3 H = normalize(Lkey + V);
                float metalSpec = pow(max(dot(N, H), 0.0001), 42.0) * 0.55;
                lit += linAlbedo * (uKeyLightColor * (diffKey * 0.9 + 0.2) + uFillLightColor * 0.25);
                lit += mix(uKeyLightColor, linAlbedo, 0.4) * metalSpec + uRimLightColor * fresnel * 0.4;
            }

            // Hemispheric studio ambient bounce
            float hemi = N.y * 0.5 + 0.5;
            vec3 ambient = mix(uAmbientColor * 0.55, uAmbientColor * 1.15, hemi) * linAlbedo * ao;
            vec3 finalLinear = lit + ambient;

            // ACES Filmic tone mapping + gamma encoding
            vec3 mapped = acesToneMap(finalLinear);
            vec3 gammaCol = pow(max(mapped, vec3(0.0001)), vec3(1.0 / 2.2));
            gl_FragColor = vec4(gammaCol, 1.0);
        }
    """

    const val BACKDROP_VERTEX_SHADER = """
        attribute vec2 aPos;
        varying vec2 vUv;
        void main() {
            vUv = aPos * 0.5 + 0.5;
            gl_Position = vec4(aPos, 0.999, 1.0);
        }
    """

    const val BACKDROP_FRAGMENT_SHADER = """
        precision mediump float;
        uniform vec3 uTopColor;
        uniform vec3 uMidColor;
        uniform vec3 uBotColor;
        uniform vec3 uSpotColor;
        uniform vec3 uAccentColor;
        uniform float uTime;
        varying vec2 vUv;

        void main() {
            vec2 uv = vUv;
            vec3 grad = mix(uBotColor, uMidColor, smoothstep(0.0, 0.48, uv.y));
            grad = mix(grad, uTopColor, smoothstep(0.45, 1.0, uv.y));

            // Soft studio cyclorama key spotlight halo behind the signer
            float sx = (uv.x - 0.50) / 0.44;
            float sy = (uv.y - 0.56) / 0.42;
            float spot = exp(-(sx * sx) - (sy * sy));
            grad += uSpotColor * (spot * 0.24);

            // Subtle warm atmospheric rim bloom on side
            float wx = (uv.x - 0.20) / 0.34;
            float wy = (uv.y - 0.68) / 0.38;
            float warm = exp(-(wx * wx) - (wy * wy));
            grad += uAccentColor * (warm * 0.14);

            // Soft studio vignette around frame edges
            float vig = 1.0 - smoothstep(0.45, 1.08, length((uv - vec2(0.5, 0.52)) * vec2(1.15, 1.0)));
            grad *= (0.68 + 0.32 * vig);

            gl_FragColor = vec4(clamp(grad, 0.0, 1.0), 1.0);
        }
    """

    const val LINE_VERTEX_SHADER = """
        uniform mat4 uMvpMatrix;
        attribute vec3 aPosition;
        attribute float aAlpha;
        varying float vAlpha;
        void main() {
            vAlpha = aAlpha;
            gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
        }
    """

    const val LINE_FRAGMENT_SHADER = """
        precision mediump float;
        uniform vec3 uColor;
        uniform float uOpacity;
        varying float vAlpha;
        void main() {
            gl_FragColor = vec4(uColor, clamp(vAlpha * uOpacity, 0.0, 1.0));
        }
    """

    fun compileProgram(vertexSrc: String, fragmentSrc: String): Int {
        val vs = loadShader(GLES20.GL_VERTEX_SHADER, vertexSrc)
        val fs = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentSrc)
        if (vs == 0 || fs == 0) {
            if (vs != 0) GLES20.glDeleteShader(vs)
            if (fs != 0) GLES20.glDeleteShader(fs)
            return 0
        }
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        GLES20.glDeleteShader(vs)
        GLES20.glDeleteShader(fs)

        val linkStatus = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linkStatus, 0)
        if (linkStatus[0] == 0) {
            Log.e(TAG, "Program link error: ${GLES20.glGetProgramInfoLog(program)}")
            GLES20.glDeleteProgram(program)
            return 0
        }
        return program
    }

    private fun loadShader(type: Int, code: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, code)
        GLES20.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            Log.e(TAG, "Shader compile error ($type): ${GLES20.glGetShaderInfoLog(shader)}")
            GLES20.glDeleteShader(shader)
            return 0
        }
        return shader
    }
}
