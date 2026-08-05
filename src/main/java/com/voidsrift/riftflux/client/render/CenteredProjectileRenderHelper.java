package com.voidsrift.riftflux.client.render;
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
            double renderDistance,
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
        renderDistance = Math.max(0.0D, renderDistance);
        return renderX * renderX + renderY * renderY + renderZ * renderZ < renderDistance * renderDistance;
    }
}
