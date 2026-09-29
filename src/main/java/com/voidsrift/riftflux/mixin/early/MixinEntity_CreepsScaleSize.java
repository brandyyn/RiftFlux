package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.morecreeps.util.ICreepsScalable;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets a ray-resized living entity re-scale whatever size it sets itself ({@code MixinEntityLivingBase_CreepsScale}). */
@Mixin(Entity.class)
public abstract class MixinEntity_CreepsScaleSize {
    @Inject(method = "setSize(FF)V", at = @At("RETURN"))
    private void riftflux$rescaleAfterSetSize(float width, float height, CallbackInfo ci) {
        if (this instanceof ICreepsScalable) {
            ((ICreepsScalable) this).riftflux$afterSetSize();
        }
    }
}
