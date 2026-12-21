package io.earthplatform.minecraft.fabric.mixin;

import io.earthplatform.minecraft.cubic.CubicEvents;
import io.earthplatform.minecraft.cubic.play.EarthBasics;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge's level save and sleep-finished events, where NeoForge fires them. */
@Mixin(ServerLevel.class)
abstract class ServerLevelHooksMixin {
    /** After the chunks and entities are written, as NeoForge's LevelEvent.Save. */
    @Inject(method = "save", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/entity/PersistentEntitySectionManager;autoSave()V", shift = At.Shift.AFTER))
    private void earthplatform$savedAuto(CallbackInfo info) { CubicEvents.save((ServerLevel) (Object) this); }

    @Inject(method = "save", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/entity/PersistentEntitySectionManager;saveAll()V", shift = At.Shift.AFTER))
    private void earthplatform$savedAll(CallbackInfo info) { CubicEvents.save((ServerLevel) (Object) this); }

    /** 26.2 advances the shared world clock via a wake-up time marker, not Level#setDayTime. */
    @Inject(method = "wakeUpAllPlayers()V", at = @At("TAIL"))
    private void earthplatform$sleptThrough(CallbackInfo info) {
        ServerLevel level = (ServerLevel) (Object) this;
        level.dimensionType().defaultClock().ifPresent(clock ->
                EarthBasics.sleptThrough(level, level.clockManager().getTotalTicks(clock)));
    }
}
