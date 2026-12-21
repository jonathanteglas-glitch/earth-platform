package io.earthplatform.minecraft.cubic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.earthplatform.minecraft.cubic.CubeWorld;
import io.earthplatform.minecraft.cubic.CubicLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.HangingEntityItem;
import net.minecraft.world.item.ItemFrameItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Item frames hang at any cubic height; other hanging entities keep vanilla build-height checks. */
@Mixin(HangingEntityItem.class)
abstract class CubicItemFrameMixin {
    @WrapOperation(method = "mayPlace(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/Direction;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/BlockPos;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/LevelHeightAccessor;isOutsideBuildHeight(Lnet/minecraft/core/BlockPos;)Z"))
    private boolean earthplatform$cubicRange(LevelHeightAccessor heightAccessor, BlockPos pos, Operation<Boolean> original) {
        Level level = (Level) heightAccessor;
        if ((Object) this instanceof ItemFrameItem && CubicLevel.of(level) != null) {
            return pos.getY() < CubeWorld.MIN_Y || pos.getY() > CubeWorld.MAX_Y;
        }
        return original.call(level, pos);
    }
}
