package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.chronos.ChronosState;
import com.voidsrift.riftflux.chronos.ChronosStateHolder;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(World.class)
public abstract class MixinWorld_ChronosState implements ChronosStateHolder {
    @Unique
    private ChronosState riftflux$chronosState;

    @Override
    public ChronosState riftflux$getChronosState() {
        if (riftflux$chronosState == null) {
            riftflux$chronosState = new ChronosState();
        }
        return riftflux$chronosState;
    }
}
