package addonMasters.render;

import net.minecraft.client.model.ModelBase;
import org.lwjgl.opengl.GL11;
import rpgInventory.renderer.ShieldRenderer;

/** Item renderer for the standalone Rogue Bash shield. */
public class RogueBashRenderer extends ShieldRenderer {
    public RogueBashRenderer(ModelBase model, String texture) {
        super(model, texture);
    }

    @Override
    public void renderEntity() {
        GL11.glTranslatef(-0.5f, -1.2f, 0.0f);
    }

    @Override
    public void renderEquipped() {
        GL11.glRotatef(-50.0f, 0.0f, 1.0f, 0.0f);
        GL11.glRotatef(-50.0f, 1.0f, 0.0f, 0.0f);
        GL11.glTranslatef(-0.7f, -0.5f, -0.9f);
        GL11.glScalef(1.15f, 1.15f, 1.15f);
    }

    @Override
    public void renderEquippedFP() {
        GL11.glTranslatef(0.0f, -1.2f, -0.6f);
    }

    @Override
    public void renderInventory() {
        GL11.glRotatef(90.0f, 0.0f, 1.0f, 0.0f);
        // DaggerShield is taller/deeper than the older shield models. Enlarge
        // while keeping the model's vertical midpoint on the item-frame center.
        // This is the previous 1.3x preview, enlarged by 15% and then 5%.
        GL11.glScalef(1.56975f, 1.56975f, 1.56975f);
        GL11.glTranslatef(-0.6f, -0.5f, 0.0f);
    }

    @Override
    public void renderScale() {
        GL11.glRotatef(180.0f, 1.0f, 0.0f, 0.0f);
    }
}
