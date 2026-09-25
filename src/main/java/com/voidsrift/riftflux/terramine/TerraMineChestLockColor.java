package com.voidsrift.riftflux.terramine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

/** Original TerraArts latch tint for its five key/loot tiers. */
@SideOnly(Side.CLIENT)
public final class TerraMineChestLockColor {
    private TerraMineChestLockColor() {
    }

    public static void apply(int tier) {
        switch (clampTier(tier)) {
            case 1:
                // Gold key.
                GL11.glColor4f(1.0F, 1.0F, 0.0F, 1.0F);
                break;
            case 2:
                // Diamond key.
                GL11.glColor4f(0.0F, 1.0F, 1.0F, 1.0F);
                break;
            case 3:
                // Gem key.
                GL11.glColor4f(1.0F, 0.0F, 0.0F, 1.0F);
                break;
            case 4:
                // Darkness key.
                GL11.glColor4f(0.6F, 0.0F, 1.0F, 1.0F);
                break;
            default:
                // Iron key and invalid/uninitialized data.
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                break;
        }
    }

    public static int clampTier(int tier) {
        return TerraMineChestLockInfo.clampTier(tier);
    }

    public static void reset() {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
