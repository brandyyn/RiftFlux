package com.voidsrift.riftflux.mixin.accessor.bundles;

import java.util.List;
import net.minecraft.nbt.NBTTagList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Bundles keep their newest stack first, which needs insertion at the head of the list. */
@Mixin(NBTTagList.class)
public interface NBTTagListAccessor {
    @Accessor("tagList")
    List<Object> riftflux$getTagList();
}
