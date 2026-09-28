package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelAtom;
import com.voidsrift.riftflux.morecreeps.entity.EntityAtom;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * 1.2.5 Atom renderer: fullbright (the entity reports full brightness), no shadow, scaled by the atom size, with the
 * charged-creeper energy shell as a second additive pass. 1.2.5 re-rolled the shell's texture offset with a random
 * number every frame; it now jumps once per tick from the entity's age, so it stops while paused.
 */
@SideOnly(Side.CLIENT)
public class RenderAtom extends RenderCreep {
    private static final ResourceLocation POWER_TEXTURE = new ResourceLocation("textures/entity/creeper/creeper_armor.png");

    public RenderAtom() {
        this(new ModelAtom());
    }

    private RenderAtom(ModelAtom model) {
        super(model, 0.0F);
        setRenderPassModel(model);
    }

    @Override
    protected float getShadowSize(EntityCreepBase creep) {
        return 0.0F;
    }

    @Override
    protected void doScaling(EntityCreepBase creep) {
        float scale = ((EntityAtom) creep).getAtomSize() * 0.3F;
        GL11.glScalef(scale, scale, scale);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (pass == 1) {
            float sparkle = (entity.ticksExisted * 7 + entity.getEntityId() * 13) % 30;
            bindTexture(POWER_TEXTURE);
            GL11.glMatrixMode(GL11.GL_TEXTURE);
            GL11.glLoadIdentity();
            GL11.glTranslatef(sparkle * 0.01F, sparkle * 0.01F, 0.0F);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glColor4f(0.5F, 0.5F, 0.5F, 1.0F);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
            return 1;
        }
        if (pass == 2) {
            GL11.glMatrixMode(GL11.GL_TEXTURE);
            GL11.glLoadIdentity();
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_BLEND);
        }
        return -1;
    }
}
