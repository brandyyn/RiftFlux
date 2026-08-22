/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockBush
 *  net.minecraft.block.IGrowable
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.init.Blocks
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 *  net.minecraftforge.common.EnumPlantType
 *  net.minecraftforge.common.IPlantable
 *  net.minecraftforge.common.util.ForgeDirection
 */
package diversity.block;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.RFPlantContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.suppliers.EnumBlock;
import diversity.world.WorldGenPhosMushroom;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockPhosMushroom
extends BlockBush
implements IGrowable {
    private int metadata = 0;

    public BlockPhosMushroom() {
        super(Material.plants);
        float f = 0.5f;
        this.setBlockBounds(0.5f - f, 0.0f, 0.5f - f, 0.5f + f, f * 2.0f, 0.5f + f);
        this.setTickRandomly(true);
    }

    @SideOnly(value=Side.CLIENT)
    public void registerBlockIcons(IIconRegister par1IconRegister) {
        this.blockIcon = par1IconRegister.registerIcon(this.getTextureName());
    }

    public AxisAlignedBB getCollisionBoundingBoxFromPool(World par1World, int par2, int par3, int i) {
        return null;
    }

    public boolean isOpaqueCube() {
        return false;
    }

    public boolean renderAsNormalBlock() {
        return false;
    }

    @SideOnly(value=Side.CLIENT)
    public int getRenderType() {
        return 1;
    }

    public void onNeighborBlockChange(World par1World, int par2, int par3, int par4, Block par5) {
        super.onNeighborBlockChange(par1World, par2, par3, par4, par5);
        this.checkFlowerChange(par1World, par2, par3, par4);
    }

    protected final void checkFlowerChange(World par1World, int par2, int par3, int par4) {
        if (!this.canBlockStay(par1World, par2, par3, par4) || par1World.getBlock(par2, par3 - 1, par4) != EnumBlock.fungal.block) {
            this.dropBlockAsItem(par1World, par2, par3, par4, par1World.getBlockMetadata(par2, par3, par4), 0);
            par1World.setBlockToAir(par2, par3, par4);
        }
    }

    public void updateTick(World par1World, int par2, int par3, int par4, Random par5Random) {
        if (par1World.canBlockSeeTheSky(par2, par3, par4)) {
            return;
        }
        if (par5Random.nextInt(100) == 0) {
            int byte0 = 4;
            int i = 5;
            for (int j = par2 - byte0; j <= par2 + byte0; ++j) {
                for (int l = par4 - byte0; l <= par4 + byte0; ++l) {
                    for (int j1 = par3 - 1; j1 <= par3 + 1; ++j1) {
                        if (par1World.getBlock(j, j1, l) != this || --i > 0) continue;
                        return;
                    }
                }
                int k = par2 + par5Random.nextInt(3) - 1;
                int i1 = par3 + par5Random.nextInt(2) - par5Random.nextInt(2);
                int k1 = par4 + par5Random.nextInt(3) - 1;
                for (int l1 = 0; l1 < 4; ++l1) {
                    if (par1World.isAirBlock(k, i1, k1) && this.canBlockStay(par1World, k, i1, k1)) {
                        par2 = k;
                        par3 = i1;
                        par4 = k1;
                    }
                    k = par2 + par5Random.nextInt(3) - 1;
                    i1 = par3 + par5Random.nextInt(2) - par5Random.nextInt(2);
                    k1 = par4 + par5Random.nextInt(3) - 1;
                }
                if (!par1World.isAirBlock(k, i1, k1) || !this.canBlockStay(par1World, k, i1, k1) || par5Random.nextInt(5) != 0) continue;
                par1World.setBlock(k, i1, k1, (Block)this);
            }
        }
    }

    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        if (ModConfig.allowPlantsOnAnyBlock
                && RFPlantContext.isItemBlockPlacementCall()
                && RFPlantContext.hasNonAirSupportBelow(world, x, y, z)
                && world.getBlock(x, y, z).isReplaceable(world, x, y, z)) {
            return true;
        }
        if (world.getBlock(x, y + 1, z) == Blocks.air && world.getBlock(x, y - 1, z) == EnumBlock.fungal.block) {
            return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
        }
        return false;
    }

    public boolean canBlockStay(World world, int x, int y, int z) {
        if (ModConfig.allowPlantsOnAnyBlock
                && RFPlantContext.isPlayerPlaced(world, x, y, z)
                && RFPlantContext.hasNonAirSupportBelow(world, x, y, z)) {
            return true;
        }
        if (y < 0 || y >= 256) {
            return false;
        }
        Block block = world.getBlock(x, y - 1, z);
        return !world.canBlockSeeTheSky(x, y, z)
                && block == EnumBlock.fungal.block
                && block.canSustainPlant((IBlockAccess)world, x, y - 1, z, ForgeDirection.UP, (IPlantable)this);
    }

    public int idDropped(int par1, Random par2Random, int par3) {
        return Block.getIdFromBlock((Block)EnumBlock.phos_mushroom.block);
    }

    public boolean fertilizeMushroom(World world, int x, int y, int z, Random random) {
        world.setBlockToAir(x, y, z);
        WorldGenPhosMushroom worldgenbigmushroom = new WorldGenPhosMushroom();
        if (worldgenbigmushroom == null || !worldgenbigmushroom.generate(world, random, x, y - 1, z)) {
            world.setBlock(x, y, z, EnumBlock.phos_mushroom.block);
            return false;
        }
        return true;
    }

    public boolean func_149851_a(World p_149851_1_, int p_149851_2_, int p_149851_3_, int p_149851_4_, boolean p_149851_5_) {
        return true;
    }

    public boolean func_149852_a(World p_149852_1_, Random p_149852_2_, int p_149852_3_, int p_149852_4_, int p_149852_5_) {
        return (double)p_149852_2_.nextFloat() < 0.4;
    }

    public void func_149853_b(World p_149853_1_, Random p_149853_2_, int p_149853_3_, int p_149853_4_, int p_149853_5_) {
        this.fertilizeMushroom(p_149853_1_, p_149853_3_, p_149853_4_, p_149853_5_, p_149853_2_);
    }

    public EnumPlantType getPlantType(IBlockAccess world, int x, int y, int z) {
        return EnumPlantType.Cave;
    }
}
