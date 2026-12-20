package io.earthplatform.minecraft.cubic.client;

import org.joml.Matrix4f;

/**
 * Occlusion query adapter.
 *
 * <p>Minecraft 26.2 replaced the direct OpenGL draw path with render passes. The old conditional
 * GL queries cannot safely run alongside that backend, so this optimization stays disabled until
 * it can be expressed through the 26.2 GPU query/render-pass API.
 */
final class CubeOcclusion {
    static final boolean ON = false;
    static final int RECHECK_EVERY = 4;
    static final float GROW = 1.0F;

    boolean ready() { return false; }
    State begin(Matrix4f modelView, Matrix4f projection) { return new State(); }
    void test(int query, float x0, float y0, float z0, float x1, float y1, float z1) {}
    static boolean answered(int query) { return false; }
    static boolean seen(int query) { return true; }
    static int newQuery() { return 0; }
    static void deleteQuery(int query) {}
    static void beginConditional(int query) {}
    static void endConditional() {}

    static final class State {
        void end() {}
    }

    void close() {}
}
