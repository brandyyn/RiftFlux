package com.voidsrift.riftflux.occultwhispers;

import java.util.UUID;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.world.World;

abstract class OccultTameable extends EntityTameable {
    private UUID ownerId;

    OccultTameable(World world) {
        super(world);
    }

    final boolean hasOwner(UUID id) {
        return id.equals(ownerId);
    }

    @Override
    public void func_152115_b(String owner) {
        super.func_152115_b(owner);
        if (owner == null || owner.isEmpty()) {
            ownerId = null;
            return;
        }
        try {
            ownerId = UUID.fromString(owner);
        } catch (IllegalArgumentException invalidOwner) {
            // An invalid saved owner UUID leaves the animal unowned, as in vanilla.
            ownerId = null;
        }
    }

    @Override
    public EntityLivingBase getOwner() {
        if (worldObj.isRemote) {
            return super.getOwner();
        }
        EntityPlayerMP owner = ownerId == null ? null : OccultWhispersPlayerData.onlinePlayer(ownerId);
        return owner == null || owner.worldObj != worldObj ? null : owner;
    }
}
