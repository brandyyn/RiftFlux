package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.particle.EntityBubbleFX;
import net.minecraft.client.particle.EntityExplodeFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.EntityFlameFX;
import net.minecraft.client.particle.EntityRainFX;
import net.minecraft.client.particle.EntitySmokeFX;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({EntityBubbleFX.class, EntityExplodeFX.class, EntityFlameFX.class, EntityRainFX.class, EntitySmokeFX.class})
public abstract class MixinParticle_LocalRandom extends EntityFX {
    private MixinParticle_LocalRandom(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Redirect(method = "<init>*", remap = false, at = @At(value = "INVOKE", target = "Ljava/lang/Math;random()D"), require = 1)
    private double riftflux$localParticleRandom() {
        return rand.nextDouble();
    }
}
