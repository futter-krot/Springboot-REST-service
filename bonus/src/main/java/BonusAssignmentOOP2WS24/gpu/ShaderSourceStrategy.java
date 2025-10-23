package BonusAssignmentOOP2WS24.gpu;

import java.io.IOException;

public interface ShaderSourceStrategy {
    String getVertexShaderSource() throws IOException;
    String getFragmentShaderSource() throws IOException;
}