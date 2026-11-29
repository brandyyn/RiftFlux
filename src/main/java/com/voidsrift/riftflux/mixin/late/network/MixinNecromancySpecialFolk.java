package com.voidsrift.riftflux.mixin.late.network;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URL;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.sirolf2009.necromancy.Necromancy", remap = false)
public abstract class MixinNecromancySpecialFolk {
    @Redirect(method = "preInit", at = @At(value = "INVOKE",
            target = "Ljava/net/URL;openStream()Ljava/io/InputStream;"), require = 1)
    private InputStream riftflux$noRemoteSpecialFolk(URL url) {
        // preInit has one URL stream: specialFolk.txt. Keep built-in names and all registry setup.
        return new ByteArrayInputStream(new byte[0]);
    }
}
