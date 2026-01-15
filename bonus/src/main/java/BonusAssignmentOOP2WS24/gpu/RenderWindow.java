package BonusAssignmentOOP2WS24.gpu;

import BonusAssignmentOOP2WS24.FractalRenderOptions;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;

import static org.lwjgl.glfw.GLFW.*;

import org.lwjgl.opengl.GL;

import static org.lwjgl.opengl.GL30.*;

import org.lwjgl.system.MemoryStack;

import static org.lwjgl.system.MemoryStack.stackPush;

import org.lwjgl.system.MemoryUtil;

import static org.lwjgl.system.MemoryUtil.*;

public abstract class RenderWindow implements AutoCloseable {

    public static final int FLOAT_SIZE = 4;
    public static final int VERTEX_COMPONENTS = 2;
    public static final int COLOR_CHANNELS = 3;
    protected long window = NULL;
    protected int vertexArrayObject;
    protected int vertexBufferObject;
    protected ShaderProgram shaderProgram;
    protected int uniformProjection;
    protected ByteBuffer pixelBuffer;

    protected abstract ShaderSourceStrategy getShaderStrategy();

    protected void init(FractalRenderOptions options) {
        window = glfwCreateWindow(options.getWidth(), options.getHeight(),
                "OOP2 Fractal Renderer", NULL, NULL);

        if (window == NULL) {
            throw new RuntimeException("Failed to create GLFW window");
        }

        glfwMakeContextCurrent(window);
        GL.createCapabilities();
        glClearColor(1, 1, 1, 0);

        vertexArrayObject = glGenVertexArrays();
        glBindVertexArray(vertexArrayObject);

        try (MemoryStack stack = stackPush()) {
            vertexBufferObject = createComplexPlane(stack);

            ShaderSourceStrategy strategy = getShaderStrategy();
            shaderProgram = new ShaderProgram(strategy);

            int positionAttribute = glGetAttribLocation(shaderProgram.getProgram(), "position");
            glEnableVertexAttribArray(positionAttribute);
            glVertexAttribPointer(positionAttribute, VERTEX_COMPONENTS, GL_FLOAT, false,
                    VERTEX_COMPONENTS * FLOAT_SIZE, NULL);

            uniformProjection = glGetUniformLocation(shaderProgram.getProgram(), "projection");
            setWindowProperties(options);

            pixelBuffer = memAlloc(options.getWidth() * options.getHeight() * COLOR_CHANNELS);
        } catch (IOException e) {
            throw new RuntimeException("Shader loading failed", e);
        }
    }

    protected void render(FractalRenderOptions options) {
        int width = options.getWidth();
        int height = options.getHeight();

        glfwMakeContextCurrent(window);
        glfwSetWindowSize(window, width, height);
        glViewport(0, 0, width, height);
        glClear(GL_COLOR_BUFFER_BIT);
        setWindowProperties(options);
        afterClear(options);

        glDrawArrays(GL_TRIANGLES, 0, 6);

        int neededBufferSize = width * height * COLOR_CHANNELS;
        if (neededBufferSize > pixelBuffer.capacity()) {
            pixelBuffer = memRealloc(pixelBuffer, neededBufferSize);
        }
        pixelBuffer.limit(neededBufferSize);
        glReadPixels(0, 0, width, height, GL_RGB, GL_UNSIGNED_BYTE, pixelBuffer);
        glfwSwapBuffers(window);
    }

    protected abstract void afterClear(FractalRenderOptions options);

    // TODO: Implement the below methods
    @Override
    public void close() {
        // TODO: Clean up resources and terminate the window context
        //  1) Ensure the window exists before attempting to clean up, the window should not be null
        //  2) Free the memory associated with the pixel buffer (MemoryUtil.memFree)
        //  3) Delete the Vertex Array Object (VAO) to free GPU resources (glDeleteVertexArrays)
        //  4) Delete the Vertex Buffer Object (VBO) to free GPU resources (glDeleteBuffers)
        //  5) Close and clean up the shader program (shaderProgram)
        //  6) Destroy the GLFW window (glfwDestroyWindow)
        //  7) Terminate GLFW to clean up resources and end the context (glfTerminate)
        if (window == NULL) {
            return;
        }
        MemoryUtil.memFree(pixelBuffer);
        glDeleteVertexArrays(vertexArrayObject);
        glDeleteBuffers(vertexBufferObject);
        shaderProgram.close();
        glfwDestroyWindow(window);
        glfwTerminate();
    }

    private void setWindowProperties(FractalRenderOptions options) {
        // TODO:
        //  Calculate the scale factors based on the zoom level and the window's aspect ratio.
        //  -------
        //  'scaleX' adjusts the zoom level horizontally. It uses the zoom factor where larger values zoom out
        //   and smaller values zoom in. The formula Math.pow(2, options.getZoom() - 1) effectively doubles or halves
        //   the zoom based on the zoom level.
        //  -------
        //  'scaleY' compensates for the window's aspect ratio, keeping the fractal's proportions correct.
        //  It uses the width-to-height ratio multiplied by 'scaleX' to adjust the vertical scaling.
        //  -------
        //  Use the 4x4 projection matrix to handle both scaling (to zoom) and translation (to center the fractal).
        //  The matrix is set up for 2D transformations, with the scaling applied to the x and y axes.
        //  The last column handles translation by adjusting the fractal's center coordinates on the screen
        //  based on 'options.getCenterX()' and 'options.getCenterY()'.
        //  -------
        //  Finally, push the matrix to the GPU by calling 'glUniformMatrix4fv', which uploads the matrix
        //  to the shader program where it can be used to transform vertex positions.

        // TODO: calculate scaleX and scaleY factors here ...
        double scaleX = Math.pow(2, options.getZoom() - 1);
        double scaleY = (double) options.getWidth() / options.getHeight() * scaleX;
        try (ProjectionMatrix projectionMatrix = new ProjectionMatrix((float) scaleX, (float) scaleY,
                options.getCenterX(), options.getCenterY())) {
            projectionMatrix.upload(uniformProjection);
        }
    }

    private static int createComplexPlane(MemoryStack stack) {
        // TODO:
        //  Define two triangles that cover the complex plane in normalized device coordinates (NDC).
        //  The values -2 and 2 are used to ensure that the triangles cover the entire visible region of the fractal.
        //  NDC typically ranges from -1 to 1, but using values beyond this (like -2 and 2) gives a larger area
        //  that allows us to zoom in and explore finer details in the fractal.
        //  Use a FloatBuffer to store the six 2D vertices. Then, create a Vertex Buffer Object (VBO)
        //  with glGenBuffers, bind it with glBindBuffer, and pass the vertices data using glBufferData,
        //  using GL_ARRAY_BUFFER and GL_STATIC_DRAW for efficient static rendering.
        float[] vertices = {
                -2.0f, -2.0f,
                2.0f, -2.0f,
                2.0f, 2.0f,

                -2.0f, -2.0f,
                -2.0f, 2.0f,
                2.0f, 2.0f
        };

        FloatBuffer verticesBuffer = stack.mallocFloat(vertices.length);
        verticesBuffer.put(vertices);
        verticesBuffer.flip();
        int vertexBuffer = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vertexBuffer);
        glBufferData(GL_ARRAY_BUFFER, verticesBuffer, GL_STATIC_DRAW);

        return vertexBuffer; // TODO: Change me (vertexBuffer)
    }
}