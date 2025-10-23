#version 120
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

void main() {
    // TODO:
    // Implement the Mandelbrot/Julia-like iteration algorithm.
    // Set up 'z' and iterate up to 'maxIterations'. In each iteration,
    // apply 'complexPow' and check if the magnitude exceeds 2.0.
    // Break the loop when the threshold is reached.

    // TODO:
    // Set the final color based on whether the maximum iterations were reached.
    // Use grayscale: white if the point diverged, black if it didn't.
    gl_FragColor = vec4(1, 0, 0, 1);
}
