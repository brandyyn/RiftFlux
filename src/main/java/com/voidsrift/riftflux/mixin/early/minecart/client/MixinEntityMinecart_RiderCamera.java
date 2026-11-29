package com.voidsrift.riftflux.mixin.early.minecart.client;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Turns the local rider's view with the cart, like modern Minecraft. Uses the direction the cart actually travelled
 * this tick rather than its yaw, which flips by 180 degrees when the cart reverses.
 */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart_RiderCamera extends Entity {
    /** Turns sharper than this in one tick are reversals or teleports, not curves. */
    @Unique
    private static final float RIFTFLUX$MAX_TURN_PER_TICK = 45.0F;

    @Unique
    private float riftflux$travelHeading = Float.NaN;

    protected MixinEntityMinecart_RiderCamera(World world) {
        super(world);
    }

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void riftflux$turnRiderView(CallbackInfo ci) {
        if (!worldObj.isRemote) {
            return;
        }
        Entity rider = riddenByEntity;
        if (rider == null || rider != Minecraft.getMinecraft().thePlayer) {
            riftflux$travelHeading = Float.NaN;
            return;
        }
        double dx = posX - lastTickPosX;
        double dz = posZ - lastTickPosZ;
        if (dx * dx + dz * dz < 1.0E-4D) {
            return;
        }
        float heading = (float) Math.toDegrees(Math.atan2(dz, dx));
        float previous = riftflux$travelHeading;
        riftflux$travelHeading = heading;
        if (Float.isNaN(previous)) {
            return;
        }
        float turn = MathHelper.wrapAngleTo180_float(heading - previous);
        if (Math.abs(turn) < RIFTFLUX$MAX_TURN_PER_TICK) {
            rider.rotationYaw += turn;
        }
    }
}
