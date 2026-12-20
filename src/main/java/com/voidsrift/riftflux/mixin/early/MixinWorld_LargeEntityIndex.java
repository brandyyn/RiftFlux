package com.voidsrift.riftflux.mixin.early;

import java.util.List;

import com.voidsrift.riftflux.mixinhooks.ILargeEntityWorld;
import com.voidsrift.riftflux.optimization.LargeEntityIndex;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps the large-entity index ({@code IndexLargeEntities}) and adds its entities to box searches; see
 * {@link LargeEntityIndex}. Both searches return at once when the world has no large entity.
 *
 * <p>The three-argument overloads are the ones that scan chunks; the two-argument forms delegate to them.
 * {@code MixinWorld_PlayerQueries} answers player-class searches at HEAD, and large entities are never players.
 */
@Mixin(World.class)
public abstract class MixinWorld_LargeEntityIndex implements ILargeEntityWorld {
    @Unique private volatile Entity[] riftflux$largeEntities = LargeEntityIndex.EMPTY;

    @Override
    public Entity[] riftflux$getLargeEntities() {
        return this.riftflux$largeEntities;
    }

    @Override
    public void riftflux$setLargeEntities(Entity[] entities) {
        this.riftflux$largeEntities = entities;
    }

    @Inject(method = "onEntityAdded", at = @At("HEAD"))
    private void riftflux$indexAdded(Entity entity, CallbackInfo ci) {
        LargeEntityIndex.onEntityAdded((World) (Object) this, entity);
    }

    @Inject(method = "onEntityRemoved", at = @At("HEAD"))
    private void riftflux$indexRemoved(Entity entity, CallbackInfo ci) {
        LargeEntityIndex.onEntityRemoved((World) (Object) this, entity);
    }

    @Inject(
            method = "getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;Lnet/minecraft/command/IEntitySelector;)Ljava/util/List;",
            at = @At("RETURN"))
    private void riftflux$addLargeExcluding(Entity excluded, AxisAlignedBB box, IEntitySelector selector,
            CallbackInfoReturnable<List> cir) {
        Entity[] large = this.riftflux$largeEntities;
        if (large.length != 0) {
            LargeEntityIndex.appendExcluding(large, excluded, box, selector, cir.getReturnValue());
        }
    }

    @Inject(method = "selectEntitiesWithinAABB", at = @At("RETURN"))
    private void riftflux$addLargeOfType(Class type, AxisAlignedBB box, IEntitySelector selector,
            CallbackInfoReturnable<List> cir) {
        Entity[] large = this.riftflux$largeEntities;
        if (large.length != 0) {
            LargeEntityIndex.appendOfType(large, type, box, selector, cir.getReturnValue());
        }
    }
}
