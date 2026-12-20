package io.earthplatform.minecraft.cubic.mixin;

import net.minecraft.core.BlockPos;

/** Internal bridge from the 26.2 ClientLevel destroy-progress tracker to extraction. */
public interface CubicDestroyProgressAccess {
    BlockPos earthplatform$realPosition(long key);
}
