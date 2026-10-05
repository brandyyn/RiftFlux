package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIAttackMelee;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * 1.2.5 Goo Goat: grazes grass while hungry, levels up (1-5) and grows as it fills with goo, hops at whatever it
 * fights, and drops Goo Donuts by level. A Bomb planted on it while sneaking (it can take a few tries) blows it up
 * into a shower of money after a short fuse; using a Bomb on it without sneaking sets it off at once. A goat made
 * angry by the bomb fiddling hunts the nearest player. The 1.12.2 grow/shrink ray hooks are kept.
 */
public class EntityGooGoat extends EntityCreepBaseOwnable implements IEntityCanChangeSize {
    private static final String BOMB_SET_SOUND = "morecreeps:bombset";

    /** Server-only grazing state. */
    private int hungryTime;
    private boolean hungry;
    private boolean angry;
    private int bombAttempts;
    private int bombPlantTime;

    /** Client-visible: the fuse icon above the goat. Both sides count {@link #bombTime} up once it is set. */
    private boolean bombSet;
    private int bombTime;

    public EntityGooGoat(World world) {
        super(world);

        setModelSize(0.7F);
        baseHealth = 25.0F;
        baseSpeed = 0.25D;
        baseAttackDamage = 1.0D;

        hungryTime = rand.nextInt(300) + 200;
        bombAttempts = rand.nextInt(4) + 1;

        updateAttributes();
    }

    // ------------------------------------------------------------------------------------------------
    // Attributes and texture
    // ------------------------------------------------------------------------------------------------

    /** 1.2.5: 25 health at level 1, then 10 x level + 25 from level 2 on. */
    @Override
    protected void updateHealth() {
        int level = getLevel();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(level <= 1 ? getBaseHealth() : 10.0F * level + 25.0F);
        syncUnspawnedHealth();
    }

    /** 1.2.5 attack: 1 at level 1, one more per level, at most 6. */
    @Override
    protected void updateAttackStrength() {
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(Math.min(6.0D, getAttackDamage() + (getLevel() - 1)));
    }

    /** The texture depends on the level, so refresh it whenever the level changes. */
    @Override
    protected void setLevel(int value) {
        super.setLevel(value);
        updateTexture();
    }

    @Override
    public void updateTexture() {
        setTexture("textures/entity/googoat" + getLevel() + ".png");
    }

    @Override
    protected float getSoundVolume() {
        return 0.5F;
    }

    public boolean isBombSet() {
        return bombSet;
    }

    public int getBombTime() {
        return bombTime;
    }

    public boolean getHungry() {
        return hungry;
    }

    public boolean isAngry() {
        return angry;
    }

    // ------------------------------------------------------------------------------------------------
    // Sync and NBT
    // ------------------------------------------------------------------------------------------------

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setBoolean("BombSet", bombSet);
        tag.setInteger("BombTime", bombTime);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        bombSet = tag.getBoolean("BombSet");
        bombTime = tag.getInteger("BombTime");
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setBoolean("Hungry", hungry);
        compound.setInteger("HungryTime", hungryTime);
        compound.setBoolean("Angry", angry);
        compound.setBoolean("BombSet", bombSet);
        compound.setInteger("BombTime", bombTime);
        compound.setInteger("BombAttempts", bombAttempts);
        compound.setInteger("BombPlantTime", bombPlantTime);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        hungry = compound.getBoolean("Hungry");
        if (compound.hasKey("HungryTime")) {
            hungryTime = compound.getInteger("HungryTime");
        }
        angry = compound.getBoolean("Angry");
        bombSet = compound.getBoolean("BombSet");
        bombTime = compound.getInteger("BombTime");
        if (compound.hasKey("BombAttempts")) {
            bombAttempts = compound.getInteger("BombAttempts");
        }
        bombPlantTime = compound.getInteger("BombPlantTime");
        markSyncDirty();
    }

    // ------------------------------------------------------------------------------------------------
    // AI
    // ------------------------------------------------------------------------------------------------

    @Override
    protected void initEntityAI() {
        clearAITasks();

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(3, new AIGoatAttack(this));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new AIAngryTarget(this));
        targetTasks.addTask(3, new AIPreyTarget(this));
    }

    /** 1.2.5 attackEntity: the goat keeps hopping at its target and butts it when close. */
    private static final class AIGoatAttack extends EntityCreepAIAttackMelee {
        private final EntityGooGoat goat;

        AIGoatAttack(EntityGooGoat goat) {
            super(goat, 1.0D, 4.0D, true);
            this.goat = goat;
        }

        @Override
        public void updateTask() {
            super.updateTask();
            EntityLivingBase target = attacker.getAttackTarget();
            if (target == null || !goat.onGround || !goat.getEntitySenses().canSee(target)) {
                return;
            }
            double dx = target.posX - goat.posX;
            double dz = target.posZ - goat.posZ;
            float distance = MathHelper.sqrt_double(dx * dx + dz * dz);
            if (distance < 1.0E-4F) {
                return;
            }
            int level = goat.getLevel();
            goat.motionX = dx / distance * 0.2D * (0.85D + level * 0.1D) + goat.motionX * 0.2D;
            goat.motionZ = dz / distance * 0.2D * (0.8D + level * 0.1D) + goat.motionZ * 0.2D;
            goat.motionY = 0.1D + level * 0.07D;
            goat.fallDistance = -25.0F;
        }

        @Override
        protected double getAttackReachSqr(EntityLivingBase target) {
            double reach = 2.0D + goat.getLevel() * 0.1D;
            return reach * reach;
        }
    }

    /** An angry goat (bomb fiddling) goes after the nearest player within 16 blocks. */
    private static final class AIAngryTarget extends EntityAINearestAttackableTarget {
        private final EntityGooGoat goat;

        AIAngryTarget(EntityGooGoat goat) {
            super(goat, EntityPlayer.class, 0, true);
            this.goat = goat;
        }

        @Override
        public boolean shouldExecute() {
            return goat.angry && super.shouldExecute();
        }
    }

    /**
     * 1.2.5 getClosestTarget: now and then the goat picks on a visible creature within 6 blocks that is neither a
     * player, a monster, an animal nor another More Creeps creature (villagers, golems, squid, bats, ...).
     */
    private static final class AIPreyTarget extends EntityAITarget {
        private final EntityGooGoat goat;
        private EntityLivingBase candidate;

        AIPreyTarget(EntityGooGoat goat) {
            super(goat, true);
            this.goat = goat;
            setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            if (goat.rand.nextInt(20) != 0) {
                return false;
            }
            candidate = goat.findPrey();
            return candidate != null && isSuitableTarget(candidate, false);
        }

        @Override
        public void startExecuting() {
            taskOwner.setAttackTarget(candidate);
            super.startExecuting();
        }
    }

    private EntityLivingBase findPrey() {
        @SuppressWarnings("unchecked")
        List<EntityLivingBase> list = worldObj.getEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(6.0D, 6.0D, 6.0D));
        EntityLivingBase best = null;
        double bestDistance = 36.0D;
        for (int i = 0; i < list.size(); i++) {
            EntityLivingBase entity = list.get(i);
            if (entity == this || entity == riddenByEntity || entity == ridingEntity || !entity.isEntityAlive()
                    || entity instanceof EntityPlayer || entity instanceof IMob || entity instanceof EntityAnimal
                    || entity instanceof EntityCreepBase) {
                continue;
            }
            double distance = getDistanceSqToEntity(entity);
            if (distance < bestDistance && entity.canEntityBeSeen(this)) {
                bestDistance = distance;
                best = entity;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------
    // Ticking
    // ------------------------------------------------------------------------------------------------

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (bombSet && bombTime++ > 90 && !worldObj.isRemote && !isDead) {
            blowUp();
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        float modelSize = getModelSize();
        float w = modelSize * 0.75F;
        float h = modelSize * 1.5F;
        if (width != w || height != h) {
            setSize(w, h);
        }
        ignoreFrustumCheck = modelSize > 1.0F;

        if (worldObj.isRemote) {
            return;
        }

        if (hungry) {
            int x = MathHelper.floor_double(posX);
            int y = MathHelper.floor_double(boundingBox.minY);
            int z = MathHelper.floor_double(posZ);

            if (worldObj.getBlock(x, y - 1, z) == Blocks.grass && rand.nextInt(20) == 0 && NewMobsConfig.GOO_GOAT_EATS_GRASS
                    && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
                worldObj.setBlock(x, y - 1, z, Blocks.dirt);
                // 1.2.5 cleared the goat's feet block outright; only the grass and flowers it grazes are removed now.
                Block feet = worldObj.getBlock(x, y, z);
                Material material = feet.getMaterial();
                if (material == Material.plants || material == Material.vine) {
                    worldObj.setBlockToAir(x, y, z);
                }

                hungryTime += rand.nextInt(50) + 50;

                if (hungryTime > 500 && getLevel() < 5) {
                    hungry = false;
                    hungryTime = 0;
                    setModelSize(getModelSize() + 0.15F);
                    setLevel(getLevel() + 1);
                    updateAttributes();
                    setHealth(getMaxHealth());
                    worldObj.playSoundAtEntity(this, CreepsSounds.gooGoatStretchSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
                }
            }
        } else if (--hungryTime < 1) {
            hungry = true;
            hungryTime = 1;
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (super.attackEntityFrom(source, amount)) {
            hungry = false;
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------
    // Bombs
    // ------------------------------------------------------------------------------------------------

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack stack = player.inventory.getCurrentItem();
        if (stack == null || stack.getItem() != CreepsItems.bomb) {
            return super.interact(player);
        }

        if (player.isSneaking() && !bombSet) {
            player.swingItem();
            if (worldObj.isRemote) {
                return true;
            }

            worldObj.playSoundAtEntity(this, BOMB_SET_SOUND, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
            motionX += (rand.nextFloat() - rand.nextFloat()) * 1.25F;
            motionZ += (rand.nextFloat() - rand.nextFloat()) * 1.25F;
            velocityChanged = true;
            if (rand.nextInt(50) == 25) {
                angry = true;
            }

            if (bombPlantTime++ > bombAttempts && rand.nextInt(5) == 0) {
                if (!player.capabilities.isCreativeMode) {
                    stack.stackSize--;
                    if (stack.stackSize <= 0) {
                        player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                    }
                }
                worldObj.playSoundAtEntity(this, "random.fuse", 1.0F, 0.5F);
                bombSet = true;
                bombTime = 0;
                markSyncDirty();
                if (rand.nextInt(10) == 5) {
                    angry = true;
                }
            }
            return true;
        } else if (!bombSet) {
            if (!worldObj.isRemote) {
                blowUp();
            }
            return true;
        }
        return false;
    }

    /** Explodes with the goat's level as power and showers money; the goat vanishes without dying (1.2.5). */
    private void blowUp() {
        worldObj.createExplosion(this, posX, posY - 1.0D, posZ, (float) getLevel(),
                GriefingConfig.gooGoatExplosion && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing"));

        int level = getLevel();
        for (int i = 0; i < rand.nextInt(level * 15) + 10; i++) {
            flingMoney(0.25F);
        }
        for (int i = 0; i < rand.nextInt(level * 15) + 5; i++) {
            dropItem(CreepsItems.money, 1);
        }
        for (int i = 0; i < rand.nextInt(level * 25) + 10; i++) {
            flingMoney(0.15F);
        }
        setDead();
    }

    private void flingMoney(float lift) {
        EntityItem item = entityDropItem(new ItemStack(CreepsItems.money, 1, 0), 1.0F);
        if (item == null) {
            return;
        }
        item.setPosition(item.posX, item.posY + 1.0D, item.posZ);
        item.motionY += rand.nextFloat() * 0.5F + lift;
        item.motionX += (rand.nextFloat() - rand.nextFloat()) * 1.0F;
        item.motionZ += (rand.nextFloat() - rand.nextFloat()) * 1.0F;
    }

    // ------------------------------------------------------------------------------------------------
    // Sounds, spawning, drops
    // ------------------------------------------------------------------------------------------------

    @Override
    protected String getHurtSound() {
        return CreepsSounds.gooGoatHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.gooGoatDeathSound;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.gooGoatSound;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
    }

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        Block below = worldObj.getBlock(x, y - 1, z);
        return (below == Blocks.grass || below == Blocks.dirt)
                && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty()
                && worldObj.checkNoEntityCollision(boundingBox)
                && worldObj.canBlockSeeTheSky(x, y, z)
                && worldObj.getBlockLightValue(x, y, z) > 7;
    }

    @Override
    protected void dropItemsOnDeath() {
        int count = (getLevel() - 1) + rand.nextInt(2);
        if (count > 0) {
            dropItem(CreepsItems.gooDonut, count);
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Grow and shrink rays (1.12.2)
    // ------------------------------------------------------------------------------------------------

    @Override
    public float maxShrink() {
        return 0.3F;
    }

    @Override
    public float getRayAmount() {
        return 0.25F;
    }

    @Override
    public float maxGrowth() {
        return 3.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
        increaseMoveSpeed(0.15F);
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
