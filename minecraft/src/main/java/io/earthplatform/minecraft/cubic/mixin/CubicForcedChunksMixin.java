package io.earthplatform.minecraft.cubic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.earthplatform.minecraft.cubic.ChunkTickets;
import io.earthplatform.minecraft.cubic.CubicLevel;
import io.earthplatform.minecraft.cubic.ForcedHeights;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.TicketStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Forced chunks in the Earth are saved whatever came after them; a forced chunk gets its Earth heights
 * and place in the queue, and an unforced one forgets them, however it was forced or unforced
 * ({@code /forceload}, {@code remove all}, a mod). Vanilla's saved-ticket update may report no change
 * when a second height is registered for an already-forced chunk; in a cubic level that must not clear
 * a dirty flag from an earlier unsaved change.
 */
@Mixin(ServerLevel.class)
abstract class CubicForcedChunksMixin {
    @WrapOperation(method = "setChunkForced",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/TicketStorage;updateChunkForced(Lnet/minecraft/world/level/ChunkPos;Z)Z"))
    private boolean earthplatform$keepSaved(TicketStorage data, ChunkPos pos, boolean forced,
                                             Operation<Boolean> original) {
        boolean wasDirty = data.isDirty();
        boolean changed = original.call(data, pos, forced);
        if (CubicLevel.of((ServerLevel) (Object) this) != null) {
            data.setDirty(ChunkTickets.forcedDirty(changed, wasDirty, true));
        }
        return changed;
    }

    /** A chunk forced gets its place in the queue and its ground band (a height replaces it after); one unforced forgets them. */
    @Inject(method = "setChunkForced", at = @At("RETURN"))
    private void earthplatform$heights(int chunkX, int chunkZ, boolean add, CallbackInfoReturnable<Boolean> result) {
        ServerLevel self = (ServerLevel) (Object) this;
        if (!result.getReturnValueZ() || CubicLevel.of(self) == null) return;
        long chunk = ChunkPos.pack(chunkX, chunkZ);
        if (add) ForcedHeights.of(self).ensure(chunk);
        else ForcedHeights.of(self).clear(chunk);
    }
}
