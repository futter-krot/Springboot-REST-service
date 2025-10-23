package BonusAssignmentOOP2WS24;

import lombok.Data;
import lombok.EqualsAndHashCode;

// You do not need to modify this file

@Data
@EqualsAndHashCode(callSuper = true)
public class JuliaRenderOptions extends FractalRenderOptions {

    public JuliaRenderOptions(double centerX, double centerY, int width, int height, double zoom, double power, int iterations, ColourModes mode, double k_increase, double julia_r, double julia_i) {
        super(centerX, centerY, width, height, zoom, power, iterations, FractalType.JULIA, mode, k_increase, julia_r, julia_i);
    }

}
