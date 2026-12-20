package com.voidsrift.riftflux.fairylights.item.crafting;

import com.voidsrift.riftflux.fairylights.FairyLights;
import it.unimi.dsi.fastutil.chars.Char2ObjectOpenHashMap;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

public class RecipeFairyLights implements IRecipe {
    private final int recipeWidth;
    private final int recipeHeight;
    private final Object[][] recipeItems;
    private final Item outputItem;

    private final ItemStack[] itemContained;

    private ItemStack recipeOutput;

    // 9-bit mask for 3x3 crafting grid slots (bit = x + y * 3), replacing per-check ArrayList<UsedSlot>.
    private int usedSlotMask;

    public RecipeFairyLights() {
        Object[] recipe = { "I-I", 'I', "ingotIron", '-', new Object[] { Items.string, "stickWood" } };
        outputItem = FairyLights.fairyLights;

        StringBuilder recipeString = new StringBuilder();
        int slot = 0;
        int width = 0;
        int height = 0;

        if (recipe[slot] instanceof String[]) {
            String[] recipeRows = (String[]) recipe[slot++];
            for (int i = 0; i < recipeRows.length; i++) {
                String recipeRow = recipeRows[i];
                height++;
                width = recipeRow.length();
                recipeString.append(recipeRow);
            }
        } else {
            while (recipe[slot] instanceof String) {
                String recipeRow = (String) recipe[slot++];
                height++;
                width = recipeRow.length();
                recipeString.append(recipeRow);
            }
        }

        this.recipeWidth = width;
        this.recipeHeight = height;
        this.itemContained = new ItemStack[width * height];

        Char2ObjectOpenHashMap<List<Object>> ingredientMap = new Char2ObjectOpenHashMap<List<Object>>();
        for (; slot < recipe.length; slot += 2) {
            char character = ((Character) recipe[slot]).charValue();
            List<Object> itemStacks = new ArrayList<Object>();
            Object raw = recipe[slot + 1];

            if (raw instanceof Item) {
                itemStacks.add(new ItemStack((Item) raw));
            } else if (raw instanceof Block) {
                itemStacks.add(new ItemStack((Block) raw, 1, OreDictionary.WILDCARD_VALUE));
            } else if (raw instanceof ItemStack) {
                itemStacks.add(((ItemStack) raw).copy());
            } else if (raw instanceof Object[]) {
                Object[] objects = (Object[]) raw;
                for (int i = 0; i < objects.length; i++) {
                    Object object = objects[i];
                    if (object instanceof Item) {
                        itemStacks.add(new ItemStack((Item) object));
                    } else if (object instanceof Block) {
                        itemStacks.add(new ItemStack((Block) object, 1, OreDictionary.WILDCARD_VALUE));
                    } else if (object instanceof ItemStack) {
                        itemStacks.add(((ItemStack) object).copy());
                    } else if (object instanceof String) {
                        itemStacks.add(OreDictionary.getOres((String) object));
                    }
                }
            } else if (raw instanceof String) {
                itemStacks.add(OreDictionary.getOres((String) raw));
            }

            ingredientMap.put(character, itemStacks);
        }

        recipeItems = new Object[width * height][];
        for (int i = 0; i < width * height; i++) {
            char character = recipeString.charAt(i);
            List<Object> itemStackOptions = ingredientMap.get(character);
            if (itemStackOptions != null) {
                recipeItems[i] = itemStackOptions.toArray(new Object[itemStackOptions.size()]);
            } else {
                recipeItems[i] = null;
            }
        }
    }

    private boolean checkMatch(InventoryCrafting inventoryCrafting, int offsetX, int offsetY, boolean mirror) {
        for (int i = 0; i < itemContained.length; i++) {
            itemContained[i] = null;
        }
        int mask = 0;
        for (int x = 0; x < recipeWidth; x++) {
            for (int y = 0; y < recipeHeight; y++) {
                int index = mirror ? (recipeWidth - x - 1 + y * recipeWidth) : (x + y * recipeWidth);
                Object[] options = recipeItems[index];
                int slotX = x + offsetX;
                int slotY = y + offsetY;
                ItemStack itemStack = inventoryCrafting.getStackInRowAndColumn(slotX, slotY);

                if (itemStack == null || !sharesItem(index, itemStack, options)) {
                    usedSlotMask = 0;
                    return false;
                }
                mask |= 1 << (slotX + slotY * 3);
            }
        }
        usedSlotMask = mask;
        return true;
    }

    @SuppressWarnings("unchecked")
    private boolean sharesItem(int index, ItemStack itemStack, Object[] options) {
        for (int i = 0; i < options.length; i++) {
            Object option = options[i];
            if (option instanceof ItemStack) {
                ItemStack optionItem = (ItemStack) option;
                if (OreDictionary.itemMatches(optionItem, itemStack, false)) {
                    itemContained[index] = optionItem;
                    return true;
                }
            } else if (option instanceof List) {
                List<ItemStack> ores = (List<ItemStack>) option;
                for (int j = 0; j < ores.size(); j++) {
                    ItemStack optionItem = ores.get(j);
                    if (OreDictionary.itemMatches(optionItem, itemStack, false)) {
                        itemContained[index] = optionItem;
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean containsRecipe(InventoryCrafting inventoryCrafting) {
        for (int x = 0; x <= 3 - recipeWidth; x++) {
            for (int y = 0; y <= 3 - recipeHeight; y++) {
                if (checkMatch(inventoryCrafting, x, y, true) || checkMatch(inventoryCrafting, x, y, false)) {
                    return true;
                }
            }
        }
        usedSlotMask = 0;
        return false;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inventoryCrafting) {
        if (recipeOutput == null && !matches(inventoryCrafting, null)) {
            return null;
        }
        return recipeOutput.copy();
    }

    private void getDetails(InventoryCrafting inventoryCrafting, boolean rewriteLights) {
        boolean twinkle = false;
        boolean tight = !rewriteLights && itemContained[1] != null && itemContained[1].getItem() == Items.stick;
        boolean noExtraFairyLights = true;
        NBTTagList patternList = null;

        for (int x = 0; x < 3; x++) {
            for (int y = 0; y < 3; y++) {
                if ((usedSlotMask & (1 << (x + y * 3))) != 0) {
                    continue;
                }
                ItemStack itemStack = inventoryCrafting.getStackInRowAndColumn(x, y);
                if (itemStack != null) {
                    Item item = itemStack.getItem();
                    if (item == FairyLights.light && itemStack.hasTagCompound() && itemStack.getTagCompound().hasKey("color", 3)) {
                        if (patternList == null) {
                            patternList = new NBTTagList();
                        }
                        NBTTagCompound patternCompound = new NBTTagCompound();
                        patternCompound.setInteger("light", itemStack.getItemDamage());
                        patternCompound.setByte("color", (byte) itemStack.getTagCompound().getInteger("color"));
                        patternList.appendTag(patternCompound);
                    } else if (item == Items.glowstone_dust) {
                        if (twinkle) {
                            recipeOutput = null;
                            return;
                        }
                        twinkle = true;
                    } else if (item == outputItem && noExtraFairyLights) {
                        if (itemStack.hasTagCompound()) {
                            NBTTagCompound existingCompound = itemStack.getTagCompound();
                            if (existingCompound.hasKey("tight", 1)) {
                                tight = existingCompound.getBoolean("tight");
                            }
                        }
                        noExtraFairyLights = false;
                    } else {
                        recipeOutput = null;
                        return;
                    }
                }
            }
        }

        if (patternList == null || patternList.tagCount() == 0) {
            recipeOutput = null;
            return;
        }

        ItemStack out = new ItemStack(outputItem, rewriteLights ? 1 : 2);
        NBTTagCompound tagCompound = new NBTTagCompound();
        tagCompound.setTag("pattern", patternList);
        tagCompound.setBoolean("twinkle", twinkle);
        tagCompound.setBoolean("tight", tight);
        out.setTagCompound(tagCompound);
        recipeOutput = out;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return recipeOutput;
    }

    @Override
    public int getRecipeSize() {
        return 10;
    }

    private boolean inventoryContains(IInventory inventory, Item item) {
        for (int slot = 0, size = inventory.getSizeInventory(); slot < size; slot++) {
            ItemStack itemStack = inventory.getStackInSlot(slot);
            if (itemStack != null && itemStack.getItem() == item) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean matches(InventoryCrafting inventoryCrafting, World world) {
        recipeOutput = null;
        if (containsRecipe(inventoryCrafting)) {
            getDetails(inventoryCrafting, false);
        } else if (inventoryContains(inventoryCrafting, outputItem)) {
            usedSlotMask = 0;
            getDetails(inventoryCrafting, true);
        }
        return recipeOutput != null;
    }
}
