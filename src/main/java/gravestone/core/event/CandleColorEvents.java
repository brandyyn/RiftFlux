package gravestone.core.event;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import gravestone.core.CandleColorInteraction;
import gravestone.core.GSBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/** Cancels vanilla block handling while a Glint Rune recolours a candle. */
public final class CandleColorEvents {
   @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
   public void recolorCandle(PlayerInteractEvent event) {
      if (event == null || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK
         || event.entityPlayer == null || event.world == null) {
         return;
      }

      if (event.world.getBlock(event.x, event.y, event.z) != GSBlock.candle
         && event.world.getBlock(event.x, event.y, event.z) != GSBlock.skullCandle) {
         return;
      }

      // Do not cancel the client-side interaction: the normal client path
      // must send the block-use packet so the server can recolour the candle.
      if (event.world.isRemote) {
         return;
      }

      ItemStack held = event.entityPlayer.getHeldItem();
      if (!CandleColorInteraction.isRune(held)) {
         return;
      }

      if (CandleColorInteraction.applyToBlock(
         event.world, event.x, event.y, event.z, event.entityPlayer, held)) {
         event.useBlock = Event.Result.DENY;
         event.useItem = Event.Result.DENY;
         event.setCanceled(true);
      }
   }
}
