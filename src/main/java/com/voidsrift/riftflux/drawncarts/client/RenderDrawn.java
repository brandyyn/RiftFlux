package com.voidsrift.riftflux.drawncarts.client;

import com.voidsrift.riftflux.drawncarts.entity.EntityDrawn;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import org.lwjgl.opengl.GL11;

/**
 * Shared cart renderer: faces the puller, wobbles when hit, and draws the model in the flipped (-1, -1, 1) space the
 * 1.18 model definitions use. Port of AstikorCarts' {@code DrawnRenderer}. Banners are not ported (1.7.10 has none).
 */
public abstract class RenderDrawn extends Render {
    protected final ModelCart model;
    private final ResourceLocation texture;
    private final RenderBlocks renderBlocks = new RenderBlocks();
    private EntityItem scratchItem;

    protected RenderDrawn(ModelCart model, ResourceLocation texture) {
        this.model = model;
        this.texture = texture;
        this.shadowSize = 1.0F;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return this.texture;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float entityYaw, float delta) {
        EntityDrawn cart = (EntityDrawn) entity;
        float yaw = cart.getRenderYaw(delta);
        float pitch = cart.getRenderPitch(delta);
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        setupRotation(cart, yaw, delta);
        this.model.setupAnim(cart, delta, pitch);
        bindEntityTexture(cart);
        this.model.renderCart(0.0625F);
        renderContents(cart, delta);
        renderBanner(cart);
        GL11.glPopMatrix();
    }

    /**
     * An Et Futurum banner standing at the back of the cart, drawn through the banner item's own renderer (its
     * standing-banner model and pattern texture), so no Et Futurum class is referenced here.
     */
    private void renderBanner(EntityDrawn cart) {
        ItemStack banner = cart.getBanner();
        if (banner == null) {
            return;
        }
        IItemRenderer renderer = MinecraftForgeClient.getItemRenderer(banner, IItemRenderer.ItemRenderType.ENTITY);
        GL11.glPushMatrix();
        this.model.body.postRender(0.0625F);
        GL11.glTranslatef(0.55F, -0.1F, 0.85F);
        // Back to world orientation (Y up) from the flipped model space.
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(0.6F, 0.6F, 0.6F);
        if (renderer != null) {
            if (this.scratchItem == null || this.scratchItem.worldObj != cart.worldObj) {
                this.scratchItem = new EntityItem(cart.worldObj);
                this.scratchItem.hoverStart = 0.0F;
            }
            this.scratchItem.setEntityItemStack(banner);
            renderer.renderItem(IItemRenderer.ItemRenderType.ENTITY, banner, this.renderBlocks, this.scratchItem);
        } else {
            renderItem(cart.worldObj, banner);
        }
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void setupRotation(EntityDrawn cart, float yaw, float delta) {
        GL11.glRotatef(180.0F - yaw, 0.0F, 1.0F, 0.0F);
        float time = cart.getTimeSinceHit() - delta;
        if (time > 0.0F) {
            GL11.glTranslatef(0.0F, 1.2F, 0.0F);
            float damage = Math.max(cart.getDamageTaken() - delta, 0.0F);
            float angle = MathHelper.sin(time) * time * damage / 60.0F;
            GL11.glRotatef(angle * cart.getForwardDirection(), 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(0.0F, -1.2F, 0.0F);
            GL11.glTranslatef(0.0F, angle / 32.0F, 0.0F);
        }
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
    }

    protected void renderContents(EntityDrawn cart, float delta) {
    }

    /** True when the stack draws as a 3D block (cube-like render types). */
    protected static boolean isBlock3d(ItemStack stack) {
        return stack.getItem() instanceof ItemBlock && stack.getItemSpriteNumber() == 0
                && RenderBlocks.renderItemIn3d(Block.getBlockFromItem(stack.getItem()).getRenderType());
    }

    /** Draws a block item as a one-block cube centred on the current origin, upright in world space. */
    protected void renderBlock(ItemStack stack) {
        Block block = Block.getBlockFromItem(stack.getItem());
        this.renderManager.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
        this.renderBlocks.useInventoryTint = true;
        this.renderBlocks.renderBlockAsItem(block, stack.getItemDamage(), 1.0F);
    }

    /**
     * Draws one copy of any item the way an item frame does (2D items get their thickness, blocks their model, custom
     * item renderers their entity form).
     */
    protected void renderItem(World world, ItemStack stack) {
        if (this.scratchItem == null || this.scratchItem.worldObj != world) {
            this.scratchItem = new EntityItem(world);
            this.scratchItem.hoverStart = 0.0F;
        }
        int count = stack.stackSize;
        stack.stackSize = 1;
        this.scratchItem.setEntityItemStack(stack);
        Render itemRender = RenderManager.instance.getEntityClassRenderObject(EntityItem.class);
        boolean frame = RenderItem.renderInFrame;
        RenderItem.renderInFrame = true;
        try {
            itemRender.doRender(this.scratchItem, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F);
        } finally {
            RenderItem.renderInFrame = frame;
            stack.stackSize = count;
        }
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** Leaves the item and block atlases for the cart texture again. */
    protected void rebindCartTexture() {
        this.renderManager.renderEngine.bindTexture(this.texture);
    }

    protected static Minecraft mc() {
        return Minecraft.getMinecraft();
    }
}
