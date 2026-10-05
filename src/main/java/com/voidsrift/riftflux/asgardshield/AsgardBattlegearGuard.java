package com.voidsrift.riftflux.asgardshield;

import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** Loaded only after the optional Battlegear dedicated-slot API is available. */
public final class AsgardBattlegearGuard {
    private AsgardBattlegearGuard() {}

    public static ItemStack getEquipped(EntityPlayer player) {
        if (!((IBattlePlayer) player).battlegear2$isBattlemode()) {
            return null;
        }
        ItemStack stack = ((IInventoryPlayerBattle) player.inventory).battlegear2$getCurrentOffhandWeapon();
        return stack != null && stack.getItem() instanceof ItemAsgardShield ? stack : null;
    }

    public static ItemStack getActive(EntityPlayer player) {
        return ((IBattlePlayer) player).battlegear2$isBlockingWithShield()
                && !AsgardShieldState.isGuardBroken(player) ? getEquipped(player) : null;
    }

    public static void stop(EntityPlayer player) {
        if (getEquipped(player) != null) {
            ((IBattlePlayer) player).battlegear2$setBlockingWithShield(false);
        }
    }

    public static void changed(EntityPlayer player, ItemStack stack) {
        if (getEquipped(player) == stack) {
            ((IInventoryPlayerBattle) player.inventory).battlegear2$setDirty(true);
        }
    }

    public static boolean destroy(EntityPlayer player, ItemStack stack) {
        if (getEquipped(player) != stack) {
            return false;
        }
        stop(player);
        mods.battlegear2.api.core.BattlegearUtils.setPlayerOffhandItem(player, null);
        net.minecraftforge.event.ForgeEventFactory.onPlayerDestroyItem(player, stack);
        return true;
    }
}
