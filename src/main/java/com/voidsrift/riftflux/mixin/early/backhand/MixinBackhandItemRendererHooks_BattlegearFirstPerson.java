package com.voidsrift.riftflux.mixin.early.backhand;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.client.battlegear.BattlegearBackhandRenderState;
import com.voidsrift.riftflux.compat.BattlegearCompat;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import mods.battlegear2.api.core.IOffhandRender;
import mods.battlegear2.api.shield.IShield;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xonin.backhand.client.utils.BackhandRenderHelper;

/** Splits first-person ownership: Battlegear draws shields/fists, Backhand draws ordinary items. */
@Pseudo
@Mixin(targets = "xonin.backhand.client.hooks.ItemRendererHooks", remap = false)
public abstract class MixinBackhandItemRendererHooks_BattlegearFirstPerson {
    @Unique
    private static boolean riftflux$overrodeBackhandCache;
    @Unique
    private static ItemStack riftflux$previousBackhandItem;
    @Unique
    private static float riftflux$previousBackhandProgress;
    @Unique
    private static float riftflux$previousBackhandPrevProgress;

    @Inject(
            method = "renderOffhandReturn(F)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void riftflux$leaveFirstPersonOffhandToBattlegear(float frame, CallbackInfo ci) {
        if (BattlegearBackhandRenderState.isActive()) {
            // The nested Backhand ItemRenderer reaches this same RETURN hook.
            ci.cancel();
            return;
        }

        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (BattlegearCompat.isBattlemode(player)) {
            ItemStack offhand = ((IInventoryPlayerBattle) player.inventory)
                    .battlegear2$getCurrentOffhandWeapon();
            if (offhand == null || offhand.getItem() instanceof IShield) {
                ci.cancel();
                return;
            }

            // Backhand's own inventory update is intentionally blocked while
            // Battlegear owns the offhand, leaving this renderer's vanilla
            // cache empty. Supply Battlegear's selected stack only for this
            // render pass; the WrapOperation below still performs the actual
            // slot swap and preserves Backhand's native transform.
            AccessorItemRenderer_BattlegearBackhand backhandRenderer =
                    (AccessorItemRenderer_BattlegearBackhand) BackhandRenderHelper.itemRenderer;
            IOffhandRender battlegearRenderer =
                    (IOffhandRender) Minecraft.getMinecraft().entityRenderer.itemRenderer;
            riftflux$previousBackhandItem = backhandRenderer.riftflux$getItemToRender();
            riftflux$previousBackhandProgress = backhandRenderer.riftflux$getEquippedProgress();
            riftflux$previousBackhandPrevProgress = backhandRenderer.riftflux$getPrevEquippedProgress();
            backhandRenderer.riftflux$setItemToRender(offhand);
            backhandRenderer.riftflux$setEquippedProgress(
                    battlegearRenderer.battlegear2$getEquippedOffHandProgress());
            backhandRenderer.riftflux$setPrevEquippedProgress(
                    battlegearRenderer.battlegear2$getPrevEquippedOffHandProgress());
            riftflux$overrodeBackhandCache = true;
        }
    }

    @Inject(method = "renderOffhandReturn(F)V", at = @At("RETURN"), remap = false)
    private static void riftflux$restoreBackhandRenderCache(float frame, CallbackInfo ci) {
        // A nested Backhand ItemRenderer call is cancelled at HEAD while the
        // render scope is active. Only the outer hook owns this saved cache.
        if (!riftflux$overrodeBackhandCache || BattlegearBackhandRenderState.isActive()) {
            return;
        }
        AccessorItemRenderer_BattlegearBackhand backhandRenderer =
                (AccessorItemRenderer_BattlegearBackhand) BackhandRenderHelper.itemRenderer;
        backhandRenderer.riftflux$setItemToRender(riftflux$previousBackhandItem);
        backhandRenderer.riftflux$setEquippedProgress(riftflux$previousBackhandProgress);
        backhandRenderer.riftflux$setPrevEquippedProgress(riftflux$previousBackhandPrevProgress);
        riftflux$previousBackhandItem = null;
        riftflux$overrodeBackhandCache = false;
    }

    @WrapOperation(
            method = "renderOffhandReturn(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lxonin/backhand/api/core/BackhandUtils;"
                            + "useOffhandItem(Lnet/minecraft/entity/player/EntityPlayer;ZLjava/lang/Runnable;)V"
            ),
            remap = false,
            require = 2
    )
    private static void riftflux$renderBattlegearItemWithBackhand(
            EntityPlayer player,
            boolean syncSlot,
            Runnable action,
            Operation<Void> original) {
        if (!BattlegearCompat.isBattlemode(player)) {
            original.call(player, syncSlot, action);
            return;
        }

        BattlegearBackhandRenderState.begin();
        try {
            original.call(player, syncSlot, action);
        } finally {
            BattlegearBackhandRenderState.end();
        }
    }
}
