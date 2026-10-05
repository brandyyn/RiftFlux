package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * 1.2.5 Atom (thrown from an Atom Packet): a glowing, drifting gravity well. It pulls creatures and dropped items
 * towards itself and now and then flings them away, merges with other atoms into a bigger, longer-lived one, and
 * explodes when its lifespan runs out.
 */
public class EntityAtom extends EntityCreepBase {
    private static final String ATOM_SOUND = "morecreeps:atom";
    private static final String ATOM_HURT_SOUND = "morecreeps:atomhurt";
    private static final String ATOM_SUCK_SOUND = "morecreeps:atomsuck";
    private static final String ATOM_BLOW_SOUND = "morecreeps:atomblow";

    /** Client-visible: drives the model scale and particle counts. */
    private float atomSize = 1.0F;
    /** Server-only: ticks until the atom explodes. */
    private int lifespan;

    public EntityAtom(World world) {
        super(world);
        baseTexture = "textures/entity/atom";
        baseHealth = 10.0F;
        baseSpeed = 0.61D;
        baseAttackDamage = 0.0D;
        renderDistanceWeight = 10.0D;
        lifespan = rand.nextInt(300) + 200;
        setSize(0.5F, 0.5F);
        updateAttributes();
    }

    public float getAtomSize() {
        return atomSize;
    }

    private void setAtomSize(float value) {
        if (atomSize != value) {
            atomSize = value;
            markSyncDirty();
        }
        applyAtomHitbox();
    }

    private void applyAtomHitbox() {
        if (atomSize > 1.0F) {
            setSize(atomSize * 0.6F, atomSize * 0.6F);
        }
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setFloat("AtomSize", atomSize);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        atomSize = tag.getFloat("AtomSize");
        applyAtomHitbox();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setFloat("AtomSize", atomSize);
        compound.setInteger("Lifespan", lifespan);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        if (compound.hasKey("AtomSize")) {
            setAtomSize(compound.getFloat("AtomSize"));
        }
        if (compound.hasKey("Lifespan")) {
            lifespan = compound.getInteger("Lifespan");
        }
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
    }

    /** Atoms are thrown, never natural spawns, so they never count towards a spawn cap. */
    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return false;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    @Override
    protected void fall(float distance) {
    }

    @Override
    protected void updateFallState(double distanceFallenThisTick, boolean onGroundIn) {
    }

    /** 1.2.5 EntityFlying movement: no gravity, air drag on every axis. */
    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (isInWater()) {
            moveFlying(strafe, forward, 0.02F);
            moveEntity(motionX, motionY, motionZ);
            motionX *= 0.800000011920929D;
            motionY *= 0.800000011920929D;
            motionZ *= 0.800000011920929D;
        } else if (handleLavaMovement()) {
            moveFlying(strafe, forward, 0.02F);
            moveEntity(motionX, motionY, motionZ);
            motionX *= 0.5D;
            motionY *= 0.5D;
            motionZ *= 0.5D;
        } else {
            float friction = 0.91F;
            if (onGround) {
                friction = worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) - 1,
                        MathHelper.floor_double(posZ)).slipperiness * 0.91F;
            }
            float accel = 0.16277136F / (friction * friction * friction);
            moveFlying(strafe, forward, onGround ? 0.1F * accel : 0.02F);
            moveEntity(motionX, motionY, motionZ);
            motionX *= friction;
            motionY *= friction;
            motionZ *= friction;
        }

        prevLimbSwingAmount = limbSwingAmount;
        double dx = posX - prevPosX;
        double dz = posZ - prevPosZ;
        float swing = MathHelper.sqrt_double(dx * dx + dz * dz) * 4.0F;
        if (swing > 1.0F) {
            swing = 1.0F;
        }
        limbSwingAmount += (swing - limbSwingAmount) * 0.4F;
        limbSwing += limbSwingAmount;
    }

    @Override
    public boolean isOnLadder() {
        return false;
    }

    @Override
    public void onLivingUpdate() {
        if (worldObj.isRemote) {
            spawnClientParticles();
        } else {
            updateGravityWell();
            if (isDead) {
                return;
            }
            drift();
        }
        super.onLivingUpdate();
    }

    private void spawnClientParticles() {
        int bx = (int) posX;
        int by = (int) posY;
        int bz = (int) posZ;
        for (int i = 0; (float) i < atomSize; i++) {
            double px = bx + worldObj.rand.nextFloat();
            double py = by + worldObj.rand.nextFloat();
            double pz = bz + worldObj.rand.nextFloat();
            double dx = px - posX;
            double dy = py - posY;
            double dz = pz - posZ;
            double length = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);
            dx /= length;
            dy /= length;
            dz /= length;
            double speed = 0.5D / (length / atomSize + 0.1D);
            speed *= worldObj.rand.nextFloat() * worldObj.rand.nextFloat() + 0.3F;
            worldObj.spawnParticle("portal", (px + posX) / 2.0D, (py + posY) / 2.0D + (int) (atomSize / 4.0F), (pz + posZ) / 2.0D,
                    dx * speed, dy * speed, dz * speed);
        }

        if (rand.nextInt(6) == 0) {
            for (int i = 0; (float) i < atomSize; i++) {
                CreepsEffects.spawn(worldObj, CreepsEffects.Effect.ATOMS, posX, posY + (int) (atomSize / 3.0F), posZ,
                        0.0D, 0.1D, 0.0D, rand.nextInt(99) + 1, 0.3F, 1, 0.0F, 0.08F);
            }
        }
    }

    private void updateGravityWell() {
        if (lifespan-- == 0) {
            if (NewMobsConfig.ATOM_EXPLOSION_POWER > 0.0F) {
                worldObj.createExplosion(this, posX, posY + atomSize, posZ, NewMobsConfig.ATOM_EXPLOSION_POWER,
                        GriefingConfig.atomExplosion && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing"));
            }
            setDead();
            return;
        }

        double reach = atomSize * 2.0F;
        @SuppressWarnings("unchecked")
        List<Entity> list = worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox.expand(reach, reach, reach));
        for (int i = 0; i < list.size(); i++) {
            Entity entity = list.get(i);
            if (entity.isDead) {
                continue;
            }
            float distance = getDistanceToEntity(entity);

            if (entity instanceof EntityAtom) {
                if (distance < 4.0F) {
                    EntityAtom other = (EntityAtom) entity;
                    worldObj.playSoundAtEntity(this, ATOM_SUCK_SOUND, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
                    lifespan += other.lifespan;
                    other.setDead();
                    setAtomSize(atomSize + other.atomSize - 0.5F);
                }
                continue;
            }

            if (!(entity instanceof EntityCreature) && !(entity instanceof EntityItem)) {
                continue;
            }

            if (entity instanceof EntityCreature && ticksExisted % 10 == 0) {
                // 1.2.5 cut the creature's move speed by 20% every tick for good; a short slowness keeps the drag
                // while the creature is inside the well without crippling it forever.
                ((EntityCreature) entity).addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 20, 1));
            }

            float pull = 0.15F / Math.max(distance, 0.1F) * atomSize;
            if (entity.posX > posX) {
                entity.motionX -= pull;
            } else if (entity.posX < posX) {
                entity.motionX += pull;
            }
            if (entity.posY > posY) {
                entity.motionY -= pull;
            } else if (entity.posY < posY) {
                entity.motionY += pull;
            }
            if (entity.posZ > posZ) {
                entity.motionZ -= pull;
            } else if (entity.posZ < posZ) {
                entity.motionZ += pull;
            }

            if (rand.nextInt(50) == 0) {
                worldObj.playSoundAtEntity(this, ATOM_BLOW_SOUND, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
                int throwPower = (int) (atomSize / 3.0F) + 1;
                entity.motionX += rand.nextInt(throwPower);
                entity.motionY += rand.nextInt(throwPower);
                entity.motionZ += rand.nextInt(throwPower);
            }
            entity.velocityChanged = true;
        }
    }

    /** 1.2.5 updateEntityActionState: random nudges plus a slow sink. */
    private void drift() {
        if (rand.nextInt(70) == 0) {
            motionX += rand.nextFloat() - 0.5F;
        }
        if (rand.nextInt(50) == 0) {
            motionY += rand.nextFloat() * 2.0F - 0.5F;
        }
        if (rand.nextInt(70) == 0) {
            motionZ += rand.nextFloat() - 0.5F;
        }
        if (rand.nextInt(10) == 0) {
            motionY = -(atomSize * 0.015F);
        }
    }

    @Override
    public float getBrightness(float partialTicks) {
        return 1.0F;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender(float partialTicks) {
        return 0xF000F0;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected String getLivingSound() {
        return ATOM_SOUND;
    }

    @Override
    protected String getHurtSound() {
        return ATOM_HURT_SOUND;
    }

    @Override
    protected String getDeathSound() {
        // 1.2.5 named "atomdead", which the mod never shipped.
        return null;
    }
}
