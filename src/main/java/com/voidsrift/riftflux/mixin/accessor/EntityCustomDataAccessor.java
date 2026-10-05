package com.voidsrift.riftflux.mixin.accessor;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Reads Forge's per-entity data without creating it. getEntityData() allocates an empty compound for every
 * entity that has none, which is then also written to the save.
 */
@Mixin(Entity.class)
public interface EntityCustomDataAccessor {
    @Accessor(value = "customEntityData", remap = false)
    NBTTagCompound riftflux$getCustomEntityDataOrNull();
}
