package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIAttackMelee;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * 1.2.5 Army Guy. Wild ones wander and fight back; loyal ones (from an Army Gem) follow the nearest player and gun
 * down creatures that are attacking players. Every 10 health lost costs a body part: helmet, left arm, right leg,
 * left leg, right arm (and the gun), then everything but the head.
 */
public class EntityArmyGuy extends EntityCreepBase {
    private static final String ARMY_SOUND = "morecreeps:army";
    private static final String ARMY_HURT_SOUND = "morecreeps:armyhurt";
    private static final String HELMET_SOUND = "morecreeps:armyhelmet";
    private static final String ARM_SOUND = "morecreeps:armyarm";
    private static final String LEG_SOUND = "morecreeps:armyleg";
    private static final String BOTH_LEGS_SOUND = "morecreeps:armybothlegs";
    private static final String HEAD_SOUND = "morecreeps:armyhead";

    private boolean armRight;
    private boolean armLeft;
    private boolean legRight;
    private boolean legLeft;
    private boolean helmet;
    private boolean head;
    private boolean shooting;
    private boolean loyal;

    /** Both sides count the raised-gun pose down locally; only the server's start and end are synced. */
    private int shootingDelay = 20;
    /** Server-only: ticks until the next shot (1.2.5 attackTime). */
    private int shootTimer;

    private ItemStack gun;

    public EntityArmyGuy(World world) {
        super(world);
        baseTexture = "textures/entity/armyguy";
        creatureType = EnumCreatureType.monster;
        baseHealth = 70.0F;
        baseSpeed = 0.3D;
        baseAttackDamage = 1.0D;
        setSize(0.6F, 1.8F);
        updateAttributes();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32.0D);
    }

    // ------------------------------------------------------------------------------------------------
    // State
    // ------------------------------------------------------------------------------------------------

    public boolean isLoyal() {
        return loyal;
    }

    /** Makes this a loyal Army Guy (Army Gem): loyal texture, no despawning, friendly AI. */
    public void setLoyal(boolean value) {
        if (loyal == value) {
            return;
        }
        loyal = value;
        baseTexture = value ? "textures/entity/armyguyloyal" : "textures/entity/armyguy";
        updateTexture();
        if (value) {
            func_110163_bv();
        }
        markSyncDirty();
        if (worldObj != null && !worldObj.isRemote) {
            initEntityAI();
        }
    }

    public boolean hasLostArmRight() {
        return armRight;
    }

    public boolean hasLostArmLeft() {
        return armLeft;
    }

    public boolean hasLostLegRight() {
        return legRight;
    }

    public boolean hasLostLegLeft() {
        return legLeft;
    }

    public boolean hasLostHelmet() {
        return helmet;
    }

    /** True once only the head is left. */
    public boolean isHeadOnly() {
        return head;
    }

    public boolean isShooting() {
        return shooting;
    }

    private void setShooting(boolean value) {
        if (shooting != value) {
            shooting = value;
            markSyncDirty();
        }
    }

    /**
     * How far the model sinks when the legs are gone (1.2.5 negative yOffset): the torso, or finally the head, rests
     * on the ground.
     */
    public float getRenderSink() {
        float size = getModelSize();
        if (legLeft && legRight && head) {
            return 1.4F - (1.0F - size);
        }
        if (legLeft && legRight) {
            return 0.75F - (1.0F - size);
        }
        return 0.0F;
    }

    /** Loyal Army Guys are allies, not monsters: they are not removed on Peaceful and never count as hostiles. */
    @Override
    public EnumCreatureType getCreatureType() {
        return loyal ? EnumCreatureType.creature : super.getCreatureType();
    }

    @Override
    protected boolean canDespawn() {
        return !loyal && super.canDespawn();
    }

    @Override
    public ItemStack getHeldItem() {
        if (armRight || head) {
            return null;
        }
        if (gun == null && CreepsItems.gun != null) {
            gun = new ItemStack(CreepsItems.gun, 1);
        }
        return gun;
    }

    // ------------------------------------------------------------------------------------------------
    // Sync and NBT
    // ------------------------------------------------------------------------------------------------

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setByte("Parts", (byte) ((armRight ? 1 : 0) | (armLeft ? 2 : 0) | (legRight ? 4 : 0) | (legLeft ? 8 : 0)
                | (helmet ? 16 : 0) | (head ? 32 : 0) | (shooting ? 64 : 0)));
        tag.setBoolean("Loyal", loyal);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        int parts = tag.getByte("Parts");
        armRight = (parts & 1) != 0;
        armLeft = (parts & 2) != 0;
        legRight = (parts & 4) != 0;
        legLeft = (parts & 8) != 0;
        helmet = (parts & 16) != 0;
        head = (parts & 32) != 0;
        boolean shootingNow = (parts & 64) != 0;
        if (shootingNow && !shooting) {
            shootingDelay = 20;
        }
        shooting = shootingNow;
        loyal = tag.getBoolean("Loyal");
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setBoolean("ArmRight", armRight);
        compound.setBoolean("ArmLeft", armLeft);
        compound.setBoolean("LegRight", legRight);
        compound.setBoolean("LegLeft", legLeft);
        compound.setBoolean("Helmet", helmet);
        compound.setBoolean("Head", head);
        compound.setBoolean("Loyal", loyal);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        armRight = compound.getBoolean("ArmRight");
        armLeft = compound.getBoolean("ArmLeft");
        legRight = compound.getBoolean("LegRight");
        legLeft = compound.getBoolean("LegLeft");
        helmet = compound.getBoolean("Helmet");
        head = compound.getBoolean("Head");
        setLoyal(compound.getBoolean("Loyal"));
        markSyncDirty();
    }

    // ------------------------------------------------------------------------------------------------
    // AI
    // ------------------------------------------------------------------------------------------------

    @Override
    protected void initEntityAI() {
        clearAITasks();

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new AIArmyAttack(this));
        if (loyal) {
            tasks.addTask(3, new AIFollowPlayer(this));
        }
        tasks.addTask(4, new EntityAIWander(this, 1.0D));
        tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(5, new EntityAILookIdle(this));

        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        if (loyal) {
            targetTasks.addTask(2, new AILoyalTarget(this));
        } else if (NewMobsConfig.ARMY_GUY_ATTACKS_PLAYERS) {
            targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        }
    }

    /** 1.2.5 findPlayerToAttack for loyal guys: a creature within 16 blocks that is attacking a player. */
    private EntityLivingBase findThreatToPlayers() {
        @SuppressWarnings("unchecked")
        List<EntityCreature> list = worldObj.getEntitiesWithinAABB(EntityCreature.class, boundingBox.expand(16.0D, 16.0D, 16.0D));
        EntityLivingBase best = null;
        double bestDistance = Double.MAX_VALUE;
        for (int i = 0; i < list.size(); i++) {
            EntityCreature creature = list.get(i);
            if (creature == this || !creature.isEntityAlive() || !(creature.getAttackTarget() instanceof EntityPlayer)
                    || creature instanceof EntityHotdog || creature instanceof EntityHunchback
                    || creature instanceof EntityGuineaPig
                    || creature instanceof EntityArmyGuy && ((EntityArmyGuy) creature).loyal) {
                continue;
            }
            double distance = getDistanceSqToEntity(creature);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = creature;
            }
        }
        return best;
    }

    private void shootAt(EntityLivingBase target) {
        double dx = target.posX - posX;
        double dz = target.posZ - posZ;
        rotationYaw = renderYawOffset = -((float) Math.atan2(dx, dz)) * 180.0F / (float) Math.PI;

        worldObj.playSoundAtEntity(this, CreepsSounds.bulletSound, 0.5F, 0.4F / (rand.nextFloat() * 0.4F + 0.8F));
        setShooting(true);
        shootingDelay = 20;

        EntityBullet bullet = new EntityBullet(worldObj, this);
        double dy = target.boundingBox.minY + target.height / 2.0F - bullet.posY;
        bullet.setThrowableHeading(dx, dy, dz, 1.6F, 0.0F);
        worldObj.spawnEntityInWorld(bullet);
    }

    /** Pathing and melee as 1.2.5 attackEntity: punches within 1.8 blocks, shoots every 35-84 ticks while armed. */
    private static final class AIArmyAttack extends EntityCreepAIAttackMelee {
        private final EntityArmyGuy guy;

        AIArmyAttack(EntityArmyGuy guy) {
            super(guy, 1.0D, 1.8D * 1.8D, true);
            this.guy = guy;
        }

        @Override
        public void updateTask() {
            super.updateTask();
            EntityLivingBase target = attacker.getAttackTarget();
            if (target == null) {
                return;
            }

            if (guy.shootTimer-- < 1 && !guy.armRight && !guy.head) {
                guy.shootTimer = guy.rand.nextInt(50) + 35;
                double distance = target.getDistanceSqToEntity(guy);
                if (target.isEntityAlive() && guy.getEntitySenses().canSee(target)
                        && !(target instanceof EntityPlayer && guy.loyal) && !(target instanceof EntityArmyGuyArm)
                        && distance < 64.0D * 64.0D && distance > 3.0D) {
                    guy.shootAt(target);
                }
            }

            if (guy.onGround && guy.legRight) {
                guy.motionY = 0.25D;
            }
        }

        @Override
        protected void checkAndPerformAttack(EntityLivingBase target, double distanceSq) {
            if (distanceSq <= getAttackReachSqr(target) && attackTick <= 0) {
                attackTick = 10;
                attacker.attackEntityAsMob(target);
            }
        }

        @Override
        protected double getAttackReachSqr(EntityLivingBase target) {
            return 1.8D * 1.8D;
        }
    }

    /** Loyal guys stay with the nearest player: they walk over once more than 8 blocks away and stop within 6. */
    private static final class AIFollowPlayer extends EntityAIBase {
        private final EntityArmyGuy guy;
        private EntityPlayer player;
        private int repathDelay;

        AIFollowPlayer(EntityArmyGuy guy) {
            this.guy = guy;
            setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            if (guy.getAttackTarget() != null || guy.ridingEntity != null) {
                return false;
            }
            EntityPlayer nearest = guy.worldObj.getClosestPlayerToEntity(guy, 16.0D);
            if (nearest == null || guy.getDistanceSqToEntity(nearest) < 64.0D) {
                return false;
            }
            player = nearest;
            return true;
        }

        @Override
        public boolean continueExecuting() {
            return guy.getAttackTarget() == null && player.isEntityAlive() && !guy.getNavigator().noPath()
                    && guy.getDistanceSqToEntity(player) > 36.0D;
        }

        @Override
        public void startExecuting() {
            repathDelay = 0;
        }

        @Override
        public void resetTask() {
            player = null;
            guy.getNavigator().clearPathEntity();
        }

        @Override
        public void updateTask() {
            guy.getLookHelper().setLookPositionWithEntity(player, 10.0F, guy.getVerticalFaceSpeed());
            if (--repathDelay <= 0) {
                repathDelay = 10;
                guy.getNavigator().tryMoveToEntityLiving(player, 1.0D);
            }
        }
    }

    /** Loyal guys target creatures that are attacking players (1.2.5 findPlayerToAttack, checked each tick there). */
    private static final class AILoyalTarget extends EntityAITarget {
        private final EntityArmyGuy guy;
        private EntityLivingBase candidate;

        AILoyalTarget(EntityArmyGuy guy) {
            super(guy, true);
            this.guy = guy;
            setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            if (guy.rand.nextInt(10) != 0) {
                return false;
            }
            candidate = guy.findThreatToPlayers();
            return candidate != null && isSuitableTarget(candidate, false);
        }

        @Override
        public void startExecuting() {
            taskOwner.setAttackTarget(candidate);
            super.startExecuting();
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Ticking
    // ------------------------------------------------------------------------------------------------

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote) {
            EntityLivingBase target = getAttackTarget();
            if (target instanceof EntityArmyGuyArm
                    || loyal && (target instanceof EntityPlayer || target instanceof EntityArmyGuy && ((EntityArmyGuy) target).loyal)) {
                setAttackTarget(null);
            }
            if (loyal && getAITarget() instanceof EntityPlayer) {
                setRevengeTarget(null);
            }
        }
        super.onUpdate();
    }

    @Override
    public void onLivingUpdate() {
        // 1.2.5: losing the right leg leaves the Army Guy hopping around.
        if (legRight && onGround && !worldObj.isRemote) {
            getJumpHelper().setJumping();
        }

        super.onLivingUpdate();

        ignoreFrustumCheck = getModelSize() > 1.0F;

        if (shootingDelay-- < 1 && shooting && !worldObj.isRemote) {
            setShooting(false);
        }

        if (!worldObj.isRemote && NewMobsConfig.ARMY_GUY_LIMB_LOSS && isEntityAlive()) {
            updateLimbs();
        }
    }

    /** 1.2.5 limb loss: the first matching 10-health band (from the top) that has not yet been applied. */
    private void updateLimbs() {
        float health = getHealth();

        if (health < 60.0F && health > 50.0F && !helmet) {
            helmet = true;
            markSyncDirty();
            worldObj.playSoundAtEntity(this, HELMET_SOUND, 1.0F, 0.95F);
            blood(posX, posY + 2.5D, posZ, 0.255F);
        } else if (health < 50.0F && health > 40.0F && !armLeft) {
            helmet = true;
            armLeft = true;
            markSyncDirty();
            worldObj.playSoundAtEntity(this, ARM_SOUND, 1.0F, 0.95F);
            throwLimb(-0.25D, false);
            blood(posX - 0.5D, posY + 1.0D, posZ, 0.255F);
        } else if (health < 40.0F && health > 30.0F && !legRight) {
            helmet = true;
            armLeft = true;
            legRight = true;
            markSyncDirty();
            worldObj.playSoundAtEntity(this, LEG_SOUND, 1.0F, 0.95F);
            throwLimb(0.25D, true);
            blood(posX - 0.5D, posY, posZ, 0.55F);
        } else if (health < 30.0F && health > 20.0F && !legLeft) {
            helmet = true;
            armLeft = true;
            legRight = true;
            legLeft = true;
            markSyncDirty();
            worldObj.playSoundAtEntity(this, BOTH_LEGS_SOUND, 1.0F, 0.95F);
            throwLimb(-0.25D, true);
            blood(posX + 0.5D, posY, posZ, 0.55F);
        } else if (health < 20.0F && health > 10.0F && !armRight) {
            helmet = true;
            armLeft = true;
            legRight = true;
            legLeft = true;
            armRight = true;
            markSyncDirty();
            worldObj.playSoundAtEntity(this, ARM_SOUND, 1.0F, 0.95F);
            throwLimb(0.25D, false);
            if (rand.nextInt(10) == 0) {
                dropItem(CreepsItems.gun, 1);
            }
            blood(posX, posY + 1.0D, posZ, 0.55F);
        } else if (health < 10.0F && health > 0.0F && !head) {
            helmet = true;
            armLeft = true;
            legRight = true;
            legLeft = true;
            armRight = true;
            head = true;
            markSyncDirty();
            worldObj.playSoundAtEntity(this, HEAD_SOUND, 1.0F, 0.95F);
            blood(posX, posY, posZ, 0.55F);
        }
    }

    private void throwLimb(double motionYIn, boolean leg) {
        EntityArmyGuyArm limb = new EntityArmyGuyArm(worldObj);
        limb.setLocationAndAngles(posX, posY + 1.0D, posZ, rotationYaw, 0.0F);
        limb.motionX = 0.25D;
        limb.motionY = motionYIn;
        limb.setLeg(leg);
        limb.setLimbSize(getModelSize());
        worldObj.spawnEntityInWorld(limb);
    }

    private void blood(double x, double y, double z, float scale) {
        if (MoreCreepsConfig.blood) {
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.BLOOD, x, y, z, 0.0D, 0.1D, 0.0D, 0, scale, 30, 0.0F, 0.08F);
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Sounds, spawning, drops
    // ------------------------------------------------------------------------------------------------

    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (1.0F - getModelSize()) * 2.0F);
        }
    }

    @Override
    protected String getLivingSound() {
        return rand.nextInt(7) == 0 ? ARMY_SOUND : null;
    }

    @Override
    protected String getHurtSound() {
        return ARMY_HURT_SOUND;
    }

    @Override
    protected String getDeathSound() {
        // 1.2.5 named "armydeath", which the mod never shipped.
        return null;
    }

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        Block below = worldObj.getBlock(x, y - 1, z);
        return below != Blocks.cobblestone && below != Blocks.log && below != Blocks.double_stone_slab
                && below != Blocks.stone_slab && below != Blocks.planks && below != Blocks.wool
                && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty()
                && worldObj.checkNoEntityCollision(boundingBox)
                && worldObj.getBlockLightValue(x, y, z) > 8;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(5) == 0) {
            dropItem(CreepsItems.gun, 1);
        } else {
            dropItem(Items.apple, 1);
        }
    }
}
