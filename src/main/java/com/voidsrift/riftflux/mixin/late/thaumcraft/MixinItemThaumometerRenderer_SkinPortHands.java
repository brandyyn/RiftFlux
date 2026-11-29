package com.voidsrift.riftflux.mixin.late.thaumcraft;

import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import com.voidsrift.riftflux.client.skinport.SkinPortRenderFlagsAccess;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Uses SkinPort's existing first-person left-arm and sleeve rendering path.
 *
 * <p>Each hand's matrix is T(0, -0.6, 1.1j) Rx(-45j) Rz(-90) Rz(59) Ry(-65j),
 * where j = -1 is the screen-left hand. Reflecting across the loop's Z plane
 * negates the X and Y rotations and keeps the Z rotations, so the left matrix
 * is already Sz * right * Sz. Appending Ry(180) = Sz * Sx in the arm frame
 * yields Sz * right * Sx: the mirrored right hand followed by the model-space
 * X reflection under which the real left arm mesh replaces the right one.</p>
 */
@Mixin(targets = "thaumcraft.client.renderers.item.ItemThaumometerRenderer", remap = false)
public abstract class MixinItemThaumometerRenderer_SkinPortHands {
    @Unique
    private boolean riftflux$leftHand;

    @ModifyArg(method = "renderItem", at = @At(value = "INVOKE",
            target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V", ordinal = 6,
            remap = false), index = 0, remap = false, require = 1)
    private float riftflux$captureHandSide(float angle) {
        // The arm loop's first rotation is -45 * j around X. Its positive
        // branch (j = -1) is screen-left.
        this.riftflux$leftHand = angle > 0.0F;
        return angle;
    }

    @Redirect(method = "renderItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/RenderPlayer;renderFirstPersonArm(Lnet/minecraft/entity/player/EntityPlayer;)V",
            remap = true), remap = false, require = 1)
    private void riftflux$renderSkinPortHands(RenderPlayer renderer, EntityPlayer player) {
        if (!(renderer instanceof SkinPortRenderFlagsAccess)) {
            renderer.renderFirstPersonArm(player);
            return;
        }
        if (!this.riftflux$leftHand) {
            if (com.voidsrift.riftflux.ModConfig.thaumcraftAlternateThaumometerHoldingPose) {
                renderer.renderFirstPersonArm(player);
                return;
            }
            ModelRenderer previousRight = SkinPortBackfaceRenderState.beginFirstPersonRightArm(
                    renderer.modelBipedMain.bipedRightArm);
            try {
                renderer.renderFirstPersonArm(player);
            } finally {
                SkinPortBackfaceRenderState.endFirstPersonRightArm(previousRight);
            }
            return;
        }
        ModelRenderer leftArm = renderer.modelBipedMain.bipedLeftArm;
        boolean shown = leftArm.showModel;
        boolean hidden = leftArm.isHidden;
        ModelRenderer previous = SkinPortBackfaceRenderState.beginFirstPersonLeftArm(leftArm);
        // The default pose draws the right hand turned about its long axis.
        // That turn is its own mirror image, so the left hand takes it too.
        ModelRenderer previousRight = SkinPortBackfaceRenderState.beginFirstPersonRightArm(
                com.voidsrift.riftflux.ModConfig.thaumcraftAlternateThaumometerHoldingPose
                        ? null : renderer.modelBipedMain.bipedRightArm);
        GL11.glPushMatrix();
        try {
            // Sz * Sx in the arm frame; see the class comment.
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            leftArm.showModel = true;
            leftArm.isHidden = false;
            renderer.renderFirstPersonArm(player);
        } finally {
            GL11.glPopMatrix();
            SkinPortBackfaceRenderState.endFirstPersonRightArm(previousRight);
            SkinPortBackfaceRenderState.endFirstPersonLeftArm(previous);
            leftArm.showModel = shown;
            leftArm.isHidden = hidden;
        }
    }
}
