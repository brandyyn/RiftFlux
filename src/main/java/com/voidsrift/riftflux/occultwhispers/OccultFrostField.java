package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultFrostField extends Entity {
    private UUID ownerId;
    private long deadline;
    private long nextPulse;
    private int faith;
    private boolean blizzard;
    private boolean icicles;

    public OccultFrostField(World world) {
        super(world);
        setSize(0.25F, 0.25F);
    }

    void icicleCloud(double dx, double dz, long lifespan) {
        icicles = true;
        motionX = dx;
        motionZ = dz;
        deadline = worldObj.getTotalWorldTime() + lifespan;
    }

    OccultFrostField(World world, EntityPlayerMP owner, int faith, boolean blizzard) {
        this(world);
        this.faith = faith;
        this.blizzard = blizzard;
        ownerId = owner.getUniqueID();
        deadline = world.getTotalWorldTime() + (blizzard ? Math.min(900, 200 + faith * 3L / 5) : 100);
    }

    @Override
    protected void entityInit() {}

    @Override
    @SuppressWarnings("unchecked")
    public void onUpdate() {
        if (worldObj.isRemote) {
            return;
        }
        long now = worldObj.getTotalWorldTime();
        if (ownerId == null || now >= deadline) {
            setDead();
            return;
        }
        if (now < nextPulse) {
            return;
        }
        if (nextPulse == 0) {
            nextPulse = now + 1 + (getEntityId() & 3);
            return;
        }
        // One pulse per hurt-resistance window. Idle catalysts never create fields.
        nextPulse = now + 10;
        EntityPlayerMP owner = OccultWhispersPlayerData.onlinePlayer(ownerId);
        if (owner == null || !owner.isEntityAlive()) {
            return;
        }
        WorldServer world = (WorldServer) worldObj;
        if (icicles && (motionX != 0 || motionZ != 0)) {
            double x = posX + motionX * 10, z = posZ + motionZ * 10;
            if (!world.blockExists(MathHelper.floor_double(x), MathHelper.floor_double(posY), MathHelper.floor_double(z))) {
                setDead();
                return;
            }
            setPosition(x, posY, z);
        }
        int radius = icicles ? 4 : blizzard ? Math.min(12, 4 + faith / 140) : 4;
        int height = icicles ? 6 : blizzard ? radius : 2;
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(posX - radius, posY - height, posZ - radius,
                        posX + radius, posY + height, posZ + radius));
        DamageSource cold = null;
        for (EntityLivingBase target : targets) {
            double dx = target.posX - posX, dz = target.posZ - posZ;
            if (!OccultElementalField.eligible(owner, target) || (icicles ? dx * dx + dz * dz : getDistanceSqToEntity(target)) > radius * radius) {
                continue;
            }
            if (target instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) target;
                if (!MinecraftServer.getServer().isPVPEnabled() || !owner.canAttackPlayer(player)
                        || "boreas".equals(OccultWhispersPlayerData.get(player).cult)) {
                    continue;
                }
            }
            if (cold == null) {
                cold = DamageSource.causeIndirectMagicDamage(this, owner);
            }
            float amount = (blizzard ? 2.0F : 1.0F) + Math.min(8, faith / 250);
            if (target.attackEntityFrom(cold, amount)) {
                target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 60,
                        Math.min(3, 1 + faith / 300)));
            }
        }
        world.func_147487_a("snowshovel", posX, posY + (icicles ? 3.5 : 0.4), posZ, blizzard || icicles ? 24 : 14,
                radius * 0.42, height * 0.25, radius * 0.42, 0.1);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        faith = MathHelper.clamp_int(tag.getInteger("Faith"), 0, Integer.MAX_VALUE);
        blizzard = tag.getBoolean("Blizzard");
        icicles = tag.getBoolean("Icicles");
        deadline = tag.getLong("Deadline");
        if (tag.hasKey("OwnerMost", 4) && tag.hasKey("OwnerLeast", 4)) {
            ownerId = new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast"));
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setInteger("Faith", faith);
        tag.setBoolean("Blizzard", blizzard);
        tag.setBoolean("Icicles", icicles);
        tag.setLong("Deadline", deadline);
        if (ownerId != null) {
            tag.setLong("OwnerMost", ownerId.getMostSignificantBits());
            tag.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
        }
    }
}
