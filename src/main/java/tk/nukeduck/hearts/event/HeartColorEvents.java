package tk.nukeduck.hearts.event;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import tk.nukeduck.hearts.HeartColorInteraction;
import tk.nukeduck.hearts.registry.HeartsBlocks;

public final class HeartColorEvents {
    @SubscribeEvent(priority=EventPriority.HIGHEST, receiveCanceled=true)
    public void recolorHeartBlock(PlayerInteractEvent event) {
        if (event == null || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK
                || event.entityPlayer == null || event.world == null) {
            return;
        }

        if (event.world.getBlock(event.x, event.y, event.z) != HeartsBlocks.crystal
                && event.world.getBlock(event.x, event.y, event.z) != HeartsBlocks.lantern) {
            return;
        }

        if (event.world.isRemote) {
            return;
        }

        ItemStack held = event.entityPlayer.getHeldItem();
        if (!HeartColorInteraction.isRune(held)) {
            return;
        }

        if (HeartColorInteraction.applyToBlock(
                event.world, event.x, event.y, event.z, event.entityPlayer, held)) {
            event.useBlock = Event.Result.DENY;
            event.useItem = Event.Result.DENY;
            event.setCanceled(true);
        }
    }
}
