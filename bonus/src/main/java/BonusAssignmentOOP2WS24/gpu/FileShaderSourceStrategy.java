package BonusAssignmentOOP2WS24.gpu;

import java.io.IOException;

public class FileShaderSourceStrategy implements ShaderSourceStrategy {
    private final String vertexPath;
    private final String fragmentPath;

    public FileShaderSourceStrategy(String vertexPath, String fragmentPath) {
        this.vertexPath = vertexPath;
        this.fragmentPath = fragmentPath;
    }

    @Override
    public String getVertexShaderSource() throws IOException {
        // TODO use loadFile from ShaderProgram
        return ShaderProgram.loadFile(vertexPath);
    }

    @Override
    public String getFragmentShaderSource() throws IOException {
        // TODO use loadFile from ShaderProgram
        return ShaderProgram.loadFile(fragmentPath);
    }
}