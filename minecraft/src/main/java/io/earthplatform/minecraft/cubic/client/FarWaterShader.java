package io.earthplatform.minecraft.cubic.client;

import javax.annotation.Nullable;

/** The 26.2 far-water shader is deferred; Minecraft continues to render near water normally. */
final class FarWaterShader {
    private FarWaterShader() {}
    @Nullable static Object get() { return null; }
    static void closeResources() {}
}
