package com.voidsrift.riftflux.foxes.ai;

import com.voidsrift.riftflux.foxes.EntityFox;
import com.voidsrift.riftflux.foxes.FoxMath;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.Vec3;

/** Flees from the closest matching entity, with the 1.14+ selection rules (target predicate, optional hidden targets). */
public class EntityAIModernAvoidEntity extends EntityAIBase {
    /** Creative players are never fled from. */
    public static final Predicate<EntityLivingBase> EXCEPT_CREATIVE = entity ->
            !(entity instanceof EntityPlayer) || !((EntityPlayer) entity).capabilities.isCreativeMode;

    protected final EntityCreature mob;
    private final EntityFox fox;
    private final double slowSpeed;
    private final double fastSpeed;
    protected Entity targetEntity;
    protected final float fleeDistance;
    protected PathEntity fleePath;
    protected final PathNavigate fleeingEntityNavigation;
    protected final Class<?> classToFleeFrom;
    private final TargetPredicate withinRangePredicate;

    public EntityAIModernAvoidEntity(EntityFox mob, Class<?> fleeFromType, Predicate<EntityLivingBase> extraInclusionSelector,
            float distance, double slowSpeed, double fastSpeed, Predicate<EntityLivingBase> inclusionSelector, boolean includeHidden) {
        if (distance > 16.0F) {
            throw new IllegalArgumentException("Flee distance beyond the fox's shared nearby range: " + distance);
        }
        this.mob = mob;
        this.fox = mob;
        this.classToFleeFrom = fleeFromType;
        this.fleeDistance = distance;
        this.slowSpeed = slowSpeed;
        this.fastSpeed = fastSpeed;
        this.fleeingEntityNavigation = mob.getNavigator();
        this.setMutexBits(FoxMath.MUTEX_MOVE);
        this.withinRangePredicate = new TargetPredicate().setBaseMaxDistance(distance)
                .setPredicate(inclusionSelector.and(extraInclusionSelector));
        if (includeHidden) {
            this.withinRangePredicate.includeHidden();
        }
    }

    public EntityAIModernAvoidEntity(EntityFox mob, Class<?> fleeFromType, float distance, double slowSpeed, double fastSpeed,
            Predicate<EntityLivingBase> inclusionSelector) {
        this(mob, fleeFromType, entity -> true, distance, slowSpeed, fastSpeed, inclusionSelector, false);
    }

    public EntityAIModernAvoidEntity(EntityFox mob, Class<?> fleeFromType, float distance, double slowSpeed, double fastSpeed,
            Predicate<EntityLivingBase> inclusionSelector, boolean includeHidden) {
        this(mob, fleeFromType, entity -> true, distance, slowSpeed, fastSpeed, inclusionSelector, includeHidden);
    }

    @Override
    public boolean shouldExecute() {
        this.targetEntity = closestTarget();
        if (this.targetEntity == null) {
            return false;
        }
        Vec3 away = RandomPositionGenerator.findRandomTargetBlockAwayFrom(this.mob, 16, 7,
                Vec3.createVectorHelper(this.targetEntity.posX, this.targetEntity.posY, this.targetEntity.posZ));
        if (away == null
                || this.targetEntity.getDistanceSq(away.xCoord, away.yCoord, away.zCoord) < this.targetEntity.getDistanceSqToEntity(this.mob)) {
            return false;
        }
        this.fleePath = this.fleeingEntityNavigation.getPathToXYZ(away.xCoord, away.yCoord, away.zCoord);
        return this.fleePath != null;
    }

    private Entity closestTarget() {
        // The fox's per-tick nearby list (16 x 6) contains this task's box (fleeDistance <= 16 x 3); the class and box
        // filters reproduce the vanilla class-filtered AABB query exactly.
        List<EntityLivingBase> candidates = this.fox.nearbyLiving();
        Entity closest = null;
        double closestDistance = -1.0D;
        for (int i = 0; i < candidates.size(); i++) {
            EntityLivingBase candidate = candidates.get(i);
            if (!this.classToFleeFrom.isInstance(candidate) || !this.fox.isWithin(candidate, this.fleeDistance, 3.0D)
                    || !this.withinRangePredicate.test(this.mob, candidate)) {
                continue;
            }
            double distance = candidate.getDistanceSq(this.mob.posX, this.mob.posY, this.mob.posZ);
            if (closestDistance == -1.0D || distance < closestDistance) {
                closestDistance = distance;
                closest = candidate;
            }
        }
        return closest;
    }

    @Override
    public boolean continueExecuting() {
        return !this.fleeingEntityNavigation.noPath();
    }

    @Override
    public void startExecuting() {
        this.fleeingEntityNavigation.setPath(this.fleePath, this.slowSpeed);
    }

    @Override
    public void resetTask() {
        this.targetEntity = null;
    }

    @Override
    public void updateTask() {
        this.mob.getNavigator().setSpeed(this.mob.getDistanceSqToEntity(this.targetEntity) < 49.0D ? this.fastSpeed : this.slowSpeed);
    }
}
