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
    @Unique
    private long riftflux$rosterLookupTick = Long.MIN_VALUE;

    @Override
    public PetRosterEntry riftflux$getRosterEntry() {
        return this.riftflux$rosterEntry;
    }

    @Override
    public void riftflux$setRosterEntry(PetRosterEntry entry) {
        this.riftflux$rosterEntry = entry;
    }

    @Override
    public long riftflux$getRosterLookupTick() {
        return this.riftflux$rosterLookupTick;
    }

    @Override
    public void riftflux$setRosterLookupTick(long tick) {
        this.riftflux$rosterLookupTick = tick;
    }
}
