package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.gtnewhorizons.angelica.rendering.particles.ParticleDescriptorRegistry;
import com.gtnewhorizons.angelica.rendering.particles.ParticleInstancer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.ModConfig;
import java.util.ArrayList;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** One RenderKey is one complete state/ordering boundary; never mix a captured run with unsupported geometry. */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Rendering.ParticleEngine$ParticleList", remap = false)
public abstract class MixinParticleList_Instancing {
    @Shadow @Final private ArrayList<?> particles;
    @Unique private boolean riftflux$directGroup;
    @Unique private boolean riftflux$instancerTouched;

    @WrapMethod(method = "render")
    private void riftflux$orderedGroup(Entity camera, float partialTicks, Operation<Void> original) {
        riftflux$directGroup = ModConfig.optimizeDragonAPICustomParticleInstancing && !particles.isEmpty();
        riftflux$instancerTouched = false;
        for (int i = 0, n = particles.size(); i < n && riftflux$directGroup; i++) {
            EntityFX fx = ((ParticleEntryAccessor) particles.get(i)).riftflux$getEffect();
            // Arbitrary renderParticle overrides can issue their own draws/state changes. Keep the
            // whole group immediate until a direct descriptor proves that class's exact billboard semantics.
            riftflux$directGroup = fx != null
                    && ParticleDescriptorRegistry.forClass(fx.getClass()) != ParticleDescriptorRegistry.CAPTURE;
        }
        try {
            original.call(camera, partialTicks);
        } finally {
            if (riftflux$instancerTouched) {
                riftflux$instancerTouched = false;
                ParticleInstancer.endLayer();
            }
            riftflux$directGroup = false;
        }
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/particle/EntityFX;renderParticle(Lnet/minecraft/client/renderer/Tessellator;FFFFFF)V",
            remap = true), require = 1)
    private void riftflux$instanceBillboard(EntityFX fx, Tessellator tess, float partialTicks,
            float rx, float rxz, float rz, float ryz, float rxy, Operation<Void> original) {
        if (riftflux$directGroup) {
            riftflux$instancerTouched = true;
            if (ParticleInstancer.renderParticle(fx, tess, partialTicks, rx, rxz, rz, ryz, rxy)) return;
        }
        original.call(fx, tess, partialTicks, rx, rxz, rz, ryz, rxy);
    }

    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/Tessellator;draw()I", remap = true), require = 1)
    private int riftflux$finishBeforeStateRestore(Tessellator tess, Operation<Integer> original) {
        if (riftflux$instancerTouched) {
            riftflux$instancerTouched = false;
            ParticleInstancer.endLayer();
        }
        return original.call(tess);
    }
}
