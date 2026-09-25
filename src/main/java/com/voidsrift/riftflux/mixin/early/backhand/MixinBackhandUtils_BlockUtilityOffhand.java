package com.voidsrift.riftflux.mixin.early.backhand;

import com.voidsrift.riftflux.avatar.glider.ItemGlider;
import com.voidsrift.riftflux.client.battlegear.BattlegearBackhandRenderState;
import com.voidsrift.riftflux.compat.BackhandCompat;
import com.voidsrift.riftflux.compat.BattlegearCompat;
import com.voidsrift.riftflux.terramine.ItemIceRod;
import java.util.function.BooleanSupplier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xonin.backhand.api.core.BackhandUtils;

@Mixin(value = BackhandUtils.class, remap = false)
public abstract class MixinBackhandUtils_BlockUtilityOffhand {
    private static final int BATTLE_SLOT_OFFSET = 150;
    private static final int BATTLE_WEAPON_SLOTS = 6;
    private static final ThreadLocal<Boolean> RIFTFLUX_BLOCK_UTILITY_OFFHAND = new ThreadLocal<Boolean>();

    @Inject(
            method = "getOffhandItem(Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void riftflux$hideBackhandOffhandDuringBattlemode(
            EntityPlayer player,
            CallbackInfoReturnable<ItemStack> cir) {
        if (BattlegearCompat.isBattlemode(player) && !BattlegearBackhandRenderState.isActive()) {
            // Hide Backhand's inactive slot from accessor-based consumers.
            // Its first-person return hook reads a cached ItemRenderer stack
            // directly and is gated separately while Battlegear owns the hand.
            cir.setReturnValue(null);
        }
    }

    @Inject(
            method = "useOffhandItem(Lnet/minecraft/entity/player/EntityPlayer;ZLjava/util/function/BooleanSupplier;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void riftflux$captureUtilityOffhandBlock(
            EntityPlayer player,
            boolean setItemInUse,
            BooleanSupplier action,
            CallbackInfoReturnable<Boolean> cir) {
        if (BattlegearCompat.isBattlemode(player)
                && !BattlegearBackhandRenderState.isActive()) {
            // Battlegear's selected weapon set owns the active offhand. Stop
            // Backhand before it swaps currentItem to its hidden slot.
            RIFTFLUX_BLOCK_UTILITY_OFFHAND.remove();
            cir.setReturnValue(Boolean.FALSE);
            return;
        }
        if (BattlegearBackhandRenderState.isActive()) {
            // The scoped first-person bridge redirects the slot lookup below
            // to Battlegear's selected offhand. This is rendering only; every
            // unscoped Battlegear utility action remains blocked above.
            RIFTFLUX_BLOCK_UTILITY_OFFHAND.set(Boolean.FALSE);
            return;
        }
        RIFTFLUX_BLOCK_UTILITY_OFFHAND.set(Boolean.valueOf(setItemInUse && riftflux$shouldBlockUtilityOffhand(player)));
    }

    @Redirect(
            method = "useOffhandItem(Lnet/minecraft/entity/player/EntityPlayer;ZLjava/util/function/BooleanSupplier;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lxonin/backhand/api/core/BackhandUtils;"
                            + "getOffhandSlot(Lnet/minecraft/entity/player/EntityPlayer;)I"
            ),
            remap = false
    )
    private static int riftflux$useBattlegearRenderSlot(EntityPlayer player) {
        int current = player.inventory.currentItem;
        if (BattlegearBackhandRenderState.isActive()
                && BattlegearCompat.isBattlemode(player)
                && current >= BATTLE_SLOT_OFFSET
                && current < BATTLE_SLOT_OFFSET + BATTLE_WEAPON_SLOTS) {
            return current + BATTLE_WEAPON_SLOTS;
        }
        return BackhandUtils.getOffhandSlot(player);
    }

    @Inject(
            method = "useOffhandItem(Lnet/minecraft/entity/player/EntityPlayer;ZLjava/util/function/BooleanSupplier;)Z",
            at = @At("RETURN"),
            remap = false
    )
    private static void riftflux$clearUtilityOffhandBlock(
            EntityPlayer player,
            boolean setItemInUse,
            BooleanSupplier action,
            CallbackInfoReturnable<Boolean> cir) {
        RIFTFLUX_BLOCK_UTILITY_OFFHAND.remove();
    }

    @Redirect(
            method = "useOffhandItem(Lnet/minecraft/entity/player/EntityPlayer;ZLjava/util/function/BooleanSupplier;)Z",
            at = @At(value = "INVOKE", target = "Ljava/util/function/BooleanSupplier;getAsBoolean()Z"),
            remap = false
    )
    private static boolean riftflux$skipBlockedUtilityOffhandAction(BooleanSupplier action) {
        Boolean blocked = RIFTFLUX_BLOCK_UTILITY_OFFHAND.get();
        if (blocked != null && blocked.booleanValue()) {
            return false;
        }
        BackhandCompat.beginOffhandAction();
        try {
            return action.getAsBoolean();
        } finally {
            BackhandCompat.endOffhandAction();
        }
    }

    private static boolean riftflux$shouldBlockUtilityOffhand(EntityPlayer player) {
        if (player == null || !BackhandCompat.isAvailable()) {
            return false;
        }
        ItemStack offhand = BackhandCompat.getOffhandItem(player);
        if (!riftflux$isIceRodOrGlider(offhand)) {
            return false;
        }
        ItemStack mainhand = BackhandCompat.getMainhandItem(player);
        return riftflux$isIceRodOrGlider(mainhand)
                || BackhandCompat.isMainhandUsingItem(player)
                || BackhandCompat.mainhandConsumesRightClick(mainhand);
    }

    private static boolean riftflux$isIceRodOrGlider(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        Item item = stack.getItem();
        return item instanceof ItemGlider || item instanceof ItemIceRod;
    }
}
