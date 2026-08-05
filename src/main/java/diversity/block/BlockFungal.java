/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.Block
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.init.Blocks
 *  net.minecraft.item.Item
 *  net.minecraft.util.IIcon
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 */
package diversity.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.suppliers.EnumBlock;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockFungal
extends Block {
    @SideOnly(value=Side.CLIENT)
    private IIcon top;
    @SideOnly(value=Side.CLIENT)
    private IIcon snow;

    public BlockFungal() {
        super(Material.grass);
        this.setTickRandomly(true);
        this.setCreativeTab(CreativeTabs.tabBlock);
    }

    @SideOnly(value=Side.CLIENT)
    public IIcon getIcon(int p_149691_1_, int p_149691_2_) {
        return p_149691_1_ == 1 ? this.top : (p_149691_1_ == 0 ? Blocks.dirt.getBlockTextureFromSide(p_149691_1_) : this.blockIcon);
    }

    public void updateTick(World world, int x, int y, int z, Random random) {
        if (y > 55 || world.canBlockSeeTheSky(x, y + 1, z) || world.getBlockLightOpacity(x, y + 1, z) > 2) {
            world.setBlock(x, y, z, Blocks.dirt, 0, 3);
        } else {
            for (int i = 0; i < 4; ++i) {
                int tempX = x + random.nextInt(3) - 1;
                int tempY = y + random.nextInt(5) - 3;
                int tempZ = z + random.nextInt(3) - 1;
                Block block = world.getBlock(tempX, tempY + 1, tempZ);
                if (!world.getBlock(tempX, tempY, tempZ).equals(Blocks.dirt) || world.canBlockSeeTheSky(x, y + 1, z) || world.getBlockLightOpacity(tempX, tempY + 1, tempZ) > 2) continue;
                world.setBlock(tempX, tempY, tempZ, EnumBlock.fungal.block, 0, 3);
            }
        }
    }

    public Item getItemDropped(int p_149650_1_, Random p_149650_2_, int p_149650_3_) {
        return Blocks.dirt.getItemDropped(0, p_149650_2_, p_149650_3_);
    }

    @SideOnly(value=Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int type) {
        if (type == 1) {
            return this.top;
        }
        if (type == 0) {
            return Blocks.dirt.getBlockTextureFromSide(type);
        }
        Material material = world.getBlock(x, y + 1, z).getMaterial();
        return !material.equals(Material.snow) && !material.equals(Material.craftedSnow) ? this.blockIcon : this.snow;
    }

    @SideOnly(value=Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister) {
        this.blockIcon = iconRegister.registerIcon(this.getTextureName() + "_side");
        this.top = iconRegister.registerIcon(this.getTextureName() + "_top");
        this.snow = iconRegister.registerIcon("grass_side_snowed");
    }

    @SideOnly(value=Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        super.randomDisplayTick(world, x, y, z, random);
        if (random.nextInt(10) == 0) {
            world.spawnParticle("townaura", (double)((float)x + random.nextFloat()), (double)((float)y + 1.1f), (double)((float)z + random.nextFloat()), 0.0, 0.0, 0.0);
        }
    }
}

