package BonusAssignmentOOP2WS24.gpu;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import lombok.Getter;
import org.apache.tomcat.util.http.fileupload.IOUtils;

import static org.lwjgl.opengl.GL20.*;

public class ShaderProgram implements AutoCloseable {

    private final int vertexShader;
    private final int fragmentShader;
    @Getter
    private final int program;

    public ShaderProgram(ShaderSourceStrategy sourceStrategy) throws IOException {
        vertexShader = compileShader(sourceStrategy.getVertexShaderSource(), GL_VERTEX_SHADER);
        fragmentShader = compileShader(sourceStrategy.getFragmentShaderSource(), GL_FRAGMENT_SHADER);
        program = glCreateProgram();
        // TODO
        //   Attach the vertex and fragment shader with glAttachShader
        //   Link the created program with glLinkProgram
        //   Use the program with glUseProgram
        glAttachShader(program, vertexShader);
        glAttachShader(program, fragmentShader);
        glLinkProgram(program);
        glUseProgram(program);
    }

    @Override
    public void close() {
        // TODO
        //  Delete all shaders and also the program
        glDeleteShader(vertexShader);
        glDeleteShader(fragmentShader);
        glDeleteProgram(program);
    }

    private static int compileShader(String sourceCode, int type) {
        // TODO
        //  Create the shader with glCreateShader, get the source code over the loadFile method
        //  Compile the shader using glCompileShader
        //  Return the compiled shader
        int shader = glCreateShader(type);
        glShaderSource(shader, sourceCode);
        glCompileShader(shader);
        return shader;
    }

    public static String loadFile(String fileName) throws IOException {
        // TODO
        //  Load the content of the shader file (.vert or .frag file)
        //  Return the content as a UTF-8 String
        try (InputStream inputStream = ShaderProgram.class.getClassLoader().getResourceAsStream(fileName)) {
            if (inputStream == null) {
                throw new FileNotFoundException(fileName);
            }
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IOException(fileName, e);
        }
    }
}