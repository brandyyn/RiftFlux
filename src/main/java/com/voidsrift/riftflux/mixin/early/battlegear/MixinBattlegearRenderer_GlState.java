package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shields and quivers can tint the next item render; restore the vanilla white color at the boundary. */
@Mixin(targets = {
        "mods.battlegear2.client.renderer.ShieldRenderer",
        "mods.battlegear2.client.renderer.QuiverItremRenderer"
}, remap = false)
public abstract class MixinBattlegearRenderer_GlState {

    @Unique
    private int rf$previousActiveTexture;
    @Unique
    private int rf$previousClientActiveTexture;
    @Unique
    private int rf$previousActiveTextureBinding;
    @Unique
    private int rf$previousDefaultTextureBinding;

    @Inject(method = "renderItem", at = @At("HEAD"))
    private void riftflux$prepareRendererTextureUnit(ItemRenderType type, ItemStack stack, Object[] data,
            CallbackInfo ci) {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_TEXTURE_BIT);
        rf$previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        rf$previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        rf$previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        rf$previousDefaultTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        // The quiver/shield base pass is multiplied by the IDyable colour.
        GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
    }

    @Inject(method = "renderItem", at = @At("RETURN"))
    private void riftflux$resetRendererColor(ItemRenderType type, ItemStack stack, Object[] data, CallbackInfo ci) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopAttrib();
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.restore(rf$previousDefaultTextureBinding);
        GlTextureStateCompat.activate(rf$previousActiveTexture);
        GlTextureStateCompat.restore(rf$previousActiveTextureBinding);
        GlTextureStateCompat.activateClient(rf$previousClientActiveTexture);
    }
}
