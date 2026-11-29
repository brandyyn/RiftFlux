package com.voidsrift.riftflux.compat;

import cpw.mods.fml.common.Loader;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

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
            // Once loading has finished the mod list is final: stop re-querying the Loader on every call
            // (54 call sites, many per tick or frame) when Battlegear is absent.
            if (Loader.instance().hasReachedState(cpw.mods.fml.common.LoaderState.AVAILABLE)) {
                checkedLoadedApi = true;
            }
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
        } catch (ClassNotFoundException ignored) {
            // Battlegear-for-Backhand omits the legacy inventory API; do not
            // activate any RiftFlux Battlegear integration for that fork.
        }
        availableCache = Boolean.FALSE;
        checkedLoadedApi = true;
        return false;
    }

    public static boolean isBattlemode(EntityPlayer player) {
        if (player == null || player.inventory == null || !isAvailable()) {
            return false;
        }
        return isBattlemodeInternal(player);
    }

    public static ItemStack getOffhandItem(EntityPlayer player) {
        if (player == null || player.inventory == null || !isAvailable()) {
            return null;
        }
        return getOffhandItemInternal(player);
    }

    private static boolean isBattlemodeInternal(EntityPlayer player) {
        return LegacyInventoryApi.isBattlemode(player);
    }

    private static ItemStack getOffhandItemInternal(EntityPlayer player) {
        return LegacyInventoryApi.getOffhandItem(player);
    }

    /** Loaded only after discovery confirms the legacy API exists; the Backhand fork omits it. */
    private static final class LegacyInventoryApi {
        private static boolean isBattlemode(EntityPlayer player) {
            return player.inventory instanceof mods.battlegear2.api.core.IInventoryPlayerBattle
                    && ((mods.battlegear2.api.core.IInventoryPlayerBattle) player.inventory).battlegear2$isBattlemode();
        }

        private static ItemStack getOffhandItem(EntityPlayer player) {
            return player.inventory instanceof mods.battlegear2.api.core.IInventoryPlayerBattle
                    ? ((mods.battlegear2.api.core.IInventoryPlayerBattle) player.inventory).battlegear2$getCurrentOffhandWeapon()
                    : null;
        }
    }
}
