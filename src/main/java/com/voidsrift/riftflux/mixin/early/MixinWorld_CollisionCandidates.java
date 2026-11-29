package com.voidsrift.riftflux.mixin.early;

import java.util.List;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.entity.EntityCollisionOptimizer;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Movement collision only needs entities that can have a solid box. Movers that collide with ordinary entities
 * (vanilla boats and minecarts, modded overrides) keep vanilla's full list. Chains with Hodgepodge's item wrap.
 */
@Mixin(World.class)
public abstract class MixinWorld_CollisionCandidates {
    @WrapOperation(
            method = "getCollidingBoundingBoxes",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;"
            )
    )
    private List<Entity> riftflux$solidCandidatesOnly(
            World world,
            Entity mover,
            AxisAlignedBB box,
            Operation<List<Entity>> original
    ) {
        if (mover == null || EntityCollisionOptimizer.needsFullCollisionList(mover)) {
            return original.call(world, mover, box);
        }
        @SuppressWarnings("unchecked")
        List<Entity> solid = world.getEntitiesWithinAABBExcludingEntity(mover, box, EntityCollisionOptimizer.SOLID_BOX);
        return solid;
    }
}
