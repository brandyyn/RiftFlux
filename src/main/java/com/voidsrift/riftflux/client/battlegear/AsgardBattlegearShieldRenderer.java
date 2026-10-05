package com.voidsrift.riftflux.client.battlegear;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import mods.battlegear2.client.utils.BattlegearRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Sprite-only adapter for Battlegear's shield grip; not registered for ordinary Asgard item rendering. */
public final class AsgardBattlegearShieldRenderer implements IItemRenderer {
    public static final AsgardBattlegearShieldRenderer INSTANCE = new AsgardBattlegearShieldRenderer();

    private AsgardBattlegearShieldRenderer() {}

    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        // Identical to Battlegear's ShieldRenderer for equipped items. Forge
        // supplies the non-block equipped transform; RenderBlocks is unused.
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        int active = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int clientActive = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
        GL11.glPushMatrix();
        try {
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationItemsTexture);
            // Turn the horizontal sprite upright in the equipped shield basis.
            // Rotate about its center without changing the grip or placement.
            GL11.glTranslatef(0.5F, 0.5F, 0.0F);
            GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(-0.5F, -0.5F, 0.0F);
            for (int pass = 0; pass < stack.getItem().getRenderPasses(stack.getItemDamage()); pass++) {
                if (pass > 0) GL11.glTranslatef(0.0F, 0.0F, 0.001F);
                BattlegearRenderHelper.applyColorFromItemStack(stack, pass);
                IIcon icon = stack.getItem().getIconFromDamageForRenderPass(stack.getItemDamage(), pass);
                ItemRenderer.renderItemIn2D(Tessellator.instance, icon.getMaxU(), icon.getMinV(),
                        icon.getMinU(), icon.getMaxV(), icon.getIconWidth(), icon.getIconHeight(), 0.0625F);
            }
            if (stack.hasEffect(0)) {
                BattlegearRenderHelper.renderEnchantmentEffects(Tessellator.instance);
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.restore(texture);
            GlTextureStateCompat.activate(active);
            GlTextureStateCompat.activateClient(clientActive);
        }
    }
}
