package io.earthplatform.minecraft.cubic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.earthplatform.minecraft.cubic.CubicWeather;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Client precipitation is resolved by ClientLevel now; keep falling rain, splashes and sound aligned
 * with the server's biome climate at real mountain heights (see CubicWeather).
 */
@Mixin(ClientLevel.class)
abstract class CubicRainRenderMixin {
    @WrapOperation(method = "getPrecipitationAt", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;I)Lnet/minecraft/world/level/biome/Biome$Precipitation;"))
    private Biome.Precipitation earthplatform$rain(Biome biome, BlockPos pos, int seaLevel, Operation<Biome.Precipitation> original) {
        return CubicWeather.precipitation((ClientLevel) (Object) this, biome, original.call(biome, pos, seaLevel));
    }
}
