package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.pets.GhostPetRenderer;
import net.minecraft.client.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelRenderer.class)
public abstract class MixinModelRenderer_GhostPetPivots {
    @Unique
    private boolean riftflux$ghostPivotSaved;
    @Unique
    private float riftflux$ghostPrevX;
    @Unique
    private float riftflux$ghostPrevY;
    @Unique
    private float riftflux$ghostPrevZ;

    @ModifyVariable(method = "render(F)V", at = @At("HEAD"), argsOnly = true)
    private float riftflux$beginGhostPartPivot(float scale) {
        if (!GhostPetRenderer.beginShellModelPart()) {
            return scale;
        }
        ModelRenderer self = (ModelRenderer) (Object) this;
        this.riftflux$ghostPrevX = self.rotationPointX;
        this.riftflux$ghostPrevY = self.rotationPointY;
        this.riftflux$ghostPrevZ = self.rotationPointZ;
        this.riftflux$ghostPivotSaved = true;
        self.rotationPointX = GhostPetRenderer.compensateRotationPoint(this.riftflux$ghostPrevX, false, scale);
        self.rotationPointY = GhostPetRenderer.compensateRotationPoint(this.riftflux$ghostPrevY, true, scale);
        self.rotationPointZ = GhostPetRenderer.compensateRotationPoint(this.riftflux$ghostPrevZ, false, scale);
        return scale;
    }

    @Inject(method = "render(F)V", at = @At("RETURN"))
    private void riftflux$endGhostPartPivot(float scale, CallbackInfo ci) {
        if (this.riftflux$ghostPivotSaved) {
            this.riftflux$ghostPivotSaved = false;
            ModelRenderer self = (ModelRenderer) (Object) this;
            self.rotationPointX = this.riftflux$ghostPrevX;
            self.rotationPointY = this.riftflux$ghostPrevY;
            self.rotationPointZ = this.riftflux$ghostPrevZ;
            GhostPetRenderer.endShellModelPart();
        }
    }
}
