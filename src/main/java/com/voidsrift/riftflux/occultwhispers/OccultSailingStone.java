package com.voidsrift.riftflux.occultwhispers;

import java.util.UUID;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public final class OccultSailingStone extends EntityFallingBlock {
    private long expiresAt;
    private double startHeight;
    private UUID owner;

    public OccultSailingStone(World world) {
        super(world, 0, 0, 0, Blocks.stone, 0);
    }

    OccultSailingStone(World world, EntityPlayer player, int x, int y, int z) {
        this(world);
        setPosition(x + 0.5, y + 0.5, z + 0.5);
        startHeight = y + 0.5;
        owner = player.getUniqueID();
        expiresAt = world.getTotalWorldTime() + 600;
    }

    @Override public boolean canBeCollidedWith() { return !isDead; }
    @Override public double getMountedYOffset() { return 0.55; }

    @Override
    public boolean interactFirst(EntityPlayer player) {
        if (riddenByEntity != null || owner == null || !owner.equals(player.getUniqueID())) return false;
        if (!worldObj.isRemote) player.mountEntity(this);
        return true;
    }

    @Override
    public void onUpdate() {
        if (worldObj.isRemote) return;
        if (expiresAt <= worldObj.getTotalWorldTime()) {
            if (riddenByEntity != null) riddenByEntity.mountEntity(null);
            setDead();
            return;
        }
        if (!(riddenByEntity instanceof EntityPlayer)) return;
        EntityPlayer pilot = (EntityPlayer) riddenByEntity;
        float yaw = pilot.rotationYaw * ((float) Math.PI / 180);
        float brake = MathHelper.clamp_float(pilot.moveForward, -1, 1);
        float sideways = MathHelper.clamp_float(pilot.moveStrafing, -1, 1);
        float sin = MathHelper.sin(yaw), cos = MathHelper.cos(yaw);
        double dx = (cos * sideways - sin * brake) * 0.34;
        double dz = (cos * brake + sin * sideways) * 0.34;
        double dy = MathHelper.clamp_double(-pilot.rotationPitch / 90.0, -0.3, 0.3) * Math.abs(brake);
        dy = MathHelper.clamp_double(posY + dy, Math.max(2, startHeight - 10), startHeight + 12) - posY;
        if (!worldObj.blockExists(MathHelper.floor_double(posX + dx), MathHelper.floor_double(posY + dy),
                MathHelper.floor_double(posZ + dz))) return;
        moveEntity(dx, dy, dz);
        pilot.fallDistance = 0;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setLong("ExpiresAt", expiresAt);
        data.setDouble("StartHeight", startHeight);
        if (owner != null) {
            data.setLong("OwnerMost", owner.getMostSignificantBits());
            data.setLong("OwnerLeast", owner.getLeastSignificantBits());
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        expiresAt = data.getLong("ExpiresAt");
        startHeight = data.getDouble("StartHeight");
        if (data.hasKey("OwnerMost", 4) && data.hasKey("OwnerLeast", 4)) {
            owner = new UUID(data.getLong("OwnerMost"), data.getLong("OwnerLeast"));
        }
    }
}
