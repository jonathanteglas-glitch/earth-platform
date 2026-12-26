package io.earthplatform.minecraft.cubic.mixin;

import io.earthplatform.minecraft.cubic.CubicLevel;
import io.earthplatform.minecraft.cubic.ServerCubeWorld;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A bed far from any player sits in an unloaded cube; load it so the respawn check can see it. */
@Mixin(ServerPlayer.class)
abstract class CubicRespawnMixin {
    @Inject(method = "findRespawnAndUseSpawnBlock(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer$RespawnConfig;Z)Ljava/util/Optional;",
            at = @At("HEAD"))
    private static void earthplatform$loadBed(ServerLevel level, ServerPlayer.RespawnConfig respawnConfig,
                                              boolean consumeSpawnBlock, CallbackInfoReturnable<Optional<?>> info) {
        if (respawnConfig != null && CubicLevel.of(level) instanceof ServerCubeWorld cubes) {
            cubes.loadAround(respawnConfig.respawnData().pos());
        }
    }
}
