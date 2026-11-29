package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.world.BlockEvent;

public final class OccultDemonFireball extends EntityThrowable {
    private int damage = 3;

    public OccultDemonFireball(World world) {
        super(world);
    }

    OccultDemonFireball(World world, EntityLivingBase caster, int damage) {
        super(world, caster);
        this.damage = damage;
    }

    @Override protected float getGravityVelocity() { return 0.001F; }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote) {
            Vec3 start = Vec3.createVectorHelper(posX, posY, posZ);
            Vec3 velocity = Vec3.createVectorHelper(motionX, motionY, motionZ);
            if (ticksExisted >= 100 || posY < 0 || posY >= worldObj.getActualHeight()
                    || ChthonicKnife.loadedRayDistance(worldObj, start, velocity, 1) < 1) {
                setDead();
                return;
            }
        }
        super.onUpdate();
        if (worldObj.isRemote && ticksExisted % 2 == 0) {
            worldObj.spawnParticle("mobSpell", posX, posY, posZ, 0.36, 0.02, 0.09);
        }
    }

    @Override
    protected void onImpact(MovingObjectPosition impact) {
        if (worldObj.isRemote) return;
        EntityLivingBase caster = getThrower();
        if (impact.entityHit instanceof EntityLivingBase) {
            if (impact.entityHit.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, caster), damage)) {
                impact.entityHit.setFire(7);
            }
        } else if (impact.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && caster instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) caster;
            ForgeDirection face = ForgeDirection.getOrientation(impact.sideHit);
            int x = impact.blockX + face.offsetX, y = impact.blockY + face.offsetY, z = impact.blockZ + face.offsetZ;
            if (face != ForgeDirection.UNKNOWN && worldObj.blockExists(x, y, z) && worldObj.isAirBlock(x, y, z)
                    && worldObj.canMineBlock(player, x, y, z)
                    && player.canPlayerEdit(x, y, z, impact.sideHit, player.getHeldItem())
                    && Blocks.fire.canPlaceBlockAt(worldObj, x, y, z)
                    && !MinecraftForge.EVENT_BUS.post(new BlockEvent.PlaceEvent(
                        new BlockSnapshot(worldObj, x, y, z, Blocks.air, 0), worldObj.getBlock(impact.blockX,
                                impact.blockY, impact.blockZ), player))
                    && worldObj.isAirBlock(x, y, z)) {
                worldObj.setBlock(x, y, z, Blocks.fire, 0, 3);
            }
        }
        ((WorldServer) worldObj).func_147487_a("flame", posX, posY, posZ, 8, 0.2, 0.2, 0.2, 0.06);
        setDead();
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        damage = MathHelper.clamp_int(data.getInteger("Damage"), 1, 9);
        ticksExisted = MathHelper.clamp_int(data.getInteger("Age"), 0, 100);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setInteger("Damage", damage);
        data.setInteger("Age", ticksExisted);
    }
}
