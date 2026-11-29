package com.voidsrift.riftflux.compat.climatecontrol;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import climateControl.api.BiomeSettings;
import climateControl.api.ClimateControlRules;
import climateControl.api.ClimateControlSettings;
import climateControl.api.ClimateDistribution;
import climateControl.api.DimensionalSettingsModifier;
import climateControl.api.DimensionalSettingsRegistry;
import climateControl.utils.Named;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Lets Climate Control generate every Overworld biome that mods put in Forge's biome lists.
 *
 * <p>Climate Control ignores Forge's {@code BiomeManager} lists and only generates biomes declared by its own biome
 * packages or its externalBiomeNames setting, so mod biomes registered the standard Forge way (RiftFlux's Wheatfield
 * and Hot Springs, saltymod's Salt Marsh, ...) never appear in Climate Control worlds. When Climate Control builds a
 * new world's Overworld settings, this adds each Forge-listed biome missing from that world's final biome pool, with
 * its Forge weight as incidence and its Forge climate list as climate. Biomes Climate Control already generates are
 * left exactly as configured.
 *
 * <p>Only worlds created while this is enabled are affected, following Climate Control's convention for new biome
 * packages; newly generated chunks of older worlds keep their original biome mix. The choice is stored in the world.
 *
 * <p>Only referenced when Climate Control is loaded and the option is enabled.
 */
public final class ForgeBiomesInClimateControl extends DimensionalSettingsModifier {
    private static final Logger LOG = LogManager.getLogger("RiftFlux Climate Control");
    private static final String SETTINGS_NAME = "RiftFluxForgeBiomes";
    /** Climate Control saves each registered biome setting to a config file with this name. */
    private static final String CONFIG_FILE = "RiftFluxForgeBiomesInCC.cfg";

    /** Whether the Overworld being loaded was created with this enabled; null until the server's Overworld loads. */
    private volatile Boolean overworldEnabled;

    private ForgeBiomesInClimateControl() {
    }

    public static void register() {
        ForgeBiomesInClimateControl modifier = new ForgeBiomesInClimateControl();
        DimensionalSettingsRegistry.instance.add(SETTINGS_NAME, modifier);
        MinecraftForge.EVENT_BUS.register(modifier.new OverworldTracker());
    }

    @Override
    public void modify(int dimension, ClimateControlSettings settings) {
        if (dimension != 0 || !Boolean.TRUE.equals(overworldEnabled)) {
            return;
        }
        boolean[] generated = generatedBiomes(settings);
        ForgeBiomeSettings added = new ForgeBiomeSettings(generated);
        if (added.names.isEmpty()) {
            return;
        }
        settings.registeredBiomeSettings().add(Named.<BiomeSettings>from(CONFIG_FILE, added));
        LOG.info("Climate Control now also generates {} biomes from Forge's Overworld biome lists: {}",
                added.names.size(), added.names);
    }

    /** Biome ids any active Climate Control biome setting of this world places with a positive incidence. */
    private static boolean[] generatedBiomes(ClimateControlSettings settings) {
        boolean[] generated = new boolean[BiomeGenBase.getBiomeGenArray().length];
        for (BiomeSettings biomeSettings : settings.biomeSettings()) {
            if (!biomeSettings.biomesAreActive()) {
                continue;
            }
            for (ClimateDistribution.Incidence incidence : biomeSettings.incidences()) {
                if (incidence.incidence > 0 && incidence.biome >= 0 && incidence.biome < generated.length) {
                    generated[incidence.biome] = true;
                }
            }
        }
        return generated;
    }

    @Override
    public boolean signalCCActive(int dimension) {
        return false;
    }

    @Override
    public void onWorldLoad(WorldEvent.Load event) {
    }

    @Override
    public void unloadWorld(WorldEvent.Unload event) {
    }

    @Override
    public void serverStarted(FMLServerStartedEvent event) {
    }

    @Override
    public void serverStopped(FMLServerStoppedEvent event) {
        overworldEnabled = null;
    }

    /**
     * Climate Control builds Overworld settings from its own CreateSpawnPosition (new world) and Load handlers, so the
     * world's choice is recorded first, at higher priority. A new world fires CreateSpawnPosition before Load.
     */
    public final class OverworldTracker {
        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public void onCreateSpawn(WorldEvent.CreateSpawnPosition event) {
            if (isServerOverworld(event.world)) {
                Marker marker = new Marker(Marker.NAME);
                event.world.mapStorage.setData(Marker.NAME, marker);
                marker.markDirty();
                overworldEnabled = Boolean.TRUE;
            }
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public void onLoad(WorldEvent.Load event) {
            if (isServerOverworld(event.world)) {
                overworldEnabled = event.world.mapStorage.loadData(Marker.class, Marker.NAME) != null;
            }
        }

        private boolean isServerOverworld(World world) {
            return !world.isRemote && world.provider.dimensionId == 0;
        }
    }

    /** Presence marks a world created with Forge biomes added to Climate Control. */
    public static final class Marker extends WorldSavedData {
        static final String NAME = "riftflux_cc_forge_biomes";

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

    /** One Climate Control element per Forge-listed Overworld biome missing from the world's pool. */
    private static final class ForgeBiomeSettings extends BiomeSettings {
        private static final int HOT = 1;
        private static final int WARM = 2;
        private static final int COOL = 4;
        private static final int SNOWY = 8;

        final List<String> names = new ArrayList<String>();

        ForgeBiomeSettings(boolean[] generated) {
            super(SETTINGS_NAME);
            BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
            int[] climates = new int[biomes.length];
            int[] weights = new int[biomes.length];
            for (BiomeManager.BiomeType type : BiomeManager.BiomeType.values()) {
                int climate = climateBit(type);
                for (BiomeManager.BiomeEntry entry : BiomeManager.getBiomes(type)) {
                    BiomeGenBase biome = entry.biome;
                    if (biome == null || entry.itemWeight <= 0) {
                        continue;
                    }
                    int id = biome.biomeID;
                    if (id < 0 || id >= biomes.length || generated[id] || biomes[id] != biome) {
                        continue;
                    }
                    climates[id] |= climate;
                    weights[id] = Math.max(weights[id], entry.itemWeight);
                }
            }
            for (int id = 0; id < biomes.length; id++) {
                if (climates[id] == 0) {
                    continue;
                }
                BiomeGenBase biome = biomes[id];
                boolean villages = MapGenVillage.villageSpawnBiomes.contains(biome);
                new Element(biome.biomeName, id, weights[id], villages, climateName(climates[id]));
                names.add(biome.biomeName + " (" + id + ")");
            }
        }

        private static int climateBit(BiomeManager.BiomeType type) {
            switch (type) {
                case DESERT:
                    return HOT;
                case WARM:
                    return WARM;
                case COOL:
                    return COOL;
                case ICY:
                    return SNOWY;
                default:
                    return 0;
            }
        }

        /** Climate Control climate names; combinations it has no name for use the warmest listed climate. */
        private static String climateName(int climates) {
            switch (climates) {
                case WARM | COOL:
                    return "MEDIUM";
                case HOT | WARM | COOL:
                    return "PLAINS";
                case HOT | WARM | COOL | SNOWY:
                    return "LAND";
                default:
                    if ((climates & HOT) != 0) {
                        return "HOT";
                    }
                    if ((climates & WARM) != 0) {
                        return "WARM";
                    }
                    return (climates & COOL) != 0 ? "COOL" : "SNOWY";
            }
        }

        @Override
        public void setNativeBiomeIDs(File configDirectory) {
            // Ids come straight from the registered biomes.
        }

        @Override
        public void setRules(ClimateControlRules rules) {
        }

        @Override
        public void onNewWorld() {
        }

        @Override
        public boolean biomesAreActive() {
            return true;
        }
    }
}
