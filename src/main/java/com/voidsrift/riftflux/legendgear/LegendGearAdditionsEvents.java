package com.voidsrift.riftflux.legendgear;

import com.voidsrift.riftflux.net.MsgSyncStarryBlocks;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.eventhandler.Event;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkWatchEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.nmccoy.legendgear.LegendGear2;
import net.nmccoy.legendgear.entity.EntitySpellEffect;

public class LegendGearAdditionsEvents {
    @SubscribeEvent
    public void carryOverlayWithFallingBlock(EntityJoinWorldEvent event) {
        if (event.world.isRemote || !(event.entity instanceof EntityFallingBlock)) {
            return;
        }
        int x = net.minecraft.util.MathHelper.floor_double(event.entity.posX);
        int y = net.minecraft.util.MathHelper.floor_double(event.entity.posY);
        int z = net.minecraft.util.MathHelper.floor_double(event.entity.posZ);
        StarryBlockData data = StarryBlockData.get(event.world);
        boolean hasAppliedOverlay = data.contains(x, y, z);
        int tint = data.getTint(x, y, z);
        long expiration = data.getExpiration(x, y, z);
        if (hasAppliedOverlay || tint != StarryBlockData.NO_TINT
                || expiration != StarryBlockData.NO_EXPIRATION) {
            StarryBlockHelper.remove(event.world, x, y, z);
            if (hasAppliedOverlay) {
                event.entity.getEntityData().setBoolean(StarryBlockHelper.NBT_STARRY_FALLING, true);
            }
            if (tint != StarryBlockData.NO_TINT) {
                event.entity.getEntityData().setInteger(StarryBlockHelper.NBT_STARRY_FALLING_TINT, tint);
            }
            if (expiration != StarryBlockData.NO_EXPIRATION) {
                event.entity.getEntityData().setLong(
                        StarryBlockHelper.NBT_STARRY_FALLING_EXPIRES_AT, expiration
                );
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void tintStarryBlock(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        ItemStack held = event.entityPlayer.getHeldItem();
        if (held == null || !StarryBlockHelper.isStarry(event.world, event.x, event.y, event.z)) {
            return;
        }

        Block targetBlock = event.world.getBlock(event.x, event.y, event.z);
        boolean removalItem = isStardustRemovalItem(held)
                && (StarryBlockData.get(event.world).contains(event.x, event.y, event.z)
                || StarryBlockHelper.isLegacyStarryBlock(targetBlock));
        boolean glintRune = held.getItem() == ModItems.glintRune
                && held.getItemDamage() >= 0
                && held.getItemDamage() <= GlintRuneColors.BLANK_RUNE_METADATA;
        if (!removalItem && !glintRune) {
            return;
        }

        event.useBlock = Event.Result.DENY;
        event.useItem = Event.Result.DENY;
        event.setCanceled(true);
        if (event.world.isRemote) {
            event.entityPlayer.swingItem();
            return;
        }

        if (removalItem) {
            if (!removeStardustFromBlock(event, targetBlock)) {
                return;
            }
            if (!event.entityPlayer.capabilities.isCreativeMode) {
                consumeHeldItem(event.entityPlayer, held);
                spawnRecoveredStardust(event);
            }
            event.world.playSoundEffect(
                    event.x + 0.5D, event.y + 0.5D, event.z + 0.5D,
                    "legendgear:transform", 0.7F, 1.2F
            );
        } else {
            int runeMetadata = held.getItemDamage();
            boolean changed = runeMetadata == GlintRuneColors.BLANK_RUNE_METADATA
                    ? StarryBlockHelper.clearTint(event.world, event.x, event.y, event.z)
                    : StarryBlockHelper.setTint(
                            event.world,
                            event.x,
                            event.y,
                            event.z,
                            GlintRuneColors.getRgb(runeMetadata)
                    );
            if (!changed) {
                return;
            }
            if (!event.entityPlayer.capabilities.isCreativeMode) {
                consumeHeldItem(event.entityPlayer, held);
            }
            event.world.playSoundEffect(
                    event.x + 0.5D, event.y + 0.5D, event.z + 0.5D,
                    "legendgear:sprinkle", 0.2F, 1.0F
            );
        }
        event.entityPlayer.inventory.markDirty();
        event.entityPlayer.swingItem();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void placeStarryBlock(BlockEvent.PlaceEvent event) {
        if (event.world.isRemote || event.isCanceled()) {
            return;
        }
        boolean appliedOverlay = StarryBlockHelper.isStarryStack(event.itemInHand);
        if (appliedOverlay) {
            StarryBlockHelper.decorate(event.world, event.x, event.y, event.z);
        } else {
            StarryBlockHelper.remove(event.world, event.x, event.y, event.z);
        }
        int tint = StarryBlockHelper.getStackTint(event.itemInHand);
        if (tint != StarryBlockData.NO_TINT
                && (appliedOverlay || StarryBlockHelper.isLegacyStarryBlock(event.block))) {
            StarryBlockHelper.setTint(event.world, event.x, event.y, event.z, tint);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void removeBrokenOverlay(BlockEvent.BreakEvent event) {
        if (!event.world.isRemote && !event.isCanceled()
                && event.getPlayer() != null && event.getPlayer().capabilities.isCreativeMode) {
            StarryBlockHelper.remove(event.world, event.x, event.y, event.z);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void preserveBrokenOverlay(BlockEvent.HarvestDropsEvent event) {
        if (event.world.isRemote) {
            return;
        }

        StarryBlockData data = StarryBlockData.get(event.world);
        boolean appliedOverlay = data.contains(event.x, event.y, event.z);
        int tint = data.getTint(event.x, event.y, event.z);
        if (!appliedOverlay && tint == StarryBlockData.NO_TINT) {
            return;
        }

        if (appliedOverlay) {
            replaceOneBlockDrop(event, tint, true);
        } else if (StarryBlockHelper.isLegacyStarryBlock(event.block)) {
            replaceOneBlockDrop(event, tint, false);
        }
        StarryBlockHelper.remove(event.world, event.x, event.y, event.z);
    }

    @SubscribeEvent
    public void removeExplodedOverlays(ExplosionEvent.Detonate event) {
        if (event.world.isRemote) {
            return;
        }
        for (ChunkPosition position : event.getAffectedBlocks()) {
            StarryBlockHelper.remove(
                    event.world,
                    position.chunkPosX,
                    position.chunkPosY,
                    position.chunkPosZ
            );
        }
    }

    @SubscribeEvent
    public void expireStarSpellOverlays(TickEvent.WorldTickEvent event) {
        if (event == null || event.world == null || event.world.isRemote
                || event.phase != TickEvent.Phase.END
                || ModConfig.legendGearStarryBlocksPermanent) {
            return;
        }

        LongArrayList expired = StarryBlockData.get(event.world)
                .getExpiredBlocks(event.world.getTotalWorldTime());
        if (expired == null) {
            return;
        }
        for (int i = 0; i < expired.size(); i++) {
            long position = expired.getLong(i);
            StarryBlockHelper.remove(
                    event.world,
                    CoordinatePacker.unpackX(position),
                    CoordinatePacker.unpackY(position),
                    CoordinatePacker.unpackZ(position)
            );
        }
    }

    @SubscribeEvent
    public void syncWatchedChunk(ChunkWatchEvent.Watch event) {
        sendChunk(event.player, event.chunk.chunkXPos, event.chunk.chunkZPos);
    }

    @SubscribeEvent
    public void clearUnwatchedChunk(ChunkWatchEvent.UnWatch event) {
        if (RFNetwork.CH != null) {
            int dimension = event.player.worldObj.provider.dimensionId;
            RFNetwork.CH.sendTo(
                    MsgSyncStarryBlocks.chunk(
                            dimension, event.chunk.chunkXPos, event.chunk.chunkZPos,
                            new int[0], new int[0]
                    ),
                    event.player
            );
        }
    }

    @SubscribeEvent
    public void addStarryTooltip(ItemTooltipEvent event) {
        if (StarryBlockHelper.isStarryStack(event.itemStack)) {
            event.toolTip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.sanimated_stardust_overlay_when_placed", EnumChatFormatting.AQUA));
        }
        Block block = event.itemStack == null
                ? null
                : Block.getBlockFromItem(event.itemStack.getItem());
        if (StarryBlockHelper.isStarryStack(event.itemStack)
                || StarryBlockHelper.isLegacyStarryBlock(block)) {
            event.toolTip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.suse_a_glint_rune_to_tint", EnumChatFormatting.GRAY));
        }
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void phoenixFeatherRevive(LivingDeathEvent event) {
        if (!LegendGear2.CONFIG_PHOENIX_FEATHER_REVIVE_ENABLED
                || !(event.entityLiving instanceof EntityPlayer)
                || event.entityLiving.worldObj.isRemote) {
            return;
        }

        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (!consumeFirst(player, LegendGear2.phoenixFeather)) {
            return;
        }

        player.setHealth(1.0F);
        player.hurtResistantTime = 65;
        LegendGear2.addConfiguredPotionEffect(player, LegendGear2.CONFIG_PHOENIX_REVIVE_REGENERATION_POTION_ID, Potion.regeneration, 28, 3, false);
        LegendGear2.addConfiguredPotionEffect(player, LegendGear2.CONFIG_PHOENIX_REVIVE_RESISTANCE_POTION_ID, Potion.resistance, 65, 4, false);
        LegendGear2.addConfiguredPotionEffect(player, LegendGear2.CONFIG_PHOENIX_REVIVE_FIRE_RESISTANCE_POTION_ID, Potion.fireResistance, 65, 1, false);
        player.removePotionEffect(Potion.poison.id);
        if (Potion.wither != null) {
            player.removePotionEffect(Potion.wither.id);
        }
        player.setFire(3);
        player.worldObj.playSoundAtEntity(player, "legendgear:revive", 1.0F, 1.0F);
        player.worldObj.playSoundAtEntity(player, "legendgear:feather", 0.8F, 1.0F);
        player.worldObj.spawnEntityInWorld(new EntitySpellEffect(player.worldObj, EntitySpellEffect.SpellType.Fire1, player,
                Vec3.createVectorHelper(player.posX, player.posY + 1.0D, player.posZ), 2.0D, 10.0D, false));
        event.setCanceled(true);
    }

    private boolean consumeFirst(EntityPlayer player, Item item) {
        for (int i = 0; i < player.inventory.mainInventory.length; i++) {
            ItemStack stack = player.inventory.mainInventory[i];
            if (stack != null && stack.getItem() == item) {
                if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
                    player.inventory.setInventorySlotContents(i, null);
                }
                player.inventory.markDirty();
                return true;
            }
        }
        return false;
    }

    // Resolved on first use and again only when a config reload replaces the string; runs on every block right-click.
    private static String stardustRemovalSource;
    private static Item stardustRemovalItem;

    private static boolean isStardustRemovalItem(ItemStack stack) {
        String configured = ModConfig.legendGearStardustRemovalItem;
        if (stack == null || configured == null) {
            return false;
        }
        if (stardustRemovalSource != configured) {
            stardustRemovalItem = resolveStardustRemovalItem(configured);
            stardustRemovalSource = configured;
        }
        return stardustRemovalItem != null && stack.getItem() == stardustRemovalItem;
    }

    private static Item resolveStardustRemovalItem(String configured) {
        String value = configured.trim();
        int separator = value.indexOf(':');
        if (separator <= 0 || separator >= value.length() - 1) {
            return null;
        }
        return GameRegistry.findItem(value.substring(0, separator), value.substring(separator + 1));
    }

    private static boolean removeStardustFromBlock(PlayerInteractEvent event, Block block) {
        if (!StarryBlockHelper.isLegacyStarryBlock(block)) {
            return StarryBlockHelper.remove(event.world, event.x, event.y, event.z);
        }

        StarryBlockHelper.remove(event.world, event.x, event.y, event.z);
        int sandMetadata = block == LegendGearAdditionsContent.redStarrySand ? 1 : 0;
        return event.world.setBlock(event.x, event.y, event.z, Blocks.sand, sandMetadata, 3);
    }

    private static void consumeHeldItem(EntityPlayer player, ItemStack held) {
        if (--held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }

    private static void spawnRecoveredStardust(PlayerInteractEvent event) {
        EntityItem drop = new EntityItem(
                event.world,
                event.x + 0.5D,
                event.y + 0.65D,
                event.z + 0.5D,
                new ItemStack(LegendGear2.starDust, 1, 0)
        );
        drop.motionX = (event.world.rand.nextDouble() - 0.5D) * 0.12D;
        drop.motionY = 0.22D;
        drop.motionZ = (event.world.rand.nextDouble() - 0.5D) * 0.12D;
        drop.delayBeforeCanPickup = 10;
        event.world.spawnEntityInWorld(drop);
    }

    private static void replaceOneBlockDrop(
            BlockEvent.HarvestDropsEvent event,
            int tint,
            boolean appliedOverlay
    ) {
        Item blockItem = Item.getItemFromBlock(event.block);
        if (blockItem != null) {
            ItemStack originalBlock = new ItemStack(
                    blockItem,
                    1,
                    event.block.damageDropped(event.blockMetadata)
            );
            ItemStack infused = appliedOverlay
                    ? StarryBlockHelper.makeStarry(originalBlock, tint)
                    : StarryBlockHelper.makeTinted(originalBlock, tint);
            for (int i = 0; i < event.drops.size(); i++) {
                ItemStack drop = event.drops.get(i);
                if (drop != null && drop.stackSize > 0 && drop.getItem() == blockItem) {
                    replaceOneDrop(
                            event,
                            i,
                            drop,
                            appliedOverlay
                                    ? StarryBlockHelper.makeStarry(drop, tint)
                                    : StarryBlockHelper.makeTinted(drop, tint)
                    );
                    return;
                }
            }
            for (int i = 0; i < event.drops.size(); i++) {
                ItemStack drop = event.drops.get(i);
                if (drop != null && drop.stackSize > 0) {
                    replaceOneDrop(event, i, drop, infused);
                    return;
                }
            }
            event.drops.add(infused);
            return;
        }

        for (int i = 0; i < event.drops.size(); i++) {
            ItemStack drop = event.drops.get(i);
            if (drop == null || drop.stackSize <= 0
                    || Block.getBlockFromItem(drop.getItem()) == Blocks.air) {
                continue;
            }
            ItemStack infused = appliedOverlay
                    ? StarryBlockHelper.makeStarry(drop, tint)
                    : StarryBlockHelper.makeTinted(drop, tint);
            replaceOneDrop(event, i, drop, infused);
            return;
        }
    }

    private static void replaceOneDrop(
            BlockEvent.HarvestDropsEvent event,
            int index,
            ItemStack oldDrop,
            ItemStack infused
    ) {
        if (oldDrop.stackSize == 1) {
            event.drops.set(index, infused);
        } else {
            oldDrop.stackSize--;
            event.drops.add(infused);
        }
    }

    private static void sendChunk(EntityPlayerMP player, int chunkX, int chunkZ) {
        if (RFNetwork.CH == null || player == null || player.worldObj == null) {
            return;
        }
        int dimension = player.worldObj.provider.dimensionId;
        StarryBlockData data = StarryBlockData.get(player.worldObj);
        int[] coordinates = data.getChunkCoordinates(chunkX, chunkZ);
        int[] tintCoordinates = data.getChunkTintCoordinates(chunkX, chunkZ);
        RFNetwork.CH.sendTo(
                MsgSyncStarryBlocks.chunk(dimension, chunkX, chunkZ, coordinates, tintCoordinates),
                player
        );
    }
}
