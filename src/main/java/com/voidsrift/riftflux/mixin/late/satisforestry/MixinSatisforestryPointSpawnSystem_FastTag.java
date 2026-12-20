package com.voidsrift.riftflux.mixin.late.satisforestry;

import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import net.minecraft.entity.EntityLiving;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces Satisforestry PointSpawnSystem.getTag/hasTag's entity.getEntityData().getCompoundTag()
 * allocations with RiftFlux's nullable EntityCustomDataAccessor so non-PinkForest mobs do not
 * allocate two empty NBTTagCompounds on every server tick.
 */
@Pseudo
@Mixin(targets = "Reika.Satisforestry.Biome.Biomewide.PointSpawnSystem", remap = false)
public abstract class MixinSatisforestryPointSpawnSystem_FastTag {

    @Inject(
            method = "getTag(Lnet/minecraft/entity/EntityLiving;Ljava/lang/String;)I",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private static void riftflux$fastGetTag(EntityLiving entity, String key, CallbackInfoReturnable<Integer> cir) {
        if (entity == null) {
            cir.setReturnValue(0);
            return;
        }
        NBTTagCompound custom = ((EntityCustomDataAccessor) entity).riftflux$getCustomEntityDataOrNull();
        if (custom == null || !custom.hasKey("PinkForestPointSpawn", 10)) {
            cir.setReturnValue(0);
        }
    }

    @Inject(
            method = "hasTag(Lnet/minecraft/entity/EntityLiving;Ljava/lang/String;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private static void riftflux$fastHasTag(EntityLiving entity, String key, CallbackInfoReturnable<Boolean> cir) {
        if (entity == null) {
            cir.setReturnValue(Boolean.FALSE);
            return;
        }
        NBTTagCompound custom = ((EntityCustomDataAccessor) entity).riftflux$getCustomEntityDataOrNull();
        if (custom == null || !custom.hasKey("PinkForestPointSpawn", 10)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
