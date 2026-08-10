package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterRuntime;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_PetRosterRuntime implements PetRosterRuntime {
    @Unique
    private PetRosterEntry riftflux$rosterEntry;

    @Override
    public PetRosterEntry riftflux$getRosterEntry() {
        return this.riftflux$rosterEntry;
    }

    @Override
    public void riftflux$setRosterEntry(PetRosterEntry entry) {
        this.riftflux$rosterEntry = entry;
    }
}
