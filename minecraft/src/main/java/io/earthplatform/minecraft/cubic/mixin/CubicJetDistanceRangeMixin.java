package io.earthplatform.minecraft.cubic.mixin;

import io.earthplatform.minecraft.cubic.jet.JetStream;
import io.earthplatform.minecraft.cubic.jet.OceanCurrent;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A high-altitude glider or fast ocean-current rider has no nearby chunks by design. When the
 * server evaluates the current entity's own ticking chunk, let that entity tick anyway so player
 * timers and carried vehicles continue to advance. Other range checks remain vanilla.
 */
@Mixin(DistanceManager.class)
abstract class CubicJetDistanceRangeMixin {
    @Inject(method = "inEntityTickingRange(J)Z", at = @At("HEAD"), cancellable = true)
    private void earthplatform$allowFastRider(long chunk, CallbackInfoReturnable<Boolean> result) {
        Entity entity = CubicJetTickContext.current();
        if (entity == null || entity.chunkPosition().toLong() != chunk) return;

        if (entity instanceof ServerPlayer player && JetStream.aboveTerrain(player)
                || OceanCurrent.carried(entity)) {
            result.setReturnValue(true);
        }
    }
}
