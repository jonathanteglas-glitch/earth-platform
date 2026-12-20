package io.earthplatform.minecraft.fabric.mixin;

import io.earthplatform.minecraft.cubic.client.CubicClient;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cubic terrain fog and deep-water colour, applied through Minecraft 26.2's FogData. */
@Mixin(FogRenderer.class)
abstract class FogRendererHooksMixin {
    /** Deep water darkens the computed fog colour before it is uploaded to the fog uniform buffer. */
    @Inject(method = "computeFogColor", at = @At("TAIL"))
    private void earthplatform$fogColour(Camera camera, float partialTicks, ClientLevel level, int renderDistance,
                                         float darkenWorldAmount, Vector4f color, CallbackInfo info) {
        float light = CubicClient.waterFogLight(camera);
        if (light != 1.0F) color.mul(light, light, light, 1.0F);
    }

    /** Extend atmospheric terrain fog to the far-terrain horizon without changing underwater/effect fog. */
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void earthplatform$fog(Camera camera, int renderDistanceInChunks, DeltaTracker deltaTracker,
                                   float darkenWorldAmount, ClientLevel level,
                                   CallbackInfoReturnable<FogData> cir) {
        float[] fog = CubicClient.fog(FogRenderer.FogMode.WORLD, camera.getFluidInCamera(), camera,
                renderDistanceInChunks * 16.0F);
        if (fog == null) return;
        FogData data = cir.getReturnValue();
        data.renderDistanceStart = fog[0];
        data.renderDistanceEnd = fog[1];
    }
}
