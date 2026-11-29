package com.voidsrift.riftflux.deepresonance.block;

import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Lens for the infusing laser, placed against a tank. Facing (metadata 0..3 = north, south, west, east) points from
 * the laser towards the tank; the thin pane sits on the tank side. No tile entity.
 */
public class BlockLens extends Block {
    public BlockLens() {
        super(Material.iron);
        setHardness(2.0F);
        setResistance(4.5F);
        setStepSound(soundTypeGlass);
        setCreativeTab(DeepResonanceContent.tab);
    }

    @Override
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon(DeepResonanceContent.tex("lens"));
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        // The player stands where the laser goes, so the lens faces away from the player.
        int rot = MathHelper.floor_double(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        int meta = rot == 0 ? 1 : rot == 1 ? 2 : rot == 2 ? 0 : 3;
        world.setBlockMetadataWithNotify(x, y, z, meta, 2);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        ForgeDirection dir = DeepResonanceContent.facing(world.getBlockMetadata(x, y, z));
        switch (dir) {
            case NORTH: setBlockBounds(0.1F, 0.1F, 0.0F, 0.9F, 0.9F, 0.1F); break;
            case SOUTH: setBlockBounds(0.1F, 0.1F, 0.9F, 0.9F, 0.9F, 1.0F); break;
            case WEST: setBlockBounds(0.0F, 0.1F, 0.1F, 0.1F, 0.9F, 0.9F); break;
            default: setBlockBounds(0.9F, 0.1F, 0.1F, 1.0F, 0.9F, 0.9F); break;
        }
    }

    @Override
    public void setBlockBoundsForItemRender() {
        setBlockBounds(0.1F, 0.1F, 0.45F, 0.9F, 0.9F, 0.55F);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public int getRenderType() {
        return DeepResonanceContent.renderId;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }
}
