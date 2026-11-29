package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.PostProcessPresentation;
import java.io.File;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ScreenShotHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ScreenShotHelper.class)
public abstract class MixinScreenShotHelper_PostProcessPresentation {
    @Redirect(method = "saveScreenshot(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/shader/Framebuffer;)Lnet/minecraft/util/IChatComponent;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/OpenGlHelper;isFramebufferEnabled()Z"), require = 1)
    private static boolean riftflux$capturePresentedWindow(File directory, String name, int width, int height, Framebuffer framebuffer) {
        return !PostProcessPresentation.captureWindow(framebuffer) && OpenGlHelper.isFramebufferEnabled();
    }
}
