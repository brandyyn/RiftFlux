package com.voidsrift.riftflux.cardinal;

import com.voidsrift.riftflux.cardinal.climatecontrol.CardinalClimateControl;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Entry points for the experimental Cardinal Biomes module. Distribution is applied through Climate Control's
 * per-location biome distribution API, so the world generator keeps making every biome choice itself.
 */
public final class CardinalBiomes {
    public static final Logger LOG = LogManager.getLogger("RiftFlux Cardinal Biomes");
    private static final String CLIMATE_CONTROL = "climatecontrol";

    private static CardinalWorldType worldType;
    private static ItemCardinalCompass compass;
    /** Layout of the running server's Overworld; null until its generator is built and after the server stops. */
    private static volatile CardinalBiomeLayout activeLayout;

    private CardinalBiomes() {
    }

    public static void preInit() {
        if (CardinalBiomesConfig.worldTypeEnabled() && worldType == null) {
            worldType = new CardinalWorldType();
        }
        if (CardinalBiomesConfig.enableModule) {
            compass = new ItemCardinalCompass();
            GameRegistry.registerItem(compass, "cardinal_compass");
        }
    }

    /** Runs after every mod's preInit, once Climate Control has created its settings registry. */
    public static void init() {
        if (!CardinalBiomesConfig.enableModule) {
            return;
        }
        CardinalNetwork.init();
        GameRegistry.addShapelessRecipe(new ItemStack(compass), Items.compass, Items.map);
        if (!Loader.isModLoaded(CLIMATE_CONTROL)) {
            return;
        }
        CardinalClimateControl.register();
    }

    /** The Overworld's sector layout, or null when cardinal distribution is not active. */
    public static CardinalBiomeLayout activeLayout() {
        return activeLayout;
    }

    public static void setActiveLayout(CardinalBiomeLayout layout) {
        activeLayout = layout;
    }

    public static boolean appliesTo(String worldTypeName) {
        for (String name : CardinalBiomesConfig.worldTypes) {
            String trimmed = name == null ? "" : name.trim();
            if ("*".equals(trimmed) || trimmed.equalsIgnoreCase(worldTypeName)) {
                return true;
            }
        }
        return false;
    }
}
