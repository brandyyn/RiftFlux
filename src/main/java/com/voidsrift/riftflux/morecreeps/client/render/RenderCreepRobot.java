package com.voidsrift.riftflux.morecreeps.client.render;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Shared 1.2.5 renderer behaviour of Robot Ted and Robot Todd: while hurt, a charged-creeper style energy layer
 * ({@code /armor/power.png} in 1.2.5, the creeper armour texture in 1.7.10) is drawn additively over the robot.
 * 1.2.5 picked a new random texture offset every frame; the offset here changes every tick instead, so it is
 * frame-rate independent and stops while the game is paused.
 */
@SideOnly(Side.CLIENT)
abstract class RenderCreepRobot extends RenderCreep {
    private static final ResourceLocation POWER_TEXTURE = new ResourceLocation("textures/entity/creeper/creeper_armor.png");

    RenderCreepRobot(ModelBase model, float shadowSize) {
        super(model, shadowSize);
        setRenderPassModel(mainModel);
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        if (entity.hurtTime <= 0) {
            return -1;
        }
        if (pass == 1) {
            // Pseudo-random 0..29 per tick, as 1.2.5 rand.nextInt(30).
            int step = (entity.ticksExisted * 1103515245 + entity.getEntityId() * 12345) >>> 16;
            float offset = (step % 30) * 0.01F;
            bindTexture(POWER_TEXTURE);
            GL11.glMatrixMode(GL11.GL_TEXTURE);
            GL11.glLoadIdentity();
            GL11.glTranslatef(offset, offset, 0.0F);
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
