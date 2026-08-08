package makamys.satchels.item;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public final class CarrierColor {
    public static final int DEFAULT_COLOR = 0xA06540;

    private CarrierColor() {
    }

    public static boolean hasColor(ItemStack stack) {
        return stack != null && stack.hasTagCompound()
                && stack.getTagCompound().hasKey("display", 10)
                && stack.getTagCompound().getCompoundTag("display").hasKey("color", 3);
    }

    public static int getColor(ItemStack stack, int defaultColor) {
        return hasColor(stack)
                ? stack.getTagCompound().getCompoundTag("display").getInteger("color")
                : defaultColor;
    }

    public static void setColor(ItemStack stack, int color) {
        NBTTagCompound root = stack.getTagCompound();
        if (root == null) {
            root = new NBTTagCompound();
            stack.setTagCompound(root);
        }
        NBTTagCompound display = root.hasKey("display", 10)
                ? root.getCompoundTag("display")
                : new NBTTagCompound();
        display.setInteger("color", color & 0xFFFFFF);
        root.setTag("display", display);
    }

    public static void removeColor(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) return;
        NBTTagCompound root = stack.getTagCompound();
        if (!root.hasKey("display", 10)) return;
        NBTTagCompound display = root.getCompoundTag("display");
        display.removeTag("color");
        if (display.hasNoTags()) {
            root.removeTag("display");
        }
    }
}
