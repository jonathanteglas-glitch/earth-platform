package io.earthplatform.minecraft.cubic.client;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import javax.annotation.Nullable;

/**
 * One near cube layer uploaded to the Minecraft 26.2 GPU backend.
 *
 * <p>Unsorted quad meshes use Minecraft's shared sequential index buffer. Sorted translucent
 * meshes keep their own index buffer so the back-to-front order survives upload.
 */
final class CubeBuffer implements AutoCloseable {
    @Nullable private GpuBuffer vertices;
    @Nullable private GpuBuffer indices;
    @Nullable private Object indexType;
    private int indexCount;
    private boolean sorted;

    /** Uploads a mesh and closes its CPU-side buffers. Must run on the render thread. */
    void upload(MeshData mesh) {
        try (mesh) {
            RenderSystem.assertOnRenderThread();
            MeshData.DrawState state = mesh.drawState();
            if (state.mode() != VertexFormat.Mode.QUADS) {
                throw new IllegalArgumentException("Cube buffers hold quads, not " + state.mode());
            }

            closeBuffers();
            ByteBuffer vertexData = mesh.vertexBuffer();
            if (vertexData == null || !vertexData.hasRemaining()) {
                indexCount = 0;
                return;
            }

            vertices = RenderSystem.getDevice().createBuffer(
                    () -> "Earth Platform cube vertices", GpuBuffer.USAGE_VERTEX, vertexData);
            ByteBuffer ownIndices = mesh.indexBuffer();
            sorted = ownIndices != null && ownIndices.hasRemaining();
            indexCount = state.indexCount();
            if (sorted) {
                indices = RenderSystem.getDevice().createBuffer(
                        () -> "Earth Platform sorted cube indices", GpuBuffer.USAGE_INDEX, ownIndices);
                indexType = invokeNoArgs(state, "indexType");
            } else {
                indexType = null;
            }
        }
    }

    boolean hasData() {
        return vertices != null && indexCount > 0;
    }

    /** Appends this cube's layer to the currently active 26.2 render pass. */
    void draw(RenderPass pass) {
        if (vertices == null || indexCount <= 0) return;
        pass.setVertexBuffer(0, vertices);

        if (sorted) {
            if (indices == null || indexType == null) return;
            bindIndexBuffer(pass, indices, indexType);
        } else {
            RenderSystem.AutoStorageIndexBuffer sequential = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
            bindIndexBuffer(pass, sequential.getBuffer(indexCount), invokeNoArgs(sequential, "type"));
        }

        pass.drawIndexed(0, 0, indexCount, 1);
    }

    private static Object invokeNoArgs(Object target, String method) {
        try {
            return target.getClass().getMethod(method).invoke(target);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Minecraft 26.2 GPU method unavailable: " + method, failure);
        }
    }

    private static void bindIndexBuffer(RenderPass pass, GpuBuffer indices, Object type) {
        try {
            for (Method method : pass.getClass().getMethods()) {
                if (method.getName().equals("setIndexBuffer") && method.getParameterCount() == 2
                        && method.getParameterTypes()[0].isAssignableFrom(GpuBuffer.class)
                        && method.getParameterTypes()[1].isInstance(type)) {
                    method.invoke(pass, indices, type);
                    return;
                }
            }
            throw new NoSuchMethodException("RenderPass.setIndexBuffer");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Minecraft 26.2 index buffer binding failed", failure);
        }
    }

    private void closeBuffers() {
        if (vertices != null) {
            vertices.close();
            vertices = null;
        }
        if (indices != null) {
            indices.close();
            indices = null;
        }
        indexType = null;
        indexCount = 0;
        sorted = false;
    }

    @Override
    public void close() {
        RenderSystem.assertOnRenderThread();
        closeBuffers();
    }
}
