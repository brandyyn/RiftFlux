package com.voidsrift.riftflux.drawncarts;

import net.minecraftforge.common.config.Configuration;

/**
 * riftflux.cfg options for Drawn Carts (a port of AstikorCarts 1.18.2). Read while the config loads, possibly at
 * coremod time, so this class must not touch Minecraft classes; entity names are resolved by
 * {@link com.voidsrift.riftflux.drawncarts.entity.PullRules} once every mod has registered its entities.
 */
public final class DrawnCartsConfig {
    public static final String CATEGORY = "drawncarts";

    public static boolean enableModule = true;
    public static final CartSettings supplyCart = new CartSettings("supply_cart", "Supply Cart: stores 54 stacks; "
            + "opens with a sneak-right-click on its back, a right-click on its back while it follows you, or the "
            + "inventory key while riding it. A jukebox inside plays records.");
    public static final CartSettings animalCart = new CartSettings("animal_cart", "Animal Cart: carries two players or "
            + "small animals. A player riding it steers a saddled horse that pulls it.");
    public static final CartSettings plow = new CartSettings("plow", "Plow: holds three tools; right-click its back to raise or lower "
            + "the blades. Lowered hoes till the ground behind it while a player pulls it or rides the animal pulling it.");

    private DrawnCartsConfig() {
    }

    public static void sync(Configuration config) {
        config.addCustomCategoryComment(CATEGORY, "Drawn Carts: carts pulled by players or animals. Right-click the front "
                + "of a cart (the shafts' half) to hitch it to you, or to the animal you ride; right-click it again to "
                + "unhitch it. Right-click the back half to use the cart. While riding, the sprint key toggles a slow pace.");
        enableModule = config.getBoolean("EnableModule", CATEGORY, true,
                "Master switch for Drawn Carts. Off: no items, entities, recipes, handlers or network channel. "
                        + "Requires restart.");
        supplyCart.sync(config);
        animalCart.sync(config);
        plow.sync(config);
    }

    public static final class CartSettings {
        private final String category;
        private final String description;
        public String[] pullAnimals = new String[0];
        public double slowSpeed = -0.65D;
        public double pullSpeed = 0.0D;

        CartSettings(String name, String description) {
            this.category = CATEGORY + "." + name;
            this.description = description;
        }

        void sync(Configuration config) {
            config.addCustomCategoryComment(category, description);
            pullAnimals = config.getStringList("PullAnimals", category, new String[0],
                    "Entities that can pull this cart: registered entity names (for example EntityHorse, Pig, "
                            + "modid.Name) or the special value player. Empty: players and every mob. A cart following you "
                            + "is handed to a mob by sneak-right-clicking the mob. Unknown names match nothing. "
                            + "Requires restart.");
            slowSpeed = config.getFloat("SlowSpeed", category, -0.65F, -1.0F, 0.0F,
                    "Speed modifier toggled by the sprint key while riding the cart or the animal pulling it "
                            + "(-0.65 = 35% of normal speed).");
            pullSpeed = config.getFloat("PullSpeed", category, 0.0F, -1.0F, 0.0F,
                    "Speed modifier applied to whatever pulls this cart (-0.5 = half normal speed).");
        }
    }
}
