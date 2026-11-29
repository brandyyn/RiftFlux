package com.voidsrift.riftflux.occultwhispers;

import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultFaePlant extends Entity {
    private static final Potion[] HEXES = {Potion.blindness, Potion.wither, Potion.moveSlowdown, Potion.weakness};
    private UUID ownerId;
    private long expiresAt;
    private int hex;

    public OccultFaePlant(World world) {
        super(world);
        setSize(0.7F, 0.65F);
    }

    OccultFaePlant(World world, EntityPlayer owner) {
        this(world);
        ownerId = owner.getUniqueID();
        expiresAt = world.getTotalWorldTime() + 360;
        hex = world.rand.nextInt(HEXES.length);
    }

    @Override protected void entityInit() {}

    @Override
    @SuppressWarnings("unchecked")
    public void onUpdate() {
        if (worldObj.isRemote) return;
        if (ownerId == null || worldObj.getTotalWorldTime() >= expiresAt) {
            setDead();
            return;
        }
        // Plant hexes refresh on an offset phase while the plant is active.
        if ((ticksExisted + getEntityId()) % 20 != 0) return;
        EntityPlayerMP owner = OccultWhispersPlayerData.onlinePlayer(ownerId);
        if (owner == null || owner.worldObj != worldObj) return;
        List<EntityLivingBase> nearby = worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(posX - 6, posY - 3, posZ - 6, posX + 6, posY + 3, posZ + 6));
        for (EntityLivingBase target : nearby) {
            if (getDistanceSqToEntity(target) >= 36 || !OccultElementalField.eligible(owner, target)
                    || target instanceof OccultBrownie || target instanceof OccultGnatSwarm) continue;
            if (target instanceof EntityPlayer) {
                OccultWhispersPlayerData player = OccultWhispersPlayerData.get((EntityPlayer) target);
                if ("gaia".equals(player.cult) && player.faith >= 50) continue;
            }
            target.addPotionEffect(new PotionEffect(HEXES[hex].id, hex == 1 ? 44 : 32, hex >= 2 ? 1 : 0));
        }
        ((WorldServer) worldObj).func_147487_a("witchMagic", posX, posY + 0.2, posZ, 24, 1.6, 0.4, 1.6, 0.03);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound data) {
        if (data.hasKey("OwnerMost", 4) && data.hasKey("OwnerLeast", 4)) {
            ownerId = new UUID(data.getLong("OwnerMost"), data.getLong("OwnerLeast"));
        }
        expiresAt = data.getLong("ExpiresAt");
        hex = MathHelper.clamp_int(data.getInteger("Hex"), 0, HEXES.length - 1);
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound data) {
        data.setLong("ExpiresAt", expiresAt);
        data.setInteger("Hex", hex);
        if (ownerId != null) {
            data.setLong("OwnerMost", ownerId.getMostSignificantBits());
            data.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
        }
    }
}
