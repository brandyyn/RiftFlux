package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mixinhooks.IEntityAITarget_AsyncAccess;
import com.voidsrift.riftflux.optimization.AsyncMobDecisionPlanning;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Moves only nearest-distance scoring out of vanilla target selection. Entity filtering and selector callbacks
 * still run on the server thread before the immutable candidate snapshot is submitted.
 */
@Mixin(EntityAINearestAttackableTarget.class)
public abstract class MixinEntityAINearestAttackableTarget_AsyncSelection
        implements AsyncMobDecisionPlanning.TargetSelectionHandle {
    @Shadow private Class targetClass;
    @Shadow private IEntitySelector targetEntitySelector;
    @Shadow private EntityLivingBase targetEntity;

    @Inject(
            method = "shouldExecute()Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;selectEntitiesWithinAABB(Ljava/lang/Class;Lnet/minecraft/util/AxisAlignedBB;Lnet/minecraft/command/IEntitySelector;)Ljava/util/List;"),
            cancellable = true
    )
    private void riftflux$asyncNearestTargetSelection(CallbackInfoReturnable<Boolean> cir) {
        if (!ModConfig.multithreadedMobTargetSelectionEnabled) {
            return;
        }

        EntityCreature taskOwner = ((IEntityAITarget_AsyncAccess)(Object)this).riftflux$getTaskOwner();
        World world = taskOwner.worldObj;
        double distance = ((IEntityAITarget_AsyncAccess)(Object)this).riftflux$getTargetDistance();
        AsyncMobDecisionPlanning.TargetDispatchResult result =
                AsyncMobDecisionPlanning.requestNearestTarget(this, taskOwner, null);
        List candidates = null;
        if (result.status == AsyncMobDecisionPlanning.DECLINE) {
            candidates = world.selectEntitiesWithinAABB(
                    this.targetClass,
                    taskOwner.boundingBox.expand(distance, 4.0D, distance),
                    this.targetEntitySelector
            );
            result = AsyncMobDecisionPlanning.requestNearestTarget(this, taskOwner, candidates);
        }
        if (result.status == AsyncMobDecisionPlanning.READY) {
            Entity entity = world.getEntityByID(result.targetEntityId);
            if (entity instanceof EntityLivingBase
                    && entity.isEntityAlive()
                    && this.targetEntitySelector.isEntityApplicable(entity)) {
                this.targetEntity = (EntityLivingBase)entity;
                cir.setReturnValue(true);
            } else {
                AsyncMobDecisionPlanning.rejectNearestTarget(this);
                cir.setReturnValue(false);
            }
        } else if (result.status == AsyncMobDecisionPlanning.DECLINE) {
            // Keep small candidate lists on the server thread. The list was already
            // filtered by vanilla's selector, so this avoids a second AABB scan.
            EntityLivingBase nearest = null;
            double nearestDistance = Double.MAX_VALUE;
            for (Object value : candidates) {
                if (!(value instanceof EntityLivingBase)) {
                    continue;
                }
                EntityLivingBase candidate = (EntityLivingBase) value;
                double candidateDistance = taskOwner.getDistanceSqToEntity(candidate);
                if (candidateDistance < nearestDistance) {
                    nearest = candidate;
                    nearestDistance = candidateDistance;
                }
            }
            this.targetEntity = nearest;
            cir.setReturnValue(nearest != null);
        } else if (result.status == AsyncMobDecisionPlanning.PENDING
                || result.status == AsyncMobDecisionPlanning.NO_RESULT) {
            cir.setReturnValue(false);
        }
    }
}
