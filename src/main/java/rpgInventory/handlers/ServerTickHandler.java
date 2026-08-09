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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import rpgInventory.RpgInventoryMod;
import rpgInventory.config.RpgConfig;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.handlers.RPGEventHooks;
import rpgInventory.accessory.AccessoryRegistry.EffectType;

public class ServerTickHandler {
    private static int countdown = 20;
    public static Map<String, Integer> globalCooldownMap = new ConcurrentHashMap<String, Integer>();
    private final int lapisTimer = 400;
    private int countDownLapis = 400;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent ev) {
        this.updateGlobalCooldownMap();
        this.sendInventoryToAllAround();
        this.updateDiamondJewelryEffect();
        this.updateLapisJewelryEffect();
    }

    private void sendInventoryToAllAround() {
    }

    private void updateGlobalCooldownMap() {
        for (Map.Entry<String, Integer> entry : globalCooldownMap.entrySet()) {
            if (entry.getValue() > 0) {
                entry.setValue(entry.getValue() - 1);
            }
            if (!RpgInventoryMod.isDeveloper(entry.getKey())) continue;
            entry.setValue(0);
        }
    }

    private void updateDiamondJewelryEffect() {
        for (String username : RPGEventHooks.DiamondTick.keySet()) {
            if (RPGEventHooks.DiamondTick.get(username) > 0) {
                RPGEventHooks.DiamondTick.put(username, RPGEventHooks.DiamondTick.get(username) - 1);
                continue;
            }
            EntityPlayerMP player = MinecraftServer.getServer().getConfigurationManager().func_152612_a(username);
            if (player == null) {
                RPGEventHooks.DiamondTick.remove(username);
                continue;
            }
            PlayerRpgInventory rpginv = PlayerRpgInventory.get((EntityPlayer)player);
            if (rpginv == null) continue;
            double healingPercent = RPGEventHooks.sum(rpginv, EffectType.HEALING);
            int delay = Math.max(1, (int)Math.round(75.0D / (1.0D + healingPercent / 100.0D)));
            RPGEventHooks.DiamondTick.put(player.getDisplayName(), delay);
            if (!(player.getHealth() < player.getMaxHealth())) continue;
            player.heal(1.0f);
        }
    }

    private void updateLapisJewelryEffect() {
        for (String username : RPGEventHooks.LapisTick.keySet()) {
            if (RPGEventHooks.LapisTick.get(username) > 0) {
                RPGEventHooks.LapisTick.put(username, RPGEventHooks.LapisTick.get(username) - 1);
                continue;
            }
            EntityPlayerMP player = MinecraftServer.getServer().getConfigurationManager().func_152612_a(username);
            if (player == null) {
                RPGEventHooks.LapisTick.remove(username);
                continue;
            }
            PlayerRpgInventory rpginv = PlayerRpgInventory.get((EntityPlayer)player);
            if (rpginv == null) continue;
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
            if (!RpgConfig.instance.lapisWeaponRepair || player.getCurrentEquippedItem() == null) continue;
            ItemStack stack = player.getCurrentEquippedItem();
            --this.countDownLapis;
            if (!stack.isItemDamaged() || stack.stackSize != 1 || stack.getMaxStackSize() != 1 || stack.getItemDamage() > stack.getMaxDamage() || this.countDownLapis > 0) continue;
            stack.setItemDamage(stack.getItemDamage() - heal);
            this.countDownLapis = 400;
        }
    }
}
