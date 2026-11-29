package com.voidsrift.riftflux.mixin.early;

import net.minecraft.entity.player.EntityPlayer;
import net.nmccoy.legendgear.item.DashRingStateHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Field-only mixin behind {@link DashRingStateHolder}; no injections, so no runtime cost. */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_DashRingState implements DashRingStateHolder {
    @Unique private int riftflux$dashAirJumps;
    @Unique private boolean riftflux$dashWasGrounded;
    @Unique private double riftflux$dashPrevMotionY;

    @Override
    public int riftflux$dashAirJumps() {
        return this.riftflux$dashAirJumps;
    }

    @Override
    public void riftflux$setDashAirJumps(int jumps) {
        this.riftflux$dashAirJumps = jumps;
    }

    @Override
    public boolean riftflux$dashWasGrounded() {
        return this.riftflux$dashWasGrounded;
    }

    @Override
    public void riftflux$setDashWasGrounded(boolean grounded) {
        this.riftflux$dashWasGrounded = grounded;
    }

    @Override
    public double riftflux$dashPrevMotionY() {
        return this.riftflux$dashPrevMotionY;
    }

    @Override
    public void riftflux$setDashPrevMotionY(double motionY) {
        this.riftflux$dashPrevMotionY = motionY;
    }
}
