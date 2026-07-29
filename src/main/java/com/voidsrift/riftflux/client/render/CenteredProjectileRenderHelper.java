package com.voidsrift.riftflux.client.render;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;

@SideOnly(Side.CLIENT)
public final class CenteredProjectileRenderHelper {
    private CenteredProjectileRenderHelper() {
    }

    public static boolean shouldHide(
            Entity shooter,
            boolean centered,
            double renderX,
            double renderY,
            double renderZ
    ) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (!centered
                || minecraft.thePlayer == null
                || minecraft.gameSettings.thirdPersonView != 0
                || shooter != minecraft.thePlayer) {
            return false;
        }
        double renderDistance = Math.max(0.0D, (double)ModConfig.centeredProjectileRenderDistance);
        return renderX * renderX + renderY * renderY + renderZ * renderZ < renderDistance * renderDistance;
    }
}
