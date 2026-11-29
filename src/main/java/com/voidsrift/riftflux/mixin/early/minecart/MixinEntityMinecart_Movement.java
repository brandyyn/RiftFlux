package com.voidsrift.riftflux.mixin.early.minecart;

import com.voidsrift.riftflux.minecart.MinecartConfig;
import com.voidsrift.riftflux.minecart.MinecartMovement;
import com.voidsrift.riftflux.minecart.MinecartSpeeds;
import com.voidsrift.riftflux.mixinhooks.EntityLivingBaseJumpAccessor;
import com.voidsrift.riftflux.mixinhooks.IMinecartDrag;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cart speed, movement and jumping. With ImprovedMovement, rail movement is {@link MinecartMovement} (the Minecart
 * Improvements experiment); without it, vanilla movement runs with its speed limit scaled to MaxSpeed. A rider
 * pressing jump hops the cart off the track; while it rises it moves as an airborne cart.
 */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart_Movement extends Entity implements IMinecartDrag {
    /** Vanilla's rail speed limit in blocks per second. */
    @Unique
    private static final double RIFTFLUX$VANILLA_MAX_SPEED = 8.0D;

    /** A hopping cart lands on the rail once its underside is this close above the rail's surface. */
    @Unique
    private static final double RIFTFLUX$LANDING_HEIGHT = 0.25D;

    @Unique
    private float riftflux$speedMultiplier = Float.NaN;

    /** True from a jump until the cart starts falling or lands. */
    @Unique
    private boolean riftflux$jumping;

    /** True after a tick of movement on the rails; a hop must start from the track, not mid-air. */
    @Unique
    private boolean riftflux$onRail;

    /** Whether the rider held jump last tick: each hop needs a fresh press. */
    @Unique
    private boolean riftflux$jumpHeld;

    /** World time from which the next hop is allowed. */
    @Unique
    private long riftflux$jumpReadyAt;

    protected MixinEntityMinecart_Movement(World world) {
        super(world);
    }

    @Shadow
    protected abstract void func_145821_a(int x, int y, int z, double maxSpeed, double slopeAdjustment, Block rail, int railMeta);

    @Shadow
    protected abstract void func_94088_b(double maxSpeed);

    @Shadow
    protected abstract void applyDrag();

    @Override
    public void riftflux$applyDrag() {
        applyDrag();
    }

    @Unique
    private float riftflux$multiplier() {
        float multiplier = riftflux$speedMultiplier;
        if (Float.isNaN(multiplier)) {
            multiplier = MinecartSpeeds.forClass(getClass());
            riftflux$speedMultiplier = multiplier;
        }
        return multiplier;
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void riftflux$jumpFromRail(CallbackInfo ci) {
        if (worldObj.isRemote || MinecartConfig.cartJumpHeight <= 0.0F) {
            return;
        }
        // Players only: mobs jump on their own and would hop the cart they sit in.
        boolean pressed = riddenByEntity instanceof EntityPlayer
                && ((EntityLivingBaseJumpAccessor) riddenByEntity).riftflux$isJumping();
        boolean freshPress = pressed && !riftflux$jumpHeld;
        riftflux$jumpHeld = pressed;
        // Only a new press, from the track (so every hop starts at the same height), once the cooldown has run out.
        if (!freshPress || riftflux$jumping || !riftflux$onRail || worldObj.getTotalWorldTime() < riftflux$jumpReadyAt) {
            return;
        }
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(posY);
        int z = MathHelper.floor_double(posZ);
        if (BlockRailBase.func_150049_b_(worldObj, x, y, z) || BlockRailBase.func_150049_b_(worldObj, x, y - 1, z)) {
            motionY = MinecartMovement.jumpVelocity(MinecartConfig.cartJumpHeight, ((EntityMinecart) (Object) this).getDragAir());
            riftflux$jumping = true;
            riftflux$onRail = false;
            riftflux$jumpReadyAt = worldObj.getTotalWorldTime() + MinecartConfig.cartJumpCooldown;
        }
    }

    @Redirect(method = "onUpdate", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/item/EntityMinecart;func_145821_a(IIIDDLnet/minecraft/block/Block;I)V"))
    private void riftflux$moveAlongRail(EntityMinecart self, int x, int y, int z, double maxSpeed,
            double slopeAdjustment, Block rail, int railMeta) {
        if (riftflux$jumping) {
            // Rising, or falling but still above the track: fly on in an arc, keeping speed, and land only once the
            // cart comes down to the rail (snapping to it from the top of the hop is what pulled it straight down).
            double feet = posY - yOffset + ySize;
            if (motionY > 0.0D || feet - MinecartMovement.railSurface(self, x, y, z, railMeta) > RIFTFLUX$LANDING_HEIGHT) {
                func_94088_b(riftflux$airSpeed(maxSpeed));
                return;
            }
            riftflux$jumping = false;
        }
        riftflux$onRail = true;
        if (MinecartConfig.speedTweaks() && MinecartConfig.improvedMovement) {
            // Brakes inside, between the rail's push and the move.
            MinecartMovement.moveAlongTrack(self, riftflux$multiplier(), x, y, z, rail, railMeta);
            return;
        }
        double limit = MinecartConfig.speedTweaks()
                ? maxSpeed * MinecartConfig.maxSpeed / RIFTFLUX$VANILLA_MAX_SPEED * riftflux$multiplier() : maxSpeed;
        func_145821_a(x, y, z, limit, slopeAdjustment, rail, railMeta);
        if (MinecartMovement.isBraking(self)) {
            MinecartMovement.brake(self);
        }
    }

    /** Off the track, the experiment keeps the cart's speed up to its top speed instead of vanilla's 0.4. */
    @Redirect(method = "onUpdate", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/item/EntityMinecart;func_94088_b(D)V"))
    private void riftflux$moveOffRail(EntityMinecart self, double maxSpeed) {
        riftflux$onRail = false;
        if (riftflux$jumping && onGround) {
            riftflux$jumping = false;
        }
        func_94088_b(riftflux$airSpeed(maxSpeed));
    }

    @Unique
    private double riftflux$airSpeed(double vanillaSpeed) {
        if (MinecartConfig.speedTweaks() && (MinecartConfig.improvedMovement || riftflux$jumping)) {
            return Math.max(vanillaSpeed, MinecartMovement.maxSpeed((EntityMinecart) (Object) this, riftflux$multiplier()));
        }
        return vanillaSpeed;
    }

    /** Vanilla movement only (improved movement has its own boost): scales the powered rail push like the experiment path. */
    @ModifyConstant(method = "func_145821_a", constant = @Constant(doubleValue = 0.06D))
    private double riftflux$scalePoweredRailBoost(double boost) {
        return MinecartConfig.speedTweaks() && MinecartConfig.scalePoweredRailBoost ? boost * riftflux$multiplier() : boost;
    }

    /** The experiment slows empty carts by 0.975 per tick instead of 0.96. */
    @ModifyConstant(method = "applyDrag", constant = @Constant(doubleValue = 0.9599999785423279D))
    private double riftflux$emptyCartSlowdown(double slowdown) {
        return MinecartConfig.speedTweaks() && MinecartConfig.improvedMovement ? 0.975D : slowdown;
    }
}
