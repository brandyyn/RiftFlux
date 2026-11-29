package com.voidsrift.riftflux.bundles;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.Arrays;
import makamys.mclib.config.item.RucksackConfigHelper;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Bundles module (ported from D-Mod): the bundle item, its recipe and its NEI contents tooltip. */
public final class BundlesContent {
    private static final Logger LOG = LogManager.getLogger("RiftFlux/Bundles");

    public static Item bundle;

    private static RucksackConfigHelper blacklist;
    private static boolean preInited;
    private static boolean initialized;
    private static boolean clientInited;

    private BundlesContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableBundlesModule;
    }

    public static void preInit() {
        if (preInited) {
            return;
        }
        preInited = true;
        if (!isEnabled()) {
            return;
        }
        bundle = new ItemBundle();
        GameRegistry.registerItem(bundle, "bundle");
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        if (!isEnabled()) {
            return;
        }
        blacklist = new RucksackConfigHelper(Arrays.asList(ModConfig.bundleItemBlacklist));
        boolean added = false;
        for (String name : ModConfig.bundleCraftingItems) {
            Item hide = resolveItem(name);
            if (hide == null) {
                LOG.warn("bundles.CraftingItems: unknown item \"{}\"", name);
                continue;
            }
            GameRegistry.addShapedRecipe(new ItemStack(bundle), "SLS", "L L", "LLL", 'L', hide, 'S', Items.string);
            added = true;
        }
        if (!added) {
            Item fallback = resolveItem(ModConfig.bundleCraftingFallbackItem);
            if (fallback != null) {
                GameRegistry.addShapedRecipe(new ItemStack(bundle), "SLS", "L L", "LLL", 'L', fallback, 'S', Items.string);
            } else {
                LOG.warn("bundles.CraftingFallbackItem: unknown item \"{}\"; bundles have no recipe", ModConfig.bundleCraftingFallbackItem);
            }
        }
    }

    public static void initClient() {
        if (clientInited) {
            return;
        }
        clientInited = true;
        if (isEnabled() && Loader.isModLoaded("NotEnoughItems")) {
            com.voidsrift.riftflux.bundles.client.BundleTooltipLines.register();
        }
    }

    static boolean isAllowedInBundle(ItemStack stack) {
        return blacklist == null || blacklist.isAllowed(stack);
    }

    private static Item resolveItem(String name) {
        return name == null ? null : com.voidsrift.riftflux.util.ConfigItemRules.resolveItem(name.trim());
    }
}
