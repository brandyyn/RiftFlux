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
import java.util.HashMap;
import java.util.Map;

public class CommonTickHandlerRpgPlus {
    public static HashMap<String, Integer> rpgPluscooldownMap = new HashMap();

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent ev) {
        for (Map.Entry<String, Integer> entry : rpgPluscooldownMap.entrySet()) {
            if (entry.getValue() <= 0) continue;
            entry.setValue(entry.getValue() - 1);
        }
    }
}


