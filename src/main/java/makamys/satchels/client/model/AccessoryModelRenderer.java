package makamys.satchels.client.model;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;

public class AccessoryModelRenderer extends ModelRenderer {

    public float scaleMod;
    public ResourceLocation texture;
    public ResourceLocation overlayTexture;
    private float red = 1.0F;
    private float green = 1.0F;
    private float blue = 1.0F;
    
    public AccessoryModelRenderer(ModelBase base) {
        super(base);
    }
    
    public AccessoryModelRenderer(ModelBase base, int i, int j) {
        super(base, i, j);
    }
    
    public AccessoryModelRenderer(ModelBase base, String str) {
        super(base, str);
    }
    
    public AccessoryModelRenderer setScaleMod(float scaleMod) {
        this.scaleMod = scaleMod;
        return this;
    }
    
    public AccessoryModelRenderer setTexture(ResourceLocation texture) {
        this.texture = texture;
        return this;
    }

    public AccessoryModelRenderer setOverlayTexture(ResourceLocation overlayTexture) {
        this.overlayTexture = overlayTexture;
        return this;
    }

    public AccessoryModelRenderer setColor(int color) {
        red = (color >> 16 & 255) / 255.0F;
        green = (color >> 8 & 255) / 255.0F;
        blue = (color & 255) / 255.0F;
        return this;
    }
    
    public void render(float scale) {
        TextureState state = beginTextureState();
        try {
            Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
            GL11.glColor4f(red, green, blue, 1.0F);
            super.render(scale * scaleMod);
            if (overlayTexture != null) {
                Minecraft.getMinecraft().getTextureManager().bindTexture(overlayTexture);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                super.render(scale * scaleMod);
            }
        } finally {
            endTextureState(state);
        }
    }

    public void renderWithRotation(float scale) {
        TextureState state = beginTextureState();
        try {
            Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
            GL11.glColor4f(red, green, blue, 1.0F);
            super.renderWithRotation(scale * scaleMod);
        } finally {
            endTextureState(state);
        }
    }

    public void postRender(float scale) {
        TextureState state = beginTextureState();
        try {
            Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
            GL11.glColor4f(red, green, blue, 1.0F);
            super.postRender(scale * scaleMod);
        } finally {
            endTextureState(state);
        }
    }

    private static TextureState beginTextureState() {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        return new TextureState(previousActiveTexture, previousClientActiveTexture,
                previousActiveTextureBinding, previousDefaultTexture);
    }

    private static void endTextureState(TextureState state) {
        GL11.glPopAttrib();
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.restore(state.previousDefaultTexture);
        GlTextureStateCompat.activate(state.previousActiveTexture);
        GlTextureStateCompat.restore(state.previousActiveTextureBinding);
        GlTextureStateCompat.activateClient(state.previousClientActiveTexture);
    }

    private static final class TextureState {
        private final int previousActiveTexture;
        private final int previousClientActiveTexture;
        private final int previousActiveTextureBinding;
        private final int previousDefaultTexture;

        private TextureState(int previousActiveTexture, int previousClientActiveTexture,
                int previousActiveTextureBinding, int previousDefaultTexture) {
            this.previousActiveTexture = previousActiveTexture;
            this.previousClientActiveTexture = previousClientActiveTexture;
            this.previousActiveTextureBinding = previousActiveTextureBinding;
            this.previousDefaultTexture = previousDefaultTexture;
        }
    }

}
