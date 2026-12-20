package io.earthplatform.minecraft.cubic.client;

/**
 * Compatibility hook for Sable's sealed-ship water occlusion.
 *
 * <p>Sable's legacy integration modifies a ShaderInstance, which Minecraft 26.2 no longer uses
 * for terrain. This hook remains deliberately inactive until a render-pipeline-based bridge is
 * available.
 */
final class SableWaterOcclusion {
    private SableWaterOcclusion() {}
}
