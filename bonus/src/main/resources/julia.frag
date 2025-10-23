#version 120
uniform float power;
uniform int maxIterations;
uniform float juliaR;
uniform float juliaI;

varying vec2 c;

uniform int colorMode;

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

void main() {
    // TODO
    gl_FragColor = vec4(1, 0, 0, 1);
}
