package net.nmccoy.legendgear.legacy.recipes;

import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.items.Quiver;

/** Crafts a quiver bound to an arrow stack without placing that arrow in reserve. */
public final class QuiverArrowLockRecipe implements IRecipe {
    // Register with Forge's recipe sorter so the class gets a sort position (no "Unknown recipe class" log).
    static {
        net.minecraftforge.oredict.RecipeSorter.register("riftflux:quiver_arrow_lock_recipe", QuiverArrowLockRecipe.class,
                net.minecraftforge.oredict.RecipeSorter.Category.SHAPED, "after:minecraft:shaped before:minecraft:shapeless");
    }

    private static final int ARROW_SLOT = 4;
    private static final int[] LEATHER_SLOTS = {0, 2, 3, 5, 7};

    private final Item quiver;

    public QuiverArrowLockRecipe(Item quiver) {
        this.quiver = quiver;
    }

    @Override
    public boolean matches(InventoryCrafting inventory, World world) {
        return matchesLocking(inventory, quiver) || matchesUnlocking(inventory, quiver);
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventory) {
        if (matchesLocking(inventory, quiver)) {
            ItemStack result = new ItemStack(quiver, 1, 0);
            Quiver.setArrowLock(result, inventory.getStackInSlot(ARROW_SLOT));
            return result;
        }

        ItemStack lockedQuiver = findQuiver(inventory, quiver);
        if (lockedQuiver == null || !matchesUnlocking(inventory, quiver)) {
            return null;
        }
        ItemStack result = lockedQuiver.copy();
        result.stackSize = 1;
        Quiver.clearArrowLock(result);
        return result;
    }

    @Override
    public int getRecipeSize() {
        return 6;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(quiver);
    }

    public static boolean matchesLocking(IInventory inventory, Item quiver) {
        if (inventory == null || quiver == null || inventory.getSizeInventory() != 9) {
            return false;
        }
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (slot == ARROW_SLOT) {
                if (!Quiver.isArrowStack(stack)) {
                    return false;
                }
            } else if (isLeatherSlot(slot)) {
                if (stack == null || stack.getItem() != Items.leather) {
                    return false;
                }
            } else if (stack != null) {
                return false;
            }
        }
        return true;
    }

    public static boolean matchesUnlocking(IInventory inventory, Item quiver) {
        if (inventory == null || quiver == null) {
            return false;
        }
        ItemStack lockedQuiver = null;
        ItemStack arrow = null;
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack == null) {
                continue;
            }
            if (stack.getItem() == quiver && Quiver.isArrowLocked(stack)) {
                if (lockedQuiver != null) {
                    return false;
                }
                lockedQuiver = stack;
            } else if (Quiver.isArrowStack(stack)) {
                if (arrow != null) {
                    return false;
                }
                arrow = stack;
            } else {
                return false;
            }
        }
        return lockedQuiver != null && arrow != null && Quiver.isArrowLockedTo(lockedQuiver, arrow);
    }

    public static ItemStack findArrow(IInventory inventory, Item quiver) {
        if (inventory == null) {
            return null;
        }
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack != null && Quiver.isArrowStack(stack)
                    && (quiver == null || stack.getItem() != quiver)) {
                return stack;
            }
        }
        return null;
    }

    public static ItemStack findQuiver(IInventory inventory, Item quiver) {
        if (inventory == null) {
            return null;
        }
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack != null && stack.getItem() == quiver && Quiver.isArrowLocked(stack)) {
                return stack;
            }
        }
        return null;
    }

    private static boolean isLeatherSlot(int slot) {
        for (int i = 0; i < LEATHER_SLOTS.length; i++) {
            if (LEATHER_SLOTS[i] == slot) {
                return true;
            }
        }
        return false;
    }
}
