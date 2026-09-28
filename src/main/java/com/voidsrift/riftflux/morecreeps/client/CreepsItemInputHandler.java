package com.voidsrift.riftflux.morecreeps.client;

import com.voidsrift.riftflux.morecreeps.item.ItemGun;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * Makes the Gun fire once per click. Minecraft repeats the use action every 4 ticks while right click is held; the
 * repeat is cancelled on the client until the button has been released. Registered on the Forge bus (interact
 * event) and the FML bus (client tick) by {@link MoreCreepsClient}. The server enforces the Gun cooldown on its own.
 */
@SideOnly(Side.CLIENT)
public final class CreepsItemInputHandler {
    /** True once the use button has been released since the last shot. */
    private boolean armed = true;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !armed
                && !Minecraft.getMinecraft().gameSettings.keyBindUseItem.getIsKeyPressed()) {
            armed = true;
        }
    }

    @SubscribeEvent
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR || !event.entityPlayer.worldObj.isRemote) {
            return;
        }
        ItemStack held = event.entityPlayer.getCurrentEquippedItem();
        if (held == null || !(held.getItem() instanceof ItemGun)) {
            return;
        }
        if (armed) {
            armed = false;
        } else {
            event.setCanceled(true);
        }
    }
}
