package gravestone.core.event;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gravestone.config.GraveStoneConfig;
import gravestone.core.TimeHelper;
import gravestone.core.compatibility.forestry.GSCompatibilityForestry;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.client.event.EntityViewRenderEvent.RenderFogEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.lwjgl.opengl.GL11;
import com.gtnewhorizon.gtnhlib.datastructs.space.HashMap2D;
import java.util.ArrayList;
import net.minecraft.util.MathHelper;

public class GSRenderEventHandler {
   private static final HashMap2D<ArrayList<gravestone.tileentity.TileEntityGSGraveStone>> FOG_GRAVES =
         new HashMap2D<>();

   public static void trackGrave(gravestone.tileentity.TileEntityGSGraveStone grave) {
      if (!GraveStoneConfig.isFogEnabled) return;
      if (grave.fogTracked) return;
      int x = grave.xCoord >> 4;
      int z = grave.zCoord >> 4;
      ArrayList<gravestone.tileentity.TileEntityGSGraveStone> graves = FOG_GRAVES.get(x, z);
      if (graves == null) {
         graves = new ArrayList<>();
         FOG_GRAVES.put(x, z, graves);
      }
      graves.add(grave);
      grave.fogTracked = true;
   }

   public static void untrackGrave(gravestone.tileentity.TileEntityGSGraveStone grave) {
      if (!grave.fogTracked) return;
      grave.fogTracked = false;
      int x = grave.xCoord >> 4;
      int z = grave.zCoord >> 4;
      ArrayList<gravestone.tileentity.TileEntityGSGraveStone> graves = FOG_GRAVES.get(x, z);
      if (graves == null) return;
      graves.remove(grave);
      if (graves.isEmpty()) FOG_GRAVES.remove(x, z);
   }

   @SubscribeEvent
   public void worldUnload(net.minecraftforge.event.world.WorldEvent.Unload event) {
      if (event.world.isRemote) {
         FOG_GRAVES.clear();
         amountOfFogSources = 0;
         fogDensity = 0.0F;
         fogDensityPerTick = 0.0F;
      }
   }
   public static float fogDensityPerTick = 0.0F;
   private static float fogDensity = 0.0F;
   public static final float MAX_DENSITY = 0.08F;
   public static final float DENSITY_PER_GRAVE = 0.001F;
   public static final float DENSITY_PER_TICK = 5.0E-6F;
   private static int amountOfFogSources = 0;

   public static void addFog() {
      ++amountOfFogSources;
      updateFogDensity();
   }

   public static void resetAmountOfFogSources(World world) {
      amountOfFogSources = 0;
      net.minecraft.entity.player.EntityPlayer player = net.minecraft.client.Minecraft.getMinecraft().thePlayer;
      // Distance changes with player movement, so recompute at the existing fog
      // interval. Visit only nearby indexed chunks, without loading any chunks.
      if (GraveStoneConfig.isFogEnabled && player != null && TimeHelper.isFogTime(world)) {
         int minX = MathHelper.floor_double(player.posX - 30.5D) >> 4;
         int maxX = MathHelper.floor_double(player.posX + 30.0D) >> 4;
         int minZ = MathHelper.floor_double(player.posZ - 30.5D) >> 4;
         int maxZ = MathHelper.floor_double(player.posZ + 30.0D) >> 4;
         search:
         for (int x = minX; x <= maxX; ++x) {
            for (int z = minZ; z <= maxZ; ++z) {
               ArrayList<gravestone.tileentity.TileEntityGSGraveStone> graves = FOG_GRAVES.get(x, z);
               if (graves == null) continue;
               for (int i = 0; i < graves.size(); ++i) {
                  gravestone.tileentity.TileEntityGSGraveStone grave = graves.get(i);
                  if (grave.getWorldObj() == world && player.getDistanceSq(grave.xCoord + 0.5D,
                        grave.yCoord + 0.5D, grave.zCoord + 0.5D) < 900.0D) {
                     // Eighty graves already reach the existing density cap.
                     if (++amountOfFogSources == 80) break search;
                  }
               }
            }
         }
      }
      updateFogDensity();

   }

   private static void updateFogDensity() {
      fogDensityPerTick = 0.001F * (float)amountOfFogSources;
      if (fogDensityPerTick > 0.08F) {
         fogDensityPerTick = 0.08F;
      }

   }

   @SubscribeEvent
   @SideOnly(Side.CLIENT)
   public void backpackTooltip(ItemTooltipEvent event) {
      ItemStack stack = event.itemStack;
      if (stack != null && (stack.getItem() == GSCompatibilityForestry.backpackItemT1
            || stack.getItem() == GSCompatibilityForestry.backpackItemT2)) {
         event.toolTip.add(StatCollector.translateToLocal("item.backpack.undertaker.tooltip"));
      }
   }

   @SubscribeEvent
   @SideOnly(Side.CLIENT)
   public void fogEvent(RenderFogEvent event) {
      if (GraveStoneConfig.isFogEnabled) {
         if (fogDensity < fogDensityPerTick) {
            fogDensity += 5.0E-6F;
         } else if (fogDensity > fogDensityPerTick) {
            fogDensity -= 5.0E-6F;
         }

         if (fogDensity < 5.0E-6F) {
            fogDensity = 0.0F;
         }

         if (fogDensity > 0.0F) {
            GL11.glFogi(2917, 2048);
            GL11.glFogf(2914, fogDensity);
         }
      }

   }
}
