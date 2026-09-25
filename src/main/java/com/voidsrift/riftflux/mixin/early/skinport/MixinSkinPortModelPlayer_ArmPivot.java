package com.voidsrift.riftflux.mixin.early.skinport;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * SkinPort adds one to the right-arm pivot after its normal model render.
 * That mutation is retained by the shared RenderPlayer model and makes a
 * later first-person arm draw drift every time the player preview is drawn.
 * Preserve the pivot across the call so preview rendering cannot corrupt the
 * world or first-person arm pose.
 */
@Mixin(targets = {
        "lain.mods.skinport.impl.forge.SkinPortModelPlayer"
}, remap = false)
@Pseudo
public abstract class MixinSkinPortModelPlayer_ArmPivot {
    @Unique
    private float riftflux$rightArmPivotX;

    @Unique
    private boolean riftflux$rightArmPivotCaptured;

    @Inject(method = "func_78088_a(Lnet/minecraft/entity/Entity;FFFFFF)V", at = @At("HEAD"))
    private void riftflux$captureRightArmPivot(
            net.minecraft.entity.Entity entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scale,
            CallbackInfo callback
    ) {
        this.riftflux$rightArmPivotX = riftflux$rightArm().rotationPointX;
        this.riftflux$rightArmPivotCaptured = true;
    }

    @Inject(method = "func_78088_a(Lnet/minecraft/entity/Entity;FFFFFF)V", at = @At("RETURN"))
    private void riftflux$restoreRightArmPivot(
            net.minecraft.entity.Entity entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scale,
            CallbackInfo callback
    ) {
        if (this.riftflux$rightArmPivotCaptured) {
            riftflux$rightArm().rotationPointX = this.riftflux$rightArmPivotX;
            this.riftflux$rightArmPivotCaptured = false;
        }
    }

    @Unique
    private ModelRenderer riftflux$rightArm() {
        // SkinPortModelPlayer inherits the arm from ModelBiped; Mixin does not
        // resolve @Shadow fields declared only by a target superclass.
        return ((ModelBiped) (Object) this).bipedRightArm;
    }
}
