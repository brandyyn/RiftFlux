package gravestone.renderer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/** Reads Angelica's emulated state when available, rather than querying the driver. */
@SideOnly(Side.CLIENT)
public final class GraveRenderState {
   private static final boolean ANGELICA = com.voidsrift.riftflux.util.ModPresence.isLoaded("angelica");
   private GraveRenderState() {}

   public static int integer(int name) {
      return ANGELICA ? Angelica.integer(name) : GL11.glGetInteger(name);
   }

   public static boolean bool(int name) {
      return ANGELICA ? Angelica.bool(name) : GL11.glGetBoolean(name);
   }

   public static boolean enabled(int name) {
      return ANGELICA ? Angelica.enabled(name) : GL11.glIsEnabled(name);
   }

   /** This class is linked only when Angelica is present. */
   private static final class Angelica {
      static int integer(int name) {
         return com.gtnewhorizons.angelica.glsm.GLStateManager.glGetInteger(name);
      }
      static boolean bool(int name) {
         return com.gtnewhorizons.angelica.glsm.GLStateManager.glGetBoolean(name);
      }
      static boolean enabled(int name) {
         return com.gtnewhorizons.angelica.glsm.GLStateManager.glIsEnabled(name);
      }
   }
}
