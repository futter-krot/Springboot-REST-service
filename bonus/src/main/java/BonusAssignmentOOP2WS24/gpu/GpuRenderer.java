package BonusAssignmentOOP2WS24.gpu;

import BonusAssignmentOOP2WS24.*;
import java.util.concurrent.ThreadLocalRandom;
import static org.lwjgl.glfw.GLFW.*;

public class GpuRenderer implements AutoCloseable {
    RenderWindow fractal;

    public void init(FractalRenderOptions mandelbrotOptions) {
        if (!glfwInit()) {
            throw new RuntimeException("GLFW initialization failed");
        }

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_TRUE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 2);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);

        fractal = RendererFactory.createRenderer(mandelbrotOptions.getType());
        fractal.init(mandelbrotOptions);
    }

    public void render(FractalRenderOptions options) {
        fractal.render(options);
    }

    @Override
    public void close() {
        fractal.close();
    }

    public static void main(String[] args) throws InterruptedException {
        try (GpuRenderer gpuRenderer = new GpuRenderer()) {
            FractalRenderOptions fractalOptions;
            FractalType fractalType = FractalType.values()[
                    ThreadLocalRandom.current().nextInt(FractalType.values().length)
                    ];
            fractalType = FractalType.MANDELBROT; // TODO: Remove if other fractals implemented

            switch (fractalType) {
                // Feel free to adapt params in here
                case MANDELBROT -> fractalOptions =
                        new MandelbrotRenderOptions(0, 0, 1920, 1080, 0.1, 2,
                                1000, ColourModes.COLOUR_FADE, 0.005);
                case JULIA -> fractalOptions =
                        new JuliaRenderOptions(0, -0.07, 1920, 1080, 0.05, 2,
                                1000, ColourModes.BLACK_WHITE, 0, -0.391, -0.587);
                case BURNING_SHIP -> fractalOptions =
                        new BurningShipRenderOptions(0, -0.5, 1920, 1080, 0.001,
                                2, 1000, ColourModes.BLACK_WHITE, 0);
                default -> fractalOptions =
                        new MandelbrotRenderOptions(0, 0, 1920, 1080, 0.1, 2,
                                1000, ColourModes.BLACK_WHITE, 0.005);
            }

            gpuRenderer.init(fractalOptions);
            long startTime = System.currentTimeMillis();
            long duration = 6969;
            double k = fractalOptions.getPower();
            long startTimeStamp = System.nanoTime();

            while (System.currentTimeMillis() - startTime < duration) {
                long iterationStart = System.nanoTime();
                gpuRenderer.render(fractalOptions);
                glfwPollEvents();
                k += fractalOptions.getK_increase();
                fractalOptions.setPower(k);

                long iterationEnd = System.nanoTime();
                System.out.println("Iteration took: " + (iterationEnd - iterationStart) / 1_000_000.0 + " ms");
                Thread.sleep(1);
            }

            long endTime = System.nanoTime();
            System.out.println("Total rendering time: " + (endTime - startTimeStamp) / 1_000_000.0 + " ms");
        }
    }
}