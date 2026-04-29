#version 450

layout(location = 0) in vec3 v_dir;

layout(location = 0) out vec4 o_color;

uniform vec3 u_skyTop;
uniform vec3 u_skyBottom;
uniform float u_skyBlendCoef;
uniform vec3 u_sunDir;
uniform vec3 u_sunColor;
uniform float u_sunSize;

#define PI 3.14159265359

float hemilight(vec3 d) {
    float y = clamp(d.y * 0.5 + 0.5, 0.0, 1.0);
    return pow(y, u_skyBlendCoef);
}

void main() {
    vec3 dir = normalize(v_dir);
    float t = hemilight(dir);
    vec3 grad = mix(u_skyBottom, u_skyTop, t);

    vec3 sunDir = normalize(u_sunDir);
    float sunDot = max(dot(dir, sunDir), 0.0);
    float sunDisk = smoothstep(1.0 - u_sunSize, 1.0, sunDot);
    float corona = pow(sunDot, 256.0) * 0.35;

    vec3 col = grad + u_sunColor * (sunDisk + corona);
    o_color = vec4(col, 1.0);
}
