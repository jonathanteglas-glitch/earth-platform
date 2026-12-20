package io.earthplatform.minecraft.cubic.client;

import javax.annotation.Nullable;

/**
 * Compatibility shell for the optional far-water mesh path.
 * Near water continues to render through Minecraft's native chunk renderer.
 */
final class FarWaterBuffers {
    static final boolean SHARED = false;
    static final boolean BATCH = false;
    static final int REGION = 1 << 14;
    static final int FIRST_QUADS = 1 << 18;
    static int region(int block) { return block & -REGION; }

    static final class Mesh { int bufferId() { return 0; } }

    void attach(FarGpu gpu) {}
    Mesh reserve(FarMesher.Part part) { return null; }
    void write(@Nullable Mesh target, FarMesher.Part part, int first, int count, int x, int y, int z) {}
    void free(@Nullable Mesh mesh) {}
    void begin() {}
    void draw(@Nullable Mesh mesh) {}
    void flush() {}
    void end() {}
    void close() {}
}
