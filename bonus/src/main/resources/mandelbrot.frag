#version 120
uniform float power;
uniform int maxIterations;

varying vec2 c;

uniform int colorMode;

// Do NOT change function signatures

vec2 complexPow(in vec2 z, in float k) {
    float r = length(z);
    float theta = atan(z.y, z.x);

    float power_r = pow(r, k);
    float power_theta = k * theta;

    return vec2(power_r * cos(power_theta), power_r * sin(power_theta));
}

void colorFade(in int iteration) {
    // TODO
    float ratio = float(iteration) / float(maxIterations);
    if (ratio <= 0.10) {
        gl_FragColor = vec4(1.0, 1.0, 1.0, 1.0);
    }
    else if (ratio <= 0.33) {
        gl_FragColor = vec4(1.0, 0.5, 0.0, 1.0);
    }
    else if (ratio <= 0.67) {
        gl_FragColor = vec4(0.5, 0.0, 0.5, 1.0);
    }
    else {
        gl_FragColor = vec4(0.0, 0.0, 0.0, 1.0);
    }
}

void setPixelColor(in int iteration) {
    // TODO
    gl_FragColor = vec4(0, 0, 0, 1.0);
    if (colorMode == 0) {
        if (iteration == maxIterations) {
            gl_FragColor = vec4(0, 0, 0, 1.0);
        } else {
            gl_FragColor = vec4(1.0, 1.0, 1.0, 1.0);
        }
    } else {
        colorFade(iteration);
    }
}

void main() {
    // TODO:
    // Implement the Mandelbrot/Julia-like iteration algorithm.
    // Set up 'z' and iterate up to 'maxIterations'. In each iteration,
    // apply 'complexPow' and check if the magnitude exceeds 2.0.
    // Break the loop when the threshold is reached.

    vec2 z = vec2(0.0, 0.0);
    int i = 0;

    for (i = 0; i < maxIterations; i++) {
        z = complexPow(z, power) + c;
        if (length(z) > 2.0) {
            break;
        }
    }

    // TODO:
    // Set the final color based on whether the maximum iterations were reached.
    // Use grayscale: white if the point diverged, black if it didn't.
    setPixelColor(i);
}
