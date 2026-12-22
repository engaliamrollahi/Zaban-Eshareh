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
        uniform float uHasBeard;
        uniform float uIsAnimatedStyle;
        uniform vec3 uBeardColor;
        uniform int uRenderPipeline; // 0=standard GL, 1=Unreal MetaHuman shader, 2=Unity HDRP shader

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

        // High-contrast cinematic curve inspired by Unreal Engine 5 ACES Filmic grading
        vec3 unrealFilmicGrade(vec3 x) {
            vec3 graded = x * vec3(1.04, 1.01, 0.98);
            graded = acesToneMap(graded * 1.12);
            // Subtle cool shadow separation & crisp warm highlights
            float lum = dot(graded, vec3(0.2126, 0.7152, 0.0722));
            vec3 coolLift = vec3(-0.008, 0.004, 0.020) * (1.0 - smoothstep(0.0, 0.42, lum));
            vec3 warmPeak = vec3(0.018, 0.006, -0.008) * smoothstep(0.55, 1.0, lum);
            return clamp(graded + coolLift + warmPeak, 0.0, 1.0);
        }

        // Clean lifted midtone curve inspired by Unity HDRP Neutral tone mapping
        vec3 unityHdrpGrade(vec3 x) {
            vec3 soft = x * 1.06 + vec3(0.012);
            vec3 mapped = soft / (soft + vec3(0.88));
            mapped = mix(mapped, acesToneMap(x * 1.02), 0.35);
            float lum = dot(mapped, vec3(0.2126, 0.7152, 0.0722));
            // Slight saturation lift for crisp studio clarity
            return clamp(mix(vec3(lum), mapped, 1.14), 0.0, 1.0);
        }

        vec3 applyPipelineToneMap(vec3 linCol) {
            if (uRenderPipeline == 1) return unrealFilmicGrade(linCol);
            if (uRenderPipeline == 2) return unityHdrpGrade(linCol);
            return acesToneMap(linCol);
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
                    float poreScale = uRenderPipeline == 1 ? 235.0 : 185.0;
                    float poreAmp = uRenderPipeline == 1 ? 0.056 : (uRenderPipeline == 2 ? 0.032 : 0.035);
                    float pore = valueNoise(vWorldPos.xy * poreScale + vWorldPos.z * 95.0) - 0.5;
                    N = normalize(N + vec3(pore * poreAmp, pore * (poreAmp * 0.88), 0.0));
                    albedo *= (0.985 + pore * (uRenderPipeline == 1 ? 0.048 : 0.03));
                    // Gentle natural cheek blush and nose warmth relative to head center
                    float dy = vWorldPos.y - uHeadCenter.y;
                    float dx = abs(vWorldPos.x - uHeadCenter.x);
                    if (vWorldPos.z > uHeadCenter.z + 0.025 && dy > -0.095 && dy < 0.030) {
                        float cx = (dx - 0.043) / (uIsAnimatedStyle > 0.5 ? 0.028 : 0.024);
                        float cy = (dy + 0.018) / (uIsAnimatedStyle > 0.5 ? 0.024 : 0.021);
                        float cheek = exp(-(cx * cx) - (cy * cy));
                        float nxT = dx / 0.016;
                        float nyT = (dy + 0.024) / 0.017;
                        float noseTip = exp(-(nxT * nxT) - (nyT * nyT));
                        float blushBoost = (uIsAnimatedStyle > 0.5 ? 0.42 : 0.24) * (uRenderPipeline == 1 ? 1.18 : 1.0);
                        albedo = mix(albedo, uSssColor, clamp(cheek * blushBoost + noseTip * (blushBoost * 0.72), 0.0, 0.54));
                    }
                    // Realistic groomed beard & mustache stubble for male characters
                    if (uHasBeard > 0.05 && vWorldPos.z > uHeadCenter.z + 0.005) {
                        float jawMask = smoothstep(-0.026, -0.048, dy) * smoothstep(-0.125, -0.105, dy);
                        float sideMask = smoothstep(0.088, 0.055, dx);
                        float cheekEdge = smoothstep(0.045, 0.072, dx) * smoothstep(-0.012, -0.044, dy);
                        float jawLine = clamp(jawMask * sideMask + cheekEdge * 0.72, 0.0, 1.0);
                        // Carve clean opening around lips
                        float mouthClear = 1.0 - smoothstep(0.026, 0.009, dx) * (1.0 - smoothstep(0.006, 0.018, abs(dy + 0.055)));
                        // Subtle mustache strip above upper lip
                        float stacheY = 1.0 - smoothstep(0.005, 0.013, abs(dy + 0.040));
                        float stacheX = smoothstep(0.032, 0.016, dx);
                        float stache = stacheY * stacheX * 0.92;
                        float stubbleNoise = valueNoise(vWorldPos.xy * 340.0 + vWorldPos.z * 210.0);
                        float beardMask = clamp(max(jawLine * mouthClear, stache), 0.0, 1.0);
                        float density = beardMask * uHasBeard * (0.48 + 0.42 * stubbleNoise);
                        albedo = mix(albedo, uBeardColor, clamp(density * (uRenderPipeline == 1 ? 0.76 : 0.68), 0.0, 0.80));
                        ao *= mix(1.0, 0.84, beardMask * uHasBeard * 0.58);
                    }
                    // Soft chin warm occlusion shadow on lower face
                    float chinZone = smoothstep(0.04, -0.05, dy) * smoothstep(uHeadCenter.z, uHeadCenter.z + 0.08, vWorldPos.z);
                    ao *= mix(1.0, 0.92, chinZone * (uRenderPipeline == 1 ? 0.55 : 0.42));
                } else if (uMaterialType == 1) {
                    // Hair strand directional grooves (sharper strand relief in MetaHuman shader)
                    float strand = sin(vTexCoord.x * (uRenderPipeline == 1 ? 220.0 : 180.0) + valueNoise(vTexCoord * 28.0) * 6.0);
                    float fineStrand = valueNoise(vec2(vTexCoord.x * 140.0, vTexCoord.y * 18.0));
                    albedo *= (0.80 + fineStrand * 0.36 + strand * (uRenderPipeline == 1 ? 0.09 : 0.06));
                    N = normalize(N + vec3(strand * (uRenderPipeline == 1 ? 0.065 : 0.04), 0.0, 0.0));
                } else if (uMaterialType == 2) {
                    // Tailored knit sweater / studio shawl micro-weave
                    float weaveA = sin(vWorldPos.x * 260.0) * sin(vWorldPos.y * 260.0);
                    float weaveB = valueNoise(vWorldPos.xy * 55.0 + vWorldPos.z * 40.0) - 0.5;
                    float weaveDepth = uRenderPipeline == 1 ? 0.075 : 0.045;
                    albedo *= (0.94 + weaveA * (weaveDepth * 0.65) + weaveB * 0.07);
                    N = normalize(N + vec3(weaveA * weaveDepth, weaveB * weaveDepth, 0.0));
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
                float irisRad = uIsAnimatedStyle > 0.5 ? 0.52 : 0.44;
                float pupilRad = uIsAnimatedStyle > 0.5 ? 0.25 : 0.19;
                vec3 sclera = pow(vec3(0.96, 0.95, 0.94), vec3(2.2));
                // Subtle warm eyelid shadow over upper eye & corners
                float lidShadow = smoothstep(0.0, 0.72, ec.y) * (uIsAnimatedStyle > 0.5 ? 0.26 : 0.38);
                float cornerAO = smoothstep(0.48, 0.96, r) * 0.28;
                vec3 eyeCol = sclera * (1.0 - lidShadow - cornerAO);
                if (r < irisRad) {
                    float angle = atan(ec.y, ec.x + 0.00001);
                    float fiberFreq = uRenderPipeline == 2 ? 34.0 : 28.0;
                    float fiber = 0.5 + 0.5 * sin(angle * fiberFreq + sin(r * 24.0) * 1.4);
                    vec3 irisOuter = pow(max(uIrisOuter, vec3(0.001)), vec3(2.2));
                    vec3 irisInner = pow(max(uIrisInner, vec3(0.001)), vec3(2.2));
                    vec3 iris = mix(irisInner, irisOuter, smoothstep(pupilRad, irisRad - 0.02, r));
                    float irisGain = (uIsAnimatedStyle > 0.5 ? 0.96 : 0.80) + (uRenderPipeline == 2 ? 0.16 : 0.0);
                    iris *= irisGain + fiber * (uRenderPipeline == 2 ? 0.52 : 0.42);
                    // Crisp dark limbal ring (stronger depth in MetaHuman shader)
                    float limbal = smoothstep(irisRad - 0.09, irisRad, r);
                    iris = mix(iris, vec3(0.012, 0.010, 0.010), limbal * (uRenderPipeline == 1 ? 0.95 : 0.85));
                    eyeCol = mix(iris, eyeCol, smoothstep(irisRad - 0.02, irisRad + 0.01, r));
                }
                if (r < pupilRad) {
                    eyeCol = mix(vec3(0.006, 0.006, 0.008), eyeCol, smoothstep(pupilRad - 0.02, pupilRad + 0.005, r));
                }
                vec3 Heye = normalize(Lkey + V);
                float corneaPow = uRenderPipeline == 1 ? 185.0 : (uIsAnimatedStyle > 0.5 ? 95.0 : 140.0);
                float corneaSpec = pow(max(dot(N, Heye), 0.0001), corneaPow) * (uRenderPipeline == 1 ? 1.32 : 1.0);
                // Secondary bright softbox reflection dot
                float sx1 = (ec.x - 0.16) / 0.12;
                float sy1 = (ec.y - 0.18) / 0.12;
                float dot1Base = uIsAnimatedStyle > 0.5 ? 0.92 : (uRenderPipeline == 1 ? 0.58 : (uRenderPipeline == 2 ? 0.65 : 0.35));
                float dot1 = exp(-(sx1 * sx1) - (sy1 * sy1)) * dot1Base;
                float sx2 = (ec.x + 0.20) / 0.07;
                float sy2 = (ec.y + 0.14) / 0.07;
                float dot2Base = uIsAnimatedStyle > 0.5 ? 0.48 : (uRenderPipeline == 1 ? 0.32 : (uRenderPipeline == 2 ? 0.22 : 0.0));
                float dot2 = exp(-(sx2 * sx2) - (sy2 * sy2)) * dot2Base;
                float fillSpec = pow(max(dot(N, normalize(Lfill + V)), 0.0001), 64.0) * (uRenderPipeline == 2 ? 0.42 : 0.28);
                vec3 finalEye = eyeCol * (0.48 + 0.72 * max(dot(N, Lkey), 0.0)) + vec3(1.18) * (corneaSpec + dot1 + dot2) + uFillLightColor * fillSpec;
                finalEye = pow(max(applyPipelineToneMap(finalEye), vec3(0.0001)), vec3(1.0 / 2.2));
                gl_FragColor = vec4(finalEye, 1.0);
                return;
            }

            float NdotLkey = dot(N, Lkey);
            float NdotLfill = max(dot(N, Lfill), 0.0);
            float NdotV = max(dot(N, V), 0.0);
            float fresnel = pow(max(1.0 - NdotV, 0.0001), 3.2);

            vec3 lit = vec3(0.0);

            if (uMaterialType == 0 || uMaterialType == 4) {
                // Pre-integrated wrap Subsurface Scattering tuned per render pipeline
                float wrap = uIsAnimatedStyle > 0.5 ? 0.52 : (uRenderPipeline == 1 ? 0.44 : (uRenderPipeline == 2 ? 0.48 : 0.36));
                float diffKey = clamp((NdotLkey + wrap) / (1.0 + wrap), 0.0, 1.0);
                float sssWidth = uRenderPipeline == 1 ? 0.46 : (uIsAnimatedStyle > 0.5 ? 0.42 : 0.34);
                float sssD = (NdotLkey + 0.08) / sssWidth;
                float sssGain = uMaterialType == 4 ? 0.58 : (uRenderPipeline == 1 ? 0.74 : (uIsAnimatedStyle > 0.5 ? 0.62 : 0.42));
                float sssBand = exp(-(sssD * sssD)) * sssGain;
                vec3 sssTint = uRenderPipeline == 2 ? mix(linSss, vec3(0.95, 0.78, 0.62), 0.28) : linSss;
                vec3 diffuseTerm = mix(linShadow, linAlbedo, diffKey) + sssTint * sssBand * 0.52;
                lit += diffuseTerm * uKeyLightColor * (1.08 * ao);

                // Dual-lobe specular for oily micro-surface skin vs moist lips
                vec3 H = normalize(Lkey + V);
                float NdotH = max(dot(N, H), 0.0001);
                float broadAmp = uMaterialType == 4 ? 0.38 : (uRenderPipeline == 1 ? 0.19 : (uRenderPipeline == 2 ? 0.15 : 0.12));
                float crispAmp = uMaterialType == 4 ? 0.48 : (uRenderPipeline == 1 ? 0.26 : (uRenderPipeline == 2 ? 0.22 : 0.14));
                float broadSpec = pow(NdotH, uMaterialType == 4 ? 22.0 : 14.0) * broadAmp;
                float crispSpec = pow(NdotH, uMaterialType == 4 ? 84.0 : (uRenderPipeline == 1 ? 68.0 : 48.0)) * crispAmp;
                lit += uKeyLightColor * (broadSpec + crispSpec) * smoothstep(-0.1, 0.3, NdotLkey);

                // Cool fill bounce light & grazing Fresnel peach-fuzz sheen
                lit += linAlbedo * uFillLightColor * (NdotLfill * (uRenderPipeline == 2 ? 0.50 : 0.42) + 0.08) * ao;
                float rimFactor = fresnel * smoothstep(-0.2, 0.75, dot(N, Lrim) * 0.65 + 0.55);
                float rimStrength = uMaterialType == 4 ? 0.38 : (uRenderPipeline == 2 ? 0.82 : (uRenderPipeline == 1 ? 0.72 : 0.55));
                vec3 rimTint = uRenderPipeline == 2 ? mix(uRimLightColor, vec3(0.75, 0.94, 1.0), 0.38) : mix(uRimLightColor, linSss, 0.25);
                lit += rimTint * rimFactor * rimStrength;
                if (uRenderPipeline == 1 && uMaterialType == 0) {
                    // Subtle peach-fuzz velvet grazing sheen characteristic of MetaHuman skin
                    float peachFuzz = pow(max(1.0 - NdotV, 0.0001), 2.15) * 0.18;
                    lit += mix(linAlbedo, linSss, 0.35) * peachFuzz * max(NdotLkey + 0.35, 0.15);
                }
            } else if (uMaterialType == 1) {
                // Kajiya-Kay dual-band anisotropic studio sheen for silky hair
                float diffKey = clamp((NdotLkey + 0.25) / 1.25, 0.0, 1.0);
                lit += linAlbedo * uKeyLightColor * (diffKey * 0.88 * ao);
                vec3 T = normalize(vec3(0.0, 1.0, 0.0) - N * dot(vec3(0.0, 1.0, 0.0), N) + vec3(0.001, 0.0, 0.0));
                vec3 Tshift1 = normalize(T + N * 0.12);
                vec3 H = normalize(Lkey + V);
                float TdotH = dot(Tshift1, H);
                float aniso = pow(max(sqrt(max(1.0 - TdotH * TdotH, 0.0)), 0.0001), uRenderPipeline == 1 ? 36.0 : 26.0);
                vec3 Tshift2 = normalize(T - N * 0.16);
                float TdotH2 = dot(Tshift2, normalize(Lrim + V));
                float anisoRim = pow(max(sqrt(max(1.0 - TdotH2 * TdotH2, 0.0)), 0.0001), 20.0);
                float hairSpecMult = uRenderPipeline == 1 ? 0.44 : (uRenderPipeline == 2 ? 0.38 : 0.28);
                lit += mix(uKeyLightColor, linSss, 0.22) * aniso * hairSpecMult * max(NdotLkey + 0.3, 0.0);
                lit += uRimLightColor * (anisoRim * (uRenderPipeline == 1 ? 0.56 : 0.38) + fresnel * (uRenderPipeline == 2 ? 0.62 : 0.45));
                lit += linAlbedo * uFillLightColor * (NdotLfill * 0.28);
            } else if (uMaterialType == 2) {
                // Soft knit fabric with velvet grazing sheen
                float diffKey = clamp((NdotLkey + 0.20) / 1.20, 0.0, 1.0);
                lit += mix(linShadow, linAlbedo, diffKey) * uKeyLightColor * (0.98 * ao);
                lit += linAlbedo * uFillLightColor * (NdotLfill * 0.38 + 0.06) * ao;
                float velvetSheen = pow(max(1.0 - NdotV, 0.0001), 2.4) * (uRenderPipeline == 1 ? 0.38 : 0.28);
                lit += mix(linAlbedo * 1.4, uRimLightColor, 0.42) * velvetSheen;
                lit += uRimLightColor * fresnel * (uRenderPipeline == 2 ? 0.50 : 0.36);
            } else if (uMaterialType == 5) {
                // Glossy keratin fingernails
                float diffKey = max(NdotLkey, 0.0);
                vec3 H = normalize(Lkey + V);
                float nailSpec = pow(max(dot(N, H), 0.0001), uRenderPipeline == 1 ? 105.0 : 82.0) * (uRenderPipeline == 0 ? 0.65 : 0.85);
                lit += linAlbedo * (uKeyLightColor * diffKey + uFillLightColor * NdotLfill * 0.35);
                lit += uKeyLightColor * nailSpec;
            } else {
                // Satin metallic accent piping
                float diffKey = max(NdotLkey, 0.0);
                vec3 H = normalize(Lkey + V);
                float metalSpec = pow(max(dot(N, H), 0.0001), 46.0) * (uRenderPipeline == 0 ? 0.55 : 0.78);
                lit += linAlbedo * (uKeyLightColor * (diffKey * 0.9 + 0.2) + uFillLightColor * 0.25);
                lit += mix(uKeyLightColor, linAlbedo, 0.4) * metalSpec + uRimLightColor * fresnel * 0.45;
            }

            // Hemispheric studio ambient bounce
            float hemi = N.y * 0.5 + 0.5;
            float ambMult = uRenderPipeline == 2 ? 1.24 : (uRenderPipeline == 1 ? 0.94 : 1.0);
            vec3 ambient = mix(uAmbientColor * 0.55, uAmbientColor * 1.15, hemi) * linAlbedo * (ao * ambMult);
            vec3 finalLinear = lit + ambient;

            // Pipeline-specific filmic tone mapping + gamma encoding
            vec3 mapped = applyPipelineToneMap(finalLinear);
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
        uniform int uRenderPipeline;
        varying vec2 vUv;

        void main() {
            vec2 uv = vUv;
            vec3 grad = mix(uBotColor, uMidColor, smoothstep(0.0, 0.48, uv.y));
            grad = mix(grad, uTopColor, smoothstep(0.45, 1.0, uv.y));

            // Soft studio cyclorama key spotlight halo behind the signer
            float sx = (uv.x - 0.50) / (uRenderPipeline == 2 ? 0.52 : 0.44);
            float sy = (uv.y - 0.56) / (uRenderPipeline == 2 ? 0.48 : 0.42);
            float spot = exp(-(sx * sx) - (sy * sy));
            float spotBoost = uRenderPipeline == 1 ? 0.30 : (uRenderPipeline == 2 ? 0.36 : 0.24);
            grad += uSpotColor * (spot * spotBoost);

            // Subtle warm atmospheric rim bloom on side (stronger cinema halo in MetaHuman mode)
            float wx = (uv.x - 0.20) / 0.34;
            float wy = (uv.y - 0.68) / 0.38;
            float warm = exp(-(wx * wx) - (wy * wy));
            grad += uAccentColor * (warm * (uRenderPipeline == 1 ? 0.22 : 0.14));

            // Soft studio vignette around frame edges
            float vig = 1.0 - smoothstep(0.45, 1.08, length((uv - vec2(0.5, 0.52)) * vec2(1.15, 1.0)));
            float vigFloor = uRenderPipeline == 1 ? 0.58 : (uRenderPipeline == 2 ? 0.78 : 0.68);
            grad *= (vigFloor + (1.0 - vigFloor) * vig);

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
