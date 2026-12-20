package gravestone.core.recipe;

import gravestone.block.GraveStoneMaterialHelper;
import gravestone.block.enums.EnumGraves;
import gravestone.block.enums.EnumMemorials;
import gravestone.core.GSBlock;
import java.util.ArrayList;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

/** One recipe per grave shape; block material is captured dynamically in output NBT. */
public class GraveStoneMaterialRecipe extends ShapedOreRecipe {
    // Register with Forge's recipe sorter so the class gets a sort position (no "Unknown recipe class" log).
    static {
        net.minecraftforge.oredict.RecipeSorter.register("riftflux:grave_stone_material_recipe", GraveStoneMaterialRecipe.class,
                net.minecraftforge.oredict.RecipeSorter.Category.SHAPED, "after:minecraft:shaped before:minecraft:shapeless");
    }

   /** Kept as the recipe-local marker passed by the existing recipe definitions. */
   public static final String MATERIAL_ORE_NAME = "craftingGravestoneMaterial";
   private static final int MAX_CRAFT_GRID_WIDTH = 3;
   private static final int MAX_CRAFT_GRID_HEIGHT = 3;
   private final ItemStack output;
   private final boolean[] materialSlots;
   private final int recipeWidth;
   private final int recipeHeight;

   public GraveStoneMaterialRecipe(ItemStack output, Object... recipe) {
      // Do not register every ordinary block in the global OreDictionary.
      // Use one representative only for ShapedOreRecipe's display structure;
      // matches() below performs the material check locally.
      super(output, replaceMaterialIngredient(recipe));
      this.output = output.copy();
      this.materialSlots = findMaterialSlots(getInput());
      int[] dimensions = findRecipeDimensions(recipe);
      this.recipeWidth = dimensions[0];
      this.recipeHeight = dimensions[1];
   }

   @Override
   public boolean matches(InventoryCrafting inventory, World world) {
      for (int x = 0; x <= MAX_CRAFT_GRID_WIDTH - getRecipeWidth(); ++x) {
         for (int y = 0; y <= MAX_CRAFT_GRID_HEIGHT - getRecipeHeight(); ++y) {
            if (checkMatch(inventory, x, y, false) || checkMatch(inventory, x, y, true)) {
               return true;
            }
         }
      }
      return false;
   }

   @Override
   public ItemStack getCraftingResult(InventoryCrafting inventory) {
      ItemStack material = findMaterial(inventory);
      if (!GraveStoneMaterialHelper.isOrdinaryBlockMaterial(material)) {
         return this.output.copy();
      }
      ItemStack result = this.output.copy();
      if (result.getTagCompound() == null) {
         result.setTagCompound(new net.minecraft.nbt.NBTTagCompound());
      }
      if (result.getItem() == Item.getItemFromBlock(GSBlock.graveStone)) {
         EnumGraves shape = EnumGraves.getByID(result.getTagCompound().getByte("GraveType"));
         result.getTagCompound().setByte("GraveType",
                 (byte)GraveStoneMaterialHelper.getBuiltInGraveType(shape, material).ordinal());
      } else if (result.getItem() == Item.getItemFromBlock(GSBlock.memorial)) {
         EnumMemorials shape = EnumMemorials.getByID(result.getTagCompound().getByte("GraveType"));
         result.getTagCompound().setByte("GraveType",
                 (byte)GraveStoneMaterialHelper.getBuiltInMemorialType(shape, material).ordinal());
      }
      net.minecraft.nbt.NBTTagCompound materialTag = new net.minecraft.nbt.NBTTagCompound();
      material.writeToNBT(materialTag);
      result.getTagCompound().setTag(GraveStoneMaterialHelper.MATERIAL_TAG, materialTag);
      return result;
   }

   private boolean checkMatch(InventoryCrafting inventory, int startX, int startY, boolean mirror) {
      Object[] input = getInput();
      for (int x = 0; x < MAX_CRAFT_GRID_WIDTH; ++x) {
         for (int y = 0; y < MAX_CRAFT_GRID_HEIGHT; ++y) {
            int subX = x - startX;
            int subY = y - startY;
            int inputIndex = -1;
            if (subX >= 0 && subY >= 0 && subX < recipeWidth && subY < recipeHeight) {
               inputIndex = mirror
                     ? recipeWidth - subX - 1 + subY * recipeWidth
                     : subX + subY * recipeWidth;
            }

            Object target = inputIndex < 0 ? null : input[inputIndex];
            ItemStack slot = inventory.getStackInSlot(x + y * MAX_CRAFT_GRID_WIDTH);
            if (inputIndex >= 0 && materialSlots[inputIndex]) {
               if (!GraveStoneMaterialHelper.isOrdinaryBlockMaterial(slot)) {
                  return false;
               }
            } else if (target instanceof ItemStack) {
               if (!OreDictionary.itemMatches((ItemStack)target, slot, false)) {
                  return false;
               }
            } else if (target instanceof ArrayList) {
               boolean matched = false;
               ArrayList<ItemStack> alternatives = (ArrayList<ItemStack>)target;
               for (int i = 0; i < alternatives.size() && !matched; ++i) {
                  matched = OreDictionary.itemMatches(alternatives.get(i), slot, false);
               }
               if (!matched) {
                  return false;
               }
            } else if (target == null && slot != null) {
               return false;
            }
         }
      }
      return true;
   }

   private int getRecipeWidth() {
      return recipeWidth;
   }

   private int getRecipeHeight() {
      return recipeHeight;
   }

   private static Object[] replaceMaterialIngredient(Object[] recipe) {
      Object[] normalized = recipe.clone();
      int index = 0;
      while (index < normalized.length && normalized[index] instanceof String) {
         ++index;
      }
      for (; index + 1 < normalized.length; index += 2) {
         if (normalized[index] instanceof Character
                 && MATERIAL_ORE_NAME.equals(normalized[index + 1])) {
            normalized[index + 1] = new ItemStack(Blocks.stone, 1, 0);
         }
      }
      return normalized;
   }

   private static boolean[] findMaterialSlots(Object[] input) {
      boolean[] materialSlots = new boolean[input.length];
      Item stoneItem = Item.getItemFromBlock(Blocks.stone);
      for (int index = 0; index < input.length; ++index) {
         Object target = input[index];
         materialSlots[index] = target instanceof ItemStack
               && ((ItemStack)target).getItem() == stoneItem;
      }
      return materialSlots;
   }

   private static int[] findRecipeDimensions(Object[] recipe) {
      int index = 0;
      int width = 0;
      int height = 0;
      while (index < recipe.length && recipe[index] instanceof String) {
         width = ((String)recipe[index]).length();
         ++height;
         ++index;
      }
      return new int[]{width, height};
   }

   private static ItemStack findMaterial(InventoryCrafting inventory) {
      for (int slot = 0; slot < inventory.getSizeInventory(); ++slot) {
         ItemStack stack = inventory.getStackInSlot(slot);
         if (GraveStoneMaterialHelper.isOrdinaryBlockMaterial(stack)) {
            return stack;
         }
      }
      return null;
   }
}
