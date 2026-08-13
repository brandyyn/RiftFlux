package com.voidsrift.riftflux.bubblewand;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public final class BlockSoap extends Block {
    public BlockSoap() {
        super(Material.clay);
        this.setBlockName("riftflux.soap_block");
        this.setBlockTextureName("riftflux:soap_block");
        this.setCreativeTab(CreativeTabs.tabBlock);
        this.setHardness(1.25F);
        this.setResistance(4.0F);
        this.setStepSound(soundTypeCloth);
        this.slipperiness = 0.94F;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        if (world.isRemote) {
            spawnBubbleParticles(world, x, y, z);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean addDestroyEffects(World world, int x, int y, int z, int metadata, EffectRenderer renderer) {
        spawnBubbleParticles(world, x, y, z);
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean addHitEffects(World world, MovingObjectPosition target, EffectRenderer renderer) {
        return true;
    }

    private static void spawnBubbleParticles(World world, int x, int y, int z) {
        for (int i = 0; i < 16; i++) {
            double px = x + 0.1D + world.rand.nextDouble() * 0.8D;
            double py = y + 0.1D + world.rand.nextDouble() * 0.8D;
            double pz = z + 0.1D + world.rand.nextDouble() * 0.8D;
            riftflux.proxy.spawnBubbleWandSuds(
                    world,
                    px,
                    py,
                    pz,
                    (world.rand.nextDouble() - 0.5D) * 0.08D,
                    0.04D + world.rand.nextDouble() * 0.08D,
                    (world.rand.nextDouble() - 0.5D) * 0.08D
            );
        }
    }
}
