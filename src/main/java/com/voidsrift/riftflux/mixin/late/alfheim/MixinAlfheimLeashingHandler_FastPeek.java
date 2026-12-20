package com.voidsrift.riftflux.mixin.late.alfheim;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/**
 * Peeks Forge customEntityData directly in Alfheim's LeashingHandler instead of calling Entity.getEntityData()
 * (which allocates an empty NBTTagCompound on every mob) and World.getPlayerEntityByName("") on every rendered entity.
 * Uses WrapMethod to avoid per-entity CallbackInfoReturnable and Boolean boxing on the common unleashed fast path.
 */
@Pseudo
@Mixin(targets = "alfheim.common.item.relic.LeashingHandler", remap = false)
public abstract class MixinAlfheimLeashingHandler_FastPeek {
    @Unique
    private static final String RIFTFLUX_TAG_LEASHED_TO = "alfheim.gleipnir.leashedTo";

    @WrapMethod(method = "isLeashed")
    private boolean riftflux$fastIsLeashed(EntityLivingBase entity, Operation<Boolean> original) {
        if (entity == null) {
            return false;
        }
        NBTTagCompound data = ((EntityCustomDataAccessor) entity).riftflux$getCustomEntityDataOrNull();
        return data != null && !data.hasNoTags() && data.hasKey(RIFTFLUX_TAG_LEASHED_TO);
    }

    @WrapMethod(method = "getLeashedTo")
    private EntityPlayer riftflux$fastGetLeashedTo(EntityLivingBase entity, Operation<EntityPlayer> original) {
        if (entity == null || entity.worldObj == null) {
            return null;
        }
        NBTTagCompound data = ((EntityCustomDataAccessor) entity).riftflux$getCustomEntityDataOrNull();
        if (data == null || data.hasNoTags() || !data.hasKey(RIFTFLUX_TAG_LEASHED_TO)) {
            return null;
        }
        String name = data.getString(RIFTFLUX_TAG_LEASHED_TO);
        if (name == null || name.isEmpty()) {
            return null;
        }
        return entity.worldObj.getPlayerEntityByName(name);
    }

    @WrapMethod(method = "isBoundInRender")
    private boolean riftflux$fastIsBoundInRender(
            boolean orig,
            Entity entity,
            ICamera camera,
            Operation<Boolean> original
    ) {
        if (orig || !(entity instanceof EntityLivingBase)) {
            return orig;
        }
        NBTTagCompound data = ((EntityCustomDataAccessor) entity).riftflux$getCustomEntityDataOrNull();
        if (data == null || data.hasNoTags() || !data.hasKey(RIFTFLUX_TAG_LEASHED_TO)) {
            return false;
        }
        return original.call(orig, entity, camera);
    }
}
