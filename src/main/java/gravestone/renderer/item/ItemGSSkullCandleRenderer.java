package gravestone.renderer.item;

import gravestone.tileentity.TileEntityGSSkullCandle;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;

public class ItemGSSkullCandleRenderer implements IItemRenderer {
   private final TileEntityGSSkullCandle tileEntity = new TileEntityGSSkullCandle();
   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return true;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return true;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      TileEntityGSSkullCandle te = tileEntity;
      te.blockMetadata = item.getItemDamage();
      // Dropped items rotate about the origin; the tile renderer uses block coordinates.
      double offset = type == ItemRenderType.ENTITY ? -0.5D : 0.0D;
      TileEntityRendererDispatcher.instance.renderTileEntityAt(te, offset, offset, offset, 0.0F);
   }
}
