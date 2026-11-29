package com.voidsrift.riftflux.bundles;

import com.google.common.collect.MapMaker;
import com.voidsrift.riftflux.mixin.accessor.bundles.NBTTagListAccessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/**
 * Bundle contents, stored as in later versions: an "Items" list on the bundle, newest stack first. Capacity is 64
 * occupancy units; an item takes 64 / its max stack size, a nested bundle 4 plus its own contents.
 * <p>
 * The icon, fill bar and tooltip read the occupancy every frame. It is computed once per contents list and cached
 * by list identity: client stacks get a fresh list on every slot sync, and server-side changes go through this class,
 * which invalidates the entry. The tag count is rechecked as a guard against edits made elsewhere (commands).
 */
public final class BundleContents {
    public static final int CAPACITY = 64;
    private static final String ITEMS = "Items";
    private static final int COMPOUND = 10;

    /** Weak identity keys: the entry goes away with the stack's NBT. Read by the client and server threads. */
    private static final ConcurrentMap<NBTTagList, Summary> SUMMARIES = new MapMaker().weakKeys().makeMap();

    private BundleContents() {
    }

    private static final class Summary {
        final int tagCount;
        final int occupancy;
        volatile List<ItemStack> stacks;

        Summary(int tagCount, int occupancy) {
            this.tagCount = tagCount;
            this.occupancy = occupancy;
        }
    }

    private static NBTTagList items(ItemStack bundle) {
        NBTTagCompound tag = bundle.getTagCompound();
        return tag != null && tag.hasKey(ITEMS, 9) ? tag.getTagList(ITEMS, COMPOUND) : null;
    }

    private static Summary summary(NBTTagList items) {
        Summary summary = SUMMARIES.get(items);
        int count = items.tagCount();
        if (summary == null || summary.tagCount != count) {
            int occupancy = 0;
            for (int i = 0; i < count; i++) {
                ItemStack stack = ItemStack.loadItemStackFromNBT(items.getCompoundTagAt(i));
                if (stack != null) {
                    occupancy += itemOccupancy(stack) * stack.stackSize;
                }
            }
            summary = new Summary(count, occupancy);
            SUMMARIES.put(items, summary);
        }
        return summary;
    }

    public static int occupancy(ItemStack bundle) {
        NBTTagList items = items(bundle);
        return items == null || items.tagCount() == 0 ? 0 : summary(items).occupancy;
    }

    /** The stored stacks, newest first; immutable and shared, for display only. */
    public static List<ItemStack> stacks(ItemStack bundle) {
        NBTTagList items = items(bundle);
        if (items == null || items.tagCount() == 0) {
            return Collections.emptyList();
        }
        Summary summary = summary(items);
        List<ItemStack> stacks = summary.stacks;
        if (stacks == null) {
            List<ItemStack> loaded = new ArrayList<ItemStack>(summary.tagCount);
            for (int i = 0; i < summary.tagCount; i++) {
                ItemStack stack = ItemStack.loadItemStackFromNBT(items.getCompoundTagAt(i));
                if (stack != null) {
                    loaded.add(stack);
                }
            }
            summary.stacks = stacks = Collections.unmodifiableList(loaded);
        }
        return stacks;
    }

    static int itemOccupancy(ItemStack stack) {
        if (stack.getItem() instanceof ItemBundle) {
            return 4 + occupancy(stack);
        }
        return CAPACITY / Math.max(1, Math.min(CAPACITY, stack.getMaxStackSize()));
    }

    static boolean canAccept(ItemStack stack) {
        return stack != null && BundlesContent.isAllowedInBundle(stack);
    }

    /** Moves as much of {@code stack} as fits into the bundle (without changing {@code stack}); returns the amount. */
    static int add(ItemStack bundle, ItemStack stack) {
        if (!canAccept(stack)) {
            return 0;
        }
        int amount = Math.min(stack.stackSize, (CAPACITY - occupancy(bundle)) / itemOccupancy(stack));
        if (amount <= 0) {
            return 0;
        }
        NBTTagCompound tag = bundle.getTagCompound();
        if (tag == null) {
            bundle.setTagCompound(tag = new NBTTagCompound());
        }
        if (!tag.hasKey(ITEMS, 9)) {
            tag.setTag(ITEMS, new NBTTagList());
        }
        NBTTagList items = tag.getTagList(ITEMS, COMPOUND);
        List<Object> list = ((NBTTagListAccessor) items).riftflux$getTagList();
        int merge = stack.getItem() instanceof ItemBundle ? -1 : findMergeable(items, stack);
        NBTTagCompound entry;
        if (merge >= 0) {
            entry = items.getCompoundTagAt(merge);
            ItemStack stored = ItemStack.loadItemStackFromNBT(entry);
            stored.stackSize += amount;
            stored.writeToNBT(entry);
            list.remove(merge);
        } else {
            ItemStack stored = stack.copy();
            stored.stackSize = amount;
            entry = stored.writeToNBT(new NBTTagCompound());
        }
        insertFirst(items, list, entry);
        SUMMARIES.remove(items);
        return amount;
    }

    private static void insertFirst(NBTTagList items, List<Object> list, NBTTagCompound entry) {
        if (list.isEmpty()) {
            // appendTag also sets the list's element type.
            items.appendTag(entry);
        } else {
            list.add(0, entry);
        }
    }

    private static int findMergeable(NBTTagList items, ItemStack stack) {
        for (int i = 0; i < items.tagCount(); i++) {
            NBTTagCompound entry = items.getCompoundTagAt(i);
            if (entry.getShort("id") != (short) net.minecraft.item.Item.getIdFromItem(stack.getItem())
                    || entry.getShort("Damage") != (short) stack.getItemDamage()) {
                continue;
            }
            ItemStack stored = ItemStack.loadItemStackFromNBT(entry);
            if (stored != null && stored.getItem() == stack.getItem() && stored.getItemDamage() == stack.getItemDamage()
                    && ItemStack.areItemStackTagsEqual(stored, stack)) {
                return i;
            }
        }
        return -1;
    }

    /** Takes the newest stack out of the bundle, or returns null when it is empty. */
    static ItemStack removeFirst(ItemStack bundle) {
        NBTTagList items = items(bundle);
        if (items == null || items.tagCount() == 0) {
            return null;
        }
        ItemStack stack = ItemStack.loadItemStackFromNBT(items.getCompoundTagAt(0));
        ((NBTTagListAccessor) items).riftflux$getTagList().remove(0);
        if (items.tagCount() == 0) {
            bundle.getTagCompound().removeTag(ITEMS);
        }
        SUMMARIES.remove(items);
        return stack;
    }

    /** Drops every stored stack in front of the player (server side) and empties the bundle. */
    static boolean dropAll(ItemStack bundle, EntityPlayer player) {
        NBTTagList items = items(bundle);
        if (items == null) {
            return false;
        }
        if (player instanceof EntityPlayerMP) {
            for (int i = 0; i < items.tagCount(); i++) {
                ItemStack stack = ItemStack.loadItemStackFromNBT(items.getCompoundTagAt(i));
                if (stack != null) {
                    player.dropPlayerItemWithRandomChoice(stack, true);
                }
            }
        }
        bundle.getTagCompound().removeTag(ITEMS);
        SUMMARIES.remove(items);
        return true;
    }
}
