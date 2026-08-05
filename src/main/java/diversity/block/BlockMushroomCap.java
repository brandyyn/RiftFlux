/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.Block
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.init.Blocks
 *  net.minecraft.item.Item
 *  net.minecraft.util.IIcon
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
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockMushroomCap
extends Block {
    @SideOnly(value=Side.CLIENT)
    private IIcon capOUT;
    @SideOnly(value=Side.CLIENT)
    private IIcon capIN;

    public BlockMushroomCap(Material material) {
        super(material);
    }

    @SideOnly(value=Side.CLIENT)
    public void registerBlockIcons(IIconRegister par1IconRegister) {
        this.blockIcon = par1IconRegister.registerIcon(this.getTextureName() + "_sterm_side");
        this.capIN = par1IconRegister.registerIcon(this.getTextureName() + "_cap_in");
        this.capOUT = par1IconRegister.registerIcon(this.getTextureName() + "_cap_out");
    }

    public IIcon getIcon(int par1, int par2) {
        if (par2 == 11 && par1 > 0) {
            return this.capOUT;
        }
        if (par2 == 10 && par1 > 1) {
            return this.blockIcon;
        }
        if (par2 >= 1 && par2 <= 9 && par1 == 1) {
            return this.capOUT;
        }
        if (par2 >= 1 && par2 <= 3 && par1 == 2) {
            return this.capOUT;
        }
        if (par2 >= 7 && par2 <= 9 && par1 == 3) {
            return this.capOUT;
        }
        if ((par2 == 1 || par2 == 4 || par2 == 7) && par1 == 4) {
            return this.capOUT;
        }
        if ((par2 == 3 || par2 == 6 || par2 == 9) && par1 == 5) {
            return this.capOUT;
        }
        if (par2 == 14) {
            return this.capOUT;
        }
        if (par2 == 15) {
            return this.blockIcon;
        }
        return this.capIN;
    }

    public int quantityDropped(Random par1Random) {
        int i = par1Random.nextInt(10) - 7;
        if (i < 0) {
            i = 0;
        }
        return i;
    }

    public Item getItemDropped(int p_149650_1_, Random p_149650_2_, int p_149650_3_) {
        return Item.getItemById((int)Block.getIdFromBlock((Block)EnumBlock.blue_mushroom.block));
    }

    @SideOnly(value=Side.CLIENT)
    public Item getItem(World p_149694_1_, int p_149694_2_, int p_149694_3_, int p_149694_4_) {
        return Item.getItemById((int)Block.getIdFromBlock((Block)EnumBlock.blue_mushroom.block));
    }

    public boolean canPlaceBlockAt(World par1World, int par2, int par3, int par4) {
        if (par1World.getBlock(par2, par3 + 1, par4) == Blocks.air && par1World.getBlock(par2, par3 - 1, par4) == EnumBlock.fungal.block) {
            return super.canPlaceBlockAt(par1World, par2, par3, par4) && this.canBlockStay(par1World, par2, par3, par4);
        }
        return false;
    }
}

