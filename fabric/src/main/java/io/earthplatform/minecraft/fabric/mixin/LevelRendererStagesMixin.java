package io.earthplatform.minecraft.fabric.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.vertex.PoseStack;
import io.earthplatform.minecraft.cubic.client.CubicClient;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minecraft 26.2 extracts the level render state and executes the world through a frame graph.
 * LevelRenderer.render returns after that graph has completed, while GameRenderer still has to
 * composite hands, screen effects and the HUD. Draw the cubic world into the completed main target
 * at that point, preserving vanilla depth so entities and vanilla geometry remain in front.
 */
@Mixin(LevelRenderer.class)
abstract class LevelRendererStagesMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void earthplatform$afterLevelFrame(GraphicsResourceAllocator allocator, DeltaTracker deltaTracker,
                                               boolean renderOutline, CameraRenderState cameraState,
                                               Matrix4fc modelViewMatrix, GpuBufferSlice terrainFog,
                                               Vector4f fogColor, boolean shouldRenderSky, CallbackInfo info) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !cameraState.initialized || cameraState.isPanoramicMode
                || cameraState.cullFrustum == null || cameraState.projectionMatrix == null) return;

        Camera camera = minecraft.gameRenderer.mainCamera();
        Frustum frustum = cameraState.cullFrustum;
        Matrix4f modelView = new Matrix4f(modelViewMatrix);
        Matrix4f projection = new Matrix4f(cameraState.projectionMatrix);
        PoseStack pose = new PoseStack();
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);

        CubicClient.render(CubicClient.Stage.AFTER_CUTOUT_BLOCKS, camera, frustum, modelView, projection, pose, partialTick);
        CubicClient.render(CubicClient.Stage.AFTER_BLOCK_ENTITIES, camera, frustum, modelView, projection, pose, partialTick);
        CubicClient.render(CubicClient.Stage.AFTER_PARTICLES, camera, frustum, modelView, projection, pose, partialTick);
    }
}
