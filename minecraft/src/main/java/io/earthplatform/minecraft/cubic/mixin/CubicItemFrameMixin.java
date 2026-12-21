package io.earthplatform.minecraft.cubic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.earthplatform.minecraft.cubic.CubeWorld;
import io.earthplatform.minecraft.cubic.CubicLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemFrameItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Item frames hang at any cubic height. Other hanging entities keep vanilla build-height checks. */
@Mixin(ItemFrameItem.class)
abstract class CubicItemFrameMixin {
    @WrapOperation(method = "mayPlace(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/Direction;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/BlockPos;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;isInsideBuildHeight(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean earthplatform$cubicRange(Level level, BlockPos pos, Operation<Boolean> original) {
        return CubicLevel.of(level) != null
                ? pos.getY() >= CubeWorld.MIN_Y && pos.getY() <= CubeWorld.MAX_Y
                : original.call(level, pos);
    }
}
