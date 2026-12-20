#version 330 core

uniform mat4 inverse_roof_matrix;
uniform vec3 cam_pos;
uniform vec3 proj_params;

out vec3 vRay;

const vec2 TRI_NDC[3] = vec2[3](
    vec2(-1.0, -1.0),
    vec2( 3.0, -1.0),
    vec2(-1.0,  3.0)
);

void main() {
    vec2 ndc = TRI_NDC[gl_VertexID];
    gl_Position = vec4(ndc, 0.0, 1.0);
    vec4 p0 = inverse_roof_matrix * vec4(ndc, 0.0, 1.0);
    vec3 w0 = p0.xyz / p0.w;
    vRay = (w0 - cam_pos) / proj_params.z;
}
