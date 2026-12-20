package io.earthplatform.minecraft.neoforge;

import com.mojang.blaze3d.platform.NativeImage;
import io.earthplatform.minecraft.EarthPlatformMod;
import io.earthplatform.minecraft.platform.ClientPlatform;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.model.data.ModelData;

/** {@link ClientPlatform} on NeoForge. Minecraft 26.2 owns the shared block and fluid tessellators. */
public final class NeoForgeClientPlatform implements ClientPlatform {
    @Override @Nullable public Object blockEntityModelData(BlockEntity entity) {
        ModelData model = entity.getModelData();
        return model == ModelData.EMPTY ? null : model;
    }

    @Override public NativeImage originalImage(SpriteContents contents) {
        return contents.getOriginalImage();
    }

    @Override public Screen configScreen(Screen parent) {
        return new ConfigurationScreen(ModList.get().getModContainerById(EarthPlatformMod.MOD_ID).orElseThrow(), parent);
    }

    @Override public boolean canSendToServer(CustomPacketPayload.Type<?> type) {
        var connection = Minecraft.getInstance().getConnection();
        return connection != null && connection.hasChannel(type);
    }
}
