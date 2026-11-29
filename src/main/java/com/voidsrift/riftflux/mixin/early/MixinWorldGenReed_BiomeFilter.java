package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigResolver;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenReed;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/**
 * Registered only when a sugar cane generation biome list has entries. Runs before the
 * river-floor rules mixin so filtered biomes skip all placement attempts.
 */
@Mixin(value = WorldGenReed.class, priority = 900)
public abstract class MixinWorldGenReed_BiomeFilter {
    // Built on the first generation call, after every mod has registered its biomes.
    @Unique
    private static boolean[] riftflux$allowedBiomes;

    @Inject(method = "generate", at = @At("HEAD"), cancellable = true)
    private void riftflux$filterBiome(World world, Random random, int x, int y, int z,
                                      CallbackInfoReturnable<Boolean> cir) {
        boolean[] allowed = riftflux$allowedBiomes;
        if (allowed == null) {
            allowed = riftflux$buildAllowedBiomes();
            riftflux$allowedBiomes = allowed;
        }
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        int id = biome == null ? -1 : biome.biomeID;
        if (id < 0 || id >= allowed.length || !allowed[id]) {
            cir.setReturnValue(false);
        }
    }

    @Unique
    private static boolean[] riftflux$buildAllowedBiomes() {
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        boolean[] allowed = new boolean[biomes.length];
        String[] whitelist = ModConfig.sugarcaneGenerationBiomeWhitelist;
        String[] blacklist = ModConfig.sugarcaneGenerationBiomeBlacklist;
        boolean hasWhitelist = riftflux$hasEntries(whitelist);
        for (BiomeGenBase biome : biomes) {
            if (biome == null || biome.biomeID < 0 || biome.biomeID >= allowed.length) {
                continue;
            }
            allowed[biome.biomeID] = !riftflux$matchesAny(biome, blacklist)
                    && (!hasWhitelist || riftflux$matchesAny(biome, whitelist));
        }
        return allowed;
    }

    @Unique
    private static boolean riftflux$matchesAny(BiomeGenBase biome, String[] entries) {
        if (entries == null) {
            return false;
        }
        for (String entry : entries) {
            if (entry != null && !entry.trim().isEmpty() && ConfigResolver.matchesBiomeEntry(biome, entry)) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private static boolean riftflux$hasEntries(String[] entries) {
        if (entries == null) {
            return false;
        }
        for (String entry : entries) {
            if (entry != null && !entry.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
