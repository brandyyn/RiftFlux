package com.voidsrift.riftflux.mixin.early.dragonapi;

import net.minecraft.client.particle.EntityFX;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Rendering.ParticleEngine$ParticleEntry", remap = false)
public interface ParticleEntryAccessor {
    @Accessor("effect") EntityFX riftflux$getEffect();
}
