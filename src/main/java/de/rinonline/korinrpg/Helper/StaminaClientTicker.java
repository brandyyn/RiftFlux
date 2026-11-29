package de.rinonline.korinrpg.Helper;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import de.rinonline.korinrpg.Helper.NBT.RINPlayer2;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Client half of DSS stamina: only the local player's bar fade and sprint-key release. Other players'
 * stamina has no client-side use, so they are never ticked here.
 */
@SideOnly(Side.CLIENT)
public final class StaminaClientTicker {
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            return;
        }
        RINPlayer2 props = RINPlayer2.get(player);
        if (props != null) {
            props.onUpdate();
        }
    }
}
