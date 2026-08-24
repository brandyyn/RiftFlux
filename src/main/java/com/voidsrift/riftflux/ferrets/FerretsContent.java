package com.voidsrift.riftflux.ferrets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.biome.BiomeGenBase;

/** Native RiftFlux port of Ferret Mod 1.0. */
public final class FerretsContent {
    /** Keep original Ferret Mod registry/resource namespace for item and sound compatibility. */
    public static final String MODID = "ferretmod";
    private static final int FERRET_EGG_PRIMARY = 0x4D493F;
    private static final int FERRET_EGG_SECONDARY = 0xA39987;

    public static Item ferretItem;
    public static Item ferretSpawnEgg;
    public static Item buttercupMusicDisc;

    private static boolean preInited;
    private static boolean initialized;
    private static boolean clientInited;

    private FerretsContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableFerretsModule;
    }

    public static void preInit(FMLPreInitializationEvent event) {
        if (preInited) {
            return;
        }
        preInited = true;

        if (!isEnabled()) {
            return;
        }

        ferretItem = new ItemFerret();
        ferretSpawnEgg = new ItemFerretSpawnEgg();
        buttercupMusicDisc = new ItemButtercupMusicDisc();
        GameRegistry.registerItem(ferretItem, "ferretitem", MODID);
        GameRegistry.registerItem(ferretSpawnEgg, "ferret_spawn_egg", MODID);
        GameRegistry.registerItem(buttercupMusicDisc, "buttercupmusicdisc", MODID);

        // Equivalent to the 1.12 EntityEntryBuilder.egg(...) registration.
        int globalEntityId = EntityRegistry.findGlobalUniqueEntityId();
        EntityRegistry.registerGlobalEntityID(
                EntityFerret.class,
                MODID + ".Ferret",
                globalEntityId,
                FERRET_EGG_PRIMARY,
                FERRET_EGG_SECONDARY
        );
        RiftFluxEntityRegistry.registerModEntity(
                EntityFerret.class,
                "Ferret",
                riftflux.instance,
                64,
                3,
                true
        );
    }

    public static void init(FMLInitializationEvent event) {
        if (initialized) {
            return;
        }
        initialized = true;

        if (!isEnabled()) {
            return;
        }

        EntityRegistry.addSpawn(
                EntityFerret.class,
                15,
                1,
                6,
                EnumCreatureType.creature,
                BiomeGenBase.plains,
                BiomeGenBase.forest,
                BiomeGenBase.forestHills,
                BiomeGenBase.savanna
        );

        GameRegistry.addRecipe(
                new ItemStack(buttercupMusicDisc),
                " C ",
                "CGC",
                " C ",
                'C', net.minecraft.init.Items.coal,
                'G', new ItemStack(net.minecraft.init.Items.golden_apple, 1, 0)
        );
    }

    public static void initClient() {
        if (clientInited) {
            return;
        }
        clientInited = true;

        if (!isEnabled()) {
            return;
        }

        RenderingRegistry.registerEntityRenderingHandler(EntityFerret.class, new com.voidsrift.riftflux.ferrets.client.RenderFerret());
    }
}
