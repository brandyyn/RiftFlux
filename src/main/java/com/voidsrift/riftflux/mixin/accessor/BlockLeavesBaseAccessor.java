package com.voidsrift.riftflux.mixin.accessor;

import net.minecraft.block.BlockLeavesBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockLeavesBase.class)
public interface BlockLeavesBaseAccessor {
    /** Fancy-graphics flag: true keeps faces between leaves and makes the block non-opaque. */
    @Accessor("field_150121_P")
    void riftflux$setSeeThrough(boolean value);
}
