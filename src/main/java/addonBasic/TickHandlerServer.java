/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.gameevent.TickEvent$ServerTickEvent
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.server.MinecraftServer
 */
package addonBasic;

import addonBasic.RpgBaseAddon;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import rpgInventory.handlers.RPGEventHooks;

public class TickHandlerServer {
    @SubscribeEvent
    public void tickStart(TickEvent.ServerTickEvent ev) {
        EntityPlayerMP player;
        for (String username : RPGEventHooks.HealerTick.keySet()) {
            if (RPGEventHooks.HealerTick.get(username) > 0) {
                RPGEventHooks.HealerTick.put(username, RPGEventHooks.HealerTick.get(username) - 1);
                continue;
            }
            player = MinecraftServer.getServer().getConfigurationManager().func_152612_a(username);
            if (player != null) continue;
            RPGEventHooks.HealerTick.remove(username);
        }
        for (String username : RPGEventHooks.HealerTick.keySet()) {
            if (RPGEventHooks.HealerTick.get(username) > 0 || (player = MinecraftServer.getServer().getConfigurationManager().func_152612_a(username)).getCurrentEquippedItem() == null || !player.getCurrentEquippedItem().getItem().equals(RpgBaseAddon.lunarStaff) || !player.isUsingItem()) continue;
            RPGEventHooks.HealerTick.put(player.getDisplayName(), 30);
            if (!(player.getHealth() < player.getMaxHealth())) continue;
            player.heal(1.0f);
        }
    }
}

