package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Baby Mummy (1.2.5 behaviour): spawns in bright light on sand, and while it hunts a player 2 to 6 blocks away it
 * digs a pit under the player's feet and walls them in with sand, lunging after them. In the dark it sometimes loses
 * interest.
 */
public class EntityBabyMummy extends EntityCreepBase implements IMob {
    private static final String[] textures = {
            "textures/entity/mummy1",
            "textures/entity/mummy2",
            "textures/entity/mummy3"
    };

    public EntityBabyMummy(World world) {
        super(world);

        setSize(0.6F, 0.6F);

        creatureType = EnumCreatureType.monster;
        baseHealth = (float) rand.nextInt(10) + 5.0F;
        baseSpeed = 0.25D;
        baseAttackDamage = 1.0D;

        setModelSize((rand.nextFloat() * 0.45F) + 0.25F);
        updateAttributes();
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(5) == 0) {
            dropItem(Item.getItemFromBlock(Blocks.wool), rand.nextInt(6) + 1);
        } else {
            dropItem(Item.getItemFromBlock(Blocks.sand), rand.nextInt(3) + 1);
        }
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        // 1.7.10 EntityAIBreakDoor requires the navigator to allow breaking doors (1.12.2 checked enterDoors).
        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);
        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    /** 1.2.5 EntityMob path weight: prefers dark places. */
    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        return 0.5F - worldObj.getLightBrightness(x, y, z);
    }

    /** 1.2.5 spawn rules: bright sand or bedrock (pyramid floors), not a built floor, with room. */
    @Override
    public boolean getCanSpawnHere() {
        Block ground = CreepsSpawnRules.groundBlock(this);
        return (ground == Blocks.sand || ground == Blocks.bedrock)
                && CreepsSpawnRules.hasRoom(this)
                && CreepsSpawnRules.fullLight(this) > 10;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.babyMummyHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.babyMummyDeathSound;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.babyMummySound;
    }

    /** 1.2.5: smaller babies sound higher. */
    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (0.7F - getModelSize()) * 2.0F);
        }
    }

    @Override
    protected String[] getAvailableTextures() {
        return textures;
    }

    /**
     * 1.2.5 attackEntity ran every tick while the mummy saw its target, so the trap works at 2 to 6 blocks, beyond
     * melee reach; it runs here on the server next to the AI melee task.
     */
    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote) {
            EntityLivingBase target = getAttackTarget();
            if (target != null && target.isEntityAlive() && getEntitySenses().canSee(target)) {
                huntTarget(target);
            }
        }

        super.onLivingUpdate();
    }

    private void huntTarget(Entity entity) {
        if (getBrightness(1.0F) < 0.5F && rand.nextInt(100) == 0) {
            setAttackTarget(null);
            return;
        }

        float dist = getDistanceToEntity(entity);
        if (dist <= 2.0F || dist >= 6.0F || rand.nextInt(10) != 0 || !onGround) {
            return;
        }

        int x = MathHelper.floor_double(entity.posX);
        // 1.2.5 used the single-player client's player posY, which sits at eye level (about one block above the
        // feet block); y - 2 is therefore the block right under the player's feet.
        int y = MathHelper.floor_double(entity.boundingBox.minY) + 1;
        int z = MathHelper.floor_double(entity.posZ);

        if (worldObj.getBlock(x, y - 2, z) != Blocks.sand) {
            return;
        }

        if (HostilesConfig.babyMummySandTraps && rand.nextInt(5) == 0) {
            int r = rand.nextInt(4) + 1;

            for (int i = 0; i < r; i++) {
                worldObj.setBlockToAir(x, y - (i + 2), z);

                if (rand.nextInt(5) == 0) {
                    worldObj.setBlockToAir(x + i, y - 2, z);
                }

                if (rand.nextInt(5) == 0) {
                    worldObj.setBlockToAir(x, y - 2, z + i);
                }
            }
        }

        if (HostilesConfig.babyMummySandTraps && rand.nextInt(5) == 0) {
            if (rand.nextInt(2) == 0) {
                int r = rand.nextInt(5);

                for (int i = -3; i < 3; i++) {
                    worldObj.setBlock(x + i, y + r, z + 2, Blocks.sand);
                    worldObj.setBlock(x + i, y + r, z - 2, Blocks.sand);
                }
            }

            if (rand.nextInt(2) == 0) {
                int r = rand.nextInt(5);

                for (int i = -3; i < 3; i++) {
                    worldObj.setBlock(x + 2, y + r, z + i, Blocks.sand);
                    worldObj.setBlock(x - 2, y + r, z + i, Blocks.sand);
                }
            }
        }

        // Lunge after the trapped player.
        double dx = entity.posX - posX;
        double dz = entity.posZ - posZ;
        double distance = MathHelper.sqrt_double(dx * dx + dz * dz);

        motionX = (dx / distance) * 0.5D * 0.8000000019209289D + motionX * 0.18000000098023225D;
        motionZ = (dz / distance) * 0.5D * 0.70000000192092893D + motionZ * 0.18000000098023225D;
    }
}
