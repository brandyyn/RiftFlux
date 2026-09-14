package net.nmccoy.legendgear.potion;

import com.voidsrift.riftflux.util.RegistryIdGuard;
import net.minecraft.util.ResourceLocation;
import net.nmccoy.legendgear.LegendGear2;

public final class LegendGearPotions {
    public static final ResourceLocation icon = new ResourceLocation("legendgear", "textures/gui/potion.png");

    private LegendGearPotions() {
    }

    public static void init() {
        if (LegendGear2.manaRegenPotion != null && LegendGear2.jumpPenaltyPotion != null) {
            return;
        }

        if (LegendGear2.manaRegenPotion == null) {
            RegistryIdGuard.requireFreePotionId(
                    LegendGear2.CONFIG_MANA_REGEN_POTION_ID,
                    "LegendGear mana regeneration",
                    "legendgear.manaRegenPotionId"
            );
            LegendGear2.manaRegenPotion = new PotionManaRegen(
                    LegendGear2.CONFIG_MANA_REGEN_POTION_ID,
                    false,
                    0x49A9FF
            ).setPotionName("potion.legendgearManaRegen");
        }

        if (LegendGear2.jumpPenaltyPotion == null) {
            RegistryIdGuard.requireFreePotionId(
                    LegendGear2.CONFIG_GROUNDED_POTION_ID,
                    "LegendGear jump penalty",
                    "legendgear.groundedPotionId"
            );
            LegendGear2.jumpPenaltyPotion = new PotionJumpPenalty(
                    LegendGear2.CONFIG_GROUNDED_POTION_ID,
                    true,
                    0x6E97C8
            ).setPotionName("potion.legendgearJumpPenalty");
        }
    }
}
