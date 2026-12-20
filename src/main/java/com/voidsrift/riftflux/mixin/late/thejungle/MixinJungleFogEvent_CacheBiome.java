package com.voidsrift.riftflux.mixin.late.thejungle;

import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Caches World.getBiomeGenForCoords(x, z) per (world, blockX, blockZ) inside Welcome to the Jungle's
 * JungleFogEvent.JungleFog (FogDensity) and fogColourEvent (FogColors), avoiding repeated chunk and
 * biome lookups on every fog setup pass per frame.
 */
@Pseudo
@Mixin(targets = "com.salvestrom.w2theJungle.JungleFogEvent", remap = false)
public abstract class MixinJungleFogEvent_CacheBiome {
    @Unique private int riftflux$cachedWorldId;
    @Unique private int riftflux$cachedX = Integer.MIN_VALUE;
    @Unique private int riftflux$cachedZ = Integer.MIN_VALUE;
    @Unique private BiomeGenBase riftflux$cachedBiome;

    @Redirect(
            method = {"JungleFog", "fogColourEvent"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;func_72807_a(II)Lnet/minecraft/world/biome/BiomeGenBase;",
                    remap = false
            ),
            require = 0
    )
    private BiomeGenBase riftflux$cachedBiomeLookup(World world, int x, int z) {
        if (world == null) {
            return null;
        }
        int wid = System.identityHashCode(world);
        if (wid == this.riftflux$cachedWorldId
                && x == this.riftflux$cachedX
                && z == this.riftflux$cachedZ
                && this.riftflux$cachedBiome != null) {
            return this.riftflux$cachedBiome;
        }
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        this.riftflux$cachedWorldId = wid;
        this.riftflux$cachedX = x;
        this.riftflux$cachedZ = z;
        this.riftflux$cachedBiome = biome;
        return biome;
    }
}
