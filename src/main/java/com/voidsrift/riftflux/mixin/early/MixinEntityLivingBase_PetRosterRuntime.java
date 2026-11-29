package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterRuntime;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_PetRosterRuntime implements PetRosterRuntime {
    @Unique
    private com.voidsrift.riftflux.pets.PetLoyalty riftflux$loyalty;

    @Override
    public com.voidsrift.riftflux.pets.PetLoyalty riftflux$getLoyalty() {
        return riftflux$loyalty;
    }

    @Override
    public void riftflux$setLoyalty(com.voidsrift.riftflux.pets.PetLoyalty loyalty) {
        riftflux$loyalty = loyalty;
    }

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

    @Unique
    private String riftflux$resolvedOwnerName;
    @Unique
    private java.util.UUID riftflux$resolvedOwnerUuid;

    @Override
    public String riftflux$getResolvedOwnerName() {
        return this.riftflux$resolvedOwnerName;
    }

    @Override
    public java.util.UUID riftflux$getResolvedOwnerUuid() {
        return this.riftflux$resolvedOwnerUuid;
    }

    @Override
    public void riftflux$setResolvedOwner(String name, java.util.UUID uuid) {
        this.riftflux$resolvedOwnerName = name;
        this.riftflux$resolvedOwnerUuid = uuid;
    }
}
