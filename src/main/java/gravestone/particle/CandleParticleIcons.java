package gravestone.particle;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;

public final class CandleParticleIcons {
   public static IIcon hueFlame;
   private static boolean registered;

   private CandleParticleIcons() {
   }

   public static void bootstrap() {
      if (!registered) {
         registered = true;
         MinecraftForge.EVENT_BUS.register(new CandleParticleIcons());
      }
   }

   @SubscribeEvent
   public void onTextureStitch(TextureStitchEvent.Pre event) {
      if (event.map.getTextureType() == 0) {
         hueFlame = event.map.registerIcon("riftflux:particles/candle_flame_hue");
      }
   }
}
