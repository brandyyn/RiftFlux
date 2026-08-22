package com.voidsrift.riftflux.mixin.early.itlt;

import com.voidsrift.riftflux.client.WindowIconReplacement;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.nio.ByteBuffer;

@Pseudo
@Mixin(targets = "dk.zlepper.itlt.Itlt", remap = false)
public abstract class MixinItlt_WindowIcon {
    @Redirect(
            method = "preinit",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/Display;setIcon([Ljava/nio/ByteBuffer;)I", remap = false),
            remap = false
    )
    private int riftflux$keepConfiguredWindowIcon(ByteBuffer[] itltIcons) {
        return Display.setIcon(WindowIconReplacement.replace(itltIcons));
    }
}
