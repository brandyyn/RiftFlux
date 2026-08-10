package com.voidsrift.riftflux.invasion.wyrm;

import com.voidsrift.riftflux.invasion.wyrm.EntityEmissiveDustFX;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

@SideOnly(value=Side.CLIENT)
public final class WormClientParticles {
    private WormClientParticles() {
    }

    public static void spawnEmissiveDust(World world, double x, double y, double z, float r, float g, float b) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.effectRenderer == null || mc.theWorld == null) {
            return;
        }
        int setting = mc.gameSettings.particleSetting;
        if (setting == 1 && world.rand.nextInt(3) == 0) {
            setting = 2;
        }
        if (setting > 1) {
            return;
        }
        mc.effectRenderer.addEffect(new EntityEmissiveDustFX(world, x, y, z, r, g, b));
    }
}

