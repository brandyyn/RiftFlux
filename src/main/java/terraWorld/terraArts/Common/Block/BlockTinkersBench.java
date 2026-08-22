/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  DummyCore.Utils.MiscUtils
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockContainer
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.tileentity.TileEntity
 *  net.minecraft.util.IIcon
 *  net.minecraft.world.World
 */
package terraWorld.terraArts.Common.Block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.item.EntityItem;
import terraWorld.terraArts.Common.Tile.TileEntityTACombiner;
import terraWorld.terraArts.Mod.TerraArts;

public class BlockTinkersBench
extends BlockContainer {
    @SideOnly(value=Side.CLIENT)
    private IIcon furnaceIconTop;
    @SideOnly(value=Side.CLIENT)
    private IIcon furnaceIconFront;

    public BlockTinkersBench() {
        super(Material.wood);
    }

    @SideOnly(value=Side.CLIENT)
    public IIcon getIcon(int par1, int par2) {
        return par1 == 1 ? this.furnaceIconTop : (par1 == 0 ? this.furnaceIconTop : (par1 != par2 ? this.blockIcon : this.furnaceIconFront));
    }

    @SideOnly(value=Side.CLIENT)
    public void registerBlockIcons(IIconRegister par1IconRegister) {
        this.blockIcon = par1IconRegister.registerIcon("terraarts:ttSide");
        this.furnaceIconFront = par1IconRegister.registerIcon("terraarts:ttSide");
        this.furnaceIconTop = par1IconRegister.registerIcon("terraarts:ttTop");
    }

    public boolean onBlockActivated(World par1World, int par2, int par3, int par4, EntityPlayer par5EntityPlayer, int par6, float par7, float par8, float par9) {
        if (par1World.isRemote) {
            return true;
        }
        par5EntityPlayer.openGui((Object)TerraArts.instance, 374436, par1World, par2, par3, par4);
        return true;
    }

    public TileEntity createNewTileEntity(World par1World) {
        return new TileEntityTACombiner();
    }

    public void breakBlock(World par1World, int par2, int par3, int par4, Block par5, int par6) {
        TileEntity tile = par1World.getTileEntity(par2, par3, par4);
        if (!par1World.isRemote && tile instanceof IInventory) {
            IInventory inventory = (IInventory) tile;
            for (int i = 0; i < inventory.getSizeInventory(); i++) {
                ItemStack stack = inventory.getStackInSlot(i);
                if (stack != null) par1World.spawnEntityInWorld(new EntityItem(par1World,
                        par2 + 0.5D, par3 + 0.5D, par4 + 0.5D, stack.copy()));
            }
        }
        super.breakBlock(par1World, par2, par3, par4, par5, par6);
    }

    public TileEntity createNewTileEntity(World p_149915_1_, int p_149915_2_) {
        return this.createNewTileEntity(p_149915_1_);
    }
}
