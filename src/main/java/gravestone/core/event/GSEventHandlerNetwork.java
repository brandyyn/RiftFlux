package gravestone.core.event;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import gravestone.core.MobHandler;
import gravestone.core.compatibility.GSCompatibilityBaubles;

public class GSEventHandlerNetwork {
   @SubscribeEvent
   public void playerTick(cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent event) {
      // Players can move every tick; bucket membership changes only at chunk boundaries.
      if (event.side == cpw.mods.fml.relauncher.Side.SERVER
            && event.phase == cpw.mods.fml.common.gameevent.TickEvent.Phase.END) {
         gravestone.core.GravePlayerIndex.update(event.player);
      }
   }

   @SubscribeEvent
   public void playerLoggedOut(cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent event) {
      gravestone.core.GravePlayerIndex.remove(event.player);
   }
   @SubscribeEvent
   public void playerLoggedInEvent(PlayerLoggedInEvent event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
         MobHandler.setMobSpawnTime(event.player);
      }

   }

   @SubscribeEvent
   public void playerRespawnEvent(PlayerRespawnEvent event) {
      if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
         MobHandler.setMobSpawnTime(event.player);
         GSCompatibilityBaubles.syncAfterRespawn(event.player);
      }

   }
}
