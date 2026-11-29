package com.voidsrift.riftflux.amplified;

import com.voidsrift.riftflux.util.ConfigResolver;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Amplified Biomes runtime: records which worlds use it, resolves per-biome chances, and computes how strongly a
 * position of a biome is amplified. The terrain itself is changed by {@code MixinChunkProviderGenerate_AmplifiedBiomes}.
 */
public final class AmplifiedBiomes {
    private static final Logger LOG = LogManager.getLogger("RiftFlux Amplified Biomes");

    private AmplifiedBiomes() {
    }

    public static void init() {
        if (AmplifiedBiomesConfig.enabled) {
            MinecraftForge.EVENT_BUS.register(new CreationHandler());
        }
    }

    /**
     * Per-biome-id amplification chance (0 to 1) for this world's Overworld generator, or null when the world does not
     * use Amplified Biomes. Called once per chunk generator, after every biome has registered.
     */
    static float[] chancesFor(World world) {
        if (world == null || world.isRemote || world.provider.dimensionId != 0
                || world.getWorldInfo().getTerrainType() == WorldType.AMPLIFIED
                || world.mapStorage.loadData(Marker.class, Marker.NAME) == null) {
            return null;
        }
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        float[] chances = new float[biomes.length];
        String[] whitelist = AmplifiedBiomesConfig.whitelist;
        boolean whitelisted = hasEntries(whitelist);
        float defaultChance = AmplifiedBiomesConfig.defaultChance / 100.0F;
        int amplified = 0;
        for (BiomeGenBase biome : biomes) {
            if (biome == null || matchesAny(biome, AmplifiedBiomesConfig.blacklist)) {
                continue;
            }
            float chance = whitelisted ? whitelistChance(biome, whitelist, defaultChance) : defaultChance;
            chances[biome.biomeID] = chance;
            if (chance > 0.0F) {
                amplified++;
            }
        }
        if (amplified == 0) {
            LOG.info("Amplified biomes: enabled for this world, but no biome has a chance above 0");
            return null;
        }
        LOG.info("Amplified biomes: {} biomes can generate amplified", amplified);
        return chances;
    }

    /**
     * Per-patch amplification resolver for this world's Overworld generator, or null when the world does not use
     * Amplified Biomes. Called once per chunk generator.
     */
    public static AmplifiedPatches patchesFor(World world) {
        float[] chances = chancesFor(world);
        return chances == null ? null
                : new AmplifiedPatches(world.getWorldChunkManager(), world.getSeed(), chances, AmplifiedBiomesConfig.edgeFade);
    }

    /**
     * Amplification strength from 0 to 1 at a position for one biome, used for patches too large to trace. Each biome gets its own lattice of region
     * corners, each amplified with the biome's chance; strength interpolates smoothly between corners, so the
     * amplified share of the biome's area averages its chance and amplified terrain fades in gradually.
     */
    public static float strength(long seed, int blockX, int blockZ, int biomeId, float chance) {
        double scale = 1.0D / AmplifiedBiomesConfig.regionSize;
        double gx = blockX * scale;
        double gz = blockZ * scale;
        int ix = (int) Math.floor(gx);
        int iz = (int) Math.floor(gz);
        float tx = smooth((float) (gx - ix));
        float tz = smooth((float) (gz - iz));
        float a = corner(seed, ix, iz, biomeId, chance);
        float b = corner(seed, ix + 1, iz, biomeId, chance);
        float c = corner(seed, ix, iz + 1, biomeId, chance);
        float d = corner(seed, ix + 1, iz + 1, biomeId, chance);
        float top = a + (b - a) * tx;
        float bottom = c + (d - c) * tx;
        return top + (bottom - top) * tz;
    }

    private static float corner(long seed, int x, int z, int biomeId, float chance) {
        return rollsAmplified(seed, x, z, biomeId, chance) ? 1.0F : 0.0F;
    }

    /** Seeded roll for one biome at one key position (a lattice corner or a patch's first cell). */
    static boolean rollsAmplified(long seed, int x, int z, int biomeId, float chance) {
        long hash = mix(seed ^ x * 0x9E3779B97F4A7C15L ^ z * 0xC2B2AE3D27D4EB4FL ^ biomeId * 0x165667B19E3779F9L);
        // Top 24 bits as a uniform value in [0, 1).
        return (hash >>> 40) * 0x1.0p-24F < chance;
    }

    private static float smooth(float t) {
        return t * t * (3.0F - 2.0F * t);
    }

    private static long mix(long value) {
        value = (value ^ (value >>> 33)) * 0xFF51AFD7ED558CCDL;
        value = (value ^ (value >>> 33)) * 0xC4CEB9FE1A85EC53L;
        return value ^ (value >>> 33);
    }

    private static boolean hasEntries(String[] entries) {
        for (String entry : entries) {
            if (entry != null && !entry.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesAny(BiomeGenBase biome, String[] entries) {
        for (String entry : entries) {
            if (ConfigResolver.matchesBiomeEntry(biome, entry)) {
                return true;
            }
        }
        return false;
    }

    /** Chance of the first matching whitelist entry, 0 when none matches. */
    private static float whitelistChance(BiomeGenBase biome, String[] whitelist, float defaultChance) {
        for (String entry : whitelist) {
            if (entry == null) {
                continue;
            }
            int separator = entry.lastIndexOf('|');
            float chance = separator < 0 ? -1.0F : parsePercent(entry.substring(separator + 1));
            String biomeEntry = chance < 0.0F ? entry : entry.substring(0, separator);
            if (ConfigResolver.matchesBiomeEntry(biome, biomeEntry)) {
                return chance < 0.0F ? defaultChance : chance;
            }
        }
        return 0.0F;
    }

    /** Percent such as "11" or "11%" as a fraction clamped to 0..1; -1 when the text is not a number. */
    private static float parsePercent(String text) {
        String value = text.trim();
        if (value.endsWith("%")) {
            value = value.substring(0, value.length() - 1).trim();
        }
        try {
            float percent = Float.parseFloat(value);
            return Math.max(0.0F, Math.min(100.0F, percent)) / 100.0F;
        } catch (NumberFormatException notNumber) {
            return -1.0F;
        }
    }

    /** Marks new Overworlds when they are created, before any of their chunks generate. */
    public static final class CreationHandler {
        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public void onCreateSpawn(WorldEvent.CreateSpawnPosition event) {
            World world = event.world;
            if (world.isRemote || world.provider.dimensionId != 0) {
                return;
            }
            Marker marker = new Marker(Marker.NAME);
            world.mapStorage.setData(Marker.NAME, marker);
            marker.markDirty();
            LOG.info("Amplified biomes enabled for this new world");
        }
    }

    /** Presence marks a world created with Amplified Biomes enabled. */
    public static final class Marker extends WorldSavedData {
        static final String NAME = "riftflux_amplified_biomes";

        public Marker(String name) {
            super(name);
        }

        @Override
        public void readFromNBT(NBTTagCompound tag) {
        }

        @Override
        public void writeToNBT(NBTTagCompound tag) {
        }
    }
}
