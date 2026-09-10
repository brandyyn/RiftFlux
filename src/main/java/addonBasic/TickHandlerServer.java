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

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import rpgInventory.handlers.RPGEventHooks;
import java.util.UUID;

public class TickHandlerServer {
    @SubscribeEvent
    public void tickStart(TickEvent.ServerTickEvent ev) {
        if (ev.phase != TickEvent.Phase.END) return;
        synchronized (RPGEventHooks.HealerTick) {
            ObjectIterator<Object2IntMap.Entry<UUID>> iterator =
                    RPGEventHooks.HealerTick.object2IntEntrySet().fastIterator();
            while (iterator.hasNext()) {
                Object2IntMap.Entry<UUID> entry = iterator.next();
                int remaining = entry.getIntValue() - 1;
                if (remaining <= 0) {
                    iterator.remove();
                } else {
                    entry.setValue(remaining);
                }
            }
        }
    }
}
