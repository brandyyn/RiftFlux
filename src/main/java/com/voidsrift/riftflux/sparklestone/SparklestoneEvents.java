package com.voidsrift.riftflux.sparklestone;

import com.voidsrift.riftflux.legendgear.StarryBlockData;
import com.voidsrift.riftflux.net.MsgSyncSparkleBlocks;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.ChunkPosition;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkWatchEvent;
import net.minecraftforge.event.world.ExplosionEvent;

public final class SparklestoneEvents {
    private static final EnumChatFormatting[] TOOLTIP_COLORS = {
            EnumChatFormatting.BLACK,
            EnumChatFormatting.DARK_BLUE,
            EnumChatFormatting.DARK_GREEN,
            EnumChatFormatting.DARK_AQUA,
            EnumChatFormatting.DARK_RED,
            EnumChatFormatting.DARK_PURPLE,
            EnumChatFormatting.GOLD,
            EnumChatFormatting.GRAY,
            EnumChatFormatting.DARK_GRAY,
            EnumChatFormatting.BLUE,
            EnumChatFormatting.GREEN,
            EnumChatFormatting.AQUA,
            EnumChatFormatting.RED,
            EnumChatFormatting.LIGHT_PURPLE,
            EnumChatFormatting.YELLOW,
            EnumChatFormatting.WHITE
    };
    private static final int[] TOOLTIP_RGB = {
            0x000000, 0x0000AA, 0x00AA00, 0x00AAAA,
            0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
            0x555555, 0x5555FF, 0x55FF55, 0x55FFFF,
            0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF
    };

    @SubscribeEvent
    public void carryFallingOverlay(EntityJoinWorldEvent event) {
        if (event.world.isRemote || !(event.entity instanceof EntityFallingBlock)) return;
        int x = net.minecraft.util.MathHelper.floor_double(event.entity.posX);
        int y = net.minecraft.util.MathHelper.floor_double(event.entity.posY);
        int z = net.minecraft.util.MathHelper.floor_double(event.entity.posZ);
        StarryBlockData data = StarryBlockData.get(event.world);
        boolean applied = data.containsSparkle(x, y, z);
        int tint = data.getSparkleTint(x, y, z);
        int visualSeed = data.getSparkleVisualSeed(x, y, z);
        if (!applied && tint < 0) return;
        SparkleBlockHelper.remove(event.world, x, y, z);
        if (applied) event.entity.getEntityData().setBoolean(SparkleBlockHelper.NBT_FALLING, true);
        if (tint >= 0) event.entity.getEntityData().setInteger(SparkleBlockHelper.NBT_FALLING_TINT, tint);
        if (visualSeed >= 0) event.entity.getEntityData().setByte(
                SparkleBlockHelper.NBT_FALLING_VISUAL_SEED, (byte) visualSeed);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void applyOrTint(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) return;
        ItemStack held = event.entityPlayer.getHeldItem();
        if (held == null) return;
        boolean rune = held.getItem() == ModItems.glintRune
                && held.getItemDamage() >= 0 && held.getItemDamage() <= GlintRuneColors.BLANK_RUNE_METADATA
                && SparkleBlockHelper.isSparkle(event.world, event.x, event.y, event.z);
        if (!rune) return;

        event.useBlock = Event.Result.DENY; event.useItem = Event.Result.DENY; event.setCanceled(true);
        if (event.world.isRemote) { event.entityPlayer.swingItem(); return; }
        boolean changed;
        if (held.getItemDamage() == GlintRuneColors.BLANK_RUNE_METADATA) {
            changed = SparkleBlockHelper.clearTint(event.world, event.x, event.y, event.z);
        } else {
            changed = SparkleBlockHelper.setTint(event.world, event.x, event.y, event.z,
                    GlintRuneColors.getRgb(held.getItemDamage()));
        }
        if (!changed) return;
        if (!event.entityPlayer.capabilities.isCreativeMode && --held.stackSize <= 0)
            event.entityPlayer.inventory.setInventorySlotContents(event.entityPlayer.inventory.currentItem, null);
        event.entityPlayer.inventory.markDirty();
        event.world.playSoundEffect(event.x + .5D, event.y + .5D, event.z + .5D,
                "legendgear:mysterySparkle", .35F, 1.2F);
        event.entityPlayer.swingItem();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void place(BlockEvent.PlaceEvent event) {
        if (event.world.isRemote || event.isCanceled()) return;
        boolean applied = SparkleBlockHelper.isStack(event.itemInHand);
        int visualSeed = SparkleBlockHelper.getStackVisualSeed(event.itemInHand);
        if (applied) SparkleBlockHelper.decorate(event.world, event.x, event.y, event.z,
                visualSeed < 0 ? event.world.rand.nextInt(16) : visualSeed);
        else SparkleBlockHelper.remove(event.world, event.x, event.y, event.z);
        int tint = SparkleBlockHelper.getStackTint(event.itemInHand);
        if (tint >= 0 && (applied || SparkleBlockHelper.isDedicated(event.block)))
            SparkleBlockHelper.setTint(event.world, event.x, event.y, event.z, tint);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void creativeBreak(BlockEvent.BreakEvent event) {
        if (!event.world.isRemote && !event.isCanceled() && event.getPlayer() != null
                && event.getPlayer().capabilities.isCreativeMode) SparkleBlockHelper.remove(event.world, event.x, event.y, event.z);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void harvest(BlockEvent.HarvestDropsEvent event) {
        if (event.world.isRemote) return;
        StarryBlockData data = StarryBlockData.get(event.world);
        boolean applied = data.containsSparkle(event.x, event.y, event.z);
        int tint = data.getSparkleTint(event.x, event.y, event.z);
        int visualSeed = data.getSparkleVisualSeed(event.x, event.y, event.z);
        if (!applied && tint < 0) return;
        boolean replaced = false;
        for (int i = 0; i < event.drops.size(); i++) {
            ItemStack drop = event.drops.get(i);
            if (drop == null || drop.stackSize <= 0 || Block.getBlockFromItem(drop.getItem()) == Blocks.air) continue;
            ItemStack decorated = SparkleBlockHelper.make(drop, tint, visualSeed);
            if (!applied) decorated.getTagCompound().removeTag(SparkleBlockHelper.NBT_SPARKLE);
            if (drop.stackSize == 1) event.drops.set(i, decorated); else { drop.stackSize--; event.drops.add(decorated); }
            replaced = true;
            break;
        }
        if (!replaced && applied) {
            Item blockItem = Item.getItemFromBlock(event.block);
            if (blockItem != null) event.drops.add(SparkleBlockHelper.make(
                    new ItemStack(blockItem, 1, event.block.damageDropped(event.blockMetadata)), tint, visualSeed));
        }
        SparkleBlockHelper.remove(event.world, event.x, event.y, event.z);
    }

    @SubscribeEvent public void explode(ExplosionEvent.Detonate event) {
        if (!event.world.isRemote) for (ChunkPosition pos : event.getAffectedBlocks())
            SparkleBlockHelper.remove(event.world, pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ);
    }

    @SubscribeEvent public void watch(ChunkWatchEvent.Watch event) { sendChunk(event.player, event.chunk.chunkXPos, event.chunk.chunkZPos); }

    @SubscribeEvent public void unwatch(ChunkWatchEvent.UnWatch event) {
        if (RFNetwork.CH != null) RFNetwork.CH.sendTo(MsgSyncSparkleBlocks.chunk(
                event.player.worldObj.provider.dimensionId, event.chunk.chunkXPos, event.chunk.chunkZPos,
                new int[0], new int[0], new int[0]), event.player);
    }

    @SubscribeEvent public void tooltip(ItemTooltipEvent event) {
        Block block = event.itemStack == null ? null : Block.getBlockFromItem(event.itemStack.getItem());
        if (SparkleBlockHelper.isStack(event.itemStack)) {
            event.toolTip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.ssparklestone_glow", getTooltipColor(event.itemStack)));
        }
        if (SparkleBlockHelper.isStack(event.itemStack) || SparkleBlockHelper.isDedicated(block)) {
            event.toolTip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.suse_a_glint_rune_to_tint", EnumChatFormatting.GRAY));
        }
    }

    private static EnumChatFormatting getTooltipColor(ItemStack stack) {
        int tint = SparkleBlockHelper.getStackTint(stack);
        if (tint < 0) return EnumChatFormatting.AQUA;

        for (int metadata = 0; metadata < GlintRuneColors.BLANK_RUNE_METADATA; metadata++) {
            if (GlintRuneColors.getRgb(metadata) == tint) {
                EnumChatFormatting runeColor = GlintRuneColors.getNameColor(metadata);
                if (runeColor != null) return runeColor;
            }
        }

        int red = tint >> 16 & 255;
        int green = tint >> 8 & 255;
        int blue = tint & 255;
        int nearest = 0;
        int nearestDistance = Integer.MAX_VALUE;
        for (int i = 0; i < TOOLTIP_RGB.length; i++) {
            int palette = TOOLTIP_RGB[i];
            int dr = red - (palette >> 16 & 255);
            int dg = green - (palette >> 8 & 255);
            int db = blue - (palette & 255);
            int distance = dr * dr + dg * dg + db * db;
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = i;
            }
        }
        return TOOLTIP_COLORS[nearest];
    }

    private static void sendChunk(EntityPlayerMP player, int chunkX, int chunkZ) {
        if (RFNetwork.CH == null || player == null || player.worldObj == null) return;
        StarryBlockData data = StarryBlockData.get(player.worldObj);
        RFNetwork.CH.sendTo(MsgSyncSparkleBlocks.chunk(player.worldObj.provider.dimensionId, chunkX, chunkZ,
                data.getSparkleChunkCoordinates(chunkX, chunkZ), data.getSparkleChunkTintCoordinates(chunkX, chunkZ),
                data.getSparkleChunkSeedCoordinates(chunkX, chunkZ)), player);
    }
}
