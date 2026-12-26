package io.earthplatform.minecraft.fabric.mixin;

import io.earthplatform.minecraft.cubic.client.CubicClient;
import java.util.List;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Adds Earth Platform's cubic-world information to the left debug column. */
@Mixin(DebugScreenOverlay.class)
abstract class DebugScreenMixin {
    // Minecraft 26.2 assembles the debug columns inside extractRenderState and sends the
    // left column to extractLines first (right column second). Modify only that first list.
    @ModifyArg(
            method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/DebugScreenOverlay;extractLines(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Ljava/util/List;Z)V",
                    ordinal = 0),
            index = 1)
    private List<String> earthplatform$cubicLines(List<String> lines) {
        CubicClient.debugText(lines);
        return lines;
    }
}
