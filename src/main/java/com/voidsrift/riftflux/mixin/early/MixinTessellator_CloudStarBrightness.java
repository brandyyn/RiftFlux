package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.PostProcessRenderer;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Tessellator.class)
public abstract class MixinTessellator_CloudStarBrightness {
    @Redirect(method = "draw()I", at = @At(value = "INVOKE",
            target = "Lorg/lwjgl/opengl/GL11;glDrawArrays(III)V", remap = false))
    private void riftflux$preserveCloudStars(int mode, int first, int count) {
        // Render the original cloud colour/depth first, while its arrays are bound.
        GL11.glDrawArrays(mode, first, count);
        PostProcessRenderer.drawVanillaCloudStarDetail(mode, first, count);
    }
}
