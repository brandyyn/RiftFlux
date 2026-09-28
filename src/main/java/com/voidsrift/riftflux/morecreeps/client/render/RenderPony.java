package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.client.model.ModelPony;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.entity.EntityPony;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * 1.2.5 {@code CREEPSRenderPony}: scaled by the pony's size, a sick pony lies on its side, the winged ninth breed is
 * see-through (an additive pass plus an alpha-blended pass), and a need icon from {@code ponyicons.png} floats above
 * ponies within 32 blocks that neither ride nor carry anything: hunger, thirst, snacks, growth or sickness for babies,
 * level progress for adults. 1.2.5's name and health plate never drew (it required the pony to be riding while the
 * HUD required it not to be), so the pony name uses the vanilla name tag, lifted to the icon.
 */
@SideOnly(Side.CLIENT)
public class RenderPony extends RenderCreepOwnable {
    private static final ResourceLocation ICONS = new ResourceLocation(MoreCreeps.MODID, "textures/entity/ponyicons.png");
    private static final int ICON_RANGE = 32;

    private final ModelPony ponyModel;

    public RenderPony() {
        this(new ModelPony());
    }

    private RenderPony(ModelPony model) {
        super(model, 0.4F);
        ponyModel = model;
    }

    @Override
    protected boolean shouldDoScaling(EntityCreepBase creep) {
        return false;
    }

    @Override
    protected void preRenderCreep(EntityCreepBase creep, float partialTicks) {
        EntityPony pony = (EntityPony) creep;
        if (pony.getPonyBreed() == EntityPony.FLYING_BREED) {
            GL11.glEnable(GL11.GL_NORMALIZE);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        }
        float size = pony.getModelSize();
        GL11.glScalef(size, size, size);
        if (pony.getSicky() > 0) {
            GL11.glRotatef(-122.0F, 0.0F, 0.0F, -1.0F);
            GL11.glTranslatef(0.0F, 1.4F, 0.0F);
        }
    }

    @Override
    protected void renderCreep(EntityCreepBase creep, double x, double y, double z, float yaw, float partialTicks) {
        super.renderCreep(creep, x, y, z, yaw, partialTicks);
        if (((EntityPony) creep).getPonyBreed() == EntityPony.FLYING_BREED) {
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glDisable(GL11.GL_NORMALIZE);
        }
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (pass != 0 || ((EntityPony) entity).getPonyBreed() != EntityPony.FLYING_BREED || entity.isInvisible()) {
            return -1;
        }
        setRenderPassModel(ponyModel);
        GL11.glEnable(GL11.GL_NORMALIZE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        return 1;
    }

    /** Height of the icon's top edge above the hooves (1.2.5: size + 0.25, icon 50 scaled units up). */
    private static double iconTop(EntityPony pony) {
        float scale = pony.getAdult() ? 0.0156F : 0.0275F;
        return pony.getModelSize() + 0.25F + 50.0F * scale;
    }

    @Override
    protected void func_96449_a(EntityLivingBase entity, double x, double y, double z, String name, float scale, double distanceSq) {
        // Vanilla draws the tag at height + 0.5; move it just above the need icon instead.
        double labelY = y + iconTop((EntityPony) entity) + 0.05D - entity.height - 0.5D;
        super.func_96449_a(entity, x, labelY, z, name, scale, distanceSq);
    }

    @Override
    protected void passSpecialRender(EntityLivingBase entity, double x, double y, double z) {
        super.passSpecialRender(entity, x, y, z);

        EntityPony pony = (EntityPony) entity;
        if (pony.riddenByEntity != null || pony.ridingEntity != null || renderManager.livingPlayer == null
                || pony.getDistanceSqToEntity(renderManager.livingPlayer) > ICON_RANGE * ICON_RANGE) {
            return;
        }

        int column;
        int row;
        if (pony.getAdult()) {
            row = 4;
            column = (int) Math.min(7.0F, pony.getTotalDamage() / (float) pony.getLevelDamage() * 0.8F * 10.0F);
        } else if (pony.getSicky() > 0) {
            row = 5;
            column = (int) Math.min(7.0F, (5001 - pony.getSicky()) / 5000.0F * 7.0F);
        } else {
            int timer = pony.getIconTimer();
            if (timer < 200) {
                row = 0;
                column = pony.getHungry() / 10;
            } else if (timer < 400) {
                row = 1;
                column = pony.getThirsty() / 10;
            } else if (timer < 800) {
                row = 2;
                column = pony.getSnacky() / 10;
            } else {
                row = 3;
                column = (int) (((pony.getModelSize() - 0.25F) * 100.0F + 1.0F) / 10.0F);
            }
        }
        column = Math.max(0, Math.min(7, column));

        float scale = pony.getAdult() ? 0.0156F : 0.0275F;
        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y + pony.getModelSize() + 0.25F, (float) z);
        GL11.glNormal3f(0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
        GL11.glScalef(-scale, -scale, scale);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        bindTexture(ICONS);
        drawIcon(-16, -50, column, row);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }

    /** One 32x32 cell of the 256x256 icon sheet. */
    private static void drawIcon(int x, int y, int column, int row) {
        float f = 0.00390625F;
        float u = column * 32;
        float v = row * 32;
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + 32, 0.0D, u * f, (v + 32) * f);
        tessellator.addVertexWithUV(x + 32, y + 32, 0.0D, (u + 32) * f, (v + 32) * f);
        tessellator.addVertexWithUV(x + 32, y, 0.0D, (u + 32) * f, v * f);
        tessellator.addVertexWithUV(x, y, 0.0D, u * f, v * f);
        tessellator.draw();
    }
}
