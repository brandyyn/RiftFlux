package com.voidsrift.riftflux.mixin.early.minecart;

import java.util.Collections;
import java.util.List;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.CartRestingAccess;
import com.voidsrift.riftflux.optimization.RestingAccess;
import com.voidsrift.riftflux.optimization.RestingChunkSnapshot;
import com.voidsrift.riftflux.optimization.RestingEntities;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cheaper server-side minecart ticks.
 * <ul>
 * <li>Every cart searched all nearby entities every tick but only ever acts on other pushable carts; the search now
 * only returns those.</li>
 * <li>{@code RestingCarts}: an empty cart that has stopped skips its rail physics and that search until it is pushed,
 * hit, mounted, moved, or a block near it changes (rail power, rail removed). Everything else in its tick still runs:
 * block contact (detector rails), activator rails, portals, damage decay and MinecartUpdateEvent (chunk loading, other
 * mods).</li>
 * </ul>
 */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart_Resting extends Entity implements CartRestingAccess, RestingAccess {
    @Unique
    private static final IEntitySelector RIFTFLUX$PUSHABLE_CARTS = new IEntitySelector() {
        @Override
        public boolean isEntityApplicable(Entity entity) {
            return entity instanceof EntityMinecart && entity.canBePushed();
        }
    };

    @Unique private boolean riftflux$resting;
    @Unique private int riftflux$retryTick;
    @Unique private double riftflux$restX;
    @Unique private double riftflux$restY;
    @Unique private double riftflux$restZ;
    /** Vertical motion at the end of a settled tick. */
    @Unique private double riftflux$restMotionY;
    /** Vertical motion at the end of the previous tick; settling requires it to be steady. */
    @Unique private double riftflux$lastMotionY = Double.NaN;
    @Unique private RestingChunkSnapshot riftflux$chunks;

    private MixinEntityMinecart_Resting() {
        super(null);
    }

    @WrapOperation(method = "onUpdate", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;"))
    private List<Entity> riftflux$pushableCartsOnly(World world, Entity self, AxisAlignedBB box, Operation<List<Entity>> original) {
        if (this.riftflux$resting) {
            // Resting means the cart overlaps nothing (an overlap would have pushed it awake).
            return Collections.emptyList();
        }
        @SuppressWarnings("unchecked")
        List<Entity> carts = world.getEntitiesWithinAABBExcludingEntity(self, box, RIFTFLUX$PUSHABLE_CARTS);
        return carts;
    }

    @Inject(method = "func_145821_a", at = @At("HEAD"), cancellable = true)
    private void riftflux$restOnRail(CallbackInfo ci) {
        if (this.riftflux$skipMovement()) {
            ci.cancel();
        }
    }

    @Inject(method = "func_94088_b", at = @At("HEAD"), cancellable = true)
    private void riftflux$restOffRail(double maxSpeed, CallbackInfo ci) {
        if (this.riftflux$skipMovement()) {
            ci.cancel();
        }
    }

    /**
     * Shared resting query (quiet tracker resends, liquid checks). Carts only settle out of water, and any block
     * change around them wakes them, so skipping their liquid scans while still is exact.
     */
    @Override
    public boolean riftflux$restingStill() {
        return this.riftflux$resting
                && this.posX == this.riftflux$restX
                && this.posY == this.riftflux$restY
                && this.posZ == this.riftflux$restZ
                && this.motionX == 0.0D
                && this.motionZ == 0.0D
                && this.riddenByEntity == null
                && this.riftflux$chunks.unchanged();
    }

    @Override
    public boolean riftflux$skipMovement() {
        if (!this.riftflux$resting) {
            return false;
        }
        // onUpdate subtracts gravity just before the movement call.
        if (this.posX == this.riftflux$restX
                && this.posY == this.riftflux$restY
                && this.posZ == this.riftflux$restZ
                && this.motionX == 0.0D
                && this.motionZ == 0.0D
                && this.motionY == this.riftflux$restMotionY - 0.03999999910593033D
                && this.riddenByEntity == null
                && !this.isDead
                && this.riftflux$chunks.unchanged()) {
            this.motionY = this.riftflux$restMotionY;
            return true;
        }
        this.riftflux$resting = false;
        this.riftflux$chunks = null;
        return false;
    }

    @Inject(method = "onUpdate", at = @At("TAIL"))
    private void riftflux$trySettle(CallbackInfo ci) {
        double lastMotionY = this.riftflux$lastMotionY;
        this.riftflux$lastMotionY = this.motionY;
        if (this.riftflux$resting
                || !ModConfig.restingCarts
                || this.worldObj.isRemote
                || this.riddenByEntity != null
                || this.motionY != lastMotionY
                || Math.abs(this.motionX) >= RestingEntities.SETTLE_CART_MOTION
                || Math.abs(this.motionZ) >= RestingEntities.SETTLE_CART_MOTION
                || Math.abs(this.posX - this.prevPosX) >= RestingEntities.SETTLE_CART_MOTION
                || Math.abs(this.posZ - this.prevPosZ) >= RestingEntities.SETTLE_CART_MOTION
                || this.posY != this.prevPosY
                || this.ticksExisted < this.riftflux$retryTick
                || this.isDead
                || this.inWater
                || RestingEntities.isExcluded(this)) {
            return;
        }
        RestingChunkSnapshot chunks = RestingEntities.onActiveRail(this.worldObj, this.posX, this.posY, this.posZ)
                ? null
                : RestingChunkSnapshot.capture(this.worldObj, this.boundingBox);
        if (chunks == null) {
            this.riftflux$retryTick = this.ticksExisted + ModConfig.restingEntitiesRetryTicks;
            return;
        }
        this.motionX = 0.0D;
        this.motionZ = 0.0D;
        this.riftflux$restX = this.posX;
        this.riftflux$restY = this.posY;
        this.riftflux$restZ = this.posZ;
        this.riftflux$restMotionY = this.motionY;
        this.riftflux$chunks = chunks;
        this.riftflux$resting = true;
    }
}
