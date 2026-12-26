package io.earthplatform.minecraft.cubic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.earthplatform.minecraft.cubic.ChunkTickets;
import io.earthplatform.minecraft.cubic.CubicLevel;
import io.earthplatform.minecraft.cubic.ForcedHeights;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TicketStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Forced chunks in the Earth are saved whatever came after them; a forced chunk gets its Earth heights
 * and place in the queue, and an unforced one forgets them, however it was forced or unforced
 * ({@code /forceload}, {@code remove all}, a mod). In 26.2 the ticket update lives on
 * {@link ServerChunkCache}, not {@link ServerLevel}. A repeated update may report no new forced-state
 * change; in a cubic level that must not clear the dirty flag from an earlier unsaved change.
 */
@Mixin(ServerChunkCache.class)
abstract class CubicForcedChunksMixin {
    @Shadow @Final public ServerLevel level;

    @WrapOperation(method = "updateChunkForced(Lnet/minecraft/world/level/ChunkPos;Z)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/TicketStorage;updateChunkForced(Lnet/minecraft/world/level/ChunkPos;Z)Z"))
    private boolean earthplatform$keepSaved(TicketStorage data, ChunkPos pos, boolean forced,
                                             Operation<Boolean> original) {
        boolean wasDirty = data.isDirty();
        boolean changed = original.call(data, pos, forced);
        if (CubicLevel.of(level) != null) {
            data.setDirty(ChunkTickets.forcedDirty(changed, wasDirty, true));
        }
        return changed;
    }

    /** A chunk forced gets its place in the queue and its ground band (a height replaces it after); one unforced forgets them. */
    @Inject(method = "updateChunkForced(Lnet/minecraft/world/level/ChunkPos;Z)Z", at = @At("RETURN"))
    private void earthplatform$heights(ChunkPos pos, boolean add, CallbackInfoReturnable<Boolean> result) {
        if (!result.getReturnValueZ() || CubicLevel.of(level) == null) return;
        long chunk = pos.pack();
        if (add) ForcedHeights.of(level).ensure(chunk);
        else ForcedHeights.of(level).clear(chunk);
    }
}
