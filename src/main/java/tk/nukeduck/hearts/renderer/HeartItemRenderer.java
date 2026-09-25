package tk.nukeduck.hearts.renderer;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.item.ItemHeartCrystal;
import tk.nukeduck.hearts.item.ItemHeartLantern;
import net.minecraft.client.renderer.entity.RenderItem;

@SideOnly(Side.CLIENT)
public final class HeartItemRenderer implements IItemRenderer {
    private static final ResourceLocation ENCHANTED_ITEM_GLINT =
            new ResourceLocation("textures/misc/enchanted_item_glint.png");
    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        // Heart Crystals and Heart Lanterns use vanilla RenderItem for ENTITY.
        // That is the exact path used by dropped eggs, including centering and
        // floor anchoring; the custom entity transform caused both to drift.
        if (stack == null) {
            return false;
        }
        if (type == ItemRenderType.ENTITY) {
            return !(stack.getItem() instanceof ItemHeartCrystal)
                    && !(stack.getItem() instanceof ItemHeartLantern);
        }
        return type == ItemRenderType.EQUIPPED
                || type == ItemRenderType.EQUIPPED_FIRST_PERSON
                || type == ItemRenderType.INVENTORY;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return type == ItemRenderType.ENTITY
                && (helper == ItemRendererHelper.ENTITY_ROTATION
                || helper == ItemRendererHelper.ENTITY_BOBBING);
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        if (stack == null || stack.getItem() == null) {
            return;
        }

        TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
        IIcon icon = stack.getItem().getIcon(stack, 0);
        ResourceLocation itemTexture;
        if (stack.getItem() instanceof ItemBlock) {
            Block block = Block.getBlockFromItem(stack.getItem());
            if (block != null) {
                icon = block.getIcon(1, stack.getItemDamage());
            }
            itemTexture = TextureMap.locationBlocksTexture;
        } else {
            itemTexture = textureManager.getResourceLocation(stack.getItemSpriteNumber());
            if (itemTexture == null) {
                itemTexture = TextureMap.locationItemsTexture;
            }
        }
        if (icon == null) {
            return;
        }

        int color = HeartColorData.getColor(stack);
        boolean tintHeartOnly = stack.getItem() instanceof ItemHeartLantern;
        IIcon bakedCrystalIcon = stack.getItem() instanceof ItemHeartCrystal
                ? BakedHeartCrystalTextures.getBlockIcon(color) : null;
        boolean bakedCrystal = bakedCrystalIcon != null;
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        boolean textureUtilStatePrepared = false;
        try {
            if (type == ItemRenderType.INVENTORY) {
                GL11.glDisable(GL11.GL_LIGHTING);
                GL11.glEnable(GL11.GL_ALPHA_TEST);
                GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                if (bakedCrystal) {
                    HeartTintRenderer.renderFlatIcon(
                            textureManager, TextureMap.locationBlocksTexture, bakedCrystalIcon,
                            0.0F, 0.0F, 16.0F, 16.0F
                    );
                } else if (color == HeartColorData.NO_TINT || stack.getItem() instanceof ItemHeartCrystal) {
                    HeartTintRenderer.renderFlatIcon(textureManager, itemTexture, icon, 0.0F, 0.0F, 16.0F, 16.0F);
                } else {
                    HeartTintRenderer.renderTintedFlatIcon(
                            textureManager, itemTexture, icon, color, 0.0F, 0.0F, 16.0F, 16.0F,
                            tintHeartOnly
                    );
                }
                return;
            }

            TextureUtil.func_152777_a(false, false, 1.0F);
            textureUtilStatePrepared = true;
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (RenderItem.renderInFrame) {
                // Forge's custom-renderer branch supplies a 0.5 scale. Match
                // vanilla RenderItem's 0.5128205 frame scale and transforms.
                GL11.glScalef(1.025641F, 1.025641F, 1.025641F);
                GL11.glTranslatef(0.0F, -0.05F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                GL11.glTranslatef(-0.5F, -0.25F, -0.0421875F);
            }
            if (bakedCrystal) {
                textureManager.bindTexture(TextureMap.locationBlocksTexture);
                ItemRenderer.renderItemIn2D(
                        Tessellator.instance,
                        bakedCrystalIcon.getMaxU(),
                        bakedCrystalIcon.getMinV(),
                        bakedCrystalIcon.getMinU(),
                        bakedCrystalIcon.getMaxV(),
                        bakedCrystalIcon.getIconWidth(),
                        bakedCrystalIcon.getIconHeight(),
                        0.0625F
                );
            } else if (color == HeartColorData.NO_TINT || stack.getItem() instanceof ItemHeartCrystal) {
                textureManager.bindTexture(itemTexture);
                ItemRenderer.renderItemIn2D(
                        Tessellator.instance,
                        icon.getMaxU(),
                        icon.getMinV(),
                        icon.getMinU(),
                        icon.getMaxV(),
                        icon.getIconWidth(),
                        icon.getIconHeight(),
                        0.0625F
                );
            } else {
                HeartTintRenderer.renderTintedItemIn2D(
                        textureManager, itemTexture, icon, color, 0.0625F, tintHeartOnly
                );
            }
            if (stack.hasEffect(0)) {
                this.renderGlint(textureManager);
            }
        } finally {
            if (textureUtilStatePrepared) {
                TextureUtil.func_147945_b();
            }
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    private void renderGlint(TextureManager textureManager) {
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glDepthFunc(GL11.GL_EQUAL);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glDepthMask(false);
            GL11.glDisable(GL11.GL_CULL_FACE);
        OpenGlHelper.glBlendFunc(768, 1, 1, 0);
        GL11.glColor4f(0.38F, 0.19F, 0.61F, 1.0F);
        textureManager.bindTexture(ENCHANTED_ITEM_GLINT);
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPushMatrix();
        GL11.glScalef(0.125F, 0.125F, 0.125F);
        GL11.glTranslatef((float)(Minecraft.getSystemTime() % 3000L) / 3000.0F * 8.0F, 0.0F, 0.0F);
        GL11.glRotatef(-50.0F, 0.0F, 0.0F, 1.0F);
        this.renderGlintGeometry();
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        GL11.glScalef(0.125F, 0.125F, 0.125F);
        GL11.glTranslatef((float)(-(Minecraft.getSystemTime() % 4873L)) / 4873.0F * 8.0F, 0.0F, 0.0F);
        GL11.glRotatef(10.0F, 0.0F, 0.0F, 1.0F);
        this.renderGlintGeometry();
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopAttrib();
    }

    private void renderGlintGeometry() {
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        ItemRenderer.renderItemIn2D(
                Tessellator.instance,
                0.0F,
                0.0F,
                1.0F,
                1.0F,
                256,
                256,
                0.0625F
        );
        GL11.glMatrixMode(GL11.GL_TEXTURE);
    }

}
