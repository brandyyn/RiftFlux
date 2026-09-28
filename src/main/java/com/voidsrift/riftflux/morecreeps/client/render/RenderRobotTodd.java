package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelRobotTodd;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 1.2.5 {@code CREEPSRenderRobotTodd}: shadow 0.6, energy layer while hurt, held item in the armR. */
@SideOnly(Side.CLIENT)
public class RenderRobotTodd extends RenderCreepRobot {
    public RenderRobotTodd() {
        super(new ModelRobotTodd(), 0.6F);
        setNameTagModelHeight(1.63F);
        setHeldItemArm(((ModelRobotTodd) mainModel).armR);
    }
}
