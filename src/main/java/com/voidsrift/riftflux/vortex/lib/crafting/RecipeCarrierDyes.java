package com.voidsrift.riftflux.vortex.lib.crafting;

import com.voidsrift.riftflux.bundles.ItemBundle;
import com.voidsrift.riftflux.vortex.item.ModItems;
import makamys.satchels.SatchelsItems;
import makamys.satchels.item.CarrierColor;
import net.minecraft.block.BlockColored;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipeCarrierDyes implements IRecipe {
    // Register with Forge's recipe sorter so the class gets a sort position (no "Unknown recipe class" log).
    static {
        net.minecraftforge.oredict.RecipeSorter.register("riftflux:recipe_carrier_dyes", RecipeCarrierDyes.class,
                net.minecraftforge.oredict.RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");
    }

    @Override
    public boolean matches(InventoryCrafting inventory, World world) {
        ItemStack carrier = null;
        boolean foundDye = false;
        for (int slot = 0; slot < inventory.getSizeInventory(); ++slot) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack == null) continue;
            if (isCarrier(stack)) {
                if (carrier != null) return false;
                carrier = stack;
            } else if (stack.getItem() == Items.dye) {
                foundDye = true;
            } else {
                return false;
            }
        }
        return carrier != null && foundDye;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventory) {
        ItemStack output = null;
        int[] channels = new int[3];
        int brightness = 0;
        int contributors = 0;

        for (int slot = 0; slot < inventory.getSizeInventory(); ++slot) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack == null) continue;
            if (isCarrier(stack)) {
                if (output != null) return null;
                output = stack.copy();
                output.stackSize = 1;
                if (CarrierColor.hasColor(stack)) {
                    int color = CarrierColor.getColor(stack, CarrierColor.DEFAULT_COLOR);
                    int red = color >> 16 & 255;
                    int green = color >> 8 & 255;
                    int blue = color & 255;
                    brightness += Math.max(red, Math.max(green, blue));
                    channels[0] += red;
                    channels[1] += green;
                    channels[2] += blue;
                    ++contributors;
                }
            } else if (stack.getItem() == Items.dye) {
                float[] dye = EntitySheep.fleeceColorTable[BlockColored.func_150032_b(stack.getItemDamage())];
                int red = (int)(dye[0] * 255.0F);
                int green = (int)(dye[1] * 255.0F);
                int blue = (int)(dye[2] * 255.0F);
                brightness += Math.max(red, Math.max(green, blue));
                channels[0] += red;
                channels[1] += green;
                channels[2] += blue;
                ++contributors;
            } else {
                return null;
            }
        }

        if (output == null || contributors == 0) return null;
        int red = channels[0] / contributors;
        int green = channels[1] / contributors;
        int blue = channels[2] / contributors;
        float averageBrightness = (float)brightness / contributors;
        float strongestChannel = Math.max(red, Math.max(green, blue));
        if (strongestChannel > 0.0F) {
            red = (int)(red * averageBrightness / strongestChannel);
            green = (int)(green * averageBrightness / strongestChannel);
            blue = (int)(blue * averageBrightness / strongestChannel);
        }
        CarrierColor.setColor(output, red << 16 | green << 8 | blue);
        return output;
    }

    private static boolean isCarrier(ItemStack stack) {
        return stack.getItem() == ModItems.rucksack
                || stack.getItem() == SatchelsItems.satchel
                || stack.getItem() == SatchelsItems.pouch
                || stack.getItem() instanceof ItemBundle;
    }

    @Override
    public int getRecipeSize() {
        return 10;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return null;
    }
}
