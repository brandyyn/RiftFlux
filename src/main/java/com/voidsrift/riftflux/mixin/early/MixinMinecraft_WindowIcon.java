package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.WindowIconReplacement;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.nio.ByteBuffer;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft_WindowIcon {
    @ModifyArg(
            method = "startGame",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/Display;setIcon([Ljava/nio/ByteBuffer;)I", remap = false),
            index = 0
    )
    private ByteBuffer[] riftflux$replaceWindowIconBeforeCreation(ByteBuffer[] vanillaIcons) {
        return WindowIconReplacement.replace(vanillaIcons);
    }
}
