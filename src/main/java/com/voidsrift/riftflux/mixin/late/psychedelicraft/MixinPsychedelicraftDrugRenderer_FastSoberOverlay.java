package com.voidsrift.riftflux.mixin.late.psychedelicraft;

import com.voidsrift.riftflux.optimization.PsychedelicraftDrugBridge;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Psychedelicraft's DrugRenderer.renderOverlaysAfterShaders GL state churn, HashMap value
 * iterator allocation, and per-drug drawOverlays calls (including DrugPower's per-frame new Random)
 * when the entity has no active drugs and no hurt overlay to render.
 */
@Pseudo
@Mixin(targets = "ivorius.psychedelicraft.client.rendering.DrugRenderer", remap = false)
public abstract class MixinPsychedelicraftDrugRenderer_FastSoberOverlay {
    @Shadow
    private float experiencedHealth;

    @Unique
    private int riftflux$checkedTick = Integer.MIN_VALUE;

    @Unique
    private Object riftflux$checkedProps;

    @Unique
    private boolean riftflux$hasActiveDrug = true;

    @Inject(
            method = "renderOverlaysAfterShaders(FLnet/minecraft/entity/EntityLivingBase;IIILivorius/psychedelicraft/entities/drugs/DrugProperties;)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private void riftflux$skipSoberOverlays(
            float partialTicks,
            EntityLivingBase entity,
            int ticks,
            int width,
            int height,
            @Coerce Object drugProperties,
            CallbackInfo ci
    ) {
        if (!PsychedelicraftDrugBridge.isAvailable() || entity == null || drugProperties == null) {
            return;
        }
        if (PsychedelicraftDrugBridge.isHurtOverlayEnabled()
                && (entity.hurtTime > 0 || this.experiencedHealth < 5.0F)) {
            return;
        }
        if (ticks != this.riftflux$checkedTick
                || drugProperties != this.riftflux$checkedProps
                || PsychedelicraftDrugBridge.hasChanges(drugProperties)) {
            this.riftflux$checkedTick = ticks;
            this.riftflux$checkedProps = drugProperties;
            this.riftflux$hasActiveDrug = PsychedelicraftDrugBridge.hasAnyActiveDrug(drugProperties);
        }
        if (!this.riftflux$hasActiveDrug) {
            ci.cancel();
        }
    }
}
