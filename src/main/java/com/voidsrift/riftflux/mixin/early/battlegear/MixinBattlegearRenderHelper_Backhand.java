package com.voidsrift.riftflux.mixin.early.battlegear;

import mods.battlegear2.api.core.IInventoryPlayerBattle;
import mods.battlegear2.api.shield.IShield;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xonin.backhand.client.utils.BackhandRenderHelper;

/** Keep Backhand's ordinary offhand item render, but leave fists and shields to Battlegear. */
@Pseudo
@Mixin(targets = "mods.battlegear2.client.utils.BattlegearRenderHelper", remap = false)
public abstract class MixinBattlegearRenderHelper_Backhand {
    @Inject(
            method = "renderItemInFirstPerson(FLnet/minecraft/client/Minecraft;"
                    + "Lnet/minecraft/client/renderer/ItemRenderer;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void riftflux$leaveOrdinaryOffhandItemToBackhand(
            float frame,
            Minecraft mc,
            ItemRenderer itemRenderer,
            CallbackInfo ci
    ) {
        // Backhand's nested ItemRenderer call must not recurse into the
        // Battlegear helper or draw its offhand a second time.
        if (itemRenderer == BackhandRenderHelper.itemRenderer) {
            ci.cancel();
            return;
        }

        EntityPlayer player = mc.thePlayer;
        if (player == null || player.inventory == null
                || !((mods.battlegear2.api.core.IBattlePlayer) player).battlegear2$isBattlemode()) {
            return;
        }

        ItemStack offhand = ((IInventoryPlayerBattle) player.inventory)
                .battlegear2$getCurrentOffhandWeapon();
        if (offhand != null && !(offhand.getItem() instanceof IShield)) {
            // Keep Backhand's native backhand-style transform for ordinary
            // items. Battlegear's native path remains responsible for the
            // empty fist and shield, with LeftArm mixin applied to the fist.
            ci.cancel();
        }
    }
}
