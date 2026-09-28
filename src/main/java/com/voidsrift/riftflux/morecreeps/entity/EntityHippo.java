package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityHippo extends EntityCreepBase implements IEntityCanChangeSize {
    private static final String[] textures = {
            "textures/entity/hippo2"
    };

    public EntityHippo(World world) {
        super(world);

        setSize(2.5F, 2.0F);
        setModelSize(2.0F);

        baseHealth = 35.0F;
        baseSpeed = 0.2D;
        baseAttackDamage = 2.0D;

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(1, new GoToWaterGoal(this, 1.0D));
        tasks.addTask(2, new EntityAIWander(this, 1.0D));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, false));
        tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(5, new EntityAILookIdle(this));

        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
    }

    @Override
    protected String[] getAvailableTextures() {
        return textures;
    }

    @Override
    protected void dropItemsOnDeath() {
        // 1.2.5 drops: porkchops and sugar cane, 1-3 each at one chance in ten.
        if (rand.nextInt(10) == 0) {
            dropItem(Items.porkchop, rand.nextInt(3) + 1);
        }
        if (rand.nextInt(10) == 0) {
            dropItem(Items.reeds, rand.nextInt(3) + 1);
        }
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.hippoHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.hippoDeathSound;
    }

    @Override
    protected String getLivingSound() {
        return CreepsSounds.hippoAmbientSound;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
    }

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

    /**
     * Walks to nearby still water. 1.12.2 extended {@code EntityAIMoveToBlock}, which 1.7.10 lacks; the parent
     * behaviour it relied on (run delay, start path, mutex bits 5) is inlined here.
     */
    public static class GoToWaterGoal extends EntityAIBase {
        private static final int SEARCH_LENGTH = 24;

        private final EntityHippo hippo;
        private final double speed;
        private int runDelay;
        private int destX;
        private int destY;
        private int destZ;
        private boolean isAboveDestination2;
        private int timeoutCounter2;

        public GoToWaterGoal(EntityHippo hippo, double speed) {
            this.hippo = hippo;
            this.speed = speed;
            setMutexBits(5);
        }

        @Override
        public boolean continueExecuting() {
            return !hippo.isInWater() && timeoutCounter2 <= 1200 && shouldMoveTo(hippo.worldObj, destX, destY, destZ);
        }

        @Override
        public boolean shouldExecute() {
            return !hippo.isInWater() && shouldExecute2();
        }

        public boolean shouldExecute2() {
            if (runDelay > 0) {
                --runDelay;
                return false;
            }

            runDelay = 200 + hippo.getRNG().nextInt(200);
            return searchForDestination2();
        }

        @Override
        public void startExecuting() {
            tryMoveToDestination();
            timeoutCounter2 = 0;
        }

        private void tryMoveToDestination() {
            hippo.getNavigator().tryMoveToXYZ((double) ((float) destX) + 0.5D, (double) (destY + 1), (double) ((float) destZ) + 0.5D, speed);
        }

        private boolean searchForDestination2() {
            int baseX = MathHelper.floor_double(hippo.posX);
            int baseY = MathHelper.floor_double(hippo.posY);
            int baseZ = MathHelper.floor_double(hippo.posZ);

            for (int k = -1; k <= 1; k = k > 0 ? -k : 1 - k) {
                for (int l = 0; l < SEARCH_LENGTH; ++l) {
                    for (int i1 = 0; i1 <= l; i1 = i1 > 0 ? -i1 : 1 - i1) {
                        for (int j1 = i1 < l && i1 > -l ? l : 0; j1 <= l; j1 = j1 > 0 ? -j1 : 1 - j1) {
                            int x = baseX + i1;
                            int y = baseY + k - 1;
                            int z = baseZ + j1;

                            if (hippo.isWithinHomeDistance(x, y, z) && shouldMoveTo(hippo.worldObj, x, y, z)) {
                                destX = x;
                                destY = y;
                                destZ = z;
                                return true;
                            }
                        }
                    }
                }
            }

            return false;
        }

        @Override
        public void updateTask() {
            // 1.12.2 getDistanceSqToCenter(destination.up())
            double dx = hippo.posX - (destX + 0.5D);
            double dy = hippo.posY - (destY + 1.5D);
            double dz = hippo.posZ - (destZ + 0.5D);

            if (dx * dx + dy * dy + dz * dz > 1.0D) {
                isAboveDestination2 = false;
                ++timeoutCounter2;

                if (timeoutCounter2 % 160 == 0) {
                    tryMoveToDestination();
                }
            } else {
                isAboveDestination2 = true;
                --timeoutCounter2;
            }
        }

        protected boolean getIsAboveDestination() {
            return isAboveDestination2;
        }

        protected boolean shouldMoveTo(World world, int x, int y, int z) {
            return world.getBlock(x, y, z) == Blocks.water;
        }
    }
}
