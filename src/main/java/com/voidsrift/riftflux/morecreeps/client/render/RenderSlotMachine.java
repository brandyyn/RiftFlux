package com.voidsrift.riftflux.morecreeps.client.render;

import com.voidsrift.riftflux.morecreeps.client.model.ModelSlotMachine;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/** 1.2.5 Slot Machine renderer: the model is drawn at a fixed 2.5 scale; reels animate from the entity's reel state. */
@SideOnly(Side.CLIENT)
public class RenderSlotMachine extends RenderCreep {
    public RenderSlotMachine() {
        super(new ModelSlotMachine(), 0.5F);
    }

    @Override
    protected void doScaling(EntityCreepBase creep) {
        GL11.glScalef(2.5F, 2.5F, 2.5F);
    }
}
