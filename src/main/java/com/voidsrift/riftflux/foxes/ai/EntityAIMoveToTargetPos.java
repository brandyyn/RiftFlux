package com.voidsrift.riftflux.foxes.ai;

import com.voidsrift.riftflux.foxes.FoxMath;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** 1.14+ MoveToTargetPosGoal: periodically searches nearby blocks for a target and walks onto it. */
public abstract class EntityAIMoveToTargetPos extends EntityAIBase {
    protected final EntityCreature mob;
    public final double speed;
    protected int cooldown;
    protected int tryingTime;
    private int safeWaitingTime;
    protected int targetX;
    protected int targetY;
    protected int targetZ;
    private boolean reached;
    private final int range;
    private final int maxYDifference;
    protected int lowestY;

    public EntityAIMoveToTargetPos(EntityCreature mob, double speed, int range, int maxYDifference) {
        this.mob = mob;
        this.speed = speed;
        this.range = range;
        this.maxYDifference = maxYDifference;
        this.setMutexBits(FoxMath.MUTEX_MOVE | FoxMath.MUTEX_JUMP);
    }

    @Override
    public boolean shouldExecute() {
        if (this.cooldown > 0) {
            --this.cooldown;
            return false;
        }
        this.cooldown = 200 + this.mob.getRNG().nextInt(200);
        return this.findTargetPos();
    }

    @Override
    public boolean continueExecuting() {
        return this.tryingTime >= -this.safeWaitingTime && this.tryingTime <= 1200
                && this.isTargetPos(this.mob.worldObj, this.targetX, this.targetY, this.targetZ);
    }

    @Override
    public void startExecuting() {
        this.mob.getNavigator().tryMoveToXYZ((float) this.targetX + 0.5D, this.targetY + 1, (float) this.targetZ + 0.5D, this.speed);
        this.tryingTime = 0;
        this.safeWaitingTime = this.mob.getRNG().nextInt(this.mob.getRNG().nextInt(1200) + 1200) + 1200;
    }

    public double getDesiredSquaredDistanceToTarget() {
        return 1.0D;
    }

    @Override
    public void updateTask() {
        int x = this.targetX;
        int y = this.targetY + 1;
        int z = this.targetZ;
        double desired = this.getDesiredSquaredDistanceToTarget();
        if (this.mob.getDistanceSq(x, y, z) >= desired * desired) {
            this.reached = false;
            ++this.tryingTime;
            if (this.shouldResetPath()) {
                this.mob.getNavigator().tryMoveToXYZ((float) x + 0.5D, y, (float) z + 0.5D, this.speed);
            }
        } else {
            this.reached = true;
            --this.tryingTime;
        }
    }

    public boolean shouldResetPath() {
        return this.tryingTime % 40 == 0;
    }

    protected boolean hasReached() {
        return this.reached;
    }

    protected boolean findTargetPos() {
        int mobX = MathHelper.floor_double(this.mob.posX);
        int mobY = MathHelper.floor_double(this.mob.posY);
        int mobZ = MathHelper.floor_double(this.mob.posZ);
        for (int k = this.lowestY; k <= this.maxYDifference; k = k > 0 ? -k : 1 - k) {
            for (int l = 0; l < this.range; ++l) {
                for (int m = 0; m <= l; m = m > 0 ? -m : 1 - m) {
                    for (int n = m < l && m > -l ? l : 0; n <= l; n = n > 0 ? -n : 1 - n) {
                        int bx = mobX + m;
                        int by = mobY + k - 1;
                        int bz = mobZ + n;
                        if (this.mob.isWithinHomeDistance(bx, by, bz) && this.isTargetPos(this.mob.worldObj, bx, by, bz)) {
                            this.targetX = bx;
                            this.targetY = by;
                            this.targetZ = bz;
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    protected abstract boolean isTargetPos(World world, int bx, int by, int bz);
}
