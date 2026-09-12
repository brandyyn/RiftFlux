package rpgInventory.renderer;

import net.minecraft.client.model.ModelBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class GloveRenderer implements IItemRenderer {
    private final ModelBase model;
    private final ResourceLocation texture;

    public GloveRenderer(ModelBase model, String texture) {
        this.model = model;
        this.texture = new ResourceLocation(texture);
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        if (type != ItemRenderType.EQUIPPED_FIRST_PERSON) {
            return;
        }
        net.minecraft.client.Minecraft.getMinecraft().renderEngine.bindTexture(this.texture);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            // Glove atlases contain transparent gaps between the panels. Keep
            // those pixels discarded in first person; otherwise the gaps are
            // rendered as a solid white cube when another layer leaves alpha
            // testing disabled.
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1f);
            GL11.glTranslatef(0.0f, -1.2f, -0.6f);
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            this.model.render(null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0625f);
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }
}
