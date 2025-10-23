#version 120

#define PI 3.14159265359
uniform float power;
uniform int maxIterations;

varying vec2 c;

uniform int colorMode;

// Do NOT change function signatures

vec2 complexPow(in vec2 z, in float k) {
    // TODO:
    // Implement the complex power function.
    // Use polar coordinates: calculate the magnitude and angle of 'z' with 'length(z)' and 'atan'.
    // Then apply the power transformation and reconstruct the complex number with 'cos' and 'sin'.
    return z;
}

void colorFade(in int iteration) {
    // TODO
    gl_FragColor = vec4(0, 0, 0, 1.0);
}

void setPixelColor(in int iteration) {
    // TODO
    gl_FragColor = vec4(0, 0, 0, 1.0);
}

vec2 rotate(vec2 p, float angle) {
    // TODO
    return p;
}

void main() {
    // TODO:
    // Implement the BurningShip iteration algorithm.
    gl_FragColor = vec4(1, 0, 0, 1);
}
