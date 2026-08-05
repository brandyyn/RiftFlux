package net.nmccoy.legendgear.legacy.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Arrays;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.nmccoy.legendgear.legacy.CommonProxy;
import net.nmccoy.legendgear.legacy.LegendGear;

public class BlockSwordPedestal extends BlockContainer {
    @SideOnly(Side.CLIENT)
    private IIcon frontIcon;
    @SideOnly(Side.CLIENT)
    private IIcon sideIcon;
    @SideOnly(Side.CLIENT)
    private IIcon topHorizontalIcon;
    @SideOnly(Side.CLIENT)
    private IIcon topVerticalIcon;

    public BlockSwordPedestal(int par1) {
        super(Material.rock);
        this.setStepSound(soundTypeStone);
        this.setHardness(4.0f);
        this.setBlockName("blockSwordPedestal");
        this.setCreativeTab(LegendGear.creativeTab);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.frontIcon = register.registerIcon("legendgear:blockSwordPedestal_front");
        this.sideIcon = register.registerIcon("legendgear:blockSwordPedestal_side");
        this.topHorizontalIcon = register.registerIcon("legendgear:blockSwordPedestal_top_h");
        this.topVerticalIcon = register.registerIcon("legendgear:blockSwordPedestal_top_v");
        this.blockIcon = this.frontIcon;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        return new ItemStack(this);
    }

    @Override
    public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 start, Vec3 end) {
        TileEntity tile = this.getPedestalTile(world, x, y, z);
        if (tile instanceof TileEntityPedestal && ((TileEntityPedestal) tile).contents != null) {
            MovingObjectPosition swordHit = this.getSwordSelectionBox(world, x, y, z).calculateIntercept(start, end);
            if (swordHit != null) {
                return new MovingObjectPosition(x, y + 1, z, swordHit.sideHit, swordHit.hitVec);
            }
        }
        return super.collisionRayTrace(world, x, y, z, start, end);
    }

    private AxisAlignedBB getSwordSelectionBox(IBlockAccess world, int x, int y, int z) {
        if ((world.getBlockMetadata(x, y, z) & 2) != 0) {
            return AxisAlignedBB.getBoundingBox(
                    x + 0.25D, y + 0.4375D, z + 0.46875D,
                    x + 0.75D, y + 1.5D, z + 0.53125D
            );
        }
        return AxisAlignedBB.getBoundingBox(
                x + 0.46875D, y + 0.4375D, z + 0.25D,
                x + 0.53125D, y + 1.5D, z + 0.75D
        );
    }

    @Override
    public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TileEntityPedestal && ((TileEntityPedestal) tile).isRedstonePulsing() ? 15 : 0;
    }

    @Override
    public int isProvidingStrongPower(IBlockAccess world, int x, int y, int z, int side) {
        return this.isProvidingWeakPower(world, x, y, z, side);
    }

    @Override
    public boolean canProvidePower() {
        return true;
    }

    @Override
    public IIcon getIcon(int side, int meta) {
        if ((meta & 2) == 0) {
            if (side == ForgeDirection.UP.ordinal() || side == ForgeDirection.DOWN.ordinal()) {
                return this.topVerticalIcon;
            }
            if (side == ForgeDirection.NORTH.ordinal() || side == ForgeDirection.SOUTH.ordinal()) {
                return this.sideIcon;
            }
            if (side == ForgeDirection.WEST.ordinal() || side == ForgeDirection.EAST.ordinal()) {
                return this.frontIcon;
            }
        } else {
            if (side == ForgeDirection.UP.ordinal() || side == ForgeDirection.DOWN.ordinal()) {
                return this.topHorizontalIcon;
            }
            if (side == ForgeDirection.NORTH.ordinal() || side == ForgeDirection.SOUTH.ordinal()) {
                return this.frontIcon;
            }
            if (side == ForgeDirection.WEST.ordinal() || side == ForgeDirection.EAST.ordinal()) {
                return this.sideIcon;
            }
        }
        return this.frontIcon;
    }

    public static boolean isSword(ItemStack item) {
        if (item == null) {
            return false;
        }
        int itemId = Item.getIdFromItem(item.getItem());
        int index = Arrays.binarySearch(LegendGear.alsoCountAsSwords, itemId);
        return item.getItem() instanceof ItemSword || index >= 0;
    }

    public static int getPedestalComparatorSignal(IBlockAccess world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityPedestal && ((TileEntityPedestal) tile).contents != null) {
            return 15;
        }
        return (world.getBlockMetadata(x, y, z) & 8) != 0 ? 15 : 0;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return getPedestalComparatorSignal(world, x, y, z);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
        TileEntityPedestal tile = this.getPedestalTile(world, x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        ItemStack held = player.getCurrentEquippedItem();

        if (world.isRemote && tile != null) {
            if (held == null && (tile.contents != null || (meta & 8) != 0)) {
                return true;
            }
            if (held != null
                    && tile.contents == null
                    && isSword(held)
                    && (world.isAirBlock(x, y + 1, z) || world.getBlock(x, y + 1, z) == LegendGear.blockPedestalTech)) {
                return true;
            }
        }

        if (tile != null && held == null && tile.contents != null) {
            if (!world.isRemote) {
                ItemStack removed = tile.extractItems(1);
                if (removed == null) {
                    return true;
                }
                player.inventory.setInventorySlotContents(player.inventory.currentItem, removed);
                player.inventory.markDirty();
                world.playSoundAtEntity(player, "legendgear:placementStable", 0.8f, 1.0f);
                world.setBlockMetadataWithNotify(x, y, z, meta & 7, 3);
                world.setBlockToAir(x, y + 1, z);
                tile.triggerRedstonePulse();
                world.notifyBlocksOfNeighborChange(x, y, z, this);
                world.markBlockForUpdate(x, y, z);
            }
            return true;
        }

        if (tile != null && held == null && tile.contents == null && (meta & 8) != 0) {
            if (!world.isRemote) {
                world.setBlockMetadataWithNotify(x, y, z, meta & 7, 3);
                world.setBlockToAir(x, y + 1, z);
                tile.markDirty();
                world.markBlockForUpdate(x, y, z);
            }
            return true;
        }

        if (tile != null
                && held != null
                && tile.contents == null
                && isSword(held)
                && (world.isAirBlock(x, y + 1, z) || world.getBlock(x, y + 1, z) == LegendGear.blockPedestalTech)) {
            if (!world.isRemote) {
                ItemStack stored = held.copy();
                stored.stackSize = 1;
                tile.setInventorySlotContents(0, stored);
                if (held.stackSize <= 1) {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                } else {
                    held.stackSize--;
                    player.inventory.markDirty();
                }
                world.playSoundAtEntity(player, "legendgear:placement", 0.8f, 1.0f);
                int newMeta = meta | 8;
                world.setBlockMetadataWithNotify(x, y, z, newMeta, 3);
                world.setBlock(x, y + 1, z, LegendGear.blockPedestalTech, newMeta, 3);
                tile.triggerRedstonePulse();
                world.notifyBlocksOfNeighborChange(x, y, z, this);
                world.markBlockForUpdate(x, y, z);
            }
            return true;
        }

        return false;
    }

    public void ejectSword(World world, int x, int y, int z, boolean stillAround) {
        if (world.isRemote) {
            return;
        }

        TileEntityPedestal tile = this.getPedestalTile(world, x, y, z);
        if (tile != null && tile.contents != null) {
            ItemStack sword = tile.contents.copy();
            sword.stackSize = 1;
            EntityItem drop = new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, sword);
            drop.delayBeforeCanPickup = 10;
            world.spawnEntityInWorld(drop);
            if (stillAround) {
                int meta = world.getBlockMetadata(x, y, z);
                tile.clearContents();
                world.setBlockMetadataWithNotify(x, y, z, meta & 7, 3);
                tile.triggerRedstonePulse();
                world.notifyBlocksOfNeighborChange(x, y, z, this);
                world.markBlockForUpdate(x, y, z);
            }
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        this.ejectSword(world, x, y, z, false);
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public void setBlockBoundsForItemRender() {
        this.setBlockBounds(0.25f, 0.0F, 0.0f, 0.75f, 0.5f, 1.0f);
    }

    @Override
    public int getRenderType() {
        return CommonProxy.pedestalRenderID;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        if ((world.getBlockMetadata(x, y, z) & 2) != 0) {
            this.setBlockBounds(0.0f, 0.0F, 0.25f, 1.0F, 0.5f, 0.75f);
        } else {
            this.setBlockBounds(0.25f, 0.0F, 0.0f, 0.75f, 0.5f, 1.0f);
        }
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityPedestal();
    }

    private TileEntityPedestal getPedestalTile(World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TileEntityPedestal ? (TileEntityPedestal) tile : null;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
        int facing = MathHelper.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        if (facing == 0) {
            world.setBlockMetadataWithNotify(x, y, z, 2, 3);
        } else if (facing == 1) {
            world.setBlockMetadataWithNotify(x, y, z, 1, 3);
        } else if (facing == 2) {
            world.setBlockMetadataWithNotify(x, y, z, 3, 3);
        } else if (facing == 3) {
            world.setBlockMetadataWithNotify(x, y, z, 0, 3);
        }
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }
}
