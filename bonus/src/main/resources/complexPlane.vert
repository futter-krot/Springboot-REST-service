#version 120
attribute vec2 position;

uniform mat4 projection;

varying vec2 c;

void main() {
    // TODO:
    // Update gl_Position to properly transform the vertex position using
    // the provided 'projection' matrix and 'position' attribute. Remember to
    // create a vec4 for 'position', adding 0 for the z-coordinate and 1 for w,
    // so it represents a point in 3D space.
    gl_Position = projection * vec4(position, 0.0, 1.0);
    c = position;
}
