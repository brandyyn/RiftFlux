package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

public final class OccultCorpse extends Entity {
    private long expiresAt;
    private boolean grounded;
    private boolean raising;
    private NBTTagCompound villagerData;

    public OccultCorpse(World world) {
        super(world);
        setSize(0.85F, 0.36F);
    }

    static void register() {
        OccultEntityRegistry.registerModEntity(OccultCorpse.class, "occultwhispers.corpse", riftflux.instance, 64, 20, true);
        OccultEntityRegistry.registerModEntity(OccultRaisedDead.class, "occultwhispers.raised_dead",
                riftflux.instance, 64, 3, true);
        MinecraftForge.EVENT_BUS.register(new Drops());
    }

    @Override protected void entityInit() {}
    @Override public boolean canBeCollidedWith() { return !isDead; }
    @Override public boolean canBePushed() { return false; }

    @Override
    public void onUpdate() {
        if (worldObj.isRemote) return;
        long now = worldObj.getTotalWorldTime();
        if (now >= expiresAt || posY <= 0) {
            setDead();
            return;
        }
        if (!grounded) {
            motionY = Math.max(-0.6, motionY - 0.05);
            moveEntity(0, motionY, 0);
            grounded = onGround;
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (isDead || worldObj.isRemote || damage <= 0) return false;
        if (source.isFireDamage()) {
            expiresAt = Math.min(expiresAt, worldObj.getTotalWorldTime() + 60);
        } else if (damage >= 20 || source.isExplosion()) {
            setDead();
        } else {
            expiresAt = Math.max(worldObj.getTotalWorldTime(), expiresAt - (long) (damage * 50));
        }
        return true;
    }

    void raise(EntityPlayer summoner) {
        if (isDead || raising || !worldObj.blockExists(MathHelper.floor_double(posX), MathHelper.floor_double(posY),
                MathHelper.floor_double(posZ))) return;
        OccultRaisedDead servant = new OccultRaisedDead(worldObj, summoner, worldObj.rand.nextInt(15) >= 9);
        servant.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0);
        if (!worldObj.getCollidingBoundingBoxes(servant, servant.boundingBox).isEmpty()) return;
        raising = true;
        if (worldObj.spawnEntityInWorld(servant)) {
            setDead();
            worldObj.playSoundAtEntity(servant, "mob.enderdragon.growl", 0.7F, 0.5F);
        }
        raising = false;
    }

    boolean restoreVillager() {
        if (isDead || raising || !worldObj.blockExists(MathHelper.floor_double(posX), MathHelper.floor_double(posY),
                MathHelper.floor_double(posZ))) return false;
        EntityVillager restored = new EntityVillager(worldObj);
        if (villagerData != null) restored.readEntityFromNBT(villagerData);
        restored.setHealth(restored.getMaxHealth());
        restored.deathTime = 0;
        restored.setLocationAndAngles(posX, posY + 0.1, posZ, rotationYaw, 0);
        if (!worldObj.getCollidingBoundingBoxes(restored, restored.boundingBox).isEmpty()) return false;
        raising = true;
        boolean spawned = worldObj.spawnEntityInWorld(restored);
        if (spawned) setDead();
        raising = false;
        return spawned;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound data) {
        expiresAt = data.getLong("ExpiresAt");
        grounded = data.getBoolean("Grounded");
        villagerData = data.hasKey("Villager", 10) ? data.getCompoundTag("Villager") : null;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound data) {
        data.setLong("ExpiresAt", expiresAt);
        data.setBoolean("Grounded", grounded);
        if (villagerData != null) data.setTag("Villager", villagerData);
    }

    public static final class Drops {
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onDeath(LivingDeathEvent event) {
            EntityLivingBase deceased = event.entityLiving;
            World world = deceased.worldObj;
            if (world.isRemote || !(deceased instanceof EntityPlayer || deceased instanceof EntityVillager
                    || deceased instanceof EntitySkeleton || deceased instanceof EntityZombie)) {
                return;
            }
            if (world.rand.nextInt(5) == 0) {
                OccultCorpse corpse = new OccultCorpse(world);
                corpse.expiresAt = world.getTotalWorldTime() + 6000;
                if (deceased instanceof EntityVillager) {
                    corpse.villagerData = new NBTTagCompound();
                    ((EntityVillager) deceased).writeEntityToNBT(corpse.villagerData);
                }
                corpse.setLocationAndAngles(deceased.posX, deceased.boundingBox.minY, deceased.posZ, deceased.rotationYaw, 0);
                world.spawnEntityInWorld(corpse);
            }
        }
    }
}
