package com.voidsrift.riftflux.spawning;

import net.minecraft.entity.EntityLiving;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

/**
 * Spawn entry for whitelist rows whose mobs need more setup than a plain World constructor, such as Invasion
 * night mobs built from a weighted pattern pool. The natural spawner builds each pack member through
 * {@link #create} instead of instantiating {@link #entityClass}, which only stands in for the rule lookup,
 * hostile checks, and cap counting.
 */
public final class FactorySpawnListEntry extends BiomeGenBase.SpawnListEntry {
    /** Builds one mob; the spawner positions it and runs its own spawn checks afterwards. */
    public interface Factory {
        EntityLiving create(World world);
    }

    private final Factory factory;

    public FactorySpawnListEntry(Class<? extends EntityLiving> representativeClass, int weight, int minGroup, int maxGroup,
            Factory factory) {
        super(representativeClass, weight, minGroup, maxGroup);
        this.factory = factory;
    }

    public EntityLiving create(World world) {
        return this.factory.create(world);
    }
}
