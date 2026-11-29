package gravestone.renderer.item;

import gravestone.tileentity.TileEntityGSCandle;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;

public class ItemGSCandleRenderer implements IItemRenderer {
   private final TileEntityGSCandle tileEntity = new TileEntityGSCandle();
   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return true;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      // Dropped items rotate about the origin; the tile renderer uses block coordinates.
      double offset = type == ItemRenderType.ENTITY ? -0.5D : 0.0D;
      TileEntityRendererDispatcher.instance.renderTileEntityAt(tileEntity, offset, offset, offset, 0.0F);
   }
}
