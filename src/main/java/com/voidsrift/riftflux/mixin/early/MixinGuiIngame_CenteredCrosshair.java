package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.ScaledResolutionCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.GuiIngameForge;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class MixinGuiIngame_CenteredCrosshair {
    // Vanilla's crosshair occupies pixels 0..14; pixel 7 has centre 7.5.
    private static final double CROSSHAIR_CENTER_OFFSET = 7.5D;

    @Redirect(
            method = "renderCrosshairs",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/client/GuiIngameForge;func_73729_b(IIIIII)V"
            )
    )
    private void riftflux$drawCenteredCrosshair(GuiIngameForge instance, int x, int y, int u, int v,
                                                 int width, int height) {
        if (u != 0 || v != 0 || width != 16 || height != 16) {
            instance.drawTexturedModalRect(x, y, u, v, width, height);
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        ScaledResolution resolution = ScaledResolutionCache.get(minecraft);
        double centeredX = resolution.getScaledWidth_double() / 2.0D - CROSSHAIR_CENTER_OFFSET;
        double centeredY = resolution.getScaledHeight_double() / 2.0D - CROSSHAIR_CENTER_OFFSET;

        // Preserve the native GUI draw and any texture-coordinate fixes made
        // by other mods. Rebuilding its quad here bypassed those hooks and
        // could sample neighbouring HUD pixels from resource-pack textures.
        GL11.glPushMatrix();
        GL11.glTranslated(centeredX - x, centeredY - y, 0.0D);
        instance.drawTexturedModalRect(x, y, u, v, width, height);
        GL11.glPopMatrix();
    }
}
