package com.voidsrift.riftflux.occultwhispers;

import com.voidsrift.riftflux.spawning.ConfiguredMobSpawns;
import it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

public final class OccultNaturalSpawns {
    private OccultNaturalSpawns() {}

    public static void register() {
        IntSet forest = new IntLinkedOpenHashSet();
        IntSet swamp = new IntLinkedOpenHashSet();
        IntSet woodland = new IntLinkedOpenHashSet();
        IntSet frogHabitat = new IntLinkedOpenHashSet();
        IntSet lizardHabitat = new IntLinkedOpenHashSet();
        IntSet fishHabitat = new IntLinkedOpenHashSet();
        IntSet ocean = new IntLinkedOpenHashSet();
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) continue;
            int id = biome.biomeID;
            if (OccultWhispersConfig.underworldEnabled
                    && (id == OccultWhispersConfig.hadesBiomeId || id == OccultWhispersConfig.tartarusBiomeId)) continue;
            boolean isForest = BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.FOREST);
            boolean isSwamp = BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SWAMP);
            boolean isRiver = BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.RIVER);
            boolean isOcean = BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.OCEAN);
            boolean reptileHabitat = isForest || isSwamp || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.JUNGLE);
            if (isForest) forest.add(id);
            if (isSwamp) swamp.add(id);
            if (isForest || isSwamp) woodland.add(id);
            if (reptileHabitat || isRiver) frogHabitat.add(id);
            if (reptileHabitat) lizardHabitat.add(id);
            if (isRiver || isOcean) fishHabitat.add(id);
            if (isOcean) ocean.add(id);
        }

        EnumCreatureType monster = EnumCreatureType.monster;
        EnumCreatureType creature = EnumCreatureType.creature;
        EnumCreatureType water = EnumCreatureType.waterCreature;
        defaults(OccultFrog.class, creature, OccultWhispersConfig.frogSpawnWeight, 3, frogHabitat);
        defaults(OccultLizard.class, creature, OccultWhispersConfig.lizardSpawnWeight, 3, lizardHabitat);
        defaults(OccultFish.class, water, OccultWhispersConfig.fishSpawnWeight, 3, fishHabitat);
        defaults(OccultShark.class, water, OccultWhispersConfig.sharkSpawnWeight, 2, ocean);
        defaults(OccultBrownie.class, monster, OccultWhispersConfig.brownieSpawnWeight, 5, woodland);
        defaults(OccultFomorian.class, monster, OccultWhispersConfig.fomorianSpawnWeight, 5, woodland);
        defaults(OccultWildFae.Spriggan.class, monster, OccultWhispersConfig.sprigganSpawnWeight, 3, woodland);
        defaults(OccultWildFae.Warlock.class, monster, OccultWhispersConfig.warlockSpawnWeight, 3, forest);
        defaults(OccultBoggart.class, creature, OccultWhispersConfig.boggartSpawnWeight, 3, swamp);
        realm(OccultImp.class, OccultWhispersConfig.impSpawnWeight, 3, -1, BiomeGenBase.hell.biomeID);
        int demon = OccultWhispersConfig.demonSpawnWeight;
        realm(OccultDemonMob.class, demon, 3, -1, BiomeGenBase.hell.biomeID);
        if (OccultWhispersConfig.underworldEnabled) {
            int hades = OccultWhispersConfig.hadesDimensionId;
            int tartarus = OccultWhispersConfig.tartarusDimensionId;
            int hadesBiome = OccultWhispersConfig.hadesBiomeId;
            int tartarusBiome = OccultWhispersConfig.tartarusBiomeId;
            realm(OccultBrownie.class, OccultWhispersConfig.hadesBrownieSpawnWeight, 1, hades, hadesBiome);
            realm(OccultGhost.class, OccultWhispersConfig.ghostSpawnWeight, 1, hades, hadesBiome);
            realm(OccultDamnedSoul.class, OccultWhispersConfig.damnedSoulSpawnWeight, 2, tartarus, tartarusBiome);
            realm(OccultDemonMob.class, demon == 0 ? 0 : Math.max(1, demon / 6), 1, tartarus, tartarusBiome);
        }
    }

    private static void defaults(Class<? extends EntityLiving> mob, EnumCreatureType type, int weight, int maxGroup, IntSet biomes) {
        ConfiguredMobSpawns.registerDefaultSpawn(mob, type, weight, 1, maxGroup, IntSets.EMPTY_SET, biomes);
    }

    private static void realm(Class<? extends EntityLiving> mob, int weight, int maxGroup, int dimension, int biome) {
        ConfiguredMobSpawns.registerDefaultSpawn(mob, EnumCreatureType.monster, weight, 1, maxGroup,
                IntSets.singleton(dimension), IntSets.singleton(biome));
    }
}
