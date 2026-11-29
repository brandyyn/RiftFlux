package com.voidsrift.riftflux.compat.tragicmc;

import net.minecraft.nbt.NBTTagCompound;

/** Last amulet inventory tag sent to the owning player, held on TragicMC's per-player amulet property. */
public interface TragicAmuletSyncState {
    NBTTagCompound riftflux$getLastSentAmuletTag();

    void riftflux$setLastSentAmuletTag(NBTTagCompound tag);
}
