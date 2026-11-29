package com.voidsrift.riftflux.minecart;

import baubles.api.BaublesApi;
import baubles.api.expanded.BaubleExpandedSlots;
import com.voidsrift.riftflux.mixinhooks.ISummonedCart;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** The Cart Bauble slot: which items fit and what happens when one is taken out. */
public final class CartBaubles {
    public static final String SLOT_TYPE = "cart";
    private static final String[] SLOT_TYPES = {SLOT_TYPE};
    private static final String[] NO_TYPES = new String[0];
    private static final Logger LOG = LogManager.getLogger("RiftFlux Minecart");
    private static final ReferenceOpenHashSet<Item> EQUIPPABLE = new ReferenceOpenHashSet<Item>();

    private CartBaubles() {
    }

    /** Resolves EquippableCartItems once items are registered. */
    public static void loadConfig() {
        EQUIPPABLE.clear();
        for (String entry : MinecartConfig.equippableCartItems) {
            if (entry == null || entry.trim().isEmpty()) {
                continue;
            }
            Object item = Item.itemRegistry.getObject(entry.trim());
            if (item instanceof Item) {
                EQUIPPABLE.add((Item) item);
            } else {
                // Missing optional mods are expected; an unknown name never makes other items equippable.
                LOG.info("EquippableCartItems entry not found, skipping: {}", entry);
            }
        }
    }

    public static boolean isEquippable(Item item) {
        return EQUIPPABLE.contains(item);
    }

    /** Bauble types for a minecart item: the Cart slot when listed, otherwise none. */
    public static String[] typesFor(Item item) {
        return MinecartConfig.cartBaubleSlot() && isEquippable(item) ? SLOT_TYPES : NO_TYPES;
    }

    public static String[] slotTypes() {
        return SLOT_TYPES;
    }

    /** First cart in the player's Cart Bauble slots, or null. */
    public static ItemStack equippedCart(EntityPlayer player) {
        if (!MinecartConfig.cartBaubleSlot()) {
            return null;
        }
        IInventory baubles = BaublesApi.getBaubles(player);
        if (baubles == null) {
            return null;
        }
        for (int slot : BaubleExpandedSlots.getIndexesOfAssignedSlotsOfType(SLOT_TYPE)) {
            if (slot < 0 || slot >= baubles.getSizeInventory()) {
                continue;
            }
            ItemStack stack = baubles.getStackInSlot(slot);
            if (stack != null && stack.getItem() != null) {
                return stack;
            }
        }
        return null;
    }

    /**
     * Puts a starter cart in the first Cart Bauble slot if it is empty. Returns true once settled (placed, or the
     * slot already holds a cart), false while the player's bauble inventory is not available yet.
     */
    public static boolean equipStarterCart(EntityPlayer player, ItemStack cart) {
        IInventory baubles = BaublesApi.getBaubles(player);
        if (baubles == null) {
            return false;
        }
        for (int slot : BaubleExpandedSlots.getIndexesOfAssignedSlotsOfType(SLOT_TYPE)) {
            if (slot < 0 || slot >= baubles.getSizeInventory()) {
                continue;
            }
            if (baubles.getStackInSlot(slot) == null) {
                baubles.setInventorySlotContents(slot, cart);
                baubles.markDirty();
            }
            return true;
        }
        return false;
    }

    /** Taking the cart out of its slot while riding the cart it summoned puts it away. */
    public static void onCartUnequipped(EntityLivingBase wearer) {
        Entity mount = wearer.ridingEntity;
        if (mount instanceof ISummonedCart && ((ISummonedCart) mount).riftflux$isSummoned() && !mount.worldObj.isRemote) {
            wearer.mountEntity(null);
            mount.setDead();
        }
    }
}
