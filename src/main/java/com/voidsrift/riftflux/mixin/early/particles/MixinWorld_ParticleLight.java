package com.voidsrift.riftflux.mixin.early.particles;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.ParticleLightSamples;
import com.voidsrift.riftflux.optimization.ParticleLightWorld;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(World.class)
public abstract class MixinWorld_ParticleLight implements ParticleLightWorld {
    @Unique private ParticleLightSamples riftflux$samples;
    // Inspect the actual transformed World once. ArchaicFix can be installed with Phosphor off.
    @Unique private static final boolean riftflux$canShareLight = riftflux$checkLightProviders();

    @Unique
    private static boolean riftflux$checkLightProviders() {
        for (Class<?> contract : World.class.getInterfaces()) {
            String name = contract.getName();
            if (name.equals("org.embeddedt.archaicfix.lighting.api.ILightingEngineProvider")
                    || name.equals("com.falsepattern.lumi.api.world.LumiWorld")
                    || name.equals("com.falsepattern.lumi.api.world.LumiWorldRoot")) return false;
        }
        return true;
    }

    @Override
    public ParticleLightSamples riftflux$beginParticleLight() {
        if (!riftflux$canShareLight || ((Object) this).getClass() != WorldClient.class) return null;
        if (riftflux$samples == null) riftflux$samples = new ParticleLightSamples(ModConfig.particleLightCacheEntries);
        riftflux$samples.begin();
        return riftflux$samples;
    }

    @Override
    public void riftflux$invalidateParticleLight() {
        if (riftflux$samples != null) riftflux$samples.invalidate();
    }

    @Inject(method = {"markBlockForUpdate", "markBlockRangeForRenderUpdate", "func_147479_m", "setLightValue"},
            at = @At("HEAD"), require = 4)
    private void riftflux$lightChanged(CallbackInfo ci) {
        riftflux$invalidateParticleLight();
    }

    // Leave the packed result, minimum block light, Angelica dynamic light and entity overrides
    // to their owners. In particular, never cache a renderer-specific RGB token.
    @Redirect(method = "getLightBrightnessForSkyBlocks", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;getSkyBlockTypeBrightness(Lnet/minecraft/world/EnumSkyBlock;III)I"),
            require = 2)
    private int riftflux$sample(World world, EnumSkyBlock type, int x, int y, int z) {
        ParticleLightSamples samples = riftflux$samples;
        if (samples == null || !samples.active()) return world.getSkyBlockTypeBrightness(type, x, y, z);
        boolean sky = type == EnumSkyBlock.Sky;
        int i = samples.index(x, y, z);
        int value = samples.read(i, x, y, z, sky);
        if (value >= 0) return value;
        int generation = samples.generation();
        value = world.getSkyBlockTypeBrightness(type, x, y, z);
        samples.store(i, x, y, z, sky, value, generation);
        return value;
    }
}
