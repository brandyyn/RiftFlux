package com.voidsrift.riftflux.fishing;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.BackhandCompat;
import com.voidsrift.riftflux.fishing.client.FishingClientController;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

/** Bootstrap for RiftFlux's shadow-based fishing content. */
public final class FishingContent {
    public static ItemToontownFish toontownFish;
    public static ItemJellybeanPile jellybeanPile;
    public static ItemJellybeanLace jellybeanLace;
    public static BlockJellybean jellybeanBlock;

    private static boolean preInitialized;
    private static boolean initialized;
    private static boolean clientInitialized;

    private FishingContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableFishingModule;
    }

    public static void preInit() {
        if (preInitialized) {
            return;
        }
        preInitialized = true;
        if (!isEnabled()) {
            return;
        }

        FishingCatalog.configure(ModConfig.fishingFish, ModConfig.fishingRarityColors);
        jellybeanPile = new ItemJellybeanPile();
        GameRegistry.registerItem(jellybeanPile, "jellybean_pile");
        jellybeanLace = new ItemJellybeanLace();
        GameRegistry.registerItem(jellybeanLace, "jellybean_lace");
        jellybeanBlock = new BlockJellybean();
        GameRegistry.registerBlock(jellybeanBlock, ItemBlockJellybean.class, "jellybean_block");
        GameRegistry.addRecipe(new ItemStack(jellybeanBlock, 1, 0), "JJJ", "JJJ", "JJJ", 'J', jellybeanPile);
        GameRegistry.addShapelessRecipe(new ItemStack(jellybeanPile, 9), new ItemStack(jellybeanBlock, 1, 0));
        GameRegistry.addShapelessRecipe(new ItemStack(jellybeanPile, 9), new ItemStack(jellybeanBlock, 1, 1));
        toontownFish = new ItemToontownFish();
        GameRegistry.registerItem(toontownFish, "toontown_fish");
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        if (!isEnabled()) {
            return;
        }

        // Parse after all mods have completed pre-init, so Forge fluid IDs from other mods exist.
        FishingWaterRules.configure(ModConfig.fishingWaterBlocks);
        FishingEventRules.configure(ModConfig.fishingEventRules);
        FishingRodCompatibility.configure(ModConfig.fishingRodRules, ModConfig.fishingRodBlacklist);
        // Let a supported rod in Backhand's offhand receive the same right-click
        // priority as a mainhand rod, including when the main hand holds another
        // usable item. Blacklisted rods remain outside RiftFlux's fishing events.
        BackhandCompat.addOffhandPriorityItems(ItemFishingRod.class);
        FishingRodCompatibility.registerBackhandPriorityItems();
        FishingEvents events = new FishingEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
    }

    /**
     * Loot pools parse in post-init: entity rows resolve their mob names
     * against the entity registry, which other mods finish filling in init.
     */
    public static void postInit() {
        if (!initialized || !isEnabled()) {
            return;
        }
        FishingLootPools.configure(ModConfig.fishingLootPools, ModConfig.fishingLootPoolNames);
    }

    public static void serverStopping() {
        FishingServerController.clearAll();
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public static void initClient() {
        if (clientInitialized) {
            return;
        }
        clientInitialized = true;
        if (!isEnabled()) {
            return;
        }
        FishingClientController.bootstrap();
        com.voidsrift.riftflux.fishing.client.RenderRiftFluxFishHook hookRenderer =
                new com.voidsrift.riftflux.fishing.client.RenderRiftFluxFishHook();
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(
                net.minecraft.entity.projectile.EntityFishHook.class,
                hookRenderer
        );

        // RenderingRegistry applies its queued handlers later.  Some client
        // renderers replace the fish-hook entry during that startup window,
        // which leaves RiftFlux bobbers on vanilla RenderFish.  Install the
        // same handler in the live map now as well; this is the exact map
        // RenderManager queries for every EntityFishHook render.
        net.minecraft.client.renderer.entity.RenderManager renderManager =
                net.minecraft.client.renderer.entity.RenderManager.instance;
        if (renderManager != null) {
            hookRenderer.setRenderManager(renderManager);
            renderManager.entityRenderMap.put(
                    net.minecraft.entity.projectile.EntityFishHook.class,
                    hookRenderer
            );
        }
    }
}
