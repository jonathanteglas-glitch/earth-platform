package io.earthplatform.minecraft.fabric;

import com.mojang.blaze3d.platform.NativeImage;
import io.earthplatform.minecraft.EarthPlatformMod;
import io.earthplatform.minecraft.fabric.mixin.SpriteContentsAccess;
import io.earthplatform.minecraft.platform.ClientPlatform;
import javax.annotation.Nullable;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRendering;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

/** {@link ClientPlatform} on Fabric, including Fabric's 26.2 fluid-handler hook. */
public final class FabricClientPlatform implements ClientPlatform {
    @Override @Nullable public Object blockEntityModelData(BlockEntity entity) { return null; }

    @Override public void renderFluid(FluidRenderer renderer, BlockPos pos, BlockAndTintGetter level,
                                      FluidRenderer.Output output, BlockState blockState, FluidState fluidState) {
        FluidRenderHandler handler = FluidRenderingRegistry.get(fluidState.getType());
        if (handler == null) {
            renderer.tesselate(level, pos, output, blockState, fluidState);
            return;
        }
        FluidRendering.render(renderer, handler, level, pos, output, blockState, fluidState,
                new FluidRendering.DefaultRenderer() {});
    }

    @Override public NativeImage originalImage(SpriteContents contents) {
        return ((SpriteContentsAccess) contents).earthplatform$originalImage();
    }

    @Override public Screen configScreen(Screen parent) {
        return new ConfigurationScreen(EarthPlatformMod.MOD_ID, parent);
    }

    @Override public boolean canSendToServer(CustomPacketPayload.Type<?> type) {
        return ClientPlayNetworking.canSend(type);
    }
}
