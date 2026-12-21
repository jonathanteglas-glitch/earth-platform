package io.earthplatform.minecraft.cubic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.earthplatform.minecraft.cubic.CubicDestroyProgressAccess;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import javax.annotation.Nullable;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Block-damage overlays are extracted by LevelExtractor in 26.2. Restore the original Y coordinate
 * before the encoded BlockPos is converted, falling back to vanilla outside cubic levels.
 */
@Mixin(LevelExtractor.class)
abstract class CubicDestroyProgressRenderMixin {
    @Shadow @Nullable private ClientLevel level;

    @WrapOperation(method = "extractBlockDestroyAnimation", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/core/BlockPos;of(J)Lnet/minecraft/core/BlockPos;"))
    private BlockPos earthplatform$realPosition(long key, Operation<BlockPos> original) {
        if (level instanceof CubicDestroyProgressAccess access) {
            BlockPos pos = access.earthplatform$realPosition(key);
            if (pos != null) return pos;
        }
        return original.call(key);
    }
}
