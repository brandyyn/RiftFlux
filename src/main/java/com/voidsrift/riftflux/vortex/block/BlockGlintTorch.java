package com.voidsrift.riftflux.vortex.block;

import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gravestone.particle.EntityColoredFlameFX;
import java.util.Random;
import net.minecraft.block.BlockTorch;
import net.minecraft.client.Minecraft;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.world.World;

/** A torch tinted by one Glint Rune colour; one block is registered per colour, so no tile entity is needed. */
public class BlockGlintTorch extends BlockTorch {
    private final int glint;
    private final int flameRgb;

    public BlockGlintTorch(int glint) {
        this.glint = glint;
        this.flameRgb = GlintRuneColors.getVividRgb(glint);
        this.setHardness(0.0F);
        this.setLightLevel(0.9375F);
        this.setStepSound(soundTypeWood);
        this.setBlockName("glint_torch_" + glint);
        this.setBlockTextureName("riftflux:glint_torch_" + glint);
        this.setCreativeTab(CreativeTabs.tabDecorations);
    }

    public int getGlint() {
        return this.glint;
    }

    /** Mirrors BlockTorch's flame placement with the rune colour. */
    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        int meta = world.getBlockMetadata(x, y, z);
        double px = x + 0.5F;
        double py = y + 0.7F;
        double pz = z + 0.5F;
        double up = 0.22D;
        double side = 0.27D;
        if (meta == 1) {
            px -= side;
            py += up;
        } else if (meta == 2) {
            px += side;
            py += up;
        } else if (meta == 3) {
            pz -= side;
            py += up;
        } else if (meta == 4) {
            pz += side;
            py += up;
        }
        world.spawnParticle("smoke", px, py, pz, 0.0D, 0.0D, 0.0D);
        Minecraft.getMinecraft().effectRenderer.addEffect(
                new EntityColoredFlameFX(world, px, py, pz, 0.0D, 0.0D, 0.0D, this.flameRgb));
    }
}
