package com.voidsrift.riftflux.vortex.block;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.blessings.BlockBlessingPillar;
import com.voidsrift.riftflux.blessings.TileEntityBlessingPillar;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.nmccoy.legendgear.block.TileEntityPlacedStar;
import net.nmccoy.legendgear.legacy.LegendGear;
import net.nmccoy.legendgear.legacy.blocks.BlockGrindNode;

/**
 * Applies Glint Runes to Alien Artifacts, torches, legacy Starbeam Rails and placed star pieces.
 * A null rune restores the uncoloured state. Coloured starbeam nodes only link
 * to nodes of the same colour (see EntityGrindStar).
 */
public final class GlintLightInteraction {
    private GlintLightInteraction() {
    }

    public static boolean applyToBlock(World world, int x, int y, int z, EntityPlayer player, ItemStack held) {
        if (held == null || held.getItem() != ModItems.glintRune
                || held.getItemDamage() < 0 || held.getItemDamage() > GlintRuneColors.BLANK_RUNE_METADATA) {
            return false;
        }
        int rune = held.getItemDamage();
        int newGlint = GlintRuneColors.isColoredRune(rune) ? rune : TileEntityGlint.NONE;
        Block block = world.getBlock(x, y, z);

        if (block instanceof BlockBlessingPillar) {
            // The tile entity lives on the lower half (even metadata).
            int baseY = world.getBlockMetadata(x, y, z) % 2 == 1 ? y - 1 : y;
            TileEntity tile = world.getTileEntity(x, baseY, z);
            if (!(tile instanceof TileEntityBlessingPillar)) {
                return false;
            }
            TileEntityBlessingPillar pillar = (TileEntityBlessingPillar) tile;
            if (pillar.getGlint() == newGlint) {
                player.swingItem();
                return true;
            }
            pillar.setGlint(newGlint);
            finish(world, x, baseY, z, player, held, pillar);
            return true;
        }

        if (ModConfig.glintRuneColoredTorches
                && (block == Blocks.torch || block instanceof BlockGlintTorch)) {
            int current = block instanceof BlockGlintTorch ? ((BlockGlintTorch) block).getGlint() : TileEntityGlint.NONE;
            Block target = newGlint == TileEntityGlint.NONE ? Blocks.torch : ModBlocks.glintTorches[newGlint];
            return swapBlock(world, x, y, z, player, held, current == newGlint ? null : target);
        }

        if (!ModConfig.glintRuneStarbeamNodes) {
            return false;
        }
        if (block instanceof BlockGrindNode && LegendGear.blockGrindNode != null) {
            int current = ((BlockGrindNode) block).glint;
            Block target = newGlint == TileEntityGlint.NONE ? LegendGear.blockGrindNode : LegendGear.glintStarRails[newGlint];
            return swapBlock(world, x, y, z, player, held, current == newGlint ? null : target);
        }
        TileEntity tile = world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityPlacedStar)) {
            return false;
        }
        TileEntityPlacedStar star = (TileEntityPlacedStar) tile;
        if (star.getGlint() == newGlint) {
            player.swingItem();
            return true;
        }
        star.setGlint(newGlint);
        finish(world, x, y, z, player, held, star);
        return true;
    }

    /** Replaces a coloured variant block, keeping its orientation metadata; a null target means no change. */
    private static boolean swapBlock(World world, int x, int y, int z, EntityPlayer player, ItemStack held, Block target) {
        if (target == null) {
            player.swingItem();
            return true;
        }
        world.setBlock(x, y, z, target, world.getBlockMetadata(x, y, z), 3);
        finish(world, x, y, z, player, held, null);
        return true;
    }

    /** tile is the changed tile entity, or null when the colour change was a block swap. */
    private static void finish(World world, int x, int y, int z, EntityPlayer player, ItemStack held, TileEntity tile) {
        if (tile != null) {
            tile.markDirty();
        }
        world.markBlockForUpdate(x, y, z);
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "legendgear:mysterySparkle", 0.35F, 1.2F);
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
        player.inventory.markDirty();
        player.swingItem();
    }
}
