package com.voidsrift.riftflux.cardinal;

import com.voidsrift.riftflux.mixin.early.cardinal.GenLayerParentAccessor;
import com.voidsrift.riftflux.mixin.early.cardinal.VanillaBiomePoolAccessor;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.List;
import net.minecraftforge.common.BiomeManager.BiomeEntry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.WorldTypeEvent;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.gen.layer.GenLayer;

/**
 * The CARDINAL world type: Biomes O' Plenty's world type (vanilla when Biomes O' Plenty is absent) with cardinal biome
 * distribution. It delegates through the public {@link WorldType} API, so Biomes O' Plenty is not a compile dependency.
 * Climate Control treats it like the Biomes O' Plenty world type through
 * {@code MixinClimateControlDimensionManager_CardinalWorldType}.
 */
public final class CardinalWorldType extends WorldType {
    public static final String NAME = CardinalBiomesConfig.WORLD_TYPE_NAME;
    private static final String BOP_WORLD_TYPE = "BIOMESOP";

    /** Biomes O' Plenty registers its world type during its own init, so the lookup runs on first world creation. */
    private WorldType delegate;
    private boolean delegateResolved;
    private final ThreadLocal<Generation> generation = new ThreadLocal<Generation>();

    public CardinalWorldType() {
        super(NAME);
        MinecraftForge.TERRAIN_GEN_BUS.register(this);
    }

    private WorldType delegate() {
        if (!delegateResolved) {
            WorldType found = WorldType.parseWorldType(BOP_WORLD_TYPE);
            delegate = found == this ? null : found;
            delegateResolved = true;
        }
        return delegate;
    }

    @Override
    public WorldChunkManager getChunkManager(World world) {
        WorldType bop = delegate();
        if (world.provider.dimensionId != 0 || !CardinalBiomes.appliesTo(NAME)) {
            return bop != null ? bop.getChunkManager(world) : super.getChunkManager(world);
        }
        Generation current = new Generation();
        generation.set(current);
        try {
            WorldChunkManager manager = bop != null ? bop.getChunkManager(world) : super.getChunkManager(world);
            if (!world.isRemote) {
                CardinalBiomes.setActiveLayout(current.layout);
            }
            return manager;
        } finally {
            generation.remove();
        }
    }

    @Override
    public GenLayer getBiomeLayer(long worldSeed, GenLayer parentLayer) {
        WorldType bop = delegate();
        GenLayer top = bop != null ? bop.getBiomeLayer(worldSeed, parentLayer)
                : super.getBiomeLayer(worldSeed, parentLayer);
        Generation current = generation.get();
        if (current == null) {
            return top;
        }

        // Insert before the two fixed zooms and biome-edge layer used by vanilla and BOP.
        GenLayerParentAccessor downstream = null;
        for (GenLayer layer = top; layer != null && layer != parentLayer;
                layer = downstream.riftflux$getLayerParent()) {
            List<BiomeEntry>[] pools = pools(layer);
            if (pools != null) {
                CardinalBiomeLayer selector = CardinalBiomeLayer.create(worldSeed, layer, pools, 4 + current.biomeSize);
                if (selector == null) {
                    return top;
                }
                current.layout = selector.layout();
                if (downstream == null) {
                    return selector;
                }
                downstream.riftflux$setLayerParent(selector);
                return top;
            }
            downstream = (GenLayerParentAccessor) layer;
        }
        CardinalBiomes.LOG.warn("CARDINAL could not find a biome selector in {}", top.getClass().getName());
        return top;
    }

    private static List<BiomeEntry>[] pools(GenLayer layer) {
        if (layer instanceof BopBiomePools) {
            return ((BopBiomePools) layer).riftflux$getBopPools();
        }
        return layer.getClass() == net.minecraft.world.gen.layer.GenLayerBiome.class
                ? ((VanillaBiomePoolAccessor) layer).riftflux$getVanillaPools() : null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBiomeSize(WorldTypeEvent.BiomeSize event) {
        Generation current = generation.get();
        if (current != null && event.worldType == this) {
            current.biomeSize = event.newSize;
        }
    }

    private static final class Generation {
        int biomeSize = 4;
        CardinalBiomeLayout layout;
    }
}
