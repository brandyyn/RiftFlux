package com.voidsrift.riftflux.fairylights.player;

import com.voidsrift.riftflux.fairylights.util.vectormath.Point3i;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import java.util.Iterator;
import java.util.WeakHashMap;

public class PlayerData {
    private static final Point3i UNKNOWN = new Point3i();

    // WeakHashMap allows logged-out / unloaded player instances to be garbage collected automatically.
    private static final WeakHashMap<EntityPlayer, PlayerData> playerMap = new WeakHashMap<EntityPlayer, PlayerData>();

    // Only players currently holding an active fastener connection need per-tick validation.
    private static final ObjectOpenHashSet<EntityPlayer> activePlayers = new ObjectOpenHashSet<EntityPlayer>();

    private final EntityPlayer owner;

    private Point3i lastClicked;

    private PlayerData(EntityPlayer owner) {
        this.owner = owner;
        this.lastClicked = UNKNOWN;
    }

    public static PlayerData getPlayerData(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        PlayerData data = playerMap.get(player);
        if (data == null) {
            data = new PlayerData(player);
            playerMap.put(player, data);
        }
        return data;
    }

    public static void update() {
        if (activePlayers.isEmpty()) {
            return;
        }
        Iterator<EntityPlayer> iterator = activePlayers.iterator();
        while (iterator.hasNext()) {
            EntityPlayer player = iterator.next();
            PlayerData data = playerMap.get(player);
            if (data == null || data.lastClicked == UNKNOWN || player.isDead || player.worldObj == null) {
                if (data != null) {
                    data.lastClicked = UNKNOWN;
                }
                iterator.remove();
                continue;
            }
            Point3i lastClicked = data.lastClicked;
            World world = player.worldObj;
            if (!world.blockExists(lastClicked.x, lastClicked.y, lastClicked.z)
                    || world.getTileEntity(lastClicked.x, lastClicked.y, lastClicked.z) == null) {
                data.lastClicked = UNKNOWN;
                iterator.remove();
            }
        }
    }

    public static void clear() {
        activePlayers.clear();
        playerMap.clear();
    }

    public Point3i getLastClicked() {
        return lastClicked;
    }

    public boolean hasLastClicked() {
        return lastClicked != UNKNOWN;
    }

    public void setLastClicked(int x, int y, int z) {
        if (lastClicked == UNKNOWN) {
            lastClicked = new Point3i(x, y, z);
        } else {
            lastClicked.x = x;
            lastClicked.y = y;
            lastClicked.z = z;
        }
        activePlayers.add(owner);
    }

    public void setUnknownLastClicked() {
        if (lastClicked != UNKNOWN) {
            lastClicked = UNKNOWN;
            activePlayers.remove(owner);
        }
    }
}
