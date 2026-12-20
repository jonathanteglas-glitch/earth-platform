package io.earthplatform.minecraft.cubic.mixin;

import io.earthplatform.minecraft.cubic.play.client.EarthSolarClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeProbe;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Localizes the camera's sun angle by longitude, latitude and season in Earth worlds.
 *
 * <p>26.2 replaced LevelTimeAccess#getTimeOfDay with the camera's environment-attribute probe.
 * EarthSolarClient still computes the old normalized solar day fraction; SUN_ANGLE is expressed
 * in degrees, with zero at the zenith, so the fraction is converted to one full turn here.
 */
@Mixin(EnvironmentAttributeProbe.class)
abstract class CubicLocalTimeMixin {
    @Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
    private void earthplatform$localizedSunAngle(EnvironmentAttribute<?> attribute, float partialTick,
                                                  CallbackInfoReturnable<Object> result) {
        if (attribute != EnvironmentAttributes.SUN_ANGLE) return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        float local = EarthSolarClient.timeOfDay(level, partialTick);
        if (!Float.isNaN(local)) result.setReturnValue(local * 360.0F);
    }
}
