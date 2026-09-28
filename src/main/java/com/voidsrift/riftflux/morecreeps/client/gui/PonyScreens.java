package com.voidsrift.riftflux.morecreeps.client.gui;

import com.voidsrift.riftflux.morecreeps.entity.EntityPony;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

/** Client half of {@code MessageOpenGuiPony}; kept here so common code never references the screen classes. */
@SideOnly(Side.CLIENT)
public final class PonyScreens {
    private PonyScreens() {
    }

    public static void open(int entityId, int screen) {
        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.theWorld;
        Entity entity = world == null ? null : world.getEntityByID(entityId);
        if (!(entity instanceof EntityPony)) {
            return;
        }
        EntityPony pony = (EntityPony) entity;
        switch (screen) {
            case EntityPony.SCREEN_COMMAND:
                mc.displayGuiScreen(new GuiPony(pony));
                break;
            case EntityPony.SCREEN_TRAINING:
                mc.displayGuiScreen(new GuiPonyTraining(pony));
                break;
            case EntityPony.SCREEN_NAME:
                mc.displayGuiScreen(new GuiPonyName(pony));
                break;
            default:
                break;
        }
    }
}
