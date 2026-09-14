package gravestone.core;

import com.voidsrift.riftflux.util.RegistryIdGuard;
import gravestone.config.GraveStoneConfig;
import gravestone.potion.CursePotion;

public class GSPotion {
   public static CursePotion curse;
   public static final int CURSE_DEFAULT_ID = 26;

   public static void init() {
      int configuredId = GraveStoneConfig.cursePotionEffectId;
      RegistryIdGuard.requireFreePotionId(
            configuredId,
            "Gravestone curse",
            "gravestone.CursePotionEffectId"
      );
      curse = new CursePotion(configuredId, true, 0);
   }
}
