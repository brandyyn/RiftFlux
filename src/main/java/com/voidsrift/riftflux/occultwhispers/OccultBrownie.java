package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;

public final class OccultBrownie extends EntityMob implements IRangedAttackMob {
    private static final int TELEPORT = 1;
    private static final int FIREBALL = 2;
    private static final int ROOTS = 4;
    private static final int WOLVES = 8;
    private static final int RANGED = FIREBALL | ROOTS | WOLVES;
    private static final Potion[] MELEE_EFFECTS = {
            Potion.blindness, Potion.confusion, Potion.poison, Potion.moveSlowdown
    };

    private final EntityAIAttackOnCollide melee = new EntityAIAttackOnCollide(this, 1.0, false);
    private final EntityAIArrowAttack ranged = new EntityAIArrowAttack(this, 1.0, 20, 30, 15.0F);
    private int powers;
    private int attacksUntilCast = 3;
    private EntityWolf wolf;

    public OccultBrownie(World world) {
        super(world);
        setSize(1.0F, 1.0F);
        isImmuneToFire = true;
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(5, new EntityAIWander(this, 1.0));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 10.0F));
        tasks.addTask(7, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, OccultFomorian.class, 0, true));
        int rolled = 0;
        if (!world.isRemote) {
            for (int power = TELEPORT; power <= WOLVES; power <<= 1) {
                if (rand.nextInt(3) == 0) {
                    rolled |= power;
                }
            }
        }
        setPowers(rolled);
    }

    private void setPowers(int value) {
        powers = value;
        tasks.removeTask(melee);
        tasks.removeTask(ranged);
        tasks.addTask(2, (value & RANGED) == 0 ? melee : ranged);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(30.0);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.27);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(8.0);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30.0);
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    @Override
    protected Item getDropItem() {
        return OccultFairyContent.milkOfDanu;
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        if (!super.attackEntityAsMob(target)) {
            return false;
        }
        if (target instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) target;
            for (int i = 0; i < MELEE_EFFECTS.length; i++) {
                if (rand.nextInt(4) == 0) {
                    living.addPotionEffect(new PotionEffect(MELEE_EFFECTS[i].id, rand.nextInt(200), rand.nextInt(4)));
                    if (i == MELEE_EFFECTS.length - 1) {
                        living.addPotionEffect(new PotionEffect(Potion.weakness.id, rand.nextInt(200), rand.nextInt(4)));
                    }
                }
            }
        }
        if ((powers & TELEPORT) != 0) {
            teleportAway();
        }
        return true;
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float distance) {
        if (worldObj.isRemote || --attacksUntilCast > 0) {
            return;
        }
        attacksUntilCast = 3;
        if ((powers & FIREBALL) != 0) {
            double dx = target.posX - posX;
            double dy = target.boundingBox.minY + target.height * 0.5 - (posY + height * 0.5);
            double dz = target.posZ - posZ;
            float spread = MathHelper.sqrt_float(distance) * 0.5F;
            worldObj.playAuxSFXAtEntity(null, 1009, MathHelper.floor_double(posX), MathHelper.floor_double(posY),
                    MathHelper.floor_double(posZ), 0);
            for (int shot = 0; shot < 3; shot++) {
                EntitySmallFireball fireball = new EntitySmallFireball(worldObj, this,
                        dx + rand.nextGaussian() * spread, dy, dz + rand.nextGaussian() * spread);
                fireball.setPosition(posX, posY + height * 0.5 + 0.5, posZ);
                worldObj.spawnEntityInWorld(fireball);
            }
        }
        if ((powers & ROOTS) != 0) {
            OccultSnare snare = new OccultSnare(worldObj);
            snare.setPosition(target.posX, target.boundingBox.minY, target.posZ);
            worldObj.spawnEntityInWorld(snare);
        }
        if ((powers & WOLVES) != 0) {
            if (wolf != null && wolf.isEntityAlive() && wolf.worldObj == worldObj) {
                wolf.setAttackTarget(target);
            } else {
                EntityWolf spawned = new EntityWolf(worldObj);
                spawned.setPosition(posX, posY, posZ);
                if (worldObj.spawnEntityInWorld(spawned)) {
                    wolf = spawned;
                    wolf.setAttackTarget(target);
                }
            }
        }
    }

    private void teleportAway() {
        double x = posX + (rand.nextDouble() - 0.5) * 64;
        double z = posZ + (rand.nextDouble() - 0.5) * 64;
        int blockX = MathHelper.floor_double(x);
        int blockZ = MathHelper.floor_double(z);
        int y = MathHelper.clamp_int(MathHelper.floor_double(posY) + rand.nextInt(64) - 32,
                1, worldObj.getActualHeight() - 2);
        if (!worldObj.blockExists(blockX, y, blockZ)) {
            return;
        }
        while (y > 1 && !World.doesBlockHaveSolidTopSurface(worldObj, blockX, y - 1, blockZ)) {
            y--;
        }
        EnderTeleportEvent event = new EnderTeleportEvent(this, x, y, z, 0);
        if (MinecraftForge.EVENT_BUS.post(event)
                || !ChthonicKnife.isSafeDestination(worldObj, this, event.targetX, event.targetY, event.targetZ)) {
            return;
        }
        worldObj.playSoundAtEntity(this, "mob.endermen.portal", 1.0F, 1.0F);
        setPositionAndUpdate(event.targetX, event.targetY, event.targetZ);
        fallDistance = 0;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setByte("Powers", (byte) powers);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey("Powers", 1)) {
            setPowers(tag.getByte("Powers") & (TELEPORT | RANGED));
        }
    }

    @Override
    protected String getHurtSound() {
        return "mob.villager.hit";
    }

    @Override
    protected String getDeathSound() {
        return "mob.blaze.death";
    }
}
