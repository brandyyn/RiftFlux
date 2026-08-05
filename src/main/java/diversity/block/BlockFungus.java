/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.Block
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.util.IIcon
 */
package diversity.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

public class BlockFungus
extends Block {
    @SideOnly(value=Side.CLIENT)
    private IIcon side;

    public BlockFungus() {
        super(Material.grass);
    }

    @SideOnly(value=Side.CLIENT)
    public void registerBlockIcons(IIconRegister par1IconRegister) {
        this.side = par1IconRegister.registerIcon(this.getTextureName() + "_side");
        this.blockIcon = par1IconRegister.registerIcon(this.getTextureName());
    }

    public IIcon getIcon(int i, int k) {
        if (i == 1 || i == 0) {
            return this.blockIcon;
        }
        return this.side;
    }

    public int quantityDropped(Random par1Random) {
        return 5 + par1Random.nextInt(5);
    }

    public int idDropped(int par1, Random par2Random, int par3) {
        return 0;
    }
}

