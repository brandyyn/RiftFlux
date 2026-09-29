package com.voidsrift.riftflux.mixin.early.skinport;

import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import com.voidsrift.riftflux.client.skinport.SkinPortFirstPersonLeftArm;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * SkinPort overrides the first-person arm method to toggle skin layers, then
 * delegates the actual arm draw to RenderPlayer. Scope culling around that
 * superclass call so the base arm and its sleeve overlay both render
 * double-sided.
 */
@Mixin(targets = {
        "lain.mods.skinport.impl.forge.SkinPortRenderPlayer",
        "lain.mods.skinport.impl.forge.compat.SkinPortRenderPlayer_MPM",
        "lain.mods.skinport.impl.forge.compat.SkinPortRenderPlayer_RPA"
}, remap = false)
@Pseudo
public abstract class MixinSkinPortRenderPlayer_Backfaces {
    @WrapOperation(
            method = "func_82441_a(Lnet/minecraft/entity/player/EntityPlayer;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/RenderPlayer;func_82441_a(Lnet/minecraft/entity/player/EntityPlayer;)V",
                    remap = true
            ),
            remap = false,
            require = 1
    )
    private void riftflux$renderSkinPortFirstPersonArmWithBackfaces(
            @Coerce RenderPlayer renderer,
            EntityPlayer armPlayer,
            Operation<Void> original,
            EntityPlayer player
    ) {
        SkinPortBackfaceRenderState.begin();
        try {
            if (com.voidsrift.riftflux.ModConfig.skinPortRenderArmBackfaces) {
                SkinPortBackfaceRenderState.setCullEnabled(false);
            }
            ModelRenderer leftArm = SkinPortBackfaceRenderState.getFirstPersonLeftArm();
            if (leftArm == null) {
                original.call(renderer, armPlayer);
                return;
            }

            ModelBiped model = renderer.modelBipedMain;
            model.onGround = 0.0F;
            // Match RenderPlayer's first-person pose. A running age adds the
            // third-person breathing rotations on top of Battlegear's punch.
            model.setRotationAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, armPlayer);
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            SkinPortFirstPersonLeftArm.get(model, leftArm).render(0.0625F);
        } finally {
            SkinPortBackfaceRenderState.end();
        }
    }
}
