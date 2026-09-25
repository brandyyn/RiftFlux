package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Handles the server-side Glint Rune interaction before a chest GUI opens. */
public final class TerraMineChestRuneInteraction {
    private TerraMineChestRuneInteraction() {
    }

    public static boolean apply(World world, int x, int y, int z, EntityPlayer player, ItemStack held) {
        if (!TerraMineChestColor.isRune(held)) {
            return false;
        }
        TileEntity tile = world == null ? null : world.getTileEntity(x, y, z);
        if (!(tile instanceof TileEntityTerraMineChest)) {
            return false;
        }

        // The client only acknowledges the interaction. The server owns the
        // persisted tint, item consumption, and update packet.
        if (world.isRemote) {
            player.swingItem();
            return true;
        }

        TileEntityTerraMineChest chest = (TileEntityTerraMineChest) tile;
        int newTint = held.getItemDamage() == GlintRuneColors.BLANK_RUNE_METADATA
                ? TerraMineChestColor.NO_TINT
                : GlintRuneColors.getRgb(held.getItemDamage());
        if (chest.getGlintRuneTint() != newTint) {
            chest.setGlintRuneTint(newTint);
            world.markBlockForUpdate(x, y, z);
            if (!player.capabilities.isCreativeMode) {
                consumeRune(player, held);
            }
            world.playSoundEffect(
                    x + 0.5D,
                    y + 0.5D,
                    z + 0.5D,
                    "legendgear:mysterySparkle",
                    0.35F,
                    1.2F
            );
            player.inventory.markDirty();
        }
        player.swingItem();
        return true;
    }

    private static void consumeRune(EntityPlayer player, ItemStack held) {
        if (--held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }
}
