package com.voidsrift.riftflux.aquaticabyss.client;

import com.voidsrift.riftflux.aquaticabyss.entity.EntityAquaticCreature;
import com.voidsrift.riftflux.client.pets.PetPreviewRenderHelper;
import com.voidsrift.riftflux.entity.IPreviewBounds;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/** Shared renderer (1.1.1 {@code RenderAquaticCreature}): idle bobbing in water, size scale and body pitch. */
@SideOnly(Side.CLIENT)
public abstract class RenderAquaticCreature extends RenderLiving {
    protected RenderAquaticCreature(ModelAquatic model) {
        super(model, 0.0F);
    }

    @Override
    protected void preRenderCallback(EntityLivingBase living, float partialTick) {
        ((ModelAquatic)mainModel).partialTick = partialTick;
        EntityAquaticCreature creature = (EntityAquaticCreature)living;
        float time = creature.ticksExisted + creature.randNumTick + partialTick;
        if (creature.isInWater() && creature.riddenByEntity == null) {
            float moveScale = 0.04F;
            GL11.glTranslatef(MathHelper.cos(time * 0.16F) * moveScale, MathHelper.sin(time * 0.12F) * moveScale,
                    MathHelper.sin(time * 0.08F) * moveScale);
        }
        if (creature.scale != 1.0F) {
            GL11.glScalef(creature.scale, creature.scale, creature.scale);
        }
        if (creature instanceof IPreviewBounds && PetPreviewRenderHelper.isRenderingPreview()) {
            // Portraits face mobs at the viewer, which shows a long body end-on as a speck: turn it side-on so its
            // length spans the box, and centre the whole body instead of the head end.
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, 0.0F, -((IPreviewBounds)creature).getPreviewCenterOffset());
        }
    }

    @Override
    protected void rotateCorpse(EntityLivingBase living, float bob, float yaw, float partialTick) {
        EntityAquaticCreature creature = (EntityAquaticCreature)living;
        if (!creature.getRotatePitch()) {
            super.rotateCorpse(living, bob, yaw, partialTick);
            return;
        }

        float pitch = creature.prevCurrentPitch + (creature.currentPitch - creature.prevCurrentPitch) * partialTick;
        GL11.glRotatef(180.0F - yaw, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-pitch, 1.0F, 0.0F, 0.0F);
        if (living.deathTime > 0) {
            float f = MathHelper.sqrt_float((living.deathTime + partialTick - 1.0F) / 20.0F * 1.6F);
            GL11.glRotatef(Math.min(f, 1.0F) * getDeathMaxRotation(living), 0.0F, 0.0F, 1.0F);
        } else if (creature.hasCustomNameTag()) {
            String name = EnumChatFormatting.getTextWithoutFormattingCodes(living.getCommandSenderName());
            if ("Dinnerbone".equals(name) || "Grumm".equals(name)) {
                GL11.glTranslatef(0.0F, living.height + 0.1F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            }
        }
    }
}
