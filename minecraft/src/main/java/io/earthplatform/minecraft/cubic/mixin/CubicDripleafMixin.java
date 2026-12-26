package io.earthplatform.minecraft.cubic.mixin;

import io.earthplatform.minecraft.cubic.CubeWorld;
import io.earthplatform.minecraft.cubic.CubicLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BigDripleafBlock;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A big dripleaf grows taller at any cubic height, but never outside the actual cubic world range. */
@Mixin(BigDripleafBlock.class)
abstract class CubicDripleafMixin {
    @Inject(method = "canGrowInto(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z",
            at = @At("HEAD"), cancellable = true)
    private static void earthplatform$cubicRange(LevelReader level, BlockPos pos,
                                                  CallbackInfoReturnable<Boolean> result) {
        if (level instanceof Level live && CubicLevel.of(live) != null
                && (pos.getY() < CubeWorld.MIN_Y || pos.getY() > CubeWorld.MAX_Y)) {
            result.setReturnValue(false);
        }
    }
}
