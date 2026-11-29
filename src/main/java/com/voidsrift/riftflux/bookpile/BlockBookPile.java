package com.voidsrift.riftflux.bookpile;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.ItemDropSpreadController;
import com.voidsrift.riftflux.util.MagicPowderBlockHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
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
import net.nmccoy.legendgear.legacy.LegendGear;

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
                && this.hasSupport(world, x, y, z);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (world.isRemote || !ModConfig.bookPileBreakWhenUnsupported) {
            return;
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityBookPile && ((TileEntityBookPile)tile).isFloating()) {
            return;
        }
        if (!this.hasSupport(world, x, y, z)) {
            world.func_147480_a(x, y, z, true);
        }
    }

    private boolean hasSupport(World world, int x, int y, int z) {
        return !world.isAirBlock(x, y - 1, z);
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
        if (ModConfig.bookPileMagicFloatEnabled && MagicPowderBlockHelper.isMagicPowder(held)) {
            // Enchanting an already floating pile is a no-op so stray clicks
            // with powder do not pull books off it.
            if (pile.isFloating()) {
                return true;
            }
            double centerY = y + pile.getVisualHeight() * 0.5D;
            if (world.isRemote) {
                // Same transformation burst ItemMagicPowder plays on converted blocks.
                world.spawnParticle("largeexplode", x + 0.5D, centerY, z + 0.5D, 0.0D, 0.0D, 0.0D);
                for (int i = 0; i < 20; i++) {
                    LegendGear.proxy.addSparkleParticle(
                            world,
                            x + 0.5D + world.rand.nextGaussian() * 0.5D,
                            centerY + world.rand.nextGaussian() * 0.5D,
                            z + 0.5D + world.rand.nextGaussian() * 0.5D,
                            0.0D,
                            -0.02D,
                            0.0D,
                            1.0F
                    );
                }
            } else {
                pile.setFloating(true);
                MagicPowderBlockHelper.consume(player);
                world.playSoundEffect(x + 0.5D, centerY, z + 0.5D, "legendgear:sprinkle", 0.2F, 1.0F);
                world.playSoundEffect(x + 0.5D, centerY, z + 0.5D, "legendgear:transform", 1.0F,
                        0.7F + world.rand.nextFloat() * 0.5F);
            }
            return true;
        }
        if (!world.isRemote) {
            float dropHeight = pile.isFloating() ? pile.getVisualHeight() - 0.25F : 0.125F * pile.getBookCount();
            ItemStack removed = pile.removeTopBook();
            if (removed != null) {
                EntityItem drop = new EntityItem(
                        world,
                        x + 0.5D,
                        y + 0.25D + dropHeight,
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
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityBookPile && ((TileEntityBookPile)tile).isFloating()) {
            // Cover the hovering books so they can still be targeted and picked apart.
            float height = ((TileEntityBookPile)tile).getVisualHeight();
            this.setBlockBounds(0.1875F, 0.0F, 0.1875F, 0.8125F, height, 0.8125F);
            return;
        }
        int count = Math.min(4, world.getBlockMetadata(x, y, z) + 1);
        this.setBlockBounds(0.1875F, 0.0F, 0.1875F, 0.8125F, count * 0.25F, 0.8125F);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof TileEntityBookPile && ((TileEntityBookPile)tile).isFloating()) {
            // Floating piles collide per book through addCollisionBoxesToList.
            return null;
        }
        this.setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addCollisionBoxesToList(
            World world,
            int x,
            int y,
            int z,
            AxisAlignedBB mask,
            List boxes,
            Entity entity
    ) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityBookPile) || !((TileEntityBookPile)tile).isFloating()) {
            super.addCollisionBoxesToList(world, x, y, z, mask, boxes, entity);
            return;
        }
        // Each hovering book is a separate solid platform at its resting
        // height; the render-only bob is ignored so standing stays steady.
        TileEntityBookPile pile = (TileEntityBookPile)tile;
        int count = pile.getBookCount();
        for (int i = 0; i < count; i++) {
            double bottom = y + TileEntityBookPile.getFloatingBookBottom(i);
            AxisAlignedBB box = AxisAlignedBB.getBoundingBox(
                    x + 0.1875D, bottom, z + 0.1875D,
                    x + 0.8125D, bottom + 0.25D, z + 0.8125D);
            if (mask.intersectsWith(box)) {
                boxes.add(box);
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityBookPile) || !((TileEntityBookPile)tile).isFloating()
                || random.nextInt(3) != 0) {
            return;
        }
        float height = ((TileEntityBookPile)tile).getVisualHeight();
        world.spawnParticle(
                "enchantmenttable",
                x + 0.5D + (random.nextDouble() - 0.5D) * 0.8D,
                y + 0.2D + random.nextDouble() * height,
                z + 0.5D + (random.nextDouble() - 0.5D) * 0.8D,
                (random.nextDouble() - 0.5D) * 0.5D,
                random.nextDouble() * 0.3D,
                (random.nextDouble() - 0.5D) * 0.5D
        );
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
