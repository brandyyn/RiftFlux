package com.voidsrift.riftflux.mixin.early.angelica;

import com.gtnewhorizons.angelica.glsm.ffp.Program;
import com.gtnewhorizons.angelica.glsm.ffp.ShaderCache;
import com.voidsrift.riftflux.client.AngelicaSkyMrt;
import com.voidsrift.riftflux.client.AngelicaSkyShaderAccess;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.glsm.ffp.ShaderManager", remap = false)
public abstract class MixinShaderManager_SkyMrt implements AngelicaSkyShaderAccess {
    @Shadow public abstract void invalidateProgram();
    @Override public void riftflux$invalidateSkyProgram() { invalidateProgram(); }
    @Redirect(method = "commitVariant", at = @At(value = "INVOKE",
            target = "Lcom/gtnewhorizons/angelica/glsm/ffp/ShaderCache;getOrCreate(J[JI)Lcom/gtnewhorizons/angelica/glsm/ffp/Program;"),
            require = 1)
    private Program riftflux$skyProgram(ShaderCache cache, long vertex, long[] fragment, int length) {
        return AngelicaSkyMrt.program(cache, vertex, fragment, length);
    }
}
