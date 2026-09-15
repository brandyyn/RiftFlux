/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  DummyCore.Utils.MathUtils
 *  DummyCore.Utils.MiscUtils
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockContainer
 *  net.minecraft.block.material.Material
 *  net.minecraft.client.renderer.texture.IIconRegister
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.tileentity.TileEntity
 *  net.minecraft.util.ChatComponentText
 *  net.minecraft.util.IChatComponent
 *  net.minecraft.util.IIcon
 *  net.minecraft.util.MathHelper
 *  net.minecraft.world.World
 */
package terraWorld.terraArts.Common.Block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import terraWorld.terraArts.Common.Registry.ItemRegistry;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;
import terraWorld.terraArts.Mod.TerraArts;
import terraWorld.terraArts.Network.TAPacketHandler;
import terraWorld.terraArts.Utils.EnumOverlay;
import terraWorld.terraArts.Utils.TAConfig;

public class BlockTAChest
extends BlockContainer {
    public static String[] names = new String[]{"Iron", "Gold", "Diamond", "Gem", "Darkness"};
    public int type;
    private final Random furnaceRand = new Random();
    private boolean isActive = false;
    @SideOnly(value=Side.CLIENT)
    private IIcon furnaceIconTop;
    @SideOnly(value=Side.CLIENT)
    private IIcon furnaceIconFront;
    public IIcon[] allOverlays = new IIcon[128];

    public BlockTAChest(int rarity) {
        this(rarity, Material.iron);
    }

    /** Allows ports to retain the original chest material without changing
     * the legacy TerraArts variants (which remain iron). */
    protected BlockTAChest(int rarity, Material material) {
        super(material);
        this.type = rarity;
    }

    public boolean renderAsNormalBlock() {
        return false;
    }

    public int getRenderType() {
        return TAConfig.chestRendererID;
    }

    public Item getItemDropped(int p_149650_1_, Random p_149650_2_, int p_149650_3_) {
        return null;
    }

    public void onBlockAdded(World par1World, int par2, int par3, int par4) {
        super.onBlockAdded(par1World, par2, par3, par4);
        this.setDefaultDirection(par1World, par2, par3, par4);
    }

    private void setDefaultDirection(World par1World, int x, int y, int z) {
        if (!par1World.isRemote) {
            // World.getBlock() provides a missing chunk.  Chests can also be
            // placed by other mods or structures, so the generator's interior
            // spawn range is not sufficient protection here.  Treat an
            // unloaded neighbor as air; this preserves the default facing and
            // keeps onBlockAdded from cascading chunk generation.
            Block block = getLoadedNeighbor(par1World, x, y, z - 1);
            Block block1 = getLoadedNeighbor(par1World, x, y, z + 1);
            Block block2 = getLoadedNeighbor(par1World, x - 1, y, z);
            Block block3 = getLoadedNeighbor(par1World, x + 1, y, z);
            int b0 = 3;
            if (block.func_149730_j() && !block1.func_149730_j()) {
                b0 = 3;
            }
            if (block1.func_149730_j() && !block.func_149730_j()) {
                b0 = 2;
            }
            if (block2.func_149730_j() && !block3.func_149730_j()) {
                b0 = 5;
            }
            if (block3.func_149730_j() && !block2.func_149730_j()) {
                b0 = 4;
            }
            par1World.setBlockMetadataWithNotify(x, y, z, b0, 2);
        }
    }

    private static Block getLoadedNeighbor(World world, int x, int y, int z) {
        return world.blockExists(x, y, z) ? world.getBlock(x, y, z) : Blocks.air;
    }

    @SideOnly(value=Side.CLIENT)
    public void registerBlockIcons(IIconRegister par1IconRegister) {
        this.allOverlays[0] = par1IconRegister.registerIcon("terraarts:chestoverlay_generic");
        this.allOverlays[1] = par1IconRegister.registerIcon("terraarts:chestoverlay_side");
        this.allOverlays[2] = par1IconRegister.registerIcon("terraarts:chestoverlay_lock");
        for (int i = 3; i < EnumOverlay.values().length + 3; ++i) {
            this.allOverlays[i] = par1IconRegister.registerIcon("terraarts:chestoverlay_" + EnumOverlay.values()[i - 3].getName());
        }
    }

    public boolean onBlockActivated(World par1World, int par2, int par3, int par4, EntityPlayer par5EntityPlayer, int par6, float par7, float par8, float par9) {
        if (par1World.isRemote) {
            return true;
        }
        TileEntityTAChest chest = (TileEntityTAChest)par1World.getTileEntity(par2, par3, par4);
        ItemStack heldStack = par5EntityPlayer.getCurrentEquippedItem();
        boolean hasMatchingKey = heldStack != null
                && heldStack.getItem() == ItemRegistry.key
                && heldStack.getItemDamage() >= this.type;
        boolean wasAlreadyUnlocked = chest != null
                && TAConfig.saveChestInformation
                && chest.unlocked;
        if (hasMatchingKey || !TAConfig.chestsRequireKeys || wasAlreadyUnlocked) {
            boolean newlyUnlocked = false;
            if (TAConfig.saveChestInformation && chest != null && !chest.unlocked) {
                chest.unlocked = true;
                newlyUnlocked = true;
                par1World.playSoundEffect(par2 + 0.5D, par3 + 0.5D, par4 + 0.5D, "random.levelup", 1.0F, 2.0F);
                chest.onPlaced();
            }
            if (newlyUnlocked && TAConfig.chestsConsumeKeys && hasMatchingKey) {
                par5EntityPlayer.inventory.decrStackSize(par5EntityPlayer.inventory.currentItem, 1);
                par1World.playSoundEffect(par2 + 0.5D, par3 + 0.5D, par4 + 0.5D, "random.break", 1.0F, 1.0F);
            }
            par5EntityPlayer.openGui((Object)TerraArts.instance, 374436, par1World, par2, par3, par4);
        } else {
            par5EntityPlayer.addChatMessage((IChatComponent)new ChatComponentText(
                    StatCollector.translateToLocal("chat.terraarts.chestLocked")));
            par1World.playSoundEffect(par2 + 0.5D, par3 + 0.5D, par4 + 0.5D, "random.door_open", 1.0F, 2.0F);
        }
        return true;
    }

    public TileEntity createNewTileEntity(World par1World) {
        return new TileEntityTAChest();
    }

    public void onBlockPlacedBy(World par1World, int par2, int par3, int par4, EntityLivingBase par5EntityLivingBase, ItemStack chestDropStack) {
        int l = MathHelper.floor_double((double)((double)(par5EntityLivingBase.rotationYaw * 4.0f / 360.0f) + 0.5)) & 3;
        if (l == 0) {
            par1World.setBlockMetadataWithNotify(par2, par3, par4, 2, 2);
        }
        if (l == 1) {
            par1World.setBlockMetadataWithNotify(par2, par3, par4, 5, 2);
        }
        if (l == 2) {
            par1World.setBlockMetadataWithNotify(par2, par3, par4, 3, 2);
        }
        if (l == 3) {
            par1World.setBlockMetadataWithNotify(par2, par3, par4, 4, 2);
        }
        TileEntityTAChest chest = (TileEntityTAChest)par1World.getTileEntity(par2, par3, par4);
        NBTTagCompound dropTag = chestDropStack.getTagCompound();
        if (dropTag == null) dropTag = new NBTTagCompound();
        chest.readFromNBT(dropTag);
        chest.xCoord = par2;
        chest.yCoord = par3;
        chest.zCoord = par4;
        chest.onPlaced();
    }

    public void breakBlock(World par1World, int par2, int par3, int par4, Block par5, int par6) {
        ItemStack chestDropStack = new ItemStack((Block)this, 1, 0);
        NBTTagCompound dropTag = new NBTTagCompound();
        TileEntityTAChest chest = (TileEntityTAChest)par1World.getTileEntity(par2, par3, par4);
        chest.writeToNBT(dropTag);
        chestDropStack.setTagCompound(dropTag);
        EntityItem chestItem = new EntityItem(par1World, (double)par2 + 0.5, (double)par3 + 0.5, (double)par4 + 0.5, chestDropStack);
        chestItem.setPositionAndRotation((double)par2 + 0.5, (double)par3 + 0.5, (double)par4 + 0.5, 1.0f, 1.0f);
        chestItem.motionX += (par1World.rand.nextDouble() - 0.5D) / 3.0D;
        chestItem.motionY += par1World.rand.nextDouble() / 3.0D;
        chestItem.motionZ += (par1World.rand.nextDouble() - 0.5D) / 3.0D;
        if (!par1World.isRemote) {
            par1World.spawnEntityInWorld((Entity)chestItem);
        }
        par1World.playSoundEffect(par2 + 0.5D, par3 + 0.5D, par4 + 0.5D, "fireworks.blast", 1.0F, 0.1F);
        super.breakBlock(par1World, par2, par3, par4, par5, par6);
    }

    public TileEntity createNewTileEntity(World p_149915_1_, int p_149915_2_) {
        return this.createNewTileEntity(p_149915_1_);
    }
}
