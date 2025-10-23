package BonusAssignmentOOP2WS24.gpu;

import BonusAssignmentOOP2WS24.FractalType;

public class RendererFactory {
    public static RenderWindow createRenderer(FractalType type) {
        return switch (type) {
            case MANDELBROT -> new MandelbrotRenderer();
            case JULIA -> new JuliaRenderer();
            case BURNING_SHIP -> new BurningShipRenderer();
            default -> throw new IllegalArgumentException("Unsupported fractal type: " + type);
        };
    }
}