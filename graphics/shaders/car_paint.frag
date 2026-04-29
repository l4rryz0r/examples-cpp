#version 450

layout(location = 0) in vec3 v_worldPos;
layout(location = 1) in vec3 v_normal;

layout(location = 0) out vec4 o_color;

layout(set = 0, binding = 0) uniform FrameUbo {
    mat4 u_model;
    mat4 u_view;
    mat4 u_proj;
    vec3 u_cameraPos;
    float u_pad0;
} frame;

layout(set = 0, binding = 1) uniform MaterialUbo {
    vec3 u_baseColor;
    float u_metallic;
    float u_roughness;
    vec3 u_skyTop;
    vec3 u_skyBottom;
    vec3 u_sunDir;
    vec3 u_sunColor;
} mat;

#define PI 3.14159265359

vec3 fresnelSchlick(float cosTheta, vec3 F0) {
    return F0 + (1.0 - F0) * pow(1.0 - cosTheta, 5.0);
}

/// Отражение окружения без кубампа: тот же градиент, что и у неба (цвета с CPU по тем же ключам, что и небо).
vec3 sampleHemisphereGradient(vec3 r) {
    float y = clamp(r.y * 0.5 + 0.5, 0.0, 1.0);
    return mix(mat.u_skyBottom, mat.u_skyTop, y);
}

void main() {
    vec3 N = normalize(v_normal);
    vec3 V = normalize(frame.u_cameraPos - v_worldPos);
    vec3 L = normalize(mat.u_sunDir);
    vec3 H = normalize(V + L);

    float NdotV = max(dot(N, V), 0.001);
    float NdotL = max(dot(N, L), 0.0);
    float NdotH = max(dot(N, H), 0.0);

    vec3 R = reflect(-V, N);
    vec3 env = sampleHemisphereGradient(normalize(R));

    vec3 F0 = mix(vec3(0.04), mat.u_baseColor, mat.u_metallic);
    vec3 F = fresnelSchlick(NdotV, F0);

    float alpha = mat.u_roughness * mat.u_roughness;
    float denom = NdotH * NdotH * (alpha * alpha - 1.0) + 1.0;
    float D = alpha * alpha / (PI * denom * denom);
    float k = (mat.u_roughness + 1.0);
    k = k * k / 8.0;
    float G = (NdotV / (NdotV * (1.0 - k) + k)) * (NdotL / (NdotL * (1.0 - k) + k));

    vec3 specBrdf = vec3(D * G) * F / max(4.0 * NdotV * NdotL, 0.001);
    vec3 diff = (1.0 - F) * (1.0 - mat.u_metallic) * mat.u_baseColor / PI;

    vec3 sunSpec = mat.u_sunColor * specBrdf * NdotL;
    vec3 diffuse = diff * mat.u_sunColor * NdotL;

    float reflAmount = mix(0.25, 0.95, mat.u_metallic);
    vec3 reflected = env * F * reflAmount;

    vec3 color = diffuse + sunSpec + reflected;
    color = color / (color + vec3(1.0));
    o_color = vec4(pow(color, vec3(1.0 / 2.2)), 1.0);
}
