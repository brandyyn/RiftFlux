package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelArmyGuy;
import com.voidsrift.riftflux.morecreeps.entity.EntityArmyGuy;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

/** 1.2.5 Army Guy renderer: gun in the right hand, and the body sinks to the ground as the legs come off. */
@SideOnly(Side.CLIENT)
public class RenderArmyGuy extends RenderCreep {
    private final ModelArmyGuy armyModel;

    public RenderArmyGuy() {
        this(new ModelArmyGuy());
    }

    private RenderArmyGuy(ModelArmyGuy model) {
        super(model, 0.5F);
        armyModel = model;
    }

    @Override
    protected void preRenderCreep(EntityCreepBase creep, float partialTicks) {
        float sink = ((EntityArmyGuy) creep).getRenderSink();
        if (sink != 0.0F) {
            // The model matrix is Y-flipped here, so a positive translation moves it down.
            GL11.glTranslatef(0.0F, sink, 0.0F);
        }
    }

    @Override
    protected void renderEquippedItems(EntityLivingBase entity, float partialTicks) {
        super.renderEquippedItems(entity, partialTicks);
        CreepsHeldItemRenderer.renderHeldItem(renderManager, entity, armyModel.bipedRightArm);
    }
}
