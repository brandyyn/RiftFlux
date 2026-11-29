package com.voidsrift.riftflux.mixin.early.minecart.client;

import com.voidsrift.riftflux.minecart.MinecartConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * How carts move and turn on the client.
 *
 * <ul>
 * <li>Smoothing: vanilla eases a cart towards each server position over five ticks, sized for updates every third
 * tick. Carts are tracked every tick here and send every 1/32 of a block they move, so each update is eased over the
 * time it takes at the cart's speed (from the server's exact velocity, sent on small changes for carts): fast carts
 * follow closely and slow ones glide instead of stepping between 1/32-block updates.</li>
 * <li>Spawn height: a cart spawned through Forge's entity spawn packet (summoned carts) is placed with its yOffset
 * added a second time, so it and its rider sit 0.35 too high until the cart first moves. The first client tick puts
 * it back at the position the server sent.</li>
 * <li>Airborne: cart renderers (vanilla's and Railcraft's) draw a cart sitting on the rail they find up to a block
 * below it. A cart clearly above that rail (jumping, or off the end of a slope) is reported as off the rail so it is
 * drawn where it is.</li>
 * <li>Angling: off the rail, renderers turn the cart by its yaw and pitch. Those now follow the direction the cart is
 * travelling and its climb or fall, easing towards it, so a flying cart faces where it goes and tilts like modern
 * Minecraft's instead of keeping whatever yaw it last had.</li>
 * </ul>
 */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart_ClientMotion extends Entity {
    /** The rail position this lookup returns sits this far above the rail's surface. */
    @Unique
    private static final double RIFTFLUX$RAIL_POSITION_OFFSET = 0.5D;
    /**
     * Feet higher than this above the rail surface count as airborne. Carts on rails sit 0 to 0.1 above it, and a
     * freshly spawned cart sits another 0.35 higher on the client until its first vertical update.
     */
    @Unique
    private static final double RIFTFLUX$AIRBORNE_HEIGHT = 0.6D;
    /** Shortest and longest easing towards a position update, in ticks. */
    @Unique
    private static final int RIFTFLUX$MIN_SMOOTHING_TICKS = 2;
    @Unique
    private static final int RIFTFLUX$MAX_SMOOTHING_TICKS = 10;
    /** Client tick of the last position update. */
    @Unique
    private int riftflux$lastUpdateTick = -1;
    @Unique
    private boolean riftflux$spawnHeightChecked;
    /** Vanilla's rail pitch scale (atan of the slope times 73), so airborne tilt matches tilt on slopes. */
    @Unique
    private static final double RIFTFLUX$PITCH_SCALE = 73.0D;
    @Unique
    private static final float RIFTFLUX$TURN_EASING = 0.5F;
    /** Steepest airborne tilt, in degrees, so a near-vertical hop does not stand the cart on end. */
    @Unique
    private static final float RIFTFLUX$MAX_AIR_PITCH = 40.0F;
    /** Below this horizontal movement per tick the travel direction is noise; keep the facing. */
    @Unique
    private static final double RIFTFLUX$MIN_TURN_SPEED_SQ = 0.05D * 0.05D;
    /** A cart rising faster than this per tick has just left the rail (a hop) even while still close to it. */
    @Unique
    private static final double RIFTFLUX$RISING_SPEED = 0.05D;
    /** Feet higher than this above the rail count as airborne while rising. */
    @Unique
    private static final double RIFTFLUX$RISING_HEIGHT = 0.15D;

    @Shadow
    private int turnProgress;

    /** Whether the cart was on a rail at its last tick; position packets reuse it instead of looking the rail up again. */
    @Unique
    private boolean riftflux$onRail = true;

    /** Where the yaw was last lined up with the rail; a cart that has not moved since keeps it without a lookup. */
    @Unique
    private double riftflux$alignedX = Double.NaN;

    @Unique
    private double riftflux$alignedZ;

    @Shadow
    private double minecartX;

    @Shadow
    private double minecartZ;

    @Shadow
    private double velocityX;

    @Shadow
    private double velocityZ;

    @Shadow
    private double minecartYaw;

    @Shadow
    private double minecartPitch;

    protected MixinEntityMinecart_ClientMotion(World world) {
        super(world);
    }

    @Shadow
    public abstract Vec3 func_70489_a(double x, double y, double z);

    @Inject(method = "setPositionAndRotation2", at = @At("RETURN"))
    private void riftflux$shortenSmoothing(double x, double y, double z, float yaw, float pitch, int increments,
            CallbackInfo ci) {
        if (MinecartConfig.frequentCartPositionUpdates) {
            // Ease over the time since the previous update. A fast cart sends one every tick and follows closely; a
            // slow one only sends once it has moved 1/32 of a block, every few ticks, and easing over a fixed few
            // ticks made it stop and start between them.
            int gap = riftflux$lastUpdateTick < 0 ? RIFTFLUX$MIN_SMOOTHING_TICKS : ticksExisted - riftflux$lastUpdateTick;
            riftflux$lastUpdateTick = ticksExisted;
            // Positions only come in 1/32-block steps, so a slow cart's update gaps (2, 3, 4 ticks) made its speed jump
            // between levels. The server's velocity is exact: glide to the new position at that speed instead.
            double dx = minecartX - posX;
            double dz = minecartZ - posZ;
            double speedSq = velocityX * velocityX + velocityZ * velocityZ;
            int ticks = gap;
            if (speedSq > 1.0E-8D) {
                ticks = (int) Math.round(Math.sqrt((dx * dx + dz * dz) / speedSq));
            }
            turnProgress = MathHelper.clamp_int(ticks, 1, RIFTFLUX$MAX_SMOOTHING_TICKS);
        }
        if (!riftflux$onRail) {
            // Airborne the client angles the cart itself; the server's yaw (whichever way round it counts the cart)
            // would otherwise pull it through a half turn mid-air.
            minecartYaw = rotationYaw;
            minecartPitch = rotationPitch;
        } else if (Math.abs(MathHelper.wrapAngleTo180_double(minecartYaw - rotationYaw)) > 90.0D) {
            // A cart looks the same both ways round: ease to the nearer facing.
            minecartYaw += 180.0D;
            minecartPitch = -minecartPitch;
        }
    }

    @Inject(method = "func_70489_a", at = @At("RETURN"), cancellable = true)
    private void riftflux$ignoreRailBelowWhenAirborne(double x, double y, double z, CallbackInfoReturnable<Vec3> cir) {
        Vec3 railPosition = cir.getReturnValue();
        if (railPosition == null || !worldObj.isRemote) {
            return;
        }
        // The y argument is overwritten inside the lookup, so use the cart's own position.
        double feet = posY - yOffset + ySize;
        double height = feet - (railPosition.yCoord - RIFTFLUX$RAIL_POSITION_OFFSET);
        // Rising off the rail (a hop) counts as airborne at once, so the cart is not drawn back on the rail for the
        // first ticks of the jump.
        if (height > RIFTFLUX$AIRBORNE_HEIGHT || height > RIFTFLUX$RISING_HEIGHT && posY - prevPosY > RIFTFLUX$RISING_SPEED) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void riftflux$fixSpawnHeight(CallbackInfo ci) {
        if (riftflux$spawnHeightChecked || !worldObj.isRemote) {
            return;
        }
        riftflux$spawnHeightChecked = true;
        double sent = serverPosY / 32.0D;
        if (serverPosY != 0 && Math.abs(posY - sent - yOffset) < 0.05D) {
            setPosition(posX, sent, posZ);
            prevPosY = sent;
            lastTickPosY = sent;
        }
    }

    /**
     * On a rail, renderers turn the cart along the rail and ignore its yaw; once it leaves the rail they use the yaw.
     * A cart that has never moved still has its spawn yaw, so a hop from standstill swung it round. Keep the yaw on the
     * rail's heading, from the same lookup renderers use.
     */
    @Unique
    private void riftflux$faceAlongRail() {
        if (posX == riftflux$alignedX && posZ == riftflux$alignedZ) {
            return;
        }
        riftflux$alignedX = posX;
        riftflux$alignedZ = posZ;
        Vec3 ahead = func_70495_a(posX, posY, posZ, 0.3D);
        Vec3 behind = func_70495_a(posX, posY, posZ, -0.3D);
        if (ahead == null || behind == null) {
            return;
        }
        double dx = ahead.xCoord - behind.xCoord;
        double dz = ahead.zCoord - behind.zCoord;
        if (dx * dx + dz * dz < 1.0E-6D) {
            return;
        }
        float heading = (float) Math.toDegrees(Math.atan2(dz, dx));
        // Exactly the renderers' heading (not its reverse), so leaving the rail does not flip the cart either.
        rotationYaw += MathHelper.wrapAngleTo180_float(heading - rotationYaw);
        prevRotationYaw = rotationYaw;
    }

    @Shadow
    public abstract Vec3 func_70495_a(double x, double y, double z, double offset);

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void riftflux$angleWhileOffRail(CallbackInfo ci) {
        if (!worldObj.isRemote) {
            return;
        }
        // Backwards along the motion, the same sense renderers use for the rail direction.
        double dx = lastTickPosX - posX;
        double dy = lastTickPosY - posY;
        double dz = lastTickPosZ - posZ;
        double horizontalSq = dx * dx + dz * dz;
        riftflux$onRail = func_70489_a(posX, posY, posZ) != null;
        if (riftflux$onRail) {
            riftflux$faceAlongRail();
            return;
        }
        if (horizontalSq < RIFTFLUX$MIN_TURN_SPEED_SQ) {
            // Settled, or hopping straight up: level out, keep facing the same way.
            rotationPitch -= rotationPitch * RIFTFLUX$TURN_EASING;
            return;
        }
        double horizontal = Math.sqrt(horizontalSq);
        float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx));
        // A cart looks the same both ways round: turn to whichever facing is nearer.
        float turn = MathHelper.wrapAngleTo180_float(targetYaw - rotationYaw);
        float pitchSign = 1.0F;
        if (turn > 90.0F || turn < -90.0F) {
            turn = MathHelper.wrapAngleTo180_float(turn + 180.0F);
            pitchSign = -1.0F;
        }
        float targetPitch = pitchSign * MathHelper.clamp_float((float) (Math.atan(dy / horizontal) * RIFTFLUX$PITCH_SCALE),
                -RIFTFLUX$MAX_AIR_PITCH, RIFTFLUX$MAX_AIR_PITCH);
        rotationYaw += turn * RIFTFLUX$TURN_EASING;
        rotationPitch += (targetPitch - rotationPitch) * RIFTFLUX$TURN_EASING;
    }
}
