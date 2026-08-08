package makamys.satchels.client.model;

import org.lwjgl.opengl.GL11;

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
        GL11.glPushAttrib(GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        GL11.glColor4f(red, green, blue, 1.0F);
        super.render(scale * scaleMod);
        if (overlayTexture != null) {
            Minecraft.getMinecraft().getTextureManager().bindTexture(overlayTexture);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            super.render(scale * scaleMod);
        }
        
        GL11.glPopAttrib();
    }

    public void renderWithRotation(float scale) {
        GL11.glPushAttrib(GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        GL11.glColor4f(red, green, blue, 1.0F);
        super.renderWithRotation(scale * scaleMod);
        
        GL11.glPopAttrib();
    }

    public void postRender(float scale) {
        GL11.glPushAttrib(GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        GL11.glColor4f(red, green, blue, 1.0F);
        super.postRender(scale * scaleMod);
        
        GL11.glPopAttrib();
    }

}
