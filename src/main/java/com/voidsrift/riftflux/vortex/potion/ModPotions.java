package com.voidsrift.riftflux.vortex.potion;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.RegistryIdGuard;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

public class ModPotions {
   public static final ResourceLocation icon = new ResourceLocation("riftflux", "textures/gui/potion.png");
   public static Potion headBuff;

   public static final void init() {
      int configuredId = ModConfig.highlanderPotionEffectId;
      RegistryIdGuard.requireFreePotionId(
            configuredId,
            "Highlander Spirit head buff",
            "vortex.HighlanderPotionEffectId"
      );
      headBuff = (new PotionHeadBuff(configuredId, false, 0)).setPotionName("potion.headbuff");
   }
}
