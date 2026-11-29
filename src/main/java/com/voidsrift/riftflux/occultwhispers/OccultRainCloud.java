package com.voidsrift.riftflux.occultwhispers;

import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

public final class OccultRainCloud extends Entity {
    private static final int STRIPE_WIDTH = 16;
    private int radius;
    private int faith;
    private int stripe;
    private long expiresAt;
    private long nextStrike;
    private boolean ionic;
    private UUID ownerId;

    public OccultRainCloud(World world) {
        super(world);
        setSize(0.25F, 0.25F);
    }

    static boolean summon(World world, int x, int z, EntityPlayerMP player, int faith, boolean ionic) {
        int parchmentSlot = WaystoneParchment.firstBoundSlot(player);
        if (parchmentSlot >= 0) {
            NBTTagCompound tag = player.inventory.mainInventory[parchmentSlot].getTagCompound();
            world = DimensionManager.getWorld(tag.getInteger("PosD"));
            x = tag.getInteger("PosX");
            z = tag.getInteger("PosZ");
        }
        if (world == null || world.provider.hasNoSky || !world.blockExists(x, 1, z)) {
            CultStatue.tell(player, "cloud.unloaded");
            return false;
        }
        OccultRainCloud cloud = new OccultRainCloud(world);
        cloud.faith = faith;
        cloud.ionic = ionic;
        cloud.radius = (int) Math.min(128, 2L * (faith / 6));
        cloud.expiresAt = world.getTotalWorldTime() + Math.min(7200, faith * 6L);
        cloud.ownerId = player.getUniqueID();
        cloud.setPosition(x + 0.5, Math.min(200, world.getActualHeight() - 1), z + 0.5);
        if (!world.spawnEntityInWorld(cloud)) {
            return false;
        }
        if (parchmentSlot >= 0 && !player.capabilities.isCreativeMode) {
            player.inventory.decrStackSize(parchmentSlot, 1);
        }
        world.playSoundAtEntity(cloud, "ambient.weather.thunder", 1.0F, 1.0F);
        return true;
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
        if (ownerId == null || now >= expiresAt) {
            setDead();
            return;
        }
        EntityPlayerMP owner = OccultWhispersPlayerData.onlinePlayer(ownerId);
        if (owner == null || !owner.isEntityAlive()) {
            return;
        }
        WorldServer world = (WorldServer) worldObj;
        if (ionic && now < nextStrike) {
            return;
        }
        // Work through one strip of the footprint per tick instead of querying the whole sky.
        double minX = posX - radius + stripe;
        double maxX = Math.min(posX + radius, minX + STRIPE_WIDTH);
        stripe += STRIPE_WIDTH;
        if (stripe >= 2 * radius) {
            stripe = 0;
            world.func_147487_a("cloud", posX, posY, posZ, 15, 5, 0.5, 5, 0.08);
        }
        List<EntityLivingBase> targets = world.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(minX, 0, posZ - radius, maxX, posY, posZ + radius));
        DamageSource weather = null;
        for (EntityLivingBase target : targets) {
            double tx = target.posX, tz = target.posZ;
            double dx = tx - posX, dz = tz - posZ;
            if (tx < minX || tx >= maxX || dx * dx + dz * dz > radius * radius
                    || !target.isEntityAlive() || target == owner || target.canBreatheUnderwater()
                    || !canAffect(owner, target)) {
                continue;
            }
            int bx = MathHelper.floor_double(tx);
            int by = MathHelper.floor_double(target.boundingBox.maxY);
            int bz = MathHelper.floor_double(tz);
            if (!world.canBlockSeeTheSky(bx, by, bz)) {
                continue;
            }
            if (weather == null) {
                weather = DamageSource.causeIndirectMagicDamage(this, owner);
            }
            if (ionic) {
                nextStrike = now + 30;
                if (target.attackEntityFrom(weather, (float) Math.min(18, faith * 0.012))) {
                    target.setFire(4);
                    world.playSoundAtEntity(target, "ambient.weather.thunder", 1.0F, 1.5F);
                    world.func_147487_a("crit", tx, target.posY + 1, tz, 14, 0.5, 1, 0.5, 0.1);
                }
                return;
            } else if (target.attackEntityFrom(weather, (float) Math.min(16,
                    faith * (target.isWet() ? 0.00345 : 0.003)))) {
                world.func_147487_a("splash", tx, target.posY + 1, tz, 6, 0.4, 0.5, 0.4, 0.05);
            }
        }
    }

    private boolean canAffect(EntityPlayerMP owner, EntityLivingBase target) {
        if (!(target instanceof EntityPlayer)) {
            return true;
        }
        EntityPlayer player = (EntityPlayer) target;
        return MinecraftServer.getServer().isPVPEnabled() && owner.canAttackPlayer(player)
                && !(ionic ? "zeus" : "poseidon").equals(OccultWhispersPlayerData.get(player).cult);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        radius = MathHelper.clamp_int(tag.getInteger("Radius"), 1, 128);
        faith = Math.max(0, tag.getInteger("Faith"));
        ionic = tag.getBoolean("Ionic");
        expiresAt = tag.getLong("ExpiresAt");
        if (tag.hasKey("OwnerMost", 4) && tag.hasKey("OwnerLeast", 4)) {
            ownerId = new UUID(tag.getLong("OwnerMost"), tag.getLong("OwnerLeast"));
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setInteger("Radius", radius);
        tag.setInteger("Faith", faith);
        tag.setBoolean("Ionic", ionic);
        tag.setLong("ExpiresAt", expiresAt);
        if (ownerId != null) {
            tag.setLong("OwnerMost", ownerId.getMostSignificantBits());
            tag.setLong("OwnerLeast", ownerId.getLeastSignificantBits());
        }
    }
}
