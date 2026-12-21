package io.earthplatform.minecraft.cubic.mixin;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import io.earthplatform.minecraft.cubic.CubicDestroyProgressAccess;
import java.util.SortedSet;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.BlockDestructionProgress;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Block cracks are keyed by BlockPos.asLong, whose 12-bit Y wraps above Y 2047, so the overlay
 * lands thousands of blocks away. 26.2 keeps the active destruction-progress map on ClientLevel;
 * remember the real positions there for LevelExtractor's later block-destroy extraction pass.
 */
@Mixin(ClientLevel.class)
abstract class CubicDestroyProgressMixin implements CubicDestroyProgressAccess {
    @Shadow @Final private Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress;

    @Unique
    private final Long2ObjectMap<BlockPos> earthplatform$crackPositions = new Long2ObjectOpenHashMap<>();

    @Inject(method = "destroyBlockProgress", at = @At("TAIL"))
    private void earthplatform$remember(int breakerId, BlockPos pos, int progress, CallbackInfo info) {
        if (progress >= 0 && progress < 10) earthplatform$crackPositions.put(pos.asLong(), pos.immutable());
    }

    @Inject(method = "removeProgress", at = @At("TAIL"))
    private void earthplatform$forget(BlockDestructionProgress progress, CallbackInfo info) {
        long key = progress.getPos().asLong();
        if (!destructionProgress.containsKey(key)) earthplatform$crackPositions.remove(key);
    }

    @Override
    @Unique
    public BlockPos earthplatform$realPosition(long key) {
        return earthplatform$crackPositions.get(key);
    }
}
