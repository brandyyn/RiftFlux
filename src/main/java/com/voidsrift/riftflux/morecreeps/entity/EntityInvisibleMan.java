package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * Neutral creature that turns angry when a player hurts it (1.2.5); with
 * {@link Hostiles2Config#invisibleManGroupAnger} every Invisible Man nearby joins in (1.12.2).
 *
 * <p>Anger is tracked on the server; the client only sees the resulting texture, which rides the creep sync.</p>
 */
public class EntityInvisibleMan extends EntityCreepBase implements IEntityCanChangeSize {
    private static final String TEXTURE_CALM = "textures/entity/invisibleman.png";
    private static final String TEXTURE_ANGRY = "textures/entity/invisiblemanmad.png";

    private static final Item[] DROPS = {
            Items.stick, Items.stick, Items.stick, Items.stick, Items.apple, Items.bread, Items.bread, Items.cake,
            Items.stick, Items.cake, Items.stick, Items.stick, Items.stick, Items.stick, Items.stick, Items.stick,
            Items.stick, Items.stick, Items.stick, Items.stick, Items.stick, Items.stick, Items.stick, Items.stick,
            Items.gold_ingot, Items.stick, Items.stick, Items.stick, Items.apple, Items.apple, Items.stick
    };

    private int angerLevel;
    private boolean angry;

    public EntityInvisibleMan(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;
        // 1.2.5: 20-29 health, 2 damage.
        baseHealth = (float) rand.nextInt(10) + 20.0F;
        baseSpeed = 0.3D;
        baseAttackDamage = 2.0D;
        experienceValue = 7;

        setSize(0.8F, 1.8F);

        setCurrentItemOrArmor(0, new ItemStack(Items.stick));

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);

        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(3, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(4, new EntityAIWander(this, 1.0D));
        tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(5, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    @Override
    protected void updateTexture() {
        setTexture(angry ? TEXTURE_ANGRY : TEXTURE_CALM);
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float amount) {
        Entity entity = damageSource.getEntity();

        if (entity instanceof EntityPlayer && !worldObj.isRemote && Hostiles2Config.invisibleManGroupAnger) {
            @SuppressWarnings("unchecked")
            List<EntityInvisibleMan> list = worldObj.getEntitiesWithinAABB(EntityInvisibleMan.class, boundingBox.expand(32.0D, 32.0D, 32.0D));

            for (EntityInvisibleMan invisibleMan : list) {
                if (invisibleMan != this) {
                    invisibleMan.becomeAngryAt(entity);
                }
            }
        }

        if (entity instanceof EntityPlayer && !worldObj.isRemote) {
            becomeAngryAt(entity);
        }

        // 1.12.2 replaced the source with causeMobDamage(this), so kills never credited the player (no player
        // drops or experience) and the revenge target became the Invisible Man itself.
        return super.attackEntityFrom(damageSource, amount);
    }

    /** 1.2.5: anger of 5-19, which wears off by one point about every 30 ticks. */
    private void becomeAngryAt(Entity entity) {
        setAttackTarget((EntityLivingBase) entity);
        if (angerLevel == 0) {
            angerLevel = rand.nextInt(15) + 5;
        }
        setAngry(true);
    }

    private void setAngry(boolean value) {
        if (angry == value) {
            return;
        }

        angry = value;
        updateTexture();

        if (!value) {
            playSound(CreepsSounds.invisibleManForget, 1.0F, 1.0F);
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (worldObj.isRemote) {
            return;
        }

        if (isAngry()) {
            if (rand.nextInt(30) == 0) {
                --angerLevel;
                if (!isAngry()) {
                    setAngry(false);
                    setAttackTarget(null);
                    setRevengeTarget(null);
                }
            }
        } else {
            setAttackTarget(null);
        }
    }

    public boolean isAngry() {
        return angerLevel > 0;
    }

    @Override
    protected String getLivingSound() {
        return angerLevel == 0 ? CreepsSounds.invisibleManSound : CreepsSounds.invisibleManAngry;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.invisibleManHurt;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.invisibleManDeath;
    }

    /** 1.2.5: 0-2 (plus looting) of one item, usually sticks, sometimes apples, bread, cake or a gold ingot. */
    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        Item item = DROPS[rand.nextInt(DROPS.length)];
        int count = rand.nextInt(3 + looting);
        if (count > 0) {
            dropItem(item, count);
        }
    }

    /** 1.2.5: surface spawns in light above 7 under open sky, never on sand, cobblestone, logs or slabs. */
    @Override
    public boolean getCanSpawnHere() {
        Block below = worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) - 1, MathHelper.floor_double(posZ));
        if (below == Blocks.sand || below == Blocks.cobblestone || below == Blocks.log || below == Blocks.log2
                || below == Blocks.double_stone_slab || below == Blocks.stone_slab) {
            return false;
        }
        return Hostiles2Util.canSpawn(this, 7, true, false);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setShort("Anger", (short) angerLevel);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        angerLevel = compound.getShort("Anger");
        setAngry(angerLevel > 0);
    }

    @Override
    public float maxShrink() {
        return 0.4F;
    }

    @Override
    public float getRayAmount() {
        return 0.2F;
    }

    @Override
    public float maxGrowth() {
        return 4.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
