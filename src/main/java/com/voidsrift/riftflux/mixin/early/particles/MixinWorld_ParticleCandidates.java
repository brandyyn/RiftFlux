package com.voidsrift.riftflux.mixin.early.particles;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.voidsrift.riftflux.entity.EntityCollisionOptimizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Reuse storage only for RiftFlux's solid-box particle query. Recheck the entities every time:
 * vehicles can move, appear or change collision shape between two adjacent particles. */
@Mixin(World.class)
public abstract class MixinWorld_ParticleCandidates {
    @Unique private static final String RIFTFLUX_QUERY = "getEntitiesWithinAABBExcludingEntity("
            + "Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;Lnet/minecraft/command/IEntitySelector;)Ljava/util/List;";
    @Unique private ArrayList<Entity> riftflux$freeCandidates;

    @Redirect(method = RIFTFLUX_QUERY, at = @At(value = "NEW", target = "java/util/ArrayList"), require = 1)
    private ArrayList<Entity> riftflux$borrowCandidates(Entity mover, AxisAlignedBB box, IEntitySelector selector) {
        if (riftflux$freeCandidates != null && selector == EntityCollisionOptimizer.SOLID_BOX && mover instanceof EntityFX) {
            ArrayList<Entity> result = riftflux$freeCandidates;
            riftflux$freeCandidates = null;
            return result;
        }
        return new ArrayList<>();
    }

    @ModifyReturnValue(method = RIFTFLUX_QUERY, at = @At("RETURN"), require = 1)
    private List<Entity> riftflux$releaseEmptyCandidates(List<Entity> result, Entity mover, AxisAlignedBB box,
                                                         IEntitySelector selector) {
        if (selector == EntityCollisionOptimizer.SOLID_BOX && mover instanceof EntityFX
                && result.getClass() == ArrayList.class && result.isEmpty()) {
            riftflux$freeCandidates = (ArrayList<Entity>) result;
            return Collections.emptyList();
        }
        return result;
    }
}
