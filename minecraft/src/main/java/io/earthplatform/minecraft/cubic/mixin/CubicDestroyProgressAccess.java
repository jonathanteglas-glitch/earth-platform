package io.earthplatform.minecraft.cubic.mixin;

import net.minecraft.core.BlockPos;

/** Internal bridge from the 26.2 ClientLevel tracker to LevelExtractor's render-state extraction. */
public interface CubicDestroyProgressAccess {
    BlockPos earthplatform$realPosition(long key);
}
