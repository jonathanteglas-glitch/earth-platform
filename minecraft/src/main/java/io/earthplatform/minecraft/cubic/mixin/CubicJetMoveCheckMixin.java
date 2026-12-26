package io.earthplatform.minecraft.cubic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.earthplatform.minecraft.cubic.jet.JetStream;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Jet stream speeds are far past vanilla's elytra speed check; skip it for gliders in the cubic world, who also keep jet speed for a while after leaving the wind. */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class CubicJetMoveCheckMixin {
    @Shadow public ServerPlayer player;

    // In 26.2 the gamerule read moved into shouldCheckPlayerMovement(boolean), which
    // is called by handleMovePlayer. Wrap the actual read rather than the caller.
    @WrapOperation(method = "shouldCheckPlayerMovement(Z)Z", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
    private Object earthplatform$jetSpeed(GameRules rules, GameRule<?> key, Operation<Object> original) {
        if (key == GameRules.ELYTRA_MOVEMENT_CHECK && player.isFallFlying() && JetStream.inCubic(player)) return Boolean.TRUE;
        return original.call(rules, key);
    }
}
