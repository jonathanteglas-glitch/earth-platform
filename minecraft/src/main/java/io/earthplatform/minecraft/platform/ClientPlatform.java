package io.earthplatform.minecraft.platform;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.FluidState;

/**
 * Small loader-specific client hooks. Minecraft 26.2 owns block-model and fluid tessellation;
 * loaders only supply custom fluid rendering and loader-specific client facilities.
 */
public interface ClientPlatform {
    ClientPlatform INSTANCE = Loader.load(ClientPlatform.class);

    /** A block entity's loader-specific model data, or null when it has none. */
    @Nullable Object blockEntityModelData(BlockEntity entity);

    /** Draws a fluid into the cube's per-layer builders. */
    default void renderFluid(FluidRenderer renderer, BlockPos pos, BlockAndTintGetter level,
                             FluidRenderer.Output output, net.minecraft.world.level.block.state.BlockState blockState,
                             FluidState fluidState) {
        renderer.tesselate(level, pos, output, blockState, fluidState);
    }

    /** The fluid model's world tint, or -1 when it has none. */
    default int fluidTint(FluidState fluid, BlockAndTintGetter level, BlockPos pos) {
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid);
        return model.tintSource() == null ? -1
                : model.tintSource().colorInWorld(fluid.createLegacyBlock(), level, pos);
    }

    /** The still sprite from the fluid's baked model. */
    default TextureAtlasSprite fluidStill(FluidState fluid, BlockAndTintGetter level, BlockPos pos) {
        return Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid).stillMaterial().sprite();
    }

    /** A sprite's pixels as loaded, before mipmaps. */
    NativeImage originalImage(SpriteContents contents);

    /** The mod's full settings screen. */
    Screen configScreen(Screen parent);

    /** Whether the connected server advertised support for an optional C2S payload channel. */
    boolean canSendToServer(CustomPacketPayload.Type<?> type);
}
