package com.voidsrift.riftflux.mixin.early.skinport;

import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import net.minecraft.client.model.ModelBiped;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Registers SkinPort arm trees for the mirror preview's scoped backface pass.
 * The pass is intentionally not opened from the model's normal render method:
 * that method is also used by world and first-person rendering, where normal
 * face culling must remain enabled.
 */
@Mixin(targets = {
        "lain.mods.skinport.impl.forge.SkinPortModelPlayer",
        "lain.mods.skinport.impl.forge.compat.SkinPortModelPlayer_MPM",
        "lain.mods.skinport.impl.forge.compat.SkinPortModelPlayer_RPA"
}, remap = false)
@Pseudo
public abstract class MixinSkinPortModelPlayer_Backfaces {
    @Inject(method = "<init>(FZ)V", at = @At("RETURN"))
    private void riftflux$registerSkinPortArmParts(
            float scale,
            boolean smallArms,
            CallbackInfo ci
    ) {
        ModelBiped model = (ModelBiped) (Object) this;
        SkinPortBackfaceRenderState.registerArmPartTree(model.bipedRightArm);
        SkinPortBackfaceRenderState.registerArmPartTree(model.bipedLeftArm);
    }
}
