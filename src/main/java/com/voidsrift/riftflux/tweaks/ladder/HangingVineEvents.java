package com.voidsrift.riftflux.tweaks.ladder;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockVine;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;

/**
 * Extends a vine column downward when a player right-clicks a vine with the same vine
 * item. Works for vanilla vines and any modded block extending BlockVine.
 */
@EventBusSubscriber
public final class HangingVineEvents {

    private HangingVineEvents() {
    }

    @EventBusSubscriber.Condition
    public static boolean shouldRegister() {
        return ModConfig.enableHangingVines && ModConfig.extendVinesDownward;
    }

    /** True when the held stack places the clicked vine block. */
    public static boolean isMatchingVine(Block target, Block held) {
        return target instanceof BlockVine && target == held;
    }

    @SubscribeEvent
    public static void onPlayerInteract(PlayerInteractEvent event) {
        // Fires for every interaction: reject anything not a right-click with a vine item before touching the world.
        if (event.action != Action.RIGHT_CLICK_BLOCK || event.useItem == Result.DENY) return;
        EntityPlayer player = event.entityPlayer;
        ItemStack stack = player == null ? null : player.getHeldItem();
        if (stack == null || !(stack.getItem() instanceof ItemBlock)) return;
        Block held = ((ItemBlock) stack.getItem()).field_150939_a;
        if (!(held instanceof BlockVine)) return;
        World world = event.world;
        if (world == null || world.isRemote) return;
        if (ModConfig.hangingVinesRequireSneak && !player.isSneaking()) return;

        int x = event.x;
        int y = event.y;
        int z = event.z;
        Block vine = world.getBlock(x, y, z);
        if (!isMatchingVine(vine, held)) return;
        if (!player.canPlayerEdit(x, y, z, event.face, stack)) return;

        int scan = 0;
        int scanY = y;
        while (scan < ModConfig.hangingVinesMaxScan && world.getBlock(x, scanY, z) == vine) {
            scanY--;
            scan++;
            if (scanY <= 0) break;
        }
        if (scan <= 0) return;

        int meta = world.getBlockMetadata(x, scanY + 1, z) & 15;
        // Ceiling-only vines have no side face to hang from.
        if (meta == 0) return;
        if (!world.isAirBlock(x, scanY, z) || !world.canMineBlock(player, x, scanY, z)
                || !player.canPlayerEdit(x, scanY, z, 0, stack)) return;

        event.setCanceled(true);
        if (!world.setBlock(x, scanY, z, vine, meta, 3)) return;

        if (!player.capabilities.isCreativeMode) {
            stack.stackSize--;
            if (stack.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
            player.inventory.markDirty();
        }
        world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, vine.stepSound.func_150496_b(),
                (vine.stepSound.getVolume() + 1.0F) / 2.0F, vine.stepSound.getPitch() * 0.8F);
    }
}
