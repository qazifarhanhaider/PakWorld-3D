package com.example.engine3d

import android.opengl.GLES30
import android.util.Log

object GlShaderUtils {
    private const val TAG = "GlShaderUtils"

    fun createProgram(vertexSource: String, fragmentSource: String): Int {
        val vs = compileShader(GLES30.GL_VERTEX_SHADER, vertexSource)
        val fs = compileShader(GLES30.GL_FRAGMENT_SHADER, fragmentSource)
        val prog = GLES30.glCreateProgram()
        GLES30.glAttachShader(prog, vs)
        GLES30.glAttachShader(prog, fs)
        GLES30.glLinkProgram(prog)
        val linkStatus = IntArray(1)
        GLES30.glGetProgramiv(prog, GLES30.GL_LINK_STATUS, linkStatus, 0)
        if (linkStatus[0] == 0) {
            val log = GLES30.glGetProgramInfoLog(prog)
            Log.e(TAG, "Program link error: $log")
            GLES30.glDeleteProgram(prog)
            return 0
        }
        GLES30.glDeleteShader(vs)
        GLES30.glDeleteShader(fs)
        return prog
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, source)
        GLES30.glCompileShader(shader)
        val status = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES30.glGetShaderInfoLog(shader)
            Log.e(TAG, "Shader compile error ($type): $log")
        }
        return shader
    }

    const val LIT_VERTEX_SHADER = """#version 300 es
layout(location = 0) in vec3 aPosition;
layout(location = 1) in vec3 aNormal;
layout(location = 2) in vec2 aTexCoord;

uniform mat4 uMvpMatrix;
uniform mat4 uModelMatrix;
uniform mat3 uNormalMatrix;

out vec3 vWorldPos;
out vec3 vWorldNormal;
out vec2 vTexCoord;

void main() {
    vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
    vWorldPos = worldPos.xyz;
    vWorldNormal = normalize(uNormalMatrix * aNormal);
    vTexCoord = aTexCoord;
    gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
}
"""

    const val LIT_FRAGMENT_SHADER = """#version 300 es
precision mediump float;

in vec3 vWorldPos;
in vec3 vWorldNormal;
in vec2 vTexCoord;

uniform vec4 uBaseColor;
uniform int uUseTexture;
uniform sampler2D uTexture;
uniform vec3 uSunDir;
uniform vec3 uSunColor;
uniform vec3 uSkyColor;
uniform vec3 uHorizonColor;
uniform float uAmbient;
uniform vec3 uCameraPos;
uniform float uFogDensity;
uniform float uHighlight;

out vec4 fragColor;

void main() {
    vec4 texColor = uUseTexture == 1 ? texture(uTexture, vTexCoord) : vec4(1.0);
    vec4 albedo = uBaseColor * texColor;
    if (albedo.a < 0.05) discard;

    vec3 N = normalize(vWorldNormal);
    vec3 L = normalize(uSunDir);
    vec3 V = normalize(uCameraPos - vWorldPos);
    vec3 H = normalize(L + V);

    float diff = max(dot(N, L), 0.0);
    float hemi = 0.5 + 0.5 * N.y;
    vec3 ambientColor = mix(vec3(0.18, 0.16, 0.14), uSkyColor * 0.7 + vec3(0.25), hemi) * uAmbient;

    float spec = pow(max(dot(N, H), 0.0), 32.0) * 0.22;
    vec3 lit = albedo.rgb * (ambientColor + uSunColor * diff * 0.88) + uSunColor * spec;

    // Selection glow rim
    if (uHighlight > 0.01) {
        float fresnel = pow(1.0 - max(dot(N, V), 0.0), 2.0);
        lit = mix(lit, vec3(0.06, 0.85, 0.68), uHighlight * (0.28 + 0.5 * fresnel));
    }

    // Distance atmospheric fog
    float dist = length(uCameraPos - vWorldPos);
    float fogFactor = clamp(1.0 - exp(-dist * uFogDensity), 0.0, 0.85);
    vec3 finalRgb = mix(lit, uHorizonColor, fogFactor);

    fragColor = vec4(finalRgb, albedo.a);
}
"""

    const val LINE_VERTEX_SHADER = """#version 300 es
layout(location = 0) in vec3 aPosition;
uniform mat4 uMvpMatrix;
void main() {
    gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
}
"""

    const val LINE_FRAGMENT_SHADER = """#version 300 es
precision mediump float;
uniform vec4 uColor;
out vec4 fragColor;
void main() {
    fragColor = uColor;
}
"""

    const val SKY_VERTEX_SHADER = """#version 300 es
layout(location = 0) in vec2 aPos;
out vec2 vUv;
void main() {
    vUv = aPos * 0.5 + 0.5;
    gl_Position = vec4(aPos, 0.9999, 1.0);
}
"""

    const val SKY_FRAGMENT_SHADER = """#version 300 es
precision mediump float;
in vec2 vUv;
uniform vec3 uZenithColor;
uniform vec3 uHorizonColor;
out vec4 fragColor;
void main() {
    float t = smoothstep(0.0, 0.88, vUv.y);
    vec3 col = mix(uHorizonColor, uZenithColor, t);
    fragColor = vec4(col, 1.0);
}
"""
}
