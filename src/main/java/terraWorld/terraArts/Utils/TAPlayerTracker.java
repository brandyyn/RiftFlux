package terraWorld.terraArts.Utils;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.Clone;

public final class TAPlayerTracker {
    @SubscribeEvent
    public void onClone(Clone event) {
        TAUtils.removeInventory(event.original);
        TAUtils.removeInventory(event.entityPlayer);
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        TAUtils.reloadInventory(event.player).getLoadout();
    }

    @SubscribeEvent
    public void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        // Rebuild from Baubles' world-bound inventory after a dimension
        // transition so no old TerraArts cache survives the boundary.
        TAUtils.reloadInventory(event.player).getLoadout();
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        TAUtils.removeInventory(event.player);
    }
}
