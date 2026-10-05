package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mixinhooks.EntityArrowFlightAccessor;
import net.minecraft.entity.projectile.EntityArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Accessors only: the Aero Amulet resets a reflected arrow's flight state. */
@Mixin(EntityArrow.class)
public abstract class MixinEntityArrow_FlightAccessor implements EntityArrowFlightAccessor {
    @Override
    @Accessor("inGround")
    public abstract void riftflux$setInGround(boolean inGround);

    @Override
    @Accessor("ticksInGround")
    public abstract void riftflux$setTicksInGround(int ticks);

    @Override
    @Accessor("ticksInAir")
    public abstract void riftflux$setTicksInAir(int ticks);
}
