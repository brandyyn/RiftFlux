package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.spawning.ConfiguredMobSpawns;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.unimi.dsi.fastutil.ints.IntLinkedOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import it.unimi.dsi.fastutil.ints.IntSets;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.item.Item;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.MinecraftForge;

/**
 * NotEnoughPets features on vanilla entities and RiftFlux systems: parrots and crows (pet roster, shoulder perching,
 * RiftFlux spawning), cat/dog/wolf breeds and brown mooshrooms as texture variants, village strays and swamp hut cats.
 */
public final class NotEnoughPetsContent {
    public static Item birdSpawnEgg;
    public static Item petSpawnEgg;

    private static boolean preInited;
    private static boolean loadCompleted;
    private static boolean clientInited;

    private NotEnoughPetsContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableNotEnoughPetsModule;
    }

    public static boolean birdsEnabled() {
        return isEnabled() && (ModConfig.nepParrots || ModConfig.nepCrows);
    }

    public static void preInit() {
        if (preInited) return;
        preInited = true;
        if (!isEnabled()) return;

        if (birdsEnabled()) {
            // Both bird classes stay registered while either is enabled so saved birds of the other kind still load.
            RiftFluxEntityRegistry.registerModEntity(EntityParrot.class, "Parrot", riftflux.instance, 64, 3, true);
            RiftFluxEntityRegistry.registerModEntity(EntityCrow.class, "Crow", riftflux.instance, 64, 3, true);
            birdSpawnEgg = new ItemBirdSpawnEgg();
            GameRegistry.registerItem(birdSpawnEgg, "bird_spawn_egg");
            if (ModConfig.nepShoulderPerching) {
                MinecraftForge.EVENT_BUS.register(new NepEvents.Shoulders());
                FMLCommonHandler.instance().bus().register(new NepEvents.ShoulderTicks());
            }
        }
        if (ModConfig.nepCatBreeds || ModConfig.nepDogBreeds || ModConfig.nepBrownMooshrooms) {
            petSpawnEgg = new ItemPetSpawnEgg();
            GameRegistry.registerItem(petSpawnEgg, "pet_spawn_egg");
        }
        if (ModConfig.nepBrownMooshrooms || ModConfig.nepCatBreeds && ModConfig.nepCatCollars) {
            MinecraftForge.EVENT_BUS.register(new NepEvents.Appearance());
        }
        if (ModConfig.nepVillageStrays && (ModConfig.nepCatBreeds || ModConfig.nepDogBreeds)) {
            FMLCommonHandler.instance().bus().register(new NepEvents.Strays());
        }
    }

    /** After every mod registered its items, ore names, biomes and entities; before ConfiguredMobSpawns.init. */
    public static void loadComplete() {
        if (loadCompleted) return;
        loadCompleted = true;
        if (!isEnabled()) return;
        NepRules.resolve();
        boolean ocelotJungles = ModConfig.nepOcelotBehaviour && ModConfig.nepOcelotJungleSpawns;
        if (!birdsEnabled() && !ocelotJungles) return;

        IntSet jungle = new IntLinkedOpenHashSet();
        IntSet crowHabitat = new IntLinkedOpenHashSet();
        for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
            if (biome == null) continue;
            boolean isJungle = BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.JUNGLE);
            if (isJungle) {
                jungle.add(biome.biomeID);
                continue;
            }
            boolean wooded = BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.FOREST);
            boolean snowyConifers = BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SNOWY)
                    && BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.CONIFEROUS);
            if (wooded || snowyConifers) crowHabitat.add(biome.biomeID);
        }
        if (ocelotJungles) {
            // Vanilla lists ocelots as monsters in vanilla jungles only; registering keeps the vanilla type (and mob
            // cap) and replaces those entries with every JUNGLE biome.
            ConfiguredMobSpawns.registerDefaultSpawn(EntityOcelot.class, EnumCreatureType.monster,
                    ModConfig.nepOcelotSpawnWeight, 1, ModConfig.nepOcelotMaxGroup, IntSets.EMPTY_SET, jungle);
        }
        if (!birdsEnabled()) return;
        if (ModConfig.nepParrots) {
            ConfiguredMobSpawns.registerDefaultSpawn(EntityParrot.class, EnumCreatureType.creature,
                    ModConfig.nepParrotSpawnWeight, 1, ModConfig.nepParrotMaxGroup, IntSets.EMPTY_SET, jungle);
        }
        if (ModConfig.nepCrows) {
            ConfiguredMobSpawns.registerDefaultSpawn(EntityCrow.class, EnumCreatureType.creature,
                    ModConfig.nepCrowSpawnWeight, 1, ModConfig.nepCrowMaxGroup, IntSets.EMPTY_SET, crowHabitat);
        }
    }

    @SideOnly(Side.CLIENT)
    public static void initClient() {
        if (clientInited) return;
        clientInited = true;
        if (!birdsEnabled()) return;
        com.voidsrift.riftflux.notenoughpets.client.NepClient.init();
    }
}
