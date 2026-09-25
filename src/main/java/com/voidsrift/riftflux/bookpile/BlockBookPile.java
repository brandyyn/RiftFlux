package com.voidsrift.riftflux.bookpile;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.ItemDropSpreadController;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public final class BlockBookPile extends BlockContainer {
    @SideOnly(Side.CLIENT)
    private IIcon bookIcon;

    public BlockBookPile() {
        super(Material.cloth);
        this.setBlockName("riftflux.book_pile");
        // A pile should take a moment to break rather than disappearing on a
        // near-instant hand tap, while remaining softer than ordinary blocks.
        this.setHardness(0.3F);
        this.setStepSound(Block.soundTypeCloth);
        this.setCreativeTab(null);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityBookPile();
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return super.canPlaceBlockAt(world, x, y, z)
                && this.hasSolidFloor(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!this.hasSolidFloor(world, x, y, z)) {
            world.func_147480_a(x, y, z, true);
        }
    }

    private boolean hasSolidFloor(World world, int x, int y, int z) {
        return BookPilePlacement.isChestBlock(world, x, y - 1, z)
                || World.doesBlockHaveSolidTopSurface(world, x, y - 1, z);
    }

    @Override
    public boolean onBlockActivated(
            World world,
            int x,
            int y,
            int z,
            EntityPlayer player,
            int side,
            float hitX,
            float hitY,
            float hitZ
    ) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityBookPile)) {
            return false;
        }
        TileEntityBookPile pile = (TileEntityBookPile)tile;
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && player.isSneaking() && BookPilePlacement.isPlaceableBook(held)) {
            // Handle stacking at the block boundary as well as through the
            // item-use/event hooks.  Block activation is the authoritative
            // path for an already placed pile, so this remains reliable when
            // another block or item consumes the interaction event first.
            return BookPilePlacement.tryPlaceOrStack(held, player, world, x, y, z, side);
        }
        if (!world.isRemote) {
            int previousCount = pile.getBookCount();
            ItemStack removed = pile.removeTopBook();
            if (removed != null) {
                EntityItem drop = new EntityItem(
                        world,
                        x + 0.5D,
                        y + 0.25D + 0.125D * previousCount,
                        z + 0.5D,
                        removed.copy()
                );
                drop.motionX = 0.0D;
                drop.motionY = 0.0D;
                drop.motionZ = 0.0D;
                drop.delayBeforeCanPickup = 0;
                world.spawnEntityInWorld(drop);

                if (ModConfig.bookPileInstantPickup) {
                    drop.onCollideWithPlayer(player);
                }
                if (pile.getBookCount() == 0) {
                    world.setBlockToAir(x, y, z);
                }
                world.playSoundEffect(
                        x + 0.5D,
                        y + 0.5D,
                        z + 0.5D,
                        "random.pop",
                        0.3F,
                        1.2F
                );
            }
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int metadata) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!world.isRemote && tile instanceof TileEntityBookPile) {
            TileEntityBookPile pile = (TileEntityBookPile)tile;
            for (int i = 0; i < 4; i++) {
                ItemStack book = pile.getBook(i);
                if (book != null) {
                    spawnBook(world, x, y, z, book);
                }
            }
            pile.clearBooks();
        }
        super.breakBlock(world, x, y, z, block, metadata);
    }

    private static void spawnBook(World world, int x, int y, int z, ItemStack stack) {
        EntityItem entity = new EntityItem(world, x + 0.5D, y + 0.25D, z + 0.5D, stack.copy());
        entity.delayBeforeCanPickup = 10;
        ItemDropSpreadController.applyBlockDropMotion(entity);
        world.spawnEntityInWorld(entity);
    }

    @Override
    public ItemStack getPickBlock(
            MovingObjectPosition target,
            World world,
            int x,
            int y,
            int z,
            EntityPlayer player
    ) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityBookPile) {
            TileEntityBookPile pile = (TileEntityBookPile)tile;
            ItemStack book = pile.getBook(pile.getBookCount() - 1);
            if (book != null) {
                return book.copy();
            }
        }
        return new ItemStack(net.minecraft.init.Items.book);
    }

    @Override
    public float getEnchantPowerBonus(World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        int books = tile instanceof TileEntityBookPile ? ((TileEntityBookPile)tile).getBookCount() : 0;
        return books * ModConfig.bookPileEnchantingPowerPerBook;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int count = Math.min(4, world.getBlockMetadata(x, y, z) + 1);
        this.setBlockBounds(0.1875F, 0.0F, 0.1875F, 0.8125F, count * 0.25F, 0.8125F);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return super.getSelectedBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public Item getItemDropped(int metadata, Random random, int fortune) {
        return null;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    /** Suppress vanilla's destroy particles; the pile's books are rendered by its tile entity. */
    @Override
    @SideOnly(Side.CLIENT)
    public boolean addDestroyEffects(
            World world,
            int x,
            int y,
            int z,
            int metadata,
            EffectRenderer effectRenderer
    ) {
        // The pile is rendered by its tile entity and has no block-dust texture.
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean addHitEffects(World world, MovingObjectPosition target, EffectRenderer effectRenderer) {
        // Suppress vanilla's fallback to the pile's placeholder block sprite.
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        this.bookIcon = register.registerIcon("riftflux:books/book_brown");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int metadata) {
        return this.bookIcon;
    }
}
