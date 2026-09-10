package gravestone.core.recipe;

import gravestone.block.GraveStoneMaterialHelper;
import gravestone.block.enums.EnumGraves;
import gravestone.block.enums.EnumMemorials;
import gravestone.core.GSBlock;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

/** One recipe per grave shape; block material is captured dynamically in output NBT. */
public class GraveStoneMaterialRecipe extends ShapedOreRecipe {
   public static final String MATERIAL_ORE_NAME = "craftingGravestoneMaterial";
   private static final Set<Item> REGISTERED_MATERIAL_ITEMS = new HashSet<Item>();
   private final ItemStack output;

   public GraveStoneMaterialRecipe(ItemStack output, Object... recipe) {
      super(output, recipe);
      this.output = output.copy();
   }

   @Override
   public boolean matches(InventoryCrafting inventory, World world) {
      return super.matches(inventory, world) && findMaterial(inventory) != null;
   }

   public static void registerOrdinaryBlockMaterials() {
      for (Object value : Item.itemRegistry) {
         if (!(value instanceof ItemBlock)) {
            continue;
         }
         Item item = (Item)value;
         Block block = Block.getBlockFromItem(item);
         try {
            if (block == null || block == GSBlock.graveStone || block == GSBlock.memorial
                    || block.getRenderType() != 0 || block instanceof BlockContainer
                    || !REGISTERED_MATERIAL_ITEMS.add(item)) {
               continue;
            }
         } catch (RuntimeException ignored) {
            // Third-party blocks may expose an invalid render hook during
            // registry enumeration. They are not ordinary materials, but a
            // broken hook must not abort global recipe registration.
            continue;
         }
         OreDictionary.registerOre(MATERIAL_ORE_NAME,
                 new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
      }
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
