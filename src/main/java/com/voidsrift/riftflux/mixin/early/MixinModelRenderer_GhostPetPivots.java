package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.pets.GhostPetRenderer;
import net.minecraft.client.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelRenderer.class)
public abstract class MixinModelRenderer_GhostPetPivots {
    @Unique private boolean riftflux$ghostPivotAdjusted;
    @Unique private float riftflux$ghostRotationPointX;
    @Unique private float riftflux$ghostRotationPointY;
    @Unique private float riftflux$ghostRotationPointZ;

    @Inject(method = "render(F)V", at = @At("HEAD"))
    private void riftflux$keepGhostPartPivotCentered(float scale, CallbackInfo ci) {
        ModelRenderer self = (ModelRenderer)(Object)this;
        if (!GhostPetRenderer.beginShellModelPart()) {
            return;
        }
        this.riftflux$ghostPivotAdjusted = true;
        this.riftflux$ghostRotationPointX = self.rotationPointX;
        this.riftflux$ghostRotationPointY = self.rotationPointY;
        this.riftflux$ghostRotationPointZ = self.rotationPointZ;
        self.rotationPointX = GhostPetRenderer.compensateRotationPoint(self.rotationPointX, false, scale);
        self.rotationPointY = GhostPetRenderer.compensateRotationPoint(self.rotationPointY, true, scale);
        self.rotationPointZ = GhostPetRenderer.compensateRotationPoint(self.rotationPointZ, false, scale);
    }

    @Inject(method = "render(F)V", at = @At("RETURN"))
    private void riftflux$restoreGhostPartPivot(float scale, CallbackInfo ci) {
        if (!this.riftflux$ghostPivotAdjusted) {
            return;
        }
        ModelRenderer self = (ModelRenderer)(Object)this;
        self.rotationPointX = this.riftflux$ghostRotationPointX;
        self.rotationPointY = this.riftflux$ghostRotationPointY;
        self.rotationPointZ = this.riftflux$ghostRotationPointZ;
        this.riftflux$ghostPivotAdjusted = false;
        GhostPetRenderer.endShellModelPart();
    }
}
