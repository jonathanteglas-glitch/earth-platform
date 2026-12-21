package io.earthplatform.minecraft.cubic.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityTickList;
import java.util.function.Consumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Marks the entity currently being visited by ServerLevel's real 26.2 EntityTickList loop.
 * CubicJetDistanceRangeMixin uses this scoped context to extend only that entity's range check,
 * without relying on compiler-generated lambda names or descriptors.
 */
@Mixin(ServerLevel.class)
abstract class CubicJetTickMixin {
    @WrapOperation(
            method = "tick(Ljava/util/function/BooleanSupplier;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/entity/EntityTickList;forEach(Ljava/util/function/Consumer;)V"))
    private void earthplatform$trackTickingEntity(EntityTickList list, Consumer<Entity> output,
                                                  Operation<Void> original) {
        Consumer<Entity> scoped = entity -> {
            Entity previous = CubicJetTickContext.enter(entity);
            try {
                output.accept(entity);
            } finally {
                CubicJetTickContext.leave(previous);
            }
        };
        original.call(list, scoped);
    }
}
