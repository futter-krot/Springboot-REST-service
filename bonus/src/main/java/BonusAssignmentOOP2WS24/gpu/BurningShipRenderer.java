package BonusAssignmentOOP2WS24.gpu;

import BonusAssignmentOOP2WS24.FractalRenderOptions;
import static org.lwjgl.opengl.GL30.*;

public class BurningShipRenderer extends RenderWindow {

    protected int uniformPower;
    protected int uniformMaxIterations;
    protected int colorMode;

    @Override
    public void init(FractalRenderOptions options) {
        // TODO
    }

    @Override
    protected ShaderSourceStrategy getShaderStrategy() {
        return new FileShaderSourceStrategy("complexPlane.vert", "burningShip.frag");
    }

    @Override
    protected void afterClear(FractalRenderOptions options) {
        // TODO
    }
}