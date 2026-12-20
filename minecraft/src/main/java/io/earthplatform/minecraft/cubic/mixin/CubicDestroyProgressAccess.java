package io.earthplatform.minecraft.cubic.mixin;

import net.minecraft.core.BlockPos;

/** Internal bridge for 26.2's Level destroy-progress tracker and client render-state extraction. */
public interface CubicDestroyProgressAccess {
    BlockPos earthplatform$realPosition(long key);
    void earthplatform$rememberPosition(BlockPos pos, int progress);
    void earthplatform$forgetPosition(long key);
}
