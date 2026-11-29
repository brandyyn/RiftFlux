package com.voidsrift.riftflux.mixin.early.angelica;

import com.gtnewhorizons.angelica.glsm.ffp.Program;
import com.voidsrift.riftflux.client.AngelicaSkyCacheAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.glsm.ffp.ShaderCache", remap = false)
public interface MixinShaderCache_SkyMrt extends AngelicaSkyCacheAccess {
    @Override @Accessor("programs") Program[] riftflux$skyPrograms();
}
