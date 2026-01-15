package BonusAssignmentOOP2WS24.gpu;

import BonusAssignmentOOP2WS24.FractalRenderOptions;
import static org.lwjgl.opengl.GL30.*;

public class MandelbrotRenderer extends RenderWindow {

    // TODO:
    //  Use these values
    //  The shader uniform variables that will hold locations for power and maxIterations.
    //  These will be used to pass values from Java to the shader.

    protected int uniformPower;
    protected int uniformMaxIterations;
    protected int colorMode;

    @Override
    public void init(FractalRenderOptions options) {
        // TODO:
        //  Call the parent class init function
        //  Retrieve the location of the 'power' 'colormode' and 'maxIterations' uniforms from the shader.
        //  Use glGetUniformLocation with the appropriate program and uniform names.
        super.init(options);
        System.out.println("Color mode being sent: " + options.getMode().ordinal());
        uniformPower = glGetUniformLocation(shaderProgram.getProgram(), "power");
        uniformMaxIterations = glGetUniformLocation(shaderProgram.getProgram(), "maxIterations");
        colorMode = glGetUniformLocation(shaderProgram.getProgram(), "colorMode");

    }

    @Override
    protected ShaderSourceStrategy getShaderStrategy() {
        return new FileShaderSourceStrategy("complexPlane.vert", "mandelbrot.frag");
    }

    @Override
    protected void afterClear(FractalRenderOptions options) {
        // TODO:
        //  Pass the class field values from the options to the shader using glUniform.
        //  Call glUniform1f for floating point values and glUniform1i for integer values.
        glUniform1f(uniformPower, (float) options.getPower());
        glUniform1i(uniformMaxIterations, options.getIterations());
        glUniform1i(colorMode, options.getMode().ordinal());
    }
}