package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.World;

/**
 * The Rock Monster (1.2.5 {@code CREEPSEntityRockMonster}): a huge boulder that minds its own business until hit, then
 * charges its attacker and flings it into the air. The kill achievement is granted centrally.
 */
public class EntityRockMonster extends EntityCreepBase implements IEntityCanChangeSize {
    private static final Block[] DROPS = {
            Blocks.cobblestone, Blocks.gravel, Blocks.cobblestone, Blocks.gravel, Blocks.iron_ore, Blocks.mossy_cobblestone
    };

    public EntityRockMonster(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;

        // 1.2.5: a 3 x 4 block boulder, drawn at model size 3.
        setSize(3.0F, 4.0F);
        setModelSize(3.0F);

        baseSpeed = 0.25D;
        baseHealth = 60.0F;
        baseAttackDamage = 5.0D;
        experienceValue = 10;

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/rockmonster.png");
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        // 1.12.2 disabled door entry, so the door-breaking task never runs; the navigator keeps doors closed.
        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(false);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new AIAttackEntity());
        tasks.addTask(4, new EntityAIWander(this, 0.85D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 24.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        // 1.2.5 Rock Monsters are peaceful until something hits them.
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        if (Hostiles2Config.rockMonsterAlwaysHostile) {
            targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        }
    }

    /** 1.2.5: 0-2 (plus looting) of one of cobblestone, gravel, iron ore or mossy cobblestone. */
    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        Item item = Item.getItemFromBlock(DROPS[rand.nextInt(DROPS.length)]);
        int count = rand.nextInt(3 + looting);
        if (count > 0) {
            dropItem(item, count);
        }
    }

    /** 1.2.5: surface spawns in light above 8 under open sky, never on player-made blocks. */
    @Override
    public boolean getCanSpawnHere() {
        return Hostiles2Util.canSpawnOnSurface(this, 8);
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.rockMonsterDeath;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.rockMonster;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.rockMonsterHurt;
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

    /** Charges the target and flings it into the air on contact. */
    public class AIAttackEntity extends EntityAIBase {
        public EntityRockMonster rockM = EntityRockMonster.this;
        public int attackTime;

        @Override
        public boolean shouldExecute() {
            EntityLivingBase target = rockM.getAttackTarget();
            return target != null && target.isEntityAlive();
        }

        @Override
        public void updateTask() {
            --attackTime;
            EntityLivingBase target = rockM.getAttackTarget();
            double distanceSq = rockM.getDistanceSqToEntity(target);

            // 1.2.5 reach: model size * 0.7 + 1.1 blocks.
            double reach = rockM.getModelSize() * 0.7D + 1.1D;
            if (distanceSq < reach * reach) {
                if (attackTime <= 0) {
                    attackTime = 10;
                    target.motionX = rockM.motionX * 3.0D;
                    target.motionY = rockM.rand.nextFloat() * 2.533F;
                    target.motionZ = rockM.motionZ * 3.0D;
                    rockM.attackEntityAsMob(target);
                }

                rockM.getMoveHelper().setMoveTo(target.posX, target.posY, target.posZ, 1.0D);
            } else if (distanceSq < 256.0D) {
                rockM.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
                rockM.getMoveHelper().setMoveTo(target.posX, target.posY, target.posZ, 1.0D);
            }
        }
    }
}
