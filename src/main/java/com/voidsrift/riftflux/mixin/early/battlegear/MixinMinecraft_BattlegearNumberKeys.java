package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearNumberKeyHandler;
import com.voidsrift.riftflux.mixin.accessor.PlayerControllerMPAccessor;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.InventoryPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Keeps vanilla number-key selection usable while Battlegear is active.
 *
 * Battlegear stores its selected weapon-set slots in the extended 150-155
 * range.  Vanilla's runTick hotbar loop is therefore the correct boundary:
 * consume the pressed key there, switch to the normal 0-8 slot, and let the
 * normal controller sync send the held-item change to the server.
 */
@Mixin(Minecraft.class)
public abstract class MixinMinecraft_BattlegearNumberKeys {
    /**
     * Own the wheel transition while Battlegear is in battle mode.  Letting
     * vanilla call InventoryPlayer.changeCurrentItem leaves Battlegear's
     * extended 150-152 selection and the normal hotbar/dual-hotbar sync paths
     * competing for currentItem, which can replay the previous weapon set or
     * advance twice when the server sync arrives in the same tick.
     */
    @Redirect(
            method = "runTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/InventoryPlayer;changeCurrentItem(I)V"
            )
    )
    private void riftflux$changeBattleSlotOnce(InventoryPlayer inventory, int wheel) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (minecraft.thePlayer == null
                || inventory != minecraft.thePlayer.inventory
                || !(inventory instanceof IInventoryPlayerBattle)
                || !((IInventoryPlayerBattle) inventory).battlegear2$isBattlemode()) {
            inventory.changeCurrentItem(wheel);
            return;
        }

        int direction = wheel > 0 ? 1 : -1;
        int slot = inventory.currentItem - direction;
        while (slot < IInventoryPlayerBattle.OFFSET) {
            slot += IInventoryPlayerBattle.WEAPON_SETS;
        }
        while (slot >= IInventoryPlayerBattle.OFFSET + IInventoryPlayerBattle.WEAPON_SETS) {
            slot -= IInventoryPlayerBattle.WEAPON_SETS;
        }
        inventory.currentItem = slot;
        if (minecraft.playerController instanceof PlayerControllerMPAccessor) {
            // Only emit C09 here.  updateController() also drains inbound
            // packets, which can replay an older BattlegearSyncItemPacket and
            // visibly snap the wheel selection back for one tick.
            ((PlayerControllerMPAccessor) minecraft.playerController).riftflux$syncCurrentPlayItem();
        }
    }

    @Redirect(
            method = "runTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/settings/KeyBinding;isPressed()Z"
            )
    )
    private boolean riftflux$selectNormalHotbar(KeyBinding binding) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (!ModConfig.battlegearNumberKeysSelectInventory
                || minecraft.currentScreen != null
                || minecraft.thePlayer == null
                || minecraft.gameSettings == null
                || !(minecraft.thePlayer.inventory instanceof IInventoryPlayerBattle)
                || !((IInventoryPlayerBattle) minecraft.thePlayer.inventory).battlegear2$isBattlemode()) {
            return binding.isPressed();
        }

        KeyBinding[] hotbarKeys = minecraft.gameSettings.keyBindsHotbar;
        int hotbarIndex = -1;
        for (int index = 0; index < hotbarKeys.length && index < 9; index++) {
            if (hotbarKeys[index] == binding) {
                hotbarIndex = index;
                break;
            }
        }

        if (hotbarIndex < 0) {
            return binding.isPressed();
        }

        // Consume the queued press so vanilla's loop does not process it a
        // second time, then select the ordinary hotbar slot.
        boolean pressed = binding.isPressed();
        if (pressed) {
            BattlegearNumberKeyHandler.markNormalHotbarSelection(hotbarIndex);
            minecraft.thePlayer.inventory.currentItem = hotbarIndex;
            if (minecraft.playerController != null) {
                minecraft.playerController.updateController();
            }
        }
        return false;
    }
}
