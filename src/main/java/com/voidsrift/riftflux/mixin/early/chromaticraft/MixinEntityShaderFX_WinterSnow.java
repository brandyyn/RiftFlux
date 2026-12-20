package com.voidsrift.riftflux.mixin.early.chromaticraft;

import Reika.ChromatiCraft.Registry.ChromaShaders;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "Reika.ChromatiCraft.Render.Particle.EntityShaderFX", remap = false)
public abstract class MixinEntityShaderFX_WinterSnow {
    @Shadow private ChromaShaders shaderType;
    @Shadow private boolean stillRender;

    // V33a draws the sprite before the first shaderType read. Avoid registering a
    // compound shader focus (and its uniform map) for each visible winter flake.
    @Inject(method = {"func_70539_a", "renderParticle"}, remap = false, require = 1,
            at = @At(value = "FIELD", ordinal = 0,
                    target = "LReika/ChromatiCraft/Render/Particle/EntityShaderFX;shaderType:LReika/ChromatiCraft/Registry/ChromaShaders;"),
            cancellable = true)
    private void riftflux$skipWinterDistortion(CallbackInfo ci) {
        if (stillRender && shaderType == ChromaShaders.CRYSTALLIZEPARTICLE) ci.cancel();
    }
}
