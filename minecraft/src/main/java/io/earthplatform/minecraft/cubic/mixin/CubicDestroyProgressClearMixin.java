package io.earthplatform.minecraft.cubic.mixin;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.SortedSet;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.level.BlockDestructionProgress;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remove the saved high-Y position when the corresponding client breaking entry is gone. */
@Mixin(ClientLevel.class)
abstract class CubicDestroyProgressClearMixin {
    @Shadow @Final private Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress;

    @Inject(method = "removeProgress", at = @At("TAIL"))
    private void earthplatform$forget(BlockDestructionProgress progress, CallbackInfo info) {
        long key = progress.getPos().asLong();
        if (!destructionProgress.containsKey(key)) {
            ((CubicDestroyProgressAccess) (Object) this).earthplatform$forgetPosition(key);
        }
    }
}
