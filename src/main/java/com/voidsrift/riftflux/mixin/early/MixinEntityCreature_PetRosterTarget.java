package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetBehaviorMode;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Prevents vanilla target AI from waking passive roster pets. */
@Mixin(EntityCreature.class)
public abstract class MixinEntityCreature_PetRosterTarget {

    @ModifyVariable(
            method = "setTarget(Lnet/minecraft/entity/Entity;)V",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private Entity riftflux$rejectPassivePetTarget(Entity target) {
        EntityCreature self = (EntityCreature) (Object) this;
        if (!(target instanceof EntityLivingBase)) {
            return target;
        }
        PetRosterEntry entry = PetRosterService.getRuntimeEntry(self);
        if (entry == null) {
            return target;
        }
        // A roster pet never targets its owner; checked when the target is set rather than every pet tick.
        if (entry.ownerUuid != null && entry.ownerUuid.equals(target.getUniqueID())) {
            return null;
        }
        if (entry.mode == PetBehaviorMode.FOLLOWING) {
            return target;
        }
        return PetRosterService.canEngageTarget(self, target, entry) ? target : null;
    }
}
