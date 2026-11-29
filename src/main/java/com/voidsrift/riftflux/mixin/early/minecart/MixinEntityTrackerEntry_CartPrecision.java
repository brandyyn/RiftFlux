package com.voidsrift.riftflux.mixin.early.minecart;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.item.EntityMinecart;
import com.voidsrift.riftflux.minecart.entity.EntityRailRoller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Vanilla sends an entity's position only once it has moved 4/32 of a block (and its rotation after 4/256 of a turn).
 * A slow cart (or Rail Roller) then moves on other clients in bursts every few ticks, so they stutter as they slow
 * down. They send every change of 1/32 instead; parked ones still send nothing.
 */
@Mixin(EntityTrackerEntry.class)
public abstract class MixinEntityTrackerEntry_CartPrecision {
    @Shadow
    public Entity myEntity;

    /**
     * Velocity is sent once it changes by 0.02 blocks per tick; a slowing cart's speed changes far less than that per
     * tick, so clients knew it only roughly. Carts and rollers send changes of 0.001. Clients glide at this speed.
     */
    @ModifyConstant(method = "sendLocationToAllClients", constant = @Constant(doubleValue = 0.02D))
    private double riftflux$sendSmallCartVelocityChanges(double threshold) {
        return myEntity instanceof EntityMinecart || myEntity instanceof EntityRailRoller ? 0.001D : threshold;
    }

    @ModifyConstant(method = "sendLocationToAllClients", constant = @Constant(intValue = 4))
    private int riftflux$sendSmallCartMoves(int threshold) {
        return myEntity instanceof EntityMinecart || myEntity instanceof EntityRailRoller ? 1 : threshold;
    }
}
