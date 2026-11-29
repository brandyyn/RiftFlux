package com.voidsrift.riftflux.aquaticabyss;

import com.voidsrift.riftflux.aquaticabyss.entity.EntityAquaticCreature;
import com.voidsrift.riftflux.aquaticabyss.entity.EntityBodyPart;
import com.voidsrift.riftflux.aquaticabyss.entity.EntitySailfish;
import com.voidsrift.riftflux.aquaticabyss.entity.EntitySeahorse;
import com.voidsrift.riftflux.aquaticabyss.entity.EntitySerpent;
import com.voidsrift.riftflux.aquaticabyss.entity.EntitySwordfish;
import com.voidsrift.riftflux.aquaticabyss.item.ItemAquaticSpawnEgg;
import com.voidsrift.riftflux.aquaticabyss.item.ItemBillfishSpike;
import com.voidsrift.riftflux.aquaticabyss.item.ItemSpikeSword;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Native RiftFlux port of the Serpent, Seahorse, Sailfish and Swordfish from Aquatic Abyss 1.1.1 (TheHippoMaster). */
public final class AquaticAbyssContent {
    public static final String MODID = "aquaticabyss";

    public static final CreativeTabs CREATIVE_TAB = new CreativeTabs(MODID) {
        @Override
        public Item getTabIconItem() {
            return spikeSword;
        }
    };

    private static final List<CreatureEntry> ENTRIES = new ArrayList<CreatureEntry>();

    public static Item spawnEgg;
    public static Item shortBillfishSpike;
    public static Item longBillfishSpike;
    public static Item spikeSword;

    /** Client particle spawner; the client proxy replaces this no-op. */
    public static ParticleSpawner particles = new ParticleSpawner();

    private static boolean preInited;
    private static boolean initialized;
    private static boolean clientInited;

    private AquaticAbyssContent() {
    }

    public static boolean isEnabled() {
        return AquaticAbyssConfig.enableModule;
    }

    /** Registered creatures in spawn egg metadata order. */
    public static List<CreatureEntry> getEntries() {
        return Collections.unmodifiableList(ENTRIES);
    }

    public static void preInit() {
        if (preInited) {
            return;
        }
        preInited = true;

        if (!isEnabled()) {
            return;
        }

        shortBillfishSpike = new ItemBillfishSpike().setUnlocalizedName(MODID + ".short_billfish_spike");
        longBillfishSpike = new ItemBillfishSpike().setUnlocalizedName(MODID + ".long_billfish_spike");
        spikeSword = new ItemSpikeSword().setUnlocalizedName(MODID + ".spike_sword");
        spawnEgg = new ItemAquaticSpawnEgg();
        GameRegistry.registerItem(shortBillfishSpike, "aquaticabyss_short_billfish_spike");
        GameRegistry.registerItem(longBillfishSpike, "aquaticabyss_long_billfish_spike");
        GameRegistry.registerItem(spikeSword, "aquaticabyss_spike_sword");
        GameRegistry.registerItem(spawnEgg, "aquaticabyss_spawn_egg");

        creature(EntitySerpent.class, "serpent", AquaticAbyssConfig.enableSerpent, 5938242, 9398119);
        creature(EntitySeahorse.class, "seahorse", AquaticAbyssConfig.enableSeahorse, 13818758, 7833651);
        creature(EntitySailfish.class, "sailfish", AquaticAbyssConfig.enableSailfish, 1060456, 14737632);
        creature(EntitySwordfish.class, "swordfish", AquaticAbyssConfig.enableSwordfish, 1060456, 14737632);
        RiftFluxEntityRegistry.registerModEntity(EntityBodyPart.class, MODID + ".body_part", riftflux.instance, 80, 3, true);
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        if (!isEnabled()) {
            return;
        }

        GameRegistry.addShapelessRecipe(new ItemStack(longBillfishSpike),
                shortBillfishSpike, shortBillfishSpike, shortBillfishSpike);
        GameRegistry.addRecipe(new ItemStack(spikeSword), "X", "X", "S", 'X', longBillfishSpike, 'S', Items.stick);
        // Only needed to refuse disabled creatures; with all enabled it would just run for every entity joining a world.
        for (int i = 0; i < ENTRIES.size(); i++) {
            if (!ENTRIES.get(i).enabled) {
                MinecraftForge.EVENT_BUS.register(new Events());
                break;
            }
        }
    }

    public static void initClient() {
        if (clientInited) {
            return;
        }
        clientInited = true;

        if (!isEnabled()) {
            return;
        }

        com.voidsrift.riftflux.aquaticabyss.client.AquaticAbyssClient.init();
    }

    private static void creature(Class<? extends EntityAquaticCreature> entityClass, String name, boolean enabled,
                                 int primaryColor, int secondaryColor) {
        // Disabled creatures stay registered so saved worlds and entity ids keep working; they are refused on join.
        RiftFluxEntityRegistry.registerModEntity(entityClass, MODID + "." + name, riftflux.instance, 80, 3, true);
        ENTRIES.add(new CreatureEntry(entityClass, name, enabled, primaryColor, secondaryColor));
    }

    public static boolean isEntityEnabled(Class<?> entityClass) {
        for (int i = 0; i < ENTRIES.size(); i++) {
            CreatureEntry entry = ENTRIES.get(i);
            if (entry.entityClass == entityClass) {
                return entry.enabled;
            }
        }
        return true;
    }

    /**
     * Natural-spawn creature type of an Aquatic Abyss creature, or null for other classes. They extend EntityCreature
     * (not EntityWaterMob) and the Serpent implements IMob, so the mob spawn whitelist cannot infer the type.
     */
    public static EnumCreatureType getCreatureType(Class<?> entityClass) {
        return EntityAquaticCreature.class.isAssignableFrom(entityClass) ? EnumCreatureType.waterCreature : null;
    }

    public static final class Events {
        @SubscribeEvent
        public void onEntityJoinWorld(EntityJoinWorldEvent event) {
            if (event.entity instanceof EntityAquaticCreature && !isEntityEnabled(event.entity.getClass())) {
                event.setCanceled(true);
            }
        }
    }

    /** Client particles used by body parts entering and leaving water. No-op on the server. */
    public static class ParticleSpawner {
        public void splash(Entity entity, double x, double y, double z) {
        }

        public void water(Entity entity, double x, double y, double z, double motionX, double motionY, double motionZ) {
        }
    }

    /** One registered creature plus its spawn-egg data. */
    public static final class CreatureEntry {
        public final Class<? extends EntityAquaticCreature> entityClass;
        public final String name;
        public final boolean enabled;
        public final int primaryColor;
        public final int secondaryColor;

        CreatureEntry(Class<? extends EntityAquaticCreature> entityClass, String name, boolean enabled,
                      int primaryColor, int secondaryColor) {
            this.entityClass = entityClass;
            this.name = name;
            this.enabled = enabled;
            this.primaryColor = primaryColor;
            this.secondaryColor = secondaryColor;
        }

        public String getEntityListName() {
            return "riftflux." + MODID + "." + name;
        }
    }
}
