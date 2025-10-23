package BonusAssignmentOOP2WS24;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

// You do not need to modify this file

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public abstract class FractalRenderOptions implements Serializable {
    protected double centerX;
    protected double centerY;
    protected int width;
    protected int height;
    protected double zoom;
    protected double power;
    protected int iterations;
    protected FractalType type; // TODO: If you want to do more you will get additional points! :)
    protected ColourModes mode; // TODO: If you want to do more you will get additional points! :)
    protected double k_increase;
    protected double juliaR;
    protected double juliaI;
}
