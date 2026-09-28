package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import java.util.List;

/** Short-lived burning light spawned by the Evil Scientist's tower experiments. */
public class EntityEvilLight extends EntityCreepBase {
    private int lifespan;

    public EntityEvilLight(World worldIn) {
        super(worldIn);

        creatureType = EnumCreatureType.ambient;
        // 1.2.5 lifespan (1.12.2 halved it).
        lifespan = 200;
        motionZ = rand.nextFloat() * 2.0F - 1.0F;
        motionX = rand.nextFloat() * 2.0F - 1.0F;
        baseHealth = 1.0F;
        baseSpeed = 0.4D;
        baseAttackDamage = 3.0D;

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/evillight1.png");
    }

    @Override
    public void onLivingUpdate() {
        if (lifespan-- < 1 || handleWaterMovement()) {
            setDead();
        }

        // Burning and flinging are server-side; the motion reaches clients through the velocity update.
        if (!worldObj.isRemote) {
            @SuppressWarnings("unchecked")
            List<Entity> entities = worldObj.getEntitiesWithinAABBExcludingEntity(this,
                    boundingBox.addCoord(motionX, motionY, motionZ).expand(1.0D, 1.0D, 1.0D));
            for (Entity entity : entities) {
                if (entity.canBeCollidedWith() && entity instanceof EntityLivingBase && !(entity instanceof EntityEvilLight)
                        && !(entity instanceof EntityEvilScientist) && !(entity instanceof EntityEvilChicken)
                        && !(entity instanceof EntityEvilCreature) && !(entity instanceof EntityEvilPig)) {
                    entity.setFire(3);
                    entity.motionX = rand.nextFloat() * 0.7F;
                    entity.motionY = rand.nextFloat() * 0.4F;
                    entity.motionZ = rand.nextFloat() * 0.7F;
                    entity.velocityChanged = true;
                    playSound(CreepsSounds.evilLightSound, 0.2F, 1.0F / (rand.nextFloat() * 0.1F + 0.95F));
                }
            }
        }

        super.onLivingUpdate();
    }

    /** 1.12.2 contact damage; the 1.2.5 light only set things on fire (see {@link HostilesConfig#evilLightContactDamage}). */
    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        if (HostilesConfig.evilLightContactDamage && !worldObj.isRemote) {
            player.attackEntityFrom(DamageSource.causeMobDamage(this), 3.0F);
        }
    }

    /** Ticks left before the light burns out (1.2.5 Robot Ted death sparks use 15). */
    public void setLifespan(int ticks) {
        lifespan = ticks;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setInteger("Lifespan", lifespan);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        if (compound.hasKey("Lifespan")) {
            lifespan = compound.getInteger("Lifespan");
        }
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.evilLightSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.evilLightSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.evilLightSound;
    }
}
