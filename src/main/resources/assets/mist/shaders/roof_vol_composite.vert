#version 120
uniform mat4 roof_matrix;
uniform vec3 box_min;
uniform vec3 box_size;
void main() {
    gl_Position = roof_matrix * vec4(box_min + gl_Vertex.xyz * box_size, 1.0);
}
