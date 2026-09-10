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
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import java.util.UUID;
import rpgInventory.RpgInventoryMod;
import rpgInventory.config.RpgConfig;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.handlers.RPGEventHooks;
import rpgInventory.accessory.AccessoryRegistry.EffectType;

public class ServerTickHandler {
    private static int countdown = 20;
    public static final Object2IntOpenHashMap<UUID> globalCooldownMap = new Object2IntOpenHashMap<UUID>();
    private final int lapisTimer = 400;
    private int countDownLapis = 400;

    static {
        globalCooldownMap.defaultReturnValue(0);
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent ev) {
        if (ev.phase != TickEvent.Phase.END) return;
        this.updateGlobalCooldownMap();
        this.sendInventoryToAllAround();
        this.updateDiamondJewelryEffect();
        this.updateLapisJewelryEffect();
    }

    private void sendInventoryToAllAround() {
    }

    private void updateGlobalCooldownMap() {
        synchronized (globalCooldownMap) {
            ObjectIterator<Object2IntMap.Entry<UUID>> iterator =
                    globalCooldownMap.object2IntEntrySet().fastIterator();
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

    private void updateDiamondJewelryEffect() {
        synchronized (RPGEventHooks.DiamondTick) {
            ObjectIterator<Object2IntMap.Entry<UUID>> iterator =
                    RPGEventHooks.DiamondTick.object2IntEntrySet().fastIterator();
            while (iterator.hasNext()) {
                Object2IntMap.Entry<UUID> entry = iterator.next();
                int remaining = entry.getIntValue();
                if (remaining > 0) {
                    entry.setValue(remaining - 1);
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
                entry.setValue(delay);
                if (player.getHealth() < player.getMaxHealth()) {
                    player.heal(1.0f);
                }
            }
        }
    }

    private void updateLapisJewelryEffect() {
        synchronized (RPGEventHooks.LapisTick) {
            ObjectIterator<Object2IntMap.Entry<UUID>> iterator =
                    RPGEventHooks.LapisTick.object2IntEntrySet().fastIterator();
            while (iterator.hasNext()) {
                Object2IntMap.Entry<UUID> entry = iterator.next();
                if (entry.getIntValue() > 0) {
                    entry.setValue(entry.getIntValue() - 1);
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
                int heal = 0;
                if (rpginv.getNecklace() != null && rpginv.getNecklace().getItem().equals(RpgInventoryMod.necklap)) {
                    ++heal;
                }
                if (rpginv.getGloves() != null && rpginv.getGloves().getItem().equals(RpgInventoryMod.gloveslap)) {
                    ++heal;
                }
                if (rpginv.getRing1() != null && rpginv.getRing1().getItem().equals(RpgInventoryMod.ringlap)) {
                    ++heal;
                }
                if (rpginv.getRing2() != null && rpginv.getRing2().getItem().equals(RpgInventoryMod.ringlap)) {
                    ++heal;
                }
                if (heal == 0) {
                    iterator.remove();
                    continue;
                }
                if (!RpgConfig.instance.lapisWeaponRepair || player.getCurrentEquippedItem() == null) {
                    continue;
                }
                ItemStack stack = player.getCurrentEquippedItem();
                --this.countDownLapis;
                if (stack.isItemDamaged()
                        && stack.stackSize == 1
                        && stack.getMaxStackSize() == 1
                        && stack.getItemDamage() <= stack.getMaxDamage()
                        && this.countDownLapis <= 0) {
                    stack.setItemDamage(stack.getItemDamage() - heal);
                    this.countDownLapis = 400;
                }
            }
        }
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
            int remaining = globalCooldownMap.getInt(uuid);
            if (remaining > 0) {
                return false;
            }
            if (ticks > 0) {
                globalCooldownMap.put(uuid, ticks);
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
            return globalCooldownMap.getInt(uuid);
        }
    }

    private static EntityPlayerMP findOnlinePlayer(UUID uuid) {
        if (uuid == null || MinecraftServer.getServer() == null
                || MinecraftServer.getServer().getConfigurationManager() == null) {
            return null;
        }
        for (Object object : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
            if (object instanceof EntityPlayerMP && uuid.equals(((EntityPlayerMP)object).getUniqueID())) {
                return (EntityPlayerMP)object;
            }
        }
        return null;
    }
}
