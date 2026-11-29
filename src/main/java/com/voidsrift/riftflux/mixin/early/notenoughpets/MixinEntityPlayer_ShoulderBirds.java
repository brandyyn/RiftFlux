package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.notenoughpets.ShoulderBirds;
import com.voidsrift.riftflux.notenoughpets.ShoulderBirdsHolder;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Field-only mixin: caches the player's ShoulderBirds (also registered as an IEEP for saving). */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_ShoulderBirds implements ShoulderBirdsHolder {
    @Unique
    private ShoulderBirds riftflux$shoulderBirds;

    @Override
    public ShoulderBirds riftflux$getShoulderBirds() {
        return riftflux$shoulderBirds;
    }

    @Override
    public void riftflux$setShoulderBirds(ShoulderBirds birds) {
        riftflux$shoulderBirds = birds;
    }
}
