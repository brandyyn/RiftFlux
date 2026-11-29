package com.voidsrift.riftflux.mixin.late.thaumcraft;

import com.voidsrift.riftflux.mist.MistRenderer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets Mist fade the Eldritch Obelisk's starfield sides.
 *
 * Thaumcraft draws the side planes with fixed-function fog disabled, so the
 * dark starfield stayed fully visible through the Mist event while the
 * fogged caps vanished. During a Mist object draw the fog toggle is skipped;
 * the tunnel layer then fogs toward the mist colour like any surface, and
 * the additive particle layers fade toward black so they do not add mist
 * colour onto the obelisk. Outside Mist the original fog-off draw is kept.
 */
@Pseudo
@Mixin(targets = "thaumcraft.client.renderers.tile.TileEldritchObeliskRenderer", remap = false)
public abstract class MixinTileEldritchObeliskRenderer_MistFog {
    @Unique
    private boolean riftflux$additiveMistFog;

    @Redirect(
            // Vanilla override: deobf dev name and the production SRG name.
            method = {"renderTileEntityAt", "func_147500_a"},
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glDisable(I)V"),
            require = 1
    )
    private void riftflux$keepMistFog(int capability) {
        if (capability == GL11.GL_FOG && MistRenderer.usesUniformObjectFog()) {
            return;
        }
        GL11.glDisable(capability);
    }

    @Redirect(
            method = {"drawPlaneZPos", "drawPlaneZNeg", "drawPlaneXPos", "drawPlaneXNeg"},
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glBlendFunc(II)V"),
            require = 4
    )
    private void riftflux$fogAdditiveLayers(int source, int destination) {
        GL11.glBlendFunc(source, destination);
        boolean additive = source == GL11.GL_ONE && destination == GL11.GL_ONE;
        if (additive && !this.riftflux$additiveMistFog) {
            this.riftflux$additiveMistFog = MistRenderer.beginAdditiveObjectFog();
        } else if (!additive) {
            this.riftflux$endAdditiveMistFog();
        }
    }

    @Inject(
            method = {"drawPlaneZPos", "drawPlaneZNeg", "drawPlaneXPos", "drawPlaneXNeg"},
            at = @At("RETURN"),
            require = 4
    )
    private void riftflux$endPlaneMistFog(double x, double y, double z, float partialTicks, int side,
            CallbackInfo ci) {
        this.riftflux$endAdditiveMistFog();
    }

    @Unique
    private void riftflux$endAdditiveMistFog() {
        if (this.riftflux$additiveMistFog) {
            this.riftflux$additiveMistFog = false;
            MistRenderer.endAdditiveObjectFog();
        }
    }
}
