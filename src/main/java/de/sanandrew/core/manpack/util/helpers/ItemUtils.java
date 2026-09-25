package de.sanandrew.core.manpack.util.helpers;

import java.util.Comparator;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Item-stack comparisons used by the Clay Soldiers recipes. */
public final class ItemUtils {
    private static final Comparator<NBTTagCompound> STD_NBT_COMPARATOR = new Comparator<NBTTagCompound>() {
        @Override
        public int compare(NBTTagCompound first, NBTTagCompound second) {
            if (first != null) {
                return first.equals(second) ? 0 : 1;
            }
            return second == null ? 0 : -1;
        }
    };

    private ItemUtils() {
    }

    public static boolean areStacksEqual(ItemStack first, ItemStack second, boolean checkNbt) {
        return areStacksEqual(first, second, checkNbt ? STD_NBT_COMPARATOR : null);
    }

    private static boolean areStacksEqual(ItemStack first, ItemStack second, Comparator<NBTTagCompound> nbtComparator) {
        if (first == null || second == null) {
            return first == second;
        }
        if (first.getItem() == null || second.getItem() == null) {
            return first.getItem() == second.getItem();
        }
        if (first.getItem() != second.getItem()) {
            return false;
        }
        if (nbtComparator != null && nbtComparator.compare(first.getTagCompound(), second.getTagCompound()) != 0) {
            return false;
        }
        return first.getItemDamage() == Short.MAX_VALUE
                || second.getItemDamage() == Short.MAX_VALUE
                || first.getItemDamage() == second.getItemDamage();
    }

    public static boolean isItemStackInArray(ItemStack stack, boolean checkNbt, ItemStack ... stackArray) {
        for (ItemStack stackElement : stackArray) {
            if (areStacksEqual(stack, stackElement, checkNbt)) {
                return true;
            }
        }
        return false;
    }
}
