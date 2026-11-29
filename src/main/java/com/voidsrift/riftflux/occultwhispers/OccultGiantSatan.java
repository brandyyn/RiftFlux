package com.voidsrift.riftflux.occultwhispers;

import java.util.List;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultGiantSatan extends EntityLiving implements IBossDisplayData, OccultDemon {
    public OccultGiantSatan(World world) {
        super(world);
        setSize(8, 10);
        isImmuneToFire = true;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(666);
    }

    @Override public boolean canBePushed() { return false; }
    @Override public boolean attackEntityFrom(DamageSource source, float amount) { return false; }

    @Override
    @SuppressWarnings("unchecked")
    public void onUpdate() {
        if (worldObj.isRemote || (ticksExisted + getEntityId()) % 20 != 0) return;
        // A staggered pulse replaces the original per-tick movement of surrounding entities.
        AxisAlignedBB space = AxisAlignedBB.getBoundingBox(posX - 6, posY - 1, posZ - 6, posX + 6, posY + 3, posZ + 6);
        List<EntityPlayer> intruders = worldObj.getEntitiesWithinAABB(EntityPlayer.class, space);
        if (intruders.isEmpty()) return;
        for (EntityPlayer player : intruders) {
            double dx = player.posX - posX, dz = player.posZ - posZ;
            double squared = dx * dx + dz * dz;
            if (squared > 0.06 && squared <= 36 && !player.capabilities.disableDamage) {
                double scale = 1.25 / Math.sqrt(squared);
                player.addVelocity(dx * scale, 0.45, dz * scale);
                player.setFire(3);
            }
        }
        ((WorldServer) worldObj).func_147487_a("flame", posX, posY + 1, posZ, 36, 2.5, 0.6, 2.5, 0.06);
    }
}
