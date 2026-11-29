package com.voidsrift.riftflux.mixin.early.minecart;

import com.voidsrift.riftflux.minecart.MinecartConfig;
import com.voidsrift.riftflux.minecart.RoadKill;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Moving carts plow through living things instead of being stopped or slowed by them: the cart's own movement ignores
 * their boxes (getCollisionBox is queried along the swept path, so nothing is skipped at speed) and their push against
 * the cart is cancelled, while {@link RoadKill} knocks them aside and, at speed, damages them.
 */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart_RoadKill extends Entity {
    protected MixinEntityMinecart_RoadKill(World world) {
        super(world);
    }

    @Inject(method = "getCollisionBox", at = @At("HEAD"), cancellable = true)
    private void riftflux$plowThrough(Entity entity, CallbackInfoReturnable<AxisAlignedBB> cir) {
        if (!worldObj.isRemote && RoadKill.hit(this, riddenByEntity, entity, MinecartConfig.roadKillFullSpeed, riftflux$shoves())) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "applyEntityCollision", at = @At("HEAD"), cancellable = true)
    private void riftflux$noPushBack(Entity entity, CallbackInfo ci) {
        // Someone standing on top of a (solid, Railcraft) cart is riding along, not pushing it: their feet are above
        // the cart's middle, where anyone walking into its side has them below.
        if (entity.boundingBox.minY > (boundingBox.minY + boundingBox.maxY) * 0.5D) {
            ci.cancel();
            return;
        }
        if (!worldObj.isRemote && RoadKill.hit(this, riddenByEntity, entity, MinecartConfig.roadKillFullSpeed, riftflux$shoves())) {
            ci.cancel();
            return;
        }
        // Someone's ride is never shoved around by mobs, even when it is too slow to plow through them (a cart
        // slowing on a climb was pushed back down the slope). Carts still bump each other, and anyone can push an
        // empty cart by walking into it.
        if (riddenByEntity != null && entity != riddenByEntity && entity instanceof EntityLivingBase) {
            ci.cancel();
        }
    }

    /** Empty rideable carts leave slow collisions to vanilla, which seats mobs they bump into. */
    @Unique
    private boolean riftflux$shoves() {
        return MinecartConfig.plowThroughMobs
                && (riddenByEntity != null || !((EntityMinecart) (Object) this).canBeRidden());
    }
}
