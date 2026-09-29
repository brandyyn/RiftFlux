package com.voidsrift.riftflux.battlegear;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import mods.battlegear2.api.EnchantmentHelper;
import mods.battlegear2.api.PlayerEventChild;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import mods.battlegear2.enchantments.BaseEnchantment;
import mods.battlegear2.items.ItemMBArrow;
import mods.battlegear2.items.arrows.AbstractMBArrow;
import mods.battlegear2.utils.BattlegearConfig;
import com.voidsrift.riftflux.riftexplorer.RiftExplorerArrowCompat;
import com.voidsrift.riftflux.combat.BowCenteringHelper;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;

import com.voidsrift.riftflux.ModConfig;

/**
 * Lets registered Battlegear special arrows use the normal player inventory as a fallback source.
 *
 * <p>Vanilla arrows remain on the normal vanilla path when no registered special
 * arrow is present.  When a registered special arrow is present in the main
 * inventory, it is selected first; this matches Rift Explorer's longbow
 * selection rules and makes the inventory feature useful even when ordinary
 * arrows are also carried.</p>
 */
public final class BattlegearInventoryArrowEvents {

    public static final BattlegearInventoryArrowEvents INSTANCE = new BattlegearInventoryArrowEvents();
    private static final int VISIBLE_INVENTORY_SLOTS = 36;
    /** Pickup stars are UI metadata, not part of an arrow's identity. */
    private static final String PICKUP_STAR_TAG = "riftflux_new";
    private static boolean battlegearArrowTypesRegistered;

    private BattlegearInventoryArrowEvents() {
    }

    /** Registers Battlegear's nine metadata arrow types for ordinary bows. */
    public static void registerBattlegearArrowTypes() {
        if (battlegearArrowTypesRegistered || BattlegearConfig.MbArrows == null) {
            return;
        }
        Class<? extends AbstractMBArrow>[] arrowClasses = ItemMBArrow.arrows;
        if (arrowClasses == null || arrowClasses.length == 0) {
            return;
        }
        for (int metadata = 0; metadata < arrowClasses.length; metadata++) {
            Class<? extends AbstractMBArrow> arrowClass = arrowClasses[metadata];
            if (arrowClass != null) {
                QuiverArrowRegistry.addArrowToRegistry(
                        new ItemStack(BattlegearConfig.MbArrows, 1, metadata), arrowClass);
            }
        }
        // Battlegear initializes these statics late on some launchers. Do not
        // latch registration until the metadata table was actually ready.
        battlegearArrowTypesRegistered = true;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBowNock(ArrowNockEvent event) {
        if (!ModConfig.battlegearInventoryArrowsEnabled || event.isCanceled()) {
            return;
        }
        if (event.getResult() == cpw.mods.fml.common.eventhandler.Event.Result.DENY) {
            return;
        }
        if (event.result == null) {
            return;
        }
        if (findInventoryArrow(event.entityPlayer) == null) {
            return;
        }

        int usage = EnchantmentHelper.getEnchantmentLevel(BaseEnchantment.bowCharge, event.result) * 20000;
        event.entityPlayer.setItemInUse(event.result, event.result.getMaxItemUseDuration() - usage);
        event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBowFiring(ArrowLooseEvent event) {
        if (!ModConfig.battlegearInventoryArrowsEnabled || event.isCanceled()) {
            return;
        }
        tryFireInventoryArrow(event);
    }

    /**
     * Fires one registered inventory arrow and cancels the parent event when
     * successful.  Kept public so bow entry-point mixins can use the exact
     * same path even when a bow subclass replaces vanilla's release method.
     */
    public static boolean tryFireInventoryArrow(ArrowLooseEvent event) {
        if (!ModConfig.battlegearInventoryArrowsEnabled || event == null || event.isCanceled()) {
            return false;
        }

        EntityPlayer player = event.entityPlayer;
        if (player == null) {
            return false;
        }

        InventoryArrow inventoryArrow = findInventoryArrow(player);
        if (inventoryArrow == null) {
            return false;
        }

        float charge = new PlayerEventChild.QuiverArrowEvent.ChargeCalculations(event).getCharge();
        if (charge <= 0.0F) {
            return false;
        }

        World world = player.worldObj;
        EntityArrow arrow;
        BowCenteringHelper.setFiringBow(player, event.bow);
        try {
            // Rift Explorer has a source-stack constructor and must win before
            // Battlegear's legacy reflection handler. This also makes special
            // arrows independent of registry ordering/initialisation timing.
            arrow = RiftExplorerArrowCompat.createArrow(inventoryArrow.stack, world, player, charge * 2.0F);
            if (arrow == null) {
                arrow = QuiverArrowRegistry.getArrowType(inventoryArrow.stack, world, player, charge * 2.0F);
            }
            // Battlegear's metadata-sensitive registry compares the complete
            // ItemStack, including NBT. Pickup stars add only the
            // riftflux_new UI marker, so retry the lookup without that marker
            // while keeping the original stack for consumption and firing
            // events. Other arrow NBT remains untouched.
            if (arrow == null && hasPickupStarMarker(inventoryArrow.stack)) {
                ItemStack lookupStack = withoutPickupStarMarker(inventoryArrow.stack);
                arrow = RiftExplorerArrowCompat.createArrow(lookupStack, world, player, charge * 2.0F);
                if (arrow == null) {
                    arrow = QuiverArrowRegistry.getArrowType(lookupStack, world, player, charge * 2.0F);
                }
            }
            BowCenteringHelper.centerArrowIfConfigured(arrow, player, event.bow);
        } finally {
            BowCenteringHelper.clearFiringBow();
        }
        if (arrow == null) {
            return false;
        }

        PlayerEventChild.QuiverArrowEvent.Firing arrowEvent = new PlayerEventChild.QuiverArrowEvent.Firing(
                event,
                inventoryArrow.stack,
                arrow);
        if (MinecraftForge.EVENT_BUS.post(arrowEvent)) {
            return false;
        }

        if (arrowEvent.isCritical || charge == 1.0F) {
            arrow.setIsCritical(true);
        }
        if (arrowEvent.addEnchantments) {
            int power = net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(
                    Enchantment.power.effectId,
                    event.bow);
            if (power > 0) {
                arrow.setDamage(arrow.getDamage() + (double) power * 0.5D + 0.5D);
            }

            int punch = net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(
                    Enchantment.punch.effectId,
                    event.bow);
            if (punch > 0) {
                arrow.setKnockbackStrength(punch);
            }

            if (net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(
                    Enchantment.flame.effectId,
                    event.bow) > 0) {
                arrow.setFire(100);
            }
        }

        if (arrowEvent.bowDamage > 0) {
            event.bow.damageItem(arrowEvent.bowDamage, player);
        }
        if (arrowEvent.bowSoundVolume > 0.0F) {
            world.playSoundAtEntity(
                    player,
                    arrowEvent.bowSound,
                    arrowEvent.bowSoundVolume,
                    1.0F / (player.getRNG().nextFloat() * 0.4F + 1.2F) + charge * 0.5F);
        }
        if (!world.isRemote) {
            BowCenteringHelper.centerArrowIfConfigured(arrow, player, event.bow);
            consumeInventoryArrow(player, inventoryArrow);
            world.spawnEntityInWorld(arrow);
        }

        event.setCanceled(true);
        return true;
    }

    /**
     * Checks only the ordinary 36-slot inventory. Do not use
     * InventoryPlayer.hasItem here: Battlegear extends that method to include
     * its private weapon slots.
     */
    public static boolean hasVanillaArrowInMainInventory(EntityPlayer player) {
        if (player == null || player.inventory == null || player.inventory.mainInventory == null) {
            return false;
        }
        int visibleSlots = Math.min(VISIBLE_INVENTORY_SLOTS, player.inventory.mainInventory.length);
        for (int slot = 0; slot < visibleSlots; slot++) {
            ItemStack stack = player.inventory.mainInventory[slot];
            if (stack != null && stack.getItem() == Items.arrow) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns whether the normal player inventory contains a registered
     * Battlegear/compatible arrow. Kept public for the bow-entry mixins: the
     * vanilla bow checks for Items.arrow after posting ArrowNockEvent, so the
     * event fallback alone is too late to start drawing a special arrow.
     */
    public static boolean hasInventoryArrow(EntityPlayer player) {
        registerBattlegearArrowTypes();
        return player != null && findInventoryArrowStack(player) != null;
    }

    public static boolean hasInventoryArrow(InventoryPlayer inventory) {
        return findInventoryArrowStack(inventory) != null;
    }

    /**
     * Finds the first compatible arrow in the ordinary 36-slot inventory.
     * Battlegear's private weapon slots are deliberately not part of this
     * search; this is the same source a vanilla bow exposes to the player.
     */
    public static ItemStack findInventoryArrowStack(EntityPlayer player) {
        return player == null ? null : findInventoryArrowStack(player.inventory);
    }

    public static ItemStack findInventoryArrowStack(InventoryPlayer inventory) {
        if (inventory == null || inventory.mainInventory == null) {
            return null;
        }
        int visibleSlots = Math.min(VISIBLE_INVENTORY_SLOTS, inventory.mainInventory.length);
        for (int slot = 0; slot < visibleSlots; slot++) {
            // Read the actual ordinary inventory array. Battlegear uses
            // getStackInSlot for private slots >= 150; this path must never
            // select or hide an arrow in those slots.
            ItemStack stack = inventory.mainInventory[slot];
            if (isUsableInventoryArrow(stack)) {
                return stack;
            }
        }
        return null;
    }

    private static InventoryArrow findInventoryArrow(EntityPlayer player) {
        registerBattlegearArrowTypes();
        if (player == null || player.inventory == null || player.inventory.mainInventory == null) {
            return null;
        }
        int visibleSlots = Math.min(VISIBLE_INVENTORY_SLOTS, player.inventory.mainInventory.length);
        for (int slot = 0; slot < visibleSlots; slot++) {
            ItemStack stack = player.inventory.mainInventory[slot];
            if (!isUsableInventoryArrow(stack)) {
                continue;
            }
            registerInventoryBattlegearArrow(stack);
            return new InventoryArrow(slot, stack);
        }
        return null;
    }

    public static boolean isUsableInventoryArrow(ItemStack stack) {
        if (stack == null || stack.getItem() == null || stack.getItem() == Items.arrow) {
            return false;
        }
        if (RiftExplorerArrowCompat.isRiftExplorerArrow(stack)) {
            return RiftExplorerArrowCompat.isUsable(stack);
        }
        if (QuiverArrowRegistry.isKnownArrow(stack)) {
            return true;
        }
        // A pickup star is presentation metadata. Registry entries for
        // Battlegear/custom arrows may be NBT-sensitive, so check the same
        // stack with only RiftFlux's marker removed.
        if (hasPickupStarMarker(stack)
                && QuiverArrowRegistry.isKnownArrow(withoutPickupStarMarker(stack))) {
            return true;
        }
        // The registry can be populated after RiftFlux's init callback. Keep
        // built-in Battlegear arrows usable while that late registration is
        // catching up by checking Battlegear's own item/metadata table.
        if (!(stack.getItem() instanceof ItemMBArrow) || stack.getItemDamage() < 0) {
            return false;
        }
        // ItemMBArrow's metadata table is the canonical item definition. The
        // entity table can be populated a little later by Battlegear, so do
        // not make the inventory gate depend on registry timing.
        return ItemMBArrow.arrows != null
                && stack.getItemDamage() < ItemMBArrow.arrows.length
                && ItemMBArrow.arrows[stack.getItemDamage()] != null;
    }

    private static boolean hasPickupStarMarker(ItemStack stack) {
        NBTTagCompound tag = stack == null ? null : stack.getTagCompound();
        return tag != null && tag.getBoolean(PICKUP_STAR_TAG);
    }

    private static ItemStack withoutPickupStarMarker(ItemStack stack) {
        ItemStack copy = stack.copy();
        NBTTagCompound tag = copy.getTagCompound();
        if (tag == null) {
            return copy;
        }
        NBTTagCompound cleaned = (NBTTagCompound) tag.copy();
        cleaned.removeTag(PICKUP_STAR_TAG);
        copy.setTagCompound(cleaned.hasNoTags() ? null : cleaned);
        return copy;
    }

    private static void registerInventoryBattlegearArrow(ItemStack stack) {
        if (!(stack.getItem() instanceof ItemMBArrow)
                || ItemMBArrow.arrows == null
                || stack.getItemDamage() < 0
                || stack.getItemDamage() >= ItemMBArrow.arrows.length) {
            return;
        }
        Class<? extends AbstractMBArrow> arrowClass = ItemMBArrow.arrows[stack.getItemDamage()];
        if (arrowClass != null) {
            QuiverArrowRegistry.addArrowToRegistry(
                    new ItemStack(stack.getItem(), 1, stack.getItemDamage()), arrowClass);
        }
    }

    private static void consumeInventoryArrow(EntityPlayer player, InventoryArrow inventoryArrow) {
        if (player.capabilities.isCreativeMode) {
            return;
        }
        // Use InventoryPlayer's mutation path so stack-size changes mark the
        // inventory dirty and are included in the next server sync.
        player.inventory.decrStackSize(inventoryArrow.slot, 1);
    }

    /** Inserts a picked-up arrow through InventoryPlayer's ordinary path. */
    public static boolean addArrowToMainInventory(InventoryPlayer inventory, ItemStack incoming) {
        return InventoryArrowPickup.addToMainInventory(inventory, incoming);
    }

    private static final class InventoryArrow {
        private final int slot;
        private final ItemStack stack;

        private InventoryArrow(int slot, ItemStack stack) {
            this.slot = slot;
            this.stack = stack;
        }
    }
}
