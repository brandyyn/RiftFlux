package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.util.PlayerTicks;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

import java.util.List;

/**
 * Client half of {@link PlayerTicks}: ticks every player in the client world (the local player and other players in
 * view), so effects shown on other players keep working. Skipped while the game is paused, when the world does not
 * tick either.
 */
public final class PlayerTicksClient {
    private static boolean bootstrapped;

    private PlayerTicksClient() {
    }

    public static void bootstrap() {
        if (!bootstrapped) {
            bootstrapped = true;
            FMLCommonHandler.instance().bus().register(new PlayerTicksClient());
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.phase != TickEvent.Phase.START || mc.theWorld == null || mc.isGamePaused()) {
            return;
        }
        List<?> players = mc.theWorld.playerEntities;
        for (int i = 0; i < players.size(); i++) {
            PlayerTicks.dispatch((EntityPlayer) players.get(i));
        }
    }
}
