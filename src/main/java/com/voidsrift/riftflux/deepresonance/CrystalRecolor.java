package com.voidsrift.riftflux.deepresonance;

import com.voidsrift.riftflux.deepresonance.tile.TileCrystal;
import com.voidsrift.riftflux.util.MagicPowderBlockHelper;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Crystal right-click: a Glint Rune sets the crystal (and beam) colour, a blank rune restores natural pink; Magic Powder
 * toggles star-rail sparkle beams. One item is used per change, none in creative.
 */
public final class CrystalRecolor {
    private CrystalRecolor() {
    }

    public static boolean apply(World world, int x, int y, int z, EntityPlayer player) {
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null) {
            return false;
        }
        boolean rune = DeepResonanceConfig.runeRecolor && ModItems.glintRune != null && held.getItem() == ModItems.glintRune
                && held.getItemDamage() >= 0 && held.getItemDamage() <= GlintRuneColors.BLANK_RUNE_METADATA;
        boolean powder = !rune && DeepResonanceConfig.powderStarBeams && MagicPowderBlockHelper.isMagicPowder(held);
        if (!rune && !powder) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }
        if (rune) {
            int target = GlintRuneColors.isColoredRune(held.getItemDamage()) ? held.getItemDamage() : DRColor.NATURAL;
            TileCrystal crystal = TileCrystal.at(world, x, y, z);
            if (crystal == null || crystal.getColor() == target) {
                return true;
            }
            crystal.setColor(target);
            if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
        } else {
            TileCrystal crystal = TileCrystal.at(world, x, y, z);
            if (crystal == null) {
                return true;
            }
            crystal.setStarry(!crystal.isStarry());
            MagicPowderBlockHelper.consume(player);
        }
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, "legendgear:mysterySparkle", 0.35F, 1.2F);
        player.inventory.markDirty();
        return true;
    }
}
