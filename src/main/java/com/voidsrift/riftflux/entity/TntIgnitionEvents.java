package com.voidsrift.riftflux.entity;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.BackhandCompat;
import com.voidsrift.riftflux.util.CaseInsensitiveString;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Optional placed-TNT ignition and primed-TNT defuse behavior. */
public final class TntIgnitionEvents {
    /** Same item-list convention used by Duckling/Soot Sprite config: -1 means any metadata. */
    private static final int ANY_METADATA = -1;
    private static String[] cachedDefuseItemConfig;
    private static DefuseItem[] configuredDefuseItems = new DefuseItem[0];

    /**
     * Registered explicitly by the Vortex module.  Relying solely on GTNHLib's
     * annotation scan is not safe here because this handler must catch the
     * authoritative server-side block-break event on every installation.
     */
    public TntIgnitionEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onPunchTnt(PlayerInteractEvent event) {
        if (!ModConfig.punchTntToIgnite
                || event == null
                || event.entityPlayer == null
                || event.action != PlayerInteractEvent.Action.LEFT_CLICK_BLOCK
                || event.world == null
                || !canHandlePlacedTnt(event.entityPlayer)
                || event.world.getBlock(event.x, event.y, event.z) != Blocks.tnt) {
            return;
        }

        // LEFT_CLICK_BLOCK is normally posted on the client.  Cancelling that
        // client event prevents the C07 digging packet from reaching the
        // server, so the authoritative server-side mixin below must own the
        // actual ignition.  A server-side PlayerInteractEvent, when present,
        // can still handle the interaction directly.
        if (event.world.isRemote) {
            return;
        }

        EntityPlayer player = event.entityPlayer;
        event.setCanceled(true);
        tryIgnitePlacedTnt(event.world, event.x, event.y, event.z, player);
    }

    /**
     * Forge 1.7.10 does not reliably post PlayerInteractEvent for a left click
     * on a block. BreakEvent is the authoritative server-side hook, so handle
     * it as well to stop vanilla TNT from being harvested before it is ignited.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onTntBreak(BlockEvent.BreakEvent event) {
        if (!ModConfig.punchTntToIgnite
                || event == null
                || event.world == null
                || event.world.isRemote
                || event.world.getBlock(event.x, event.y, event.z) != Blocks.tnt
                || event.getPlayer() == null
                || !canHandlePlacedTnt(event.getPlayer())) {
            return;
        }

        event.setCanceled(true);
        tryIgnitePlacedTnt(event.world, event.x, event.y, event.z, event.getPlayer());
    }

    /**
     * Performs the authoritative placed-TNT conversion.  The return value is
     * intended for the ItemInWorldManager mixin, which must report a handled
     * harvest so vanilla never removes the TNT block or drops it as an item.
     */
    public static boolean tryIgnitePlacedTnt(World world, int x, int y, int z, EntityPlayer player) {
        if (!ModConfig.punchTntToIgnite
                || world == null
                || world.isRemote
                || player == null
                || !canHandlePlacedTnt(player)
                || world.getBlock(x, y, z) != Blocks.tnt) {
            return false;
        }

        if (shouldDropPlacedTnt(player)) {
            dropPlacedTnt(world, x, y, z);
            return true;
        }

        ignitePlacedTnt(world, x, y, z, player);
        return true;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onShearsTooltip(ItemTooltipEvent event) {
        if (event == null || event.itemStack == null || event.toolTip == null || !isShears(event.itemStack)) {
            return;
        }

        String tooltip = EnumChatFormatting.GRAY + net.minecraft.util.StatCollector.translateToLocal("tooltip.riftflux.shears_defuse");
        if (!event.toolTip.contains(tooltip)) {
            event.toolTip.add(tooltip);
        }
    }

    private static boolean canHandlePlacedTnt(EntityPlayer player) {
        return shouldDropPlacedTnt(player) || canIgniteWithHeldItem(player);
    }

    private static boolean canIgniteWithHeldItem(EntityPlayer player) {
        return !ModConfig.punchTntRequiresEmptyHand || player.getCurrentEquippedItem() == null;
    }

    private static boolean shouldDropPlacedTnt(EntityPlayer player) {
        return ModConfig.shearsBreakTntDropsItem
                && player != null
                && isShears(player.getCurrentEquippedItem());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onShearsDefuseAttack(AttackEntityEvent event) {
        if (!isDefuseEnabled()
                || event == null
                || event.entityPlayer == null
                || !(event.target instanceof EntityTNTPrimed)) {
            return;
        }

        ItemStack defuser = getInteractionDefuseItem(event.entityPlayer);
        if (defuser == null) {
            return;
        }

        event.setCanceled(true);
        if (!event.entityPlayer.worldObj.isRemote) {
            defuse((EntityTNTPrimed) event.target, event.entityPlayer, defuser);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onShearsDefuseInteract(EntityInteractEvent event) {
        tryDefusePrimedTnt(event);
    }

    /**
     * Handles the shared right-click path before any empty-hand TNT pickup
     * handler can consume the same interaction.
     */
    static boolean tryDefusePrimedTnt(EntityInteractEvent event) {
        if (!isDefuseEnabled()
                || event == null
                || event.entityPlayer == null
                || !(event.target instanceof EntityTNTPrimed)) {
            return false;
        }

        ItemStack defuser = getInteractionDefuseItem(event.entityPlayer);
        if (defuser == null) {
            return false;
        }

        event.setCanceled(true);
        if (!event.entityPlayer.worldObj.isRemote) {
            defuse((EntityTNTPrimed) event.target, event.entityPlayer, defuser);
        }
        return true;
    }

    private static ItemStack getInteractionDefuseItem(EntityPlayer player) {
        ItemStack current = player.getCurrentEquippedItem();
        if (isDefuseItem(current)) {
            return current;
        }
        if (!BackhandCompat.isAvailable()) {
            return null;
        }

        ItemStack offhand = BackhandCompat.getOffhandItem(player);
        if (BackhandCompat.isExecutingOffhandAction()
                || BackhandCompat.isUsingOffhand(player)
                || BackhandCompat.isOffhandItemInUse(player)) {
            return isDefuseItem(offhand) ? offhand : null;
        }

        if (!isDefuseItem(offhand)) {
            return null;
        }

        // TNT defusing is an explicit safety interaction. Give an offhand
        // defuser stack priority over any mainhand item, including items that
        // override onItemRightClick (for example Titan Band), so the carry
        // handler cannot win the same click.
        return offhand;
    }

    private static boolean isDefuseItem(ItemStack stack) {
        return isShears(stack) || matchesConfiguredDefuseItem(stack);
    }

    private static boolean isShears(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }

        net.minecraft.item.Item item = stack.getItem();
        if (item instanceof ItemShears) {
            return true;
        }

        // Several mods provide their own shear implementation instead of
        // extending vanilla ItemShears. Respect Forge tool-class declarations
        // and the common ore-dictionary registrations used by those items.
        Set<String> toolClasses = item.getToolClasses(stack);
        if (toolClasses != null) {
            for (String toolClass : toolClasses) {
                if (CaseInsensitiveString.contains(toolClass, "shear")) {
                    return true;
                }
            }
        }
        int[] oreIds = OreDictionary.getOreIDs(stack);
        if (oreIds != null) {
            for (int oreId : oreIds) {
                if (CaseInsensitiveString.contains(OreDictionary.getOreName(oreId), "shear")) {
                    return true;
                }
            }
        }

        // Last-resort compatibility for older mods that expose neither Forge
        // tool classes nor an ore-dictionary entry but name their item class
        // as a shear tool (for example, ShearBlade).
        return CaseInsensitiveString.contains(item.getClass().getName(), "shear")
                || CaseInsensitiveString.contains(item.getUnlocalizedName(stack), "shear");
    }

    private static void defuse(EntityTNTPrimed primed, EntityPlayer player, ItemStack defuser) {
        if (primed == null
                || primed.isDead
                || player == null
                || player.worldObj.isRemote
                || !isDefuseItem(defuser)) {
            return;
        }

        player.worldObj.playSoundAtEntity(primed, "random.fizz", 1.0F, 1.0F);
        primed.setDead();
        EntityItem drop = new EntityItem(
                player.worldObj,
                primed.posX,
                primed.posY,
                primed.posZ,
                new ItemStack(Blocks.tnt)
        );
        player.worldObj.spawnEntityInWorld(drop);
        if (!player.capabilities.isCreativeMode) {
            defuser.damageItem(1, player);
        }
    }

    private static void ignitePlacedTnt(World world, int x, int y, int z, EntityPlayer player) {
        if (world == null || world.isRemote || world.getBlock(x, y, z) != Blocks.tnt) {
            return;
        }
        EntityTNTPrimed primed = new EntityTNTPrimed(
                world,
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                player
        );
        world.setBlockToAir(x, y, z);
        world.spawnEntityInWorld(primed);
        world.playSoundAtEntity(primed, "game.tnt.primed", 1.0F, 1.0F);
    }

    private static void dropPlacedTnt(World world, int x, int y, int z) {
        if (world == null || world.isRemote || world.getBlock(x, y, z) != Blocks.tnt) {
            return;
        }
        world.setBlockToAir(x, y, z);
        world.spawnEntityInWorld(new EntityItem(
                world,
                x + 0.5D,
                y + 0.5D,
                z + 0.5D,
                new ItemStack(Blocks.tnt)
        ));
    }

    private static boolean matchesConfiguredDefuseItem(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            return false;
        }
        ensureConfiguredDefuseItems();
        for (DefuseItem configured : configuredDefuseItems) {
            if (configured.item == stack.getItem()
                    && (configured.metadata == ANY_METADATA || configured.metadata == stack.getItemDamage())) {
                return true;
            }
        }
        return false;
    }

    /** True when at least one configured defuser path can interact with a primed TNT entity. */
    public static boolean isDefuseEnabled() {
        if (ModConfig.shearsDefusePrimedTnt) {
            return true;
        }
        ensureConfiguredDefuseItems();
        return configuredDefuseItems.length > 0;
    }

    private static void ensureConfiguredDefuseItems() {
        String[] entries = ModConfig.primedTntDefuseItems;
        if (entries == null) {
            entries = new String[0];
        }
        if (cachedDefuseItemConfig != null && Arrays.equals(cachedDefuseItemConfig, entries)) {
            return;
        }

        cachedDefuseItemConfig = entries.clone();
        List<DefuseItem> resolved = new ArrayList<DefuseItem>();
        for (String raw : entries) {
            if (raw == null) {
                continue;
            }
            String entry = raw.trim();
            if (entry.isEmpty() || entry.startsWith("#")) {
                continue;
            }

            int metadata = ANY_METADATA;
            int metadataSeparator = entry.lastIndexOf('@');
            if (metadataSeparator > 0 && metadataSeparator < entry.length() - 1) {
                String metadataText = entry.substring(metadataSeparator + 1).trim();
                try {
                    metadata = Integer.parseInt(metadataText);
                } catch (NumberFormatException ignored) {
                    continue;
                }
                if (metadata < 0 || metadata > 32767) {
                    continue;
                }
                entry = entry.substring(0, metadataSeparator).trim();
            }

            Item item = resolveConfiguredItem(entry);
            if (item != null) {
                resolved.add(new DefuseItem(item, metadata));
            }
        }
        configuredDefuseItems = resolved.toArray(new DefuseItem[resolved.size()]);
    }

    private static Item resolveConfiguredItem(String rawId) {
        if (rawId == null) {
            return null;
        }
        String id = rawId.trim();
        if (id.isEmpty()) {
            return null;
        }

        String namespacedId = id.indexOf(':') >= 0 ? id : "minecraft:" + id;
        String[] split = namespacedId.split(":", 2);
        Item item = null;
        if (split.length == 2) {
            String modid = split[0].toLowerCase(Locale.ROOT);
            item = GameRegistry.findItem(modid, split[1]);
            if (item == null) {
                Block block = GameRegistry.findBlock(modid, split[1]);
                if (block != null) {
                    item = Item.getItemFromBlock(block);
                }
            }
        }
        if (item == null) {
            Object registryObject = Item.itemRegistry.getObject(namespacedId);
            if (registryObject instanceof Item) {
                item = (Item) registryObject;
            }
        }
        if (item == null && id.indexOf(':') < 0) {
            Object registryObject = Item.itemRegistry.getObject(id);
            if (registryObject instanceof Item) {
                item = (Item) registryObject;
            }
        }
        return item;
    }

    private static final class DefuseItem {
        private final Item item;
        private final int metadata;

        private DefuseItem(Item item, int metadata) {
            this.item = item;
            this.metadata = metadata;
        }
    }
}
