package io.earthplatform.minecraft.cubic.mixin;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.2 moved destroyBlockProgress from LevelRenderer to Level. BlockPos.asLong only preserves
 * 12 Y bits, so retain the original coordinate on each Level for the later client extraction pass.
 */
@Mixin(Level.class)
abstract class CubicDestroyProgressMixin implements CubicDestroyProgressAccess {
    @Unique
    private final Long2ObjectMap<BlockPos> earthplatform$crackPositions = new Long2ObjectOpenHashMap<>();

    @Inject(method = "destroyBlockProgress", at = @At("TAIL"))
    private void earthplatform$remember(int breakerId, BlockPos pos, int progress, CallbackInfo info) {
        earthplatform$rememberPosition(pos, progress);
    }

    @Override
    @Unique
    public BlockPos earthplatform$realPosition(long key) {
        return earthplatform$crackPositions.get(key);
    }

    @Override
    @Unique
    public void earthplatform$rememberPosition(BlockPos pos, int progress) {
        if (progress >= 0 && progress < 10) {
            earthplatform$crackPositions.put(pos.asLong(), pos.immutable());
        }
    }

    @Override
    @Unique
    public void earthplatform$forgetPosition(long key) {
        earthplatform$crackPositions.remove(key);
    }
}
