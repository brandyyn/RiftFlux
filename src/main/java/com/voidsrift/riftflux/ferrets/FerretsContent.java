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

    public static Item ferretItem;
    public static Item ferretItemButtercup;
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

        ferretItem = new ItemFerret("ferretitem", "ferret_item");
        ferretItemButtercup = new ItemFerret("ferretitem_buttercup", "ferret_item_buttercup");
        ferretSpawnEgg = new ItemFerretSpawnEgg();
        buttercupMusicDisc = new ItemButtercupMusicDisc();
        GameRegistry.registerItem(ferretItem, "ferretitem", MODID);
        GameRegistry.registerItem(ferretItemButtercup, "ferretitem_buttercup", MODID);
        GameRegistry.registerItem(ferretSpawnEgg, "ferret_spawn_egg", MODID);
        GameRegistry.registerItem(buttercupMusicDisc, "buttercupmusicdisc", MODID);

        // Keep the global entity name/ID for NBT and ghost respawns without creating
        // a vanilla ItemMonsterPlacer egg entry in EntityList.entityEggs.
        int globalEntityId = EntityRegistry.findGlobalUniqueEntityId();
        EntityRegistry.registerGlobalEntityID(
                EntityFerret.class,
                MODID + ".Ferret",
                globalEntityId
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

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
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
