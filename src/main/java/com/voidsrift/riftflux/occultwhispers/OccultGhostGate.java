package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultGhostGate extends Entity {
    private long expiresAt;
    private long nextSpawn;

    public OccultGhostGate(World world) {
        super(world);
        setSize(0.5F, 0.4F);
    }

    OccultGhostGate(World world, int faith) {
        this(world);
        long now = world.getTotalWorldTime();
        nextSpawn = now + 40;
        expiresAt = now + 120 + Math.min(400, faith / 2);
    }

    @Override protected void entityInit() {}

    @Override
    public void onUpdate() {
        if (worldObj.isRemote) return;
        long now = worldObj.getTotalWorldTime();
        if (now >= expiresAt || worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
            setDead();
            return;
        }
        if (now < nextSpawn) return;
        nextSpawn = now + 40;
        int x = MathHelper.floor_double(posX), y = MathHelper.floor_double(posY), z = MathHelper.floor_double(posZ);
        if (!worldObj.blockExists(x, y, z) || !worldObj.isAirBlock(x, y, z)
                || !worldObj.isAirBlock(x, y + 1, z)) return;
        OccultGhost ghost = new OccultGhost(worldObj);
        ghost.setPosition(posX, posY, posZ);
        ghost.setLife(200);
        if (worldObj.spawnEntityInWorld(ghost)) {
            ((WorldServer) worldObj).func_147487_a("witchMagic", posX, posY + 0.4, posZ, 24, 1.6, 0.35, 1.6, 0.06);
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound data) {
        expiresAt = data.getLong("ExpiresAt");
        nextSpawn = data.getLong("NextSpawn");
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound data) {
        data.setLong("ExpiresAt", expiresAt);
        data.setLong("NextSpawn", nextSpawn);
    }
}
