package gravestone.core.recipe;

import gravestone.block.GraveStoneHelper;
import gravestone.block.enums.EnumGraves;
import gravestone.config.GraveStoneConfig;
import gravestone.core.GSBlock;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/** Recovers the exact sword stored in a Sword of a Fallen Warrior grave. */
public final class SwordGraveRecoveryRecipe implements IRecipe {
    // Register with Forge's recipe sorter so the class gets a sort position (no "Unknown recipe class" log).
    static {
        net.minecraftforge.oredict.RecipeSorter.register("riftflux:sword_grave_recovery_recipe", SwordGraveRecoveryRecipe.class,
                net.minecraftforge.oredict.RecipeSorter.Category.SHAPELESS, "after:minecraft:shapeless");
    }

   private static final Item GRAVESTONE_ITEM = Item.getItemFromBlock(GSBlock.graveStone);

   @Override
   public boolean matches(InventoryCrafting inventory, World world) {
      if (!GraveStoneConfig.enableSwordGraveRecoveryRecipe || inventory == null) {
         return false;
      }

      ItemStack swordGrave = null;
      for (int slot = 0; slot < inventory.getSizeInventory(); ++slot) {
         ItemStack stack = inventory.getStackInSlot(slot);
         if (stack == null) {
            continue;
         }
         if (isSwordGrave(stack)) {
            if (swordGrave != null) {
               return false;
            }
            swordGrave = stack;
         } else {
            return false;
         }
      }
      return swordGrave != null;
   }

   @Override
   public ItemStack getCraftingResult(InventoryCrafting inventory) {
      if (!this.matches(inventory, null)) {
         return null;
      }

      for (int slot = 0; slot < inventory.getSizeInventory(); ++slot) {
         ItemStack stack = inventory.getStackInSlot(slot);
         if (isSwordGrave(stack)) {
            ItemStack sword = GraveStoneHelper.loadSwordInfo(stack.getTagCompound());
            if (sword != null) {
               sword.stackSize = 1;
               return sword;
            }
         }
      }
      return null;
   }

   @Override
   public int getRecipeSize() {
      return 1;
   }

   /** Output varies with the sword NBT stored in the input grave. */
   @Override
   public ItemStack getRecipeOutput() {
      return null;
   }

   private static boolean isSwordGrave(ItemStack stack) {
      if (stack == null || stack.getItem() != GRAVESTONE_ITEM) {
         return false;
      }

      NBTTagCompound tag = stack.getTagCompound();
      if (tag == null || tag.getByte("GraveType") != (byte)EnumGraves.SWORD.ordinal()) {
         return false;
      }

      ItemStack sword = GraveStoneHelper.loadSwordInfo(tag);
      return sword != null && sword.getItem() instanceof ItemSword;
   }
}
