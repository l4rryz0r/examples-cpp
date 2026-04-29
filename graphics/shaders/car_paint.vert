#version 450

layout(location = 0) in vec3 a_position;
layout(location = 1) in vec3 a_normal;

layout(set = 0, binding = 0) uniform FrameUbo {
    mat4 u_model;
    mat4 u_view;
    mat4 u_proj;
    vec3 u_cameraPos;
    float u_pad0;
} frame;

layout(location = 0) out vec3 v_worldPos;
layout(location = 1) out vec3 v_normal;

void main() {
    vec4 wp = frame.u_model * vec4(a_position, 1.0);
    v_worldPos = wp.xyz;
    mat3 nMat = mat3(transpose(inverse(frame.u_model)));
    v_normal = normalize(nMat * a_normal);
    gl_Position = frame.u_proj * frame.u_view * wp;
}
