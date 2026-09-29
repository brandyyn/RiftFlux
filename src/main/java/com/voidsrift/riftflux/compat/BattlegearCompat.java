package com.voidsrift.riftflux.compat;

import cpw.mods.fml.common.Loader;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Method;

public final class BattlegearCompat {
    private static Boolean availableCache;
    private static boolean checkedLoadedApi;

    private BattlegearCompat() {
    }

    public static boolean isAvailable() {
        if (Boolean.TRUE.equals(availableCache)) {
            return true;
        }
        if (checkedLoadedApi) {
            return false;
        }

        if (!Loader.isModLoaded("battlegear2")) {
            // Coremod queries can happen before Forge has discovered this
            // mod. Do not let that early negative result permanently disable
            // the left-hand slot lookup after Battlegear finishes loading.
            availableCache = Boolean.FALSE;
            return false;
        }

        // A previous negative result may have been cached before the mod list
        // was complete. Recheck once Loader reports Battlegear as present.
        availableCache = null;
        try {
            Class.forName(
                    "mods.battlegear2.api.core.IInventoryPlayerBattle",
                    false,
                    BattlegearCompat.class.getClassLoader()
            );
            availableCache = Boolean.TRUE;
            checkedLoadedApi = true;
            return true;
        } catch (Throwable ignored) {
            // Battlegear-for-Backhand omits the legacy inventory API; do not
            // activate any RiftFlux Battlegear integration for that fork.
        }
        availableCache = Boolean.FALSE;
        checkedLoadedApi = true;
        return false;
    }

    public static boolean isBattlemode(EntityPlayer player) {
        if (!isAvailable() || player == null) {
            return false;
        }
        return isBattlemodeInternal(player);
    }

    public static ItemStack getOffhandItem(EntityPlayer player) {
        if (!isAvailable() || player == null) {
            return null;
        }
        return getOffhandItemInternal(player);
    }

    private static boolean isBattlemodeInternal(EntityPlayer player) {
        Object result = invokeInventoryMethod(player, "battlegear2$isBattlemode");
        return result instanceof Boolean && ((Boolean) result).booleanValue();
    }

    private static ItemStack getOffhandItemInternal(EntityPlayer player) {
        Object result = invokeInventoryMethod(player, "battlegear2$getCurrentOffhandWeapon");
        return result instanceof ItemStack ? (ItemStack) result : null;
    }

    private static Object invokeInventoryMethod(EntityPlayer player, String methodName) {
        if (player == null || player.inventory == null) {
            return null;
        }

        try {
            Method method = player.inventory.getClass().getMethod(methodName);
            return method.invoke(player.inventory);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
