package com.voidsrift.riftflux.amethyst;

import com.voidsrift.riftflux.util.MagicPowderBlockHelper;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Recolours one RiftFlux amethyst block, budding amethyst, bud or cluster: a Glint Rune sets its colour (a blank rune
 * restores purple) and Magic Powder picks a random different colour. One item is used per change, none in creative.
 */
public final class AmethystRecolor {
    private AmethystRecolor() {
    }

    /** Called from the blocks' activation on both sides; true when the held item is a rune or Magic Powder. */
    public static boolean apply(World world, int x, int y, int z, EntityPlayer player) {
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null) {
            return false;
        }
        boolean rune = held.getItem() == ModItems.glintRune && ModItems.glintRune != null
                && held.getItemDamage() >= 0 && held.getItemDamage() <= GlintRuneColors.BLANK_RUNE_METADATA;
        boolean powder = !rune && MagicPowderBlockHelper.isMagicPowder(held);
        if (!rune && !powder) {
            return false;
        }
        if (world.isRemote) {
            // The client cannot know the powder's random colour; the server applies the change and syncs the block.
            return true;
        }
        Block block = world.getBlock(x, y, z);
        int meta = world.getBlockMetadata(x, y, z);
        int current = block instanceof BlockRFAmethystCluster ? ((BlockRFAmethystCluster) block).color : AmethystColor.clamp(meta);
        int target;
        if (rune) {
            int runeColor = held.getItemDamage();
            target = GlintRuneColors.isColoredRune(runeColor) ? runeColor : AmethystColor.NATURAL;
        } else {
            target = world.rand.nextInt(AmethystColor.COUNT - 1);
            if (target >= current) {
                target++;
            }
        }
        if (target == current) {
            return true;
        }
        if (block instanceof BlockRFAmethystCluster) {
            world.setBlock(x, y, z, AmethystContent.clusters[((BlockRFAmethystCluster) block).pair][target], meta, 3);
        } else {
            world.setBlockMetadataWithNotify(x, y, z, target, 3);
        }
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "legendgear:mysterySparkle", 0.35F, 1.2F);
        if (powder) {
            MagicPowderBlockHelper.consume(player);
        } else if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
        player.inventory.markDirty();
        return true;
    }
}
