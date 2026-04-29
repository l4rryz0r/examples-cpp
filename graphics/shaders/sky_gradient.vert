#version 450

layout(location = 0) in vec2 a_position;

layout(location = 0) out vec3 v_dir;

uniform mat4 u_invViewProj;

void main() {
    vec4 clip = vec4(a_position, 0.0, 1.0);
    vec4 worldFar = u_invViewProj * clip;
    v_dir = normalize(worldFar.xyz / worldFar.w);
    gl_Position = clip;
}
