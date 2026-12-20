package io.earthplatform.minecraft.cubic.mixin;

import io.earthplatform.minecraft.cubic.client.ClientCubeWorld;
import io.earthplatform.minecraft.cubic.client.FarRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.2 builds both the world projection and the culling frustum from Camera.depthFar while
 * extracting CameraRenderState. Extend that source value before extraction so both paths agree.
 */
@Mixin(Camera.class)
abstract class CubicCameraFarPlaneMixin {
    @Shadow private float depthFar;

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void earthplatform$extendFarTerrain(CameraRenderState cameraState, float cameraEntityPartialTicks,
                                                CallbackInfo info) {
        if (ClientCubeWorld.current() == null) return;
        Camera camera = (Camera) (Object) this;
        depthFar = Math.max(depthFar, FarRenderer.viewDepthFar(camera.position().y));
    }
}
