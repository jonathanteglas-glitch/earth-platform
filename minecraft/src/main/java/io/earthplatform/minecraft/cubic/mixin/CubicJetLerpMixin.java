package io.earthplatform.minecraft.cubic.mixin;

import io.earthplatform.minecraft.cubic.jet.JetStream;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Another player's glider, or the recorded player in a Replay Mod replay, eases toward each position the
 * server sends over three ticks, so it is drawn about three and a half ticks behind its real path, and
 * further behind while it speeds up or turns. At jet speed that is some 200 blocks, so a replay camera
 * written from the recorded path never caught it. In 26.2 the interpolation duration is carried by the
 * entity's InterpolationHandler rather than an argument to lerpTo; update that duration for each received
 * position so the cubic jet keeps the same short, steady interpolation behavior.
 */
@Mixin(Entity.class)
abstract class CubicJetLerpMixin {
    @Unique private int earthplatform$lastUpdate;

    @Inject(method = "moveOrInterpolateTo", at = @At("HEAD"))
    private void earthplatform$keepUp(CallbackInfo info) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof LivingEntity living) || !JetStream.remoteGlider(living)) return;

        int since = self.tickCount - earthplatform$lastUpdate;
        earthplatform$lastUpdate = self.tickCount;

        InterpolationHandler interpolation = self.getInterpolation();
        if (interpolation != null) {
            interpolation.setInterpolationLength(
                    JetStream.easeSteps(InterpolationHandler.DEFAULT_INTERPOLATION_STEPS, since));
        }
    }
}
