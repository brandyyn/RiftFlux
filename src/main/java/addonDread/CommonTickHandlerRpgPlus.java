/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.gameevent.TickEvent$ServerTickEvent
 */
package addonDread;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;

public class CommonTickHandlerRpgPlus {
    public static final Object2IntOpenHashMap<UUID> rpgPluscooldownMap =
            new Object2IntOpenHashMap<UUID>();

    static {
        rpgPluscooldownMap.defaultReturnValue(0);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent ev) {
        if (ev.phase != TickEvent.Phase.END) return;
        synchronized (rpgPluscooldownMap) {
            ObjectIterator<Object2IntMap.Entry<UUID>> iterator =
                    rpgPluscooldownMap.object2IntEntrySet().fastIterator();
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

    public static boolean tryStartCooldown(EntityPlayer player, int ticks) {
        UUID uuid = player == null ? null : player.getUniqueID();
        if (uuid == null) {
            return false;
        }
        synchronized (rpgPluscooldownMap) {
            if (rpgPluscooldownMap.getInt(uuid) > 0) {
                return false;
            }
            if (ticks > 0) {
                rpgPluscooldownMap.put(uuid, ticks);
            } else {
                rpgPluscooldownMap.removeInt(uuid);
            }
            return true;
        }
    }

    public static int getCooldown(EntityPlayer player) {
        UUID uuid = player == null ? null : player.getUniqueID();
        if (uuid == null) {
            return 0;
        }
        synchronized (rpgPluscooldownMap) {
            return rpgPluscooldownMap.getInt(uuid);
        }
    }
}
