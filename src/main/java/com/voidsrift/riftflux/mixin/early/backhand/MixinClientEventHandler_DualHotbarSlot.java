package com.voidsrift.riftflux.mixin.early.backhand;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.voidsrift.riftflux.compat.BattlegearCompat;
import com.voidsrift.riftflux.dualhotbar.DualHotbarConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderLivingEvent;
import xonin.backhand.api.core.BackhandUtils;
import xonin.backhand.client.ClientEventHandler;

/** Hides Backhand's duplicate HUD row while Battlegear battle slots are active. */
@Mixin(value = ClientEventHandler.class, remap = false)
public abstract class MixinClientEventHandler_DualHotbarSlot {

    private static final ThreadLocal<Boolean> RIFTFLUX_PUSHED = new ThreadLocal<Boolean>() {
        @Override
        protected Boolean initialValue() {
            return Boolean.FALSE;
        }
    };

    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true, remap = false)
    private static void riftflux$pushLowestRow(int width, int height, float partialTicks, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft == null || minecraft.thePlayer == null) {
            return;
        }
        // Battlegear owns the active offhand while its weapon-set slots are
        // selected. Do not draw Backhand's second offhand HUD slot on top of
        // Battlegear's dual-wield HUD, and let it reappear automatically when
        // the player returns to a normal hotbar slot.
        if (BattlegearCompat.isBattlemode(minecraft.thePlayer)) {
            ci.cancel();
            return;
        }
        if (minecraft.thePlayer.capabilities.isCreativeMode) {
            return;
        }
        int offsetY = DualHotbarConfig.getLowestRowOffsetY();
        if (offsetY != 0) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, offsetY, 0.0F);
            RIFTFLUX_PUSHED.set(Boolean.TRUE);
        }
    }

    @Inject(method = "renderHotbar", at = @At("RETURN"), remap = false)
    private static void riftflux$popLowestRow(int width, int height, float partialTicks, CallbackInfo ci) {
        if (RIFTFLUX_PUSHED.get()) {
            GL11.glPopMatrix();
            RIFTFLUX_PUSHED.set(Boolean.FALSE);
        }
    }

    @Redirect(
            method = "renderPlayerLeftItemUsage(Lnet/minecraftforge/client/event/RenderLivingEvent$Pre;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lxonin/backhand/api/core/BackhandUtils;getOffhandItem("
                            + "Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;"
            ),
            remap = false
    )
    private static ItemStack riftflux$useBattlegearStackForBackhandArmPose(EntityPlayer player) {
        if (BattlegearCompat.isBattlemode(player)) {
            return BattlegearCompat.getOffhandItem(player);
        }
        return BackhandUtils.getOffhandItem(player);
    }
}
