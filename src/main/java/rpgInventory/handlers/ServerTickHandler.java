/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.gameevent.TickEvent$ServerTickEvent
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.server.MinecraftServer
 */
package rpgInventory.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import java.util.UUID;
import rpgInventory.RpgInventoryMod;
import rpgInventory.accessory.AccessoryRegistry;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.handlers.RPGEventHooks;
import rpgInventory.accessory.AccessoryRegistry.EffectType;

public class ServerTickHandler {
    /**
     * Class ability energy cooldown: the server tick at which each player's cooldown ends. A deadline rather than a
     * remaining count, so nothing has to count every entry down each tick; expired entries are dropped when read.
     */
    private static final Object2IntOpenHashMap<UUID> globalCooldownMap = new Object2IntOpenHashMap<UUID>();

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent ev) {
        if (ev.phase != TickEvent.Phase.END) return;
        this.updateDiamondJewelryEffect();
        if (!RPGEventHooks.ToolRepairTick.isEmpty()) {
            this.updateConfiguredToolRepairEffect();
        }
    }

    /**
     * Healing jewellery. Each entry holds the server tick of the wearer's next heal (0: as soon as possible), so
     * waiting entries are only compared; they used to be decremented every tick.
     */
    private void updateDiamondJewelryEffect() {
        if (RPGEventHooks.DiamondTick.isEmpty()) {
            return;
        }
        int now = net.minecraft.server.MinecraftServer.getServer().getTickCounter();
        synchronized (RPGEventHooks.DiamondTick) {
            ObjectIterator<Object2IntMap.Entry<UUID>> iterator =
                    RPGEventHooks.DiamondTick.object2IntEntrySet().fastIterator();
            while (iterator.hasNext()) {
                Object2IntMap.Entry<UUID> entry = iterator.next();
                if (now < entry.getIntValue()) {
                    continue;
                }
                EntityPlayerMP player = findOnlinePlayer(entry.getKey());
                if (player == null) {
                    iterator.remove();
                    continue;
                }
                PlayerRpgInventory rpginv = PlayerRpgInventory.get((EntityPlayer)player);
                if (rpginv == null) {
                    iterator.remove();
                    continue;
                }
                double healingPercent = RPGEventHooks.sum(rpginv, EffectType.HEALING);
                if (healingPercent <= 0.0D) {
                    iterator.remove();
                    continue;
                }
                int delay = Math.max(1, (int)Math.round(75.0D / (1.0D + healingPercent / 100.0D)));
                entry.setValue(now + delay);
                if (player.getHealth() < player.getMaxHealth()) {
                    player.heal(1.0f);
                }
            }
        }
    }

    private void updateConfiguredToolRepairEffect() {
        int now = net.minecraft.server.MinecraftServer.getServer().getTickCounter();
        synchronized (RPGEventHooks.ToolRepairTick) {
            ObjectIterator<Object2ObjectMap.Entry<UUID, RPGEventHooks.ToolRepairTickState>> iterator =
                    RPGEventHooks.ToolRepairTick.object2ObjectEntrySet().fastIterator();
            while (iterator.hasNext()) {
                Object2ObjectMap.Entry<UUID, RPGEventHooks.ToolRepairTickState> entry = iterator.next();
                RPGEventHooks.ToolRepairTickState state = entry.getValue();
                if (now < state.nextDue()) {
                    continue;
                }
                EntityPlayerMP player = findOnlinePlayer(entry.getKey());
                if (player == null) {
                    iterator.remove();
                    continue;
                }
                PlayerRpgInventory inventory = PlayerRpgInventory.get((EntityPlayer)player);
                if (inventory == null || !state.synchronize(inventory, now)) {
                    iterator.remove();
                    continue;
                }
                // No damaged tool: the due repairs are skipped, but the wearer stays scheduled. The entry
                // is only dropped when the accessories change (see RPGEventHooks.syncToolRepairMap).
                ItemStack stack = findDamagedTool(player);
                boolean daytime = player.worldObj.isDaytime();
                for (int slot = 0; slot < 4; slot++) {
                    int deadline = state.getDeadline(slot);
                    if (deadline <= 0 || now < deadline) {
                        continue;
                    }
                    ItemStack accessory = state.getAccessory(slot);
                    state.setDeadline(slot, now + AccessoryRegistry.getToolRepairIntervalTicks(accessory));
                    if (stack == null) {
                        continue;
                    }
                    double repairAmount = AccessoryRegistry.getToolRepairAmount(accessory, daytime, false);
                    EffectType skyEffect = daytime ? EffectType.SKY_DAY_REPAIR : EffectType.SKY_NIGHT_REPAIR;
                    double skyRepairAmount = AccessoryRegistry.get(accessory, skyEffect);
                    if (skyRepairAmount > 0.0D && canSeeSky(player)) {
                        repairAmount += skyRepairAmount;
                    }
                    if (repairAmount <= 0.0D) {
                        continue;
                    }
                    stack.setItemDamage(Math.max(0, stack.getItemDamage() - (int)repairAmount));
                }
            }
        }
    }

    static ItemStack findDamagedTool(EntityPlayer player) {
        if (player == null || player.inventory == null || player.inventory.mainInventory == null) {
            return null;
        }
        for (ItemStack stack : player.inventory.mainInventory) {
            if (stack != null && stack.isItemStackDamageable() && stack.isItemDamaged()
                    && stack.getItem().isRepairable() && stack.stackSize == 1
                    && stack.getMaxStackSize() == 1 && stack.getItemDamage() <= stack.getMaxDamage()) {
                return stack;
            }
        }
        return null;
    }

    private static boolean canSeeSky(EntityPlayer player) {
        int x = MathHelper.floor_double(player.posX);
        int y = MathHelper.floor_double(player.posY);
        int z = MathHelper.floor_double(player.posZ);
        return player.worldObj.canBlockSeeTheSky(x, y, z);
    }

    public static boolean tryStartGlobalCooldown(EntityPlayer player, int ticks) {
        UUID uuid = player == null ? null : player.getUniqueID();
        if (uuid == null) {
            return false;
        }
        synchronized (globalCooldownMap) {
            if (RpgInventoryMod.isDeveloper(player.getDisplayName())) {
                globalCooldownMap.removeInt(uuid);
                return true;
            }
            if (remainingTicks(uuid) > 0) {
                return false;
            }
            if (ticks > 0) {
                globalCooldownMap.put(uuid, now() + ticks);
            } else {
                globalCooldownMap.removeInt(uuid);
            }
            return true;
        }
    }

    public static int getGlobalCooldown(EntityPlayer player) {
        return player == null ? 0 : getGlobalCooldown(player.getUniqueID());
    }

    public static int getGlobalCooldown(UUID uuid) {
        if (uuid == null) {
            return 0;
        }
        synchronized (globalCooldownMap) {
            return remainingTicks(uuid);
        }
    }

    /** Caller holds the lock. Drops the entry once it has expired. */
    private static int remainingTicks(UUID uuid) {
        if (!globalCooldownMap.containsKey(uuid)) {
            return 0;
        }
        int remaining = globalCooldownMap.getInt(uuid) - now();
        if (remaining <= 0) {
            globalCooldownMap.removeInt(uuid);
            return 0;
        }
        return remaining;
    }

    /** Server tick counter; the cooldown only exists on the logical server (0 on a client without one). */
    private static int now() {
        net.minecraft.server.MinecraftServer server = net.minecraft.server.MinecraftServer.getServer();
        return server == null ? 0 : server.getTickCounter();
    }

    private static EntityPlayerMP findOnlinePlayer(UUID uuid) {
        return RPGEventHooks.findOnlinePlayer(uuid);
    }
}
