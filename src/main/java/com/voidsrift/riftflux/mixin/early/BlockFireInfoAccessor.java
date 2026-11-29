package com.voidsrift.riftflux.mixin.early;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.block.BlockFire$FireInfo", remap = false)
public interface BlockFireInfoAccessor {
    @Accessor("encouragement")
    int riftflux$getEncouragement();

    @Accessor("flammibility")
    int riftflux$getFlammability();
}
