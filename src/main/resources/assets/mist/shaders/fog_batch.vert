#version 330
layout(location=0) in vec3 position;
layout(location=1) in vec2 texcoord;
layout(location=2) in vec3 metadata;
uniform mat4 roof_matrix;
out vec2 uv;
flat out vec3 plane_data;
out float x_coord;
out float y_coord;
out float z_coord;
void main() {
    gl_Position = roof_matrix * vec4(position, 1);
    uv = texcoord;
    plane_data = metadata;
    x_coord = gl_Position.x;
    y_coord = gl_Position.y;
    z_coord = gl_Position.z;
}
