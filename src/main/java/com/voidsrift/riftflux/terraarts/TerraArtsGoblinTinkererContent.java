package com.voidsrift.riftflux.terraarts;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.item.Item;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import java.util.ArrayList;
import java.util.List;

/** RiftFlux egg and optional cave spawning for TerraArts' profession-8 villager. */
public final class TerraArtsGoblinTinkererContent {
    public static final int PROFESSION_ID = 8;
    private static final String EGG_MARKER = "RiftFluxTerraArtsGoblinTinkererEgg";

    public static Item spawnEgg;

    private static boolean preInitialized;
    private static boolean initialized;

    private TerraArtsGoblinTinkererContent() {
    }

    public static void preInit() {
        if (preInitialized || !TerraArtsContent.isEnabled()) {
            return;
        }
        preInitialized = true;
        spawnEgg = new ItemTerraArtsGoblinTinkererSpawnEgg()
                .setTextureName("minecraft:spawn_egg")
                .setUnlocalizedName("goblin_tinkerer_spawn_egg");
        GameRegistry.registerItem(spawnEgg, "goblin_tinkerer_spawn_egg", "riftflux");
    }

    public static void init() {
        if (initialized || !TerraArtsContent.isEnabled()) {
            return;
        }
        initialized = true;
        if (!ModConfig.terraArtsGoblinTinkererUndergroundSpawning) {
            return;
        }

        BiomeGenBase[] allBiomes = BiomeGenBase.getBiomeGenArray();
        if (allBiomes != null) {
            List<BiomeGenBase> biomes = new ArrayList<BiomeGenBase>();
            for (BiomeGenBase biome : allBiomes) {
                if (biome != null) {
                    biomes.add(biome);
                }
            }
            if (!biomes.isEmpty()) {
                EntityRegistry.addSpawn(
                        EntityVillager.class,
                        ModConfig.terraArtsGoblinTinkererCaveSpawnWeight,
                        1,
                        1,
                        EnumCreatureType.creature,
                        biomes.toArray(new BiomeGenBase[biomes.size()])
                );
            }
        }
        MinecraftForge.EVENT_BUS.register(new TerraArtsGoblinTinkererContent());
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onVillagerNaturalSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (event.entityLiving == null
                || !(event.entityLiving instanceof EntityVillager)
                || event.entityLiving.worldObj == null
                || event.entityLiving.worldObj.isRemote) {
            return;
        }

        EntityVillager villager = (EntityVillager) event.entityLiving;
        int x = (int) Math.floor(event.x);
        int y = (int) Math.floor(villager.boundingBox.minY);
        int z = (int) Math.floor(event.z);
        boolean cave = villager.worldObj.provider != null
                && villager.worldObj.provider.dimensionId == 0
                && y >= ModConfig.terraArtsGoblinTinkererCaveSpawnMinY
                && y <= ModConfig.terraArtsGoblinTinkererCaveSpawnMaxY
                && !villager.worldObj.canBlockSeeTheSky(x, y, z);

        if (villager.getProfession() == 0 && cave) {
            villager.setProfession(PROFESSION_ID);
            event.setResult(Event.Result.ALLOW);
        } else if (villager.getProfession() == PROFESSION_ID && !cave) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onVillagerJoinWorld(EntityJoinWorldEvent event) {
        if (event.world == null
                || event.world.isRemote
                || !(event.entity instanceof EntityVillager)) {
            return;
        }
        EntityVillager villager = (EntityVillager) event.entity;
        if (villager.getProfession() == PROFESSION_ID
                && !villager.getEntityData().getBoolean(EGG_MARKER)
                && !isCave(villager)) {
            villager.setProfession(0);
        }
    }

    private static boolean isCave(EntityVillager villager) {
        int x = (int) Math.floor(villager.posX);
        int y = (int) Math.floor(villager.boundingBox.minY);
        int z = (int) Math.floor(villager.posZ);
        return villager.worldObj.provider != null
                && villager.worldObj.provider.dimensionId == 0
                && y >= ModConfig.terraArtsGoblinTinkererCaveSpawnMinY
                && y <= ModConfig.terraArtsGoblinTinkererCaveSpawnMaxY
                && !villager.worldObj.canBlockSeeTheSky(x, y, z);
    }

    static String eggMarker() {
        return EGG_MARKER;
    }
}
