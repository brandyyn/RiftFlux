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
import diversity.world.WorldGenBlueMushroom;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockBlueMushroom
extends BlockBush
implements IGrowable {
    private int metadata = 0;

    public BlockBlueMushroom() {
        super(Material.plants);
        float f = 0.3f;
        this.setBlockBounds(0.5f - f, 0.0f, 0.5f - f, 0.5f + f, f * 2.0f, 0.5f + f);
        this.setTickRandomly(true);
    }

    public AxisAlignedBB getCollisionBoundingBoxFromPool(World par1World, int par2, int par3, int i) {
        return null;
    }

    public int tickRate(World par1World) {
        return 10;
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

    public void onNeighborBlockChange(World world, int x, int y, int z, Block block) {
        super.onNeighborBlockChange(world, x, y, z, block);
        this.checkFlowerChange(world, x, y, z);
    }

    @SideOnly(value=Side.CLIENT)
    public void registerBlockIcons(IIconRegister par1IconRegister) {
        this.blockIcon = par1IconRegister.registerIcon(this.getTextureName());
    }

    protected final void checkFlowerChange(World world, int x, int y, int z) {
        if (!this.canBlockStay(world, x, y, z)) {
            this.dropBlockAsItem(world, x, y, z, world.getBlockMetadata(x, y, z), 0);
            world.setBlockToAir(x, y, z);
        }
    }

    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.canBlockSeeTheSky(x, y, z)) {
            return;
        }
        if (random.nextInt(25) == 0) {
            int tempY;
            int tempZ;
            int tempX;
            int b0 = 4;
            int l = 5;
            for (tempX = x - b0; tempX <= x + b0; ++tempX) {
                for (tempZ = z - b0; tempZ <= z + b0; ++tempZ) {
                    for (tempY = y - 1; tempY <= y + 1; ++tempY) {
                        if (world.getBlock(tempX, tempY, tempZ) != this || --l > 0) continue;
                        return;
                    }
                }
            }
            tempX = x + random.nextInt(3) - 1;
            tempZ = y + random.nextInt(2) - random.nextInt(2);
            tempY = z + random.nextInt(3) - 1;
            for (int l1 = 0; l1 < 4; ++l1) {
                if (world.isAirBlock(tempX, tempZ, tempY) && this.canBlockStay(world, tempX, tempZ, tempY)) {
                    x = tempX;
                    y = tempZ;
                    z = tempY;
                }
                tempX = x + random.nextInt(3) - 1;
                tempZ = y + random.nextInt(2) - random.nextInt(2);
                tempY = z + random.nextInt(3) - 1;
            }
            if (world.isAirBlock(tempX, tempZ, tempY) && this.canBlockStay(world, tempX, tempZ, tempY)) {
                world.setBlock(tempX, tempZ, tempY, (Block)this);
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
        return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
    }

    public boolean canBlockStay(World world, int x, int y, int z) {
        if (ModConfig.allowPlantsOnAnyBlock
                && RFPlantContext.isPlayerPlaced(world, x, y, z)
                && RFPlantContext.hasNonAirSupportBelow(world, x, y, z)) {
            return true;
        }
        if (y >= 0 && y < 256) {
            Block block = world.getBlock(x, y - 1, z);
            return !world.canBlockSeeTheSky(x, y, z) && block.equals(EnumBlock.fungal.block) && block.canSustainPlant((IBlockAccess)world, x, y - 1, z, ForgeDirection.UP, (IPlantable)this);
        }
        return false;
    }

    public boolean fertilizeMushroom(World world, int x, int y, int z, Random random) {
        int i = world.getBlockMetadata(x, y, z);
        WorldGenBlueMushroom worldgenbigmushroom = new WorldGenBlueMushroom();
        return worldgenbigmushroom.generate(world, random, x, y, z);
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
