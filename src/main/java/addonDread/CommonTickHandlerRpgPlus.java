package addonDread;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;

/**
 * Minion-summon cooldown per player. Each entry holds the server tick the cooldown ends, so nothing ticks; expired
 * entries are dropped when read.
 */
public final class CommonTickHandlerRpgPlus {
    private static final Object2IntOpenHashMap<UUID> rpgPluscooldownMap = new Object2IntOpenHashMap<UUID>();

    private CommonTickHandlerRpgPlus() {
    }

    public static boolean tryStartCooldown(EntityPlayer player, int ticks) {
        UUID uuid = player == null ? null : player.getUniqueID();
        if (uuid == null) {
            return false;
        }
        synchronized (rpgPluscooldownMap) {
            if (remainingTicks(uuid) > 0) {
                return false;
            }
            if (ticks > 0) {
                rpgPluscooldownMap.put(uuid, now() + ticks);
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
            return remainingTicks(uuid);
        }
    }

    /** Caller holds the lock. Drops the entry once it has expired. */
    private static int remainingTicks(UUID uuid) {
        if (!rpgPluscooldownMap.containsKey(uuid)) {
            return 0;
        }
        int remaining = rpgPluscooldownMap.getInt(uuid) - now();
        if (remaining <= 0) {
            rpgPluscooldownMap.removeInt(uuid);
            return 0;
        }
        return remaining;
    }

    private static int now() {
        return MinecraftServer.getServer().getTickCounter();
    }
}
