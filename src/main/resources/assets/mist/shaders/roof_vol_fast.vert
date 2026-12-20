#version 120

uniform mat4 inverse_roof_matrix;
uniform vec3 cam_pos;
uniform vec3 proj_params;

varying vec3 vRay;

void main() {
    vec2 ndc = gl_Vertex.xy;
    gl_Position = vec4(ndc, 0.0, 1.0);
    vec4 p0 = inverse_roof_matrix * vec4(ndc, 0.0, 1.0);
    vec3 w0 = p0.xyz / p0.w;
    vRay = (w0 - cam_pos) / proj_params.z;
}
