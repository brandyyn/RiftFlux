package com.voidsrift.riftflux.mixin.late.thaumichorizons;

import com.voidsrift.riftflux.pets.PetLoyalty;
import com.voidsrift.riftflux.pets.PetRosterRuntime;
import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.kentington.thaumichorizons.common.lib.EntityInfusionProperties", remap = false)
public abstract class MixinEntityInfusionProperties_PetRoster implements PetLoyalty {
    @Shadow private String owner;
    @Shadow private boolean sitting;
    @Shadow private Entity entity;
    @Shadow public abstract boolean hasInfusion(int infusion);
    @Unique private java.util.UUID riftflux$ownerUuid;

    @Override public boolean riftflux$hasLoyalty() { return hasInfusion(7); }
    @Override public String riftflux$getLoyaltyOwner() { return owner; }
    @Override public java.util.UUID riftflux$getLoyaltyOwnerUuid() {
        if (riftflux$ownerUuid == null && entity instanceof EntityLivingBase) {
            riftflux$ownerUuid = PetRosterService.resolveOwnerId((EntityLivingBase) entity, owner);
        }
        return riftflux$ownerUuid;
    }
    @Override public boolean riftflux$isLoyaltySitting() { return sitting; }
    @Override public void riftflux$setLoyaltySitting(boolean value) { sitting = value; }

    @Inject(method = "init", at = @At("TAIL"))
    private void riftflux$bind(Entity target, World world, CallbackInfo ci) {
        if (target instanceof PetRosterRuntime) {
            ((PetRosterRuntime) target).riftflux$setLoyalty(this);
        }
    }

    @Inject(method = "setOwner", at = @At("TAIL"))
    private void riftflux$ownerChanged(String value, CallbackInfo ci) {
        riftflux$ownerUuid = null;
        riftflux$refresh();
    }

    @Inject(method = "addInfusion", at = @At("TAIL"))
    private void riftflux$infusionChanged(int infusion, CallbackInfo ci) {
        if (infusion == 7) riftflux$refresh();
    }

    @Inject(method = "loadNBTData", at = @At("TAIL"))
    private void riftflux$loaded(NBTTagCompound nbt, CallbackInfo ci) {
        riftflux$ownerUuid = null;
        riftflux$refresh();
    }

    private void riftflux$refresh() {
        if (entity instanceof EntityLivingBase) {
            PetRosterService.onPetIdentityChanged((EntityLivingBase) entity);
        }
    }
}
