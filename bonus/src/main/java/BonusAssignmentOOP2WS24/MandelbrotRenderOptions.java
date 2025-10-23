package BonusAssignmentOOP2WS24;

import lombok.Data;
import lombok.EqualsAndHashCode;

// You do not need to modify this file

@Data
@EqualsAndHashCode(callSuper = true)
public class MandelbrotRenderOptions extends FractalRenderOptions {

    public MandelbrotRenderOptions(double centerX, double centerY, int width, int height, double zoom, double power, int iterations, ColourModes mode, double k_increase) {
        super(centerX, centerY, width, height, zoom, power, iterations, FractalType.MANDELBROT, mode, k_increase, 0, 0);
    }

}
