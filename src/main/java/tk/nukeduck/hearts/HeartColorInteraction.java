package tk.nukeduck.hearts;

import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import tk.nukeduck.hearts.block.TileEntityHeartCrystal;
import tk.nukeduck.hearts.block.TileEntityHeartLantern;

public final class HeartColorInteraction {
    private HeartColorInteraction() {
    }

    public static boolean isRune(ItemStack stack) {
        return stack != null
                && stack.getItem() == ModItems.glintRune
                && stack.getItemDamage() >= 0
                && stack.getItemDamage() <= GlintRuneColors.BLANK_RUNE_METADATA;
    }

    public static boolean applyToBlock(World world, int x, int y, int z, EntityPlayer player) {
        if (world == null || player == null) {
            return false;
        }

        return applyToBlock(world, x, y, z, player, player.getHeldItem());
    }

    public static boolean applyToBlock(World world, int x, int y, int z,
            EntityPlayer player, ItemStack held) {
        if (world == null || player == null || !isRune(held)) {
            return false;
        }

        TileEntity tileEntity = world.getTileEntity(x, y, z);
        if (!(tileEntity instanceof TileEntityHeartCrystal)
                && !(tileEntity instanceof TileEntityHeartLantern)) {
            return false;
        }

        int currentColor = getTileColor(tileEntity);
        int newColor = HeartColorData.getRuneColor(held);
        if (!world.isRemote && currentColor != newColor) {
            setTileColor(tileEntity, newColor);
            tileEntity.markDirty();
            world.markBlockForUpdate(x, y, z);
            consumeRune(player, held);
            world.playSoundEffect(
                    x + 0.5D, y + 0.5D, z + 0.5D,
                    "legendgear:mysterySparkle", 0.35F, 1.2F
            );
            player.inventory.markDirty();
        }
        player.swingItem();
        return true;
    }

    private static int getTileColor(TileEntity tileEntity) {
        if (tileEntity instanceof TileEntityHeartCrystal) {
            return ((TileEntityHeartCrystal)tileEntity).getHeartColor();
        }
        return ((TileEntityHeartLantern)tileEntity).getHeartColor();
    }

    private static void setTileColor(TileEntity tileEntity, int color) {
        if (tileEntity instanceof TileEntityHeartCrystal) {
            ((TileEntityHeartCrystal)tileEntity).setHeartColor(color);
        } else {
            ((TileEntityHeartLantern)tileEntity).setHeartColor(color);
        }
    }

    private static void consumeRune(EntityPlayer player, ItemStack held) {
        if (player.capabilities.isCreativeMode) {
            return;
        }
        if (--held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }
}
