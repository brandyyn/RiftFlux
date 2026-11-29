package com.voidsrift.riftflux.mixin.early.minecart.client;

import com.voidsrift.riftflux.minecart.client.CartRollingSounds;
import com.voidsrift.riftflux.mixinhooks.IRollingCartSound;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Starts the rolling sound from the server's movement updates, so stationary carts cost nothing. */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart_RollingSound extends Entity implements IRollingCartSound {
    @Unique
    private boolean riftflux$rollingSoundPlaying;

    protected MixinEntityMinecart_RollingSound(World world) {
        super(world);
    }

    @Override
    public boolean riftflux$isRollingSoundPlaying() {
        return riftflux$rollingSoundPlaying;
    }

    @Override
    public void riftflux$setRollingSoundPlaying(boolean playing) {
        riftflux$rollingSoundPlaying = playing;
    }

    @Inject(method = "setPositionAndRotation2", at = @At("RETURN"))
    private void riftflux$startOnMove(double x, double y, double z, float yaw, float pitch, int increments,
            CallbackInfo ci) {
        if (!riftflux$rollingSoundPlaying) {
            CartRollingSounds.onMovementUpdate((EntityMinecart) (Object) this, x - posX, z - posZ);
        }
    }

    @Inject(method = "setVelocity", at = @At("RETURN"))
    private void riftflux$startOnVelocity(double x, double y, double z, CallbackInfo ci) {
        if (!riftflux$rollingSoundPlaying) {
            CartRollingSounds.onMovementUpdate((EntityMinecart) (Object) this, x, z);
        }
    }
}
