package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelRobotTed;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.entity.EntityRobotTed;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/**
 * 1.2.5 {@code CREEPSRenderRobotTed}: shadow 0.6, energy layer while hurt, held item in the arm1R, and the model
 * raised by the robot's hover cycle ({@link EntityRobotTed#getFloatOffset}).
 */
@SideOnly(Side.CLIENT)
public class RenderRobotTed extends RenderCreepRobot {
    public RenderRobotTed() {
        super(new ModelRobotTed(), 0.6F);
        setNameTagModelHeight(1.67F);
        setHeldItemArm(((ModelRobotTed) mainModel).arm1R);
    }

    @Override
    protected void preRenderCreep(EntityCreepBase creep, float partialTicks) {
        // The model space is flipped (y down) here, so a negative translation raises the robot.
        GL11.glTranslatef(0.0F, -((EntityRobotTed) creep).getFloatOffset(partialTicks), 0.0F);
    }

    @Override
    protected float getNameTagHeight(EntityCreepBase creep) {
        return super.getNameTagHeight(creep) + ((EntityRobotTed) creep).getFloatOffset(1.0F);
    }
}
