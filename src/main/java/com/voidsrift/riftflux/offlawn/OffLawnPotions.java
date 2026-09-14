package com.voidsrift.riftflux.offlawn;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.RegistryIdGuard;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

public final class OffLawnPotions {
    public static final ResourceLocation HAPPY_ICON =
            new ResourceLocation("riftflux", "textures/gui/happy_potion.png");
    public static Potion happy;

    private OffLawnPotions() {
    }

    public static void init() {
        if (happy != null) {
            return;
        }
        int configuredId = ModConfig.offLawnBrightSunflowerHappyPotionId;
        RegistryIdGuard.requireFreePotionId(
                configuredId,
                "Bright Sunflower Happy!",
                "offlawn.BrightSunflowerHappyPotionId"
        );
        happy = new PotionHappy(configuredId).setPotionName("potion.riftflux.happy");
    }
}
