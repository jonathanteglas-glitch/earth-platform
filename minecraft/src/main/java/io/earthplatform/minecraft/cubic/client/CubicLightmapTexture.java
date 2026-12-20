package io.earthplatform.minecraft.cubic.client;

import net.minecraft.client.renderer.texture.DynamicTexture;

/**
 * Uses Minecraft's own managed lightmap texture on 26.2.
 *
 * The previous triple-texture upload ring relied on raw OpenGL texture ids and DynamicTexture
 * internals that no longer exist in the 26.2 texture manager. The ordinary managed texture keeps
 * the vanilla light values and upload path; only the optional upload-ring optimisation is disabled.
 */
public final class CubicLightmapTexture extends DynamicTexture {
    public static final boolean ENABLED = false;

    public CubicLightmapTexture(int width, int height, boolean clear) {
        super("Earth Platform lightmap", width, height, clear);
    }
}
