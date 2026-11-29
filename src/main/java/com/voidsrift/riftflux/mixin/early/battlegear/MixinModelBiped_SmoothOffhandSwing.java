package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.client.skinport.BattlegearSwingFrameAccess;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Supplies Battlegear's model hook with render partial ticks rather than model scale. */
@Mixin(ModelBiped.class)
public abstract class MixinModelBiped_SmoothOffhandSwing implements BattlegearSwingFrameAccess {
    @Unique private float riftflux$battlegearSwingFrame;

    @Inject(method = "setRotationAngles", at = @At("HEAD"), require = 1)
    private void riftflux$captureSwingFrame(float limbSwing, float limbSwingAmount,
            float ageInTicks, float yaw, float pitch, float modelScale, Entity entity, CallbackInfo ci) {
        // RenderLiving supplies ticksExisted + partialTicks, as in Backhand's
        // corrected hook. First-person and GUI poses may use zero age instead.
        this.riftflux$battlegearSwingFrame = entity == null ? 0.0F
                : MathHelper.clamp_float(ageInTicks - entity.ticksExisted, 0.0F, 1.0F);
    }

    @Override
    @Unique
    public float riftflux$getBattlegearSwingFrame() {
        return this.riftflux$battlegearSwingFrame;
    }
}
