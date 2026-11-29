package com.voidsrift.riftflux.mixin.early.cardinal;

import net.minecraft.world.gen.layer.GenLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GenLayer.class)
public interface GenLayerParentAccessor {
    @Accessor(value = "parent", remap = true)
    GenLayer riftflux$getLayerParent();

    @Accessor("parent")
    void riftflux$setLayerParent(GenLayer layer);
}
