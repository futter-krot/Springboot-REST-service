package BonusAssignmentOOP2WS24.gpu;

import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;

public class ProjectionMatrix implements AutoCloseable {
    private final FloatBuffer buffer;

    public ProjectionMatrix(float scaleX, float scaleY, double centerX, double centerY) {
        // Allocate memory for a 4x4 matrix (16 floats)
        buffer = MemoryUtil.memAllocFloat(16);

        // TODO: Initialize the projection matrix in column-major order
        //  1. First column: scaleX, 0, 0, 0
        //  2. Second column: 0, scaleY, 0, 0
        //  3. Third column: 0, 0, 1, 0
        //  4. Fourth column: centerX, centerY, 0, 1
        //  Remember to flip the buffer after writing

        buffer.put(scaleX);
        buffer.put(0f);
        buffer.put(0f);
        buffer.put(0f);

        buffer.put(0f);
        buffer.put(scaleY);
        buffer.put(0f);
        buffer.put(0f);

        buffer.put(0f);
        buffer.put(0f);
        buffer.put(1f);
        buffer.put(0f);

        buffer.put((float) centerX);
        buffer.put((float) centerY);
        buffer.put(0f);
        buffer.put(1f);

        buffer.flip();
    }

    public void upload(int uniformLocation) {
        // Do NOT modify - uploads matrix to GPU
        org.lwjgl.opengl.GL30.glUniformMatrix4fv(uniformLocation, false, buffer);
    }

    @Override
    public void close() {
        // TODO: Release allocated native memory
        //  Free the buffer's native memory resources
        MemoryUtil.memFree(buffer);
    }
}