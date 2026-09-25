package com.voidsrift.riftflux.mixin.early.battlegear;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Restores the color state changed by Battlegear's glint and item-pass renderers. */
@Mixin(targets = "mods.battlegear2.client.utils.BattlegearRenderHelper", remap = false)
public abstract class MixinBattlegearRenderHelper_GlState {

    @Inject(method = "renderEnchantmentEffects", at = @At("RETURN"))
    private static void riftflux$resetGlintColor(Tessellator tessellator, CallbackInfo ci) {
        resetColor();
    }

    @Inject(method = "renderItemAllPasses", at = @At("RETURN"))
    private static void riftflux$resetItemPassColor(EntityLivingBase entity, ItemStack stack, CallbackInfo ci) {
        resetColor();
    }

    @Inject(method = "renderItemIn3rdPerson", at = @At("RETURN"))
    private static void riftflux$resetThirdPersonColor(EntityPlayer player, ModelBiped model, float frame,
            CallbackInfo ci) {
        resetColor();
    }

    private static void resetColor() {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
