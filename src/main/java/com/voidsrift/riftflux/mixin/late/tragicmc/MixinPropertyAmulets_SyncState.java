package com.voidsrift.riftflux.mixin.late.tragicmc;

import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.voidsrift.riftflux.compat.tragicmc.TragicAmuletSyncState;

import tragicneko.tragicmc.properties.PropertyAmulets;

/**
 * Stores the last amulet tag sent to the player. The property is recreated with each new player entity (login,
 * respawn, dimension change), so a fresh client always receives a first sync.
 */
@Mixin(value = PropertyAmulets.class, remap = false)
public abstract class MixinPropertyAmulets_SyncState implements TragicAmuletSyncState {
    @Unique
    private NBTTagCompound riftflux$lastSentAmuletTag;

    @Override
    public NBTTagCompound riftflux$getLastSentAmuletTag() {
        return this.riftflux$lastSentAmuletTag;
    }

    @Override
    public void riftflux$setLastSentAmuletTag(NBTTagCompound tag) {
        this.riftflux$lastSentAmuletTag = tag;
    }
}
