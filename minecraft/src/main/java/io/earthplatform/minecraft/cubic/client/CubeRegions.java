package io.earthplatform.minecraft.cubic.client;

import com.mojang.blaze3d.vertex.MeshData;
import javax.annotation.Nullable;
import net.minecraft.world.phys.Vec3;

/**
 * Region-wide GL buffer batching.
 *
 * <p>The GL arena implementation used vertex arrays, multi-draw and an uploaded ShaderInstance
 * offset uniform. Those APIs were removed in 26.2. The per-cube GPU-buffer path is used until this
 * optimization is rebuilt on RenderPass.drawMultipleIndexed.
 */
final class CubeRegions implements AutoCloseable {
    static final boolean ON = false;
    static final int SHIFT = 3, MASK = (1 << SHIFT) - 1;

    static final class Slice {}

    static void shift(MeshData mesh, int x, int y, int z) {}

    @Nullable Slice upload(long key, int layer, MeshData mesh) {
        mesh.close();
        return null;
    }
    void free(@Nullable Slice slice) {}
    void sweep() {}
    int bufferCount() { return 0; }
    long bytes() { return 0L; }
    long usedBytes() { return 0L; }
    void begin(@Nullable Object offset, Vec3 camera, boolean ordered) {}
    void draw(Slice slice) {}
    void drawOnCondition(Slice slice, int query) {}
    void end() {}
    int takeCalls() { return 0; }
    @Override public void close() {}
}
