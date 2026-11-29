package com.voidsrift.riftflux.tweaks.ladder;

import com.voidsrift.riftflux.ModConfig;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLadder;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.eventhandler.Event.Result;

/**
 * Lets players extend ladders downward by right-clicking an existing ladder with a ladder item.
 */
@EventBusSubscriber
public final class FloatingLadderEvents {

    private FloatingLadderEvents() {
    }

    @EventBusSubscriber.Condition
    public static boolean shouldRegister() {
        return ModConfig.enableHangingLadders && ModConfig.extendLaddersDownward;
    }

    @SubscribeEvent
    public static void onPlayerInteract(PlayerInteractEvent event) {
        if (!ModConfig.enableHangingLadders) return;
        if (event.action != Action.RIGHT_CLICK_BLOCK || event.useItem == Result.DENY) return;

        World world = event.world;
        if (world == null || world.isRemote) return;

        EntityPlayer player = event.entityPlayer;
        if (player == null) return;
        if (ModConfig.floatingLaddersRequireSneak && !player.isSneaking()) return;

        ItemStack stack = player.getHeldItem();
        Block extension = RiftFluxLadderContent.extensionBlock();
        if (extension == null || stack == null || stack.getItem() != Item.getItemFromBlock(extension)) return;

        int x = event.x;
        int y = event.y;
        int z = event.z;
        // Play the placement sound at the interacted ladder position
        final int soundX = x;
        final int soundY = y;
        final int soundZ = z;

        Block target = world.getBlock(x, y, z);
        if (!isColumnLadder(target)) return;

        // Respect vanilla edit permissions.
        if (!player.canPlayerEdit(x, y, z, event.face, stack)) return;

        // Walk downward to find the bottom-most ladder in this column.
        int scan = 0;
        int scanY = y;
        while (scan < ModConfig.floatingLaddersMaxScan) {
            Block b = world.getBlock(x, scanY, z);
            if (!isColumnLadder(b)) break;
            scanY--;
            scan++;
            if (scanY <= 0) break;
        }

        // scanY is now the first non-ladder block below the column
        if (scan <= 0) return;

        int placeY = scanY; // this is the non-ladder position
        if (!world.isAirBlock(x, placeY, z) || !world.canMineBlock(player, x, placeY, z)
                || !player.canPlayerEdit(x, placeY, z, 0, stack)) return;

        // Match ladder orientation by copying metadata from the bottom-most ladder block (placeY + 1)
        int meta = world.getBlockMetadata(x, placeY + 1, z);

        if (HangingLadderShape.forMetadata(meta) == null) return;

        // Cancel the default ladder placement so we don't place a normal ladder against the wall.
        event.setCanceled(true);

        // Place our floating ladder.
        if (!world.setBlock(x, placeY, z, extension, meta, 3)) {
            return;
        }

        // Consume one ladder item (unless creative).
        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
            if (stack.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
            player.inventory.markDirty();
        }

        // Small placement sound for feedback.
        world.playSoundEffect(soundX + 0.5D, soundY + 0.5D, soundZ + 0.5D,
                Blocks.ladder.stepSound.getStepResourcePath(),
                (Blocks.ladder.stepSound.getVolume() + 1.0F) / 2.0F,
                Blocks.ladder.stepSound.getPitch() * 0.8F);
    }

    public static boolean isColumnLadder(Block block) {
        return ModConfig.useVanillaHangingLadders ? block == Blocks.ladder : block instanceof BlockLadder;
    }

}
