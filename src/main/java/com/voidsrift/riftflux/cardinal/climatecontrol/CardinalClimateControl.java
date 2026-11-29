package com.voidsrift.riftflux.cardinal.climatecontrol;

import climateControl.api.ClimateControlSettings;
import climateControl.api.DimensionalSettingsModifier;
import climateControl.api.DimensionalSettingsRegistry;
import com.voidsrift.riftflux.cardinal.CardinalBiomes;
import com.voidsrift.riftflux.mixin.late.climatecontrol.ClimateControlSettingsAccessor;
import cpw.mods.fml.common.event.FMLServerStartedEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import net.minecraft.world.World;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;

/**
 * Climate Control compatibility boundary: only loaded when Climate Control is installed. Climate Control asks every
 * registered modifier to adjust a dimension's settings once, when it first builds that dimension's generator; the
 * Overworld of a configured world type gets a {@link CardinalPartitioner}.
 */
public final class CardinalClimateControl extends DimensionalSettingsModifier {
    private static final String REGISTRY_NAME = "riftflux:cardinal_biomes";
    /** Biome selection layer to quarter resolution: the fixed two zooms before Climate Control's biome-size zooms. */
    private static final int FIXED_ZOOMS = 2;
    /** Quarter resolution to blocks. */
    private static final int QUARTER_SHIFT = 2;

    /**
     * World type of the server Overworld being created or loaded. Climate Control builds the Overworld's settings from
     * its own CreateSpawnPosition and world-load handlers, while the world is still being constructed and before Forge
     * registers it, so the world type is recorded from the same events at a higher priority.
     */
    private volatile String overworldType;

    private CardinalClimateControl() {
    }

    public static void register() {
        CardinalClimateControl modifier = new CardinalClimateControl();
        DimensionalSettingsRegistry.instance.add(REGISTRY_NAME, modifier);
        MinecraftForge.EVENT_BUS.register(modifier.new OverworldTracker());
        CardinalBiomes.LOG.info("Cardinal Biomes registered with Climate Control");
    }

    /** Records the Overworld's world type before Climate Control's handlers for the same events run. */
    public final class OverworldTracker {
        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public void onCreateSpawn(WorldEvent.CreateSpawnPosition event) {
            record(event.world);
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public void onWorldLoad(WorldEvent.Load event) {
            record(event.world);
        }

        private void record(World world) {
            if (!world.isRemote && world.provider.dimensionId == 0) {
                overworldType = world.getWorldInfo().getTerrainType().getWorldTypeName();
            }
        }
    }

    @Override
    public boolean signalCCActive(int dimension) {
        // Never force Climate Control into a dimension; only adjust where it already runs.
        return false;
    }

    @Override
    public void modify(int dimension, ClimateControlSettings settings) {
        if (dimension != 0) {
            return;
        }
        String worldType = overworldType;
        if (worldType == null) {
            CardinalBiomes.LOG.warn("Cardinal biomes skipped: Climate Control built Overworld settings before the "
                    + "Overworld's creation or load event");
            return;
        }
        if (!CardinalBiomes.appliesTo(worldType)) {
            CardinalBiomes.LOG.info("Cardinal biomes not applied: world type {} is not listed in WorldTypes", worldType);
            return;
        }
        // biomeSize is Climate Control's fixed Mutable<Integer> API; read once per world.
        int biomeSize = settings.biomeSize.value();
        int blockShift = FIXED_ZOOMS + biomeSize + QUARTER_SHIFT;
        // partitioners() returns a copy; append to the live list. Appended last, so it filters whatever Climate
        // Control's own partitioners (mountain chains) already chose.
        ((ClimateControlSettingsAccessor) (Object) settings).riftflux$getPartitioners()
                .add(new CardinalPartitioner(settings, blockShift));
        CardinalBiomes.LOG.info("Cardinal biomes attached to Climate Control for world type {} (biome size {})",
                worldType, biomeSize);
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
        overworldType = null;
        CardinalBiomes.setActiveLayout(null);
    }
}
