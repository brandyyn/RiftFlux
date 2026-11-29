package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Base renderer for More Creeps creatures: texture from {@link EntityCreepBase#getTextureLocation()} and
 * model scaling by {@link EntityCreepBase#getModelSize()}. Subclasses override the typed hooks
 * ({@link #preRenderCreep}, {@link #shouldDoScaling}, {@link #getShadowSize}) instead of the raw 1.7.10
 * callbacks.
 */
@SideOnly(Side.CLIENT)
public class RenderCreep extends RenderLiving {
    /** Top of the unscaled model above its feet in blocks, or 0 to place the name tag by the hitbox height. */
    private float nameTagModelHeight;
    /** Model part the held item is attached to, or null when the creature shows no held item. */
    private ModelRenderer heldItemArm;
    private ModelRenderer mouthPart;
    private float mouthX;
    private float mouthY;
    private float mouthZ;
    private float mouthItemSize;

    public RenderCreep(ModelBase model, float shadowSize) {
        super(model, shadowSize);
    }

    public RenderCreep(ModelBase model) {
        this(model, 1.0F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityCreepBase) entity).getTextureLocation();
    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks) {
        EntityCreepBase creep = (EntityCreepBase) entity;
        shadowSize = getShadowSize(creep);
        renderCreep(creep, x, y, z, yaw, partialTicks);
    }

    /** Renders the creep; subclasses add overlays around {@code super.renderCreep}. */
    protected void renderCreep(EntityCreepBase creep, double x, double y, double z, float yaw, float partialTicks) {
        super.doRender(creep, x, y, z, yaw, partialTicks);
    }

    @Override
    protected final void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        EntityCreepBase creep = (EntityCreepBase) entity;
        preRenderCreep(creep, partialTicks);
        if (shouldDoScaling(creep)) {
            doScaling(creep);
        }
    }

    /** Extra GL setup before the model renders (1.12.2 {@code preRenderCallback} body minus scaling). */
    protected void preRenderCreep(EntityCreepBase creep, float partialTicks) {
    }

    protected void doScaling(EntityCreepBase creep) {
        float modelSize = creep.getModelSize();
        GL11.glScalef(modelSize, modelSize, modelSize);
    }

    protected boolean shouldDoScaling(EntityCreepBase creep) {
        return true;
    }

    protected float getShadowSize(EntityCreepBase creep) {
        return shadowSize;
    }

    /**
     * Places the name tag above the rendered model instead of the hitbox: {@code height} is the top of the model
     * at scale 1 (blocks above the feet) and is multiplied by {@link #getRenderScaleY}. Tall creatures whose model
     * rises above the hitbox and creatures whose model is scaled independently of the hitbox need this.
     */
    protected final void setNameTagModelHeight(float height) {
        nameTagModelHeight = height;
    }

    /** Vertical scale applied by {@link #doScaling}; renderers that scale differently override both. */
    protected float getRenderScaleY(EntityCreepBase creep) {
        return shouldDoScaling(creep) ? creep.getModelSize() : 1.0F;
    }

    /** Height of the rendered model's top above the feet, in blocks. */
    protected float getNameTagHeight(EntityCreepBase creep) {
        return nameTagModelHeight > 0.0F ? nameTagModelHeight * getRenderScaleY(creep) : creep.height;
    }

    /** Offset that moves a vanilla label (drawn at {@code height + 0.5}) to {@link #getNameTagHeight} + 0.5. */
    protected final double getNameTagOffset(EntityCreepBase creep) {
        return getNameTagHeight(creep) - creep.height;
    }

    @Override
    protected void passSpecialRender(EntityLivingBase entity, double x, double y, double z) {
        super.passSpecialRender(entity, x, y + getNameTagOffset((EntityCreepBase) entity), z);
    }

    /**
     * The 1.2.5 "eye glow" render pass ({@code CREEPSRender*.eyeGlow}): {@code texture} drawn over the body with an
     * alpha that grows as the creature's surroundings get darker. 1.2.5 set the pass colour directly, which drew it
     * unlit; the 1.7.10 equivalent is full lightmap brightness. Call from {@code shouldRenderPass} for pass 0 after
     * {@code setRenderPassModel(mainModel)}.
     *
     * @param additive 1.2.5 Evil Light used {@code GL_ONE, GL_ONE_MINUS_SRC_ALPHA} instead of normal alpha blending
     */
    protected final int renderGlowPass(EntityLivingBase entity, ResourceLocation texture, boolean additive) {
        bindTexture(texture);
        GL11.glEnable(GL11.GL_BLEND);
        if (additive) {
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        } else {
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        }
        GL11.glDepthMask(!entity.isInvisible());
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, (1.0F - entity.getBrightness(1.0F)) * 0.5F);
        return 1;
    }

    /** Draws the creature's held item in {@code arm} like 1.2.5 did (its renderers' held-item pass). */
    protected final void setHeldItemArm(ModelRenderer arm) {
        heldItemArm = arm;
    }

    /** Draws a carried mouth item (the fetched frisbee) in {@code head}'s jaws; see {@link CreepsHeldItemRenderer#renderInMouth}. */
    protected final void setMouth(ModelRenderer head, float x, float y, float z, float itemSize) {
        mouthPart = head;
        mouthX = x;
        mouthY = y;
        mouthZ = z;
        mouthItemSize = itemSize;
    }

    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        super.renderEquippedItems(entity, partialTicks);
        if (mouthPart != null && CreepsHeldItemRenderer.isMouthItem(entity.getHeldItem())) {
            CreepsHeldItemRenderer.renderInMouth(renderManager, entity, mouthPart, mouthX, mouthY, mouthZ, mouthItemSize);
        } else if (heldItemArm != null) {
            CreepsHeldItemRenderer.renderHeldItem(renderManager, entity, heldItemArm);
        }
    }

    /**
     * Vanilla nametag rules, except for creeps stacked on the viewer: those sit at the camera, so a label above them
     * would swing around the screen as the viewer looks around.
     */
    @Override
    protected boolean func_110813_b(EntityLivingBase entity) {
        return !isOnViewerStack(entity) && super.func_110813_b(entity);
    }

    protected final boolean isOnViewerStack(EntityLivingBase entity) {
        return renderManager.livingPlayer != null
                && entity instanceof EntityCreepBase
                && ((EntityCreepBase) entity).isRidingStackOf(renderManager.livingPlayer);
    }
}
