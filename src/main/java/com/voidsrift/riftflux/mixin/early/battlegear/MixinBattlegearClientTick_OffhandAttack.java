package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.BattlegearDualWieldAttack;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The native tick handler uses the offhand independently of rightClickMouse. */
@Pseudo
@Mixin(targets = "mods.battlegear2.client.BattlegearClientTickHandeler", remap = false)
public abstract class MixinBattlegearClientTick_OffhandAttack {
    // The Backhand edition removed Battlegear's native offhand-use method;
    // Backhand owns offhand attacks there, so this hook is intentionally optional.
    @Inject(method = "tryCheckUseItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void riftflux$attackInsteadOfUsing(ItemStack offhand, EntityPlayer player, CallbackInfo ci) {
        if (!BattlegearDualWieldAttack.hasRightClickAttackWeapons(player)) return;
        // rightClickMouse owns both the attack and its immediate local swing.
        // Native tick use would otherwise start blocking or swing a second time.
        ci.cancel();
    }
}
