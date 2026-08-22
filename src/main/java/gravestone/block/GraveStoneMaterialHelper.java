package gravestone.block;

import gravestone.block.enums.EnumGraves;
import gravestone.block.enums.EnumMemorials;
import gravestone.core.GSBlock;
import gravestone.tileentity.TileEntityGSGrave;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** Material capture and validation for model-shaped graves. */
public final class GraveStoneMaterialHelper {
   public static final String MATERIAL_TAG = "GraveMaterial";
   private static final ItemStack[] DEFAULT_GRAVE_MATERIALS = createGraveMaterials();
   private static final ItemStack[] DEFAULT_MEMORIAL_MATERIALS = createMemorialMaterials();

   private GraveStoneMaterialHelper() {
   }

   public static boolean isOrdinaryBlockMaterial(ItemStack stack) {
      if (stack == null || !(stack.getItem() instanceof ItemBlock)) {
         return false;
      }
      Block block = Block.getBlockFromItem(stack.getItem());
      return block != null
              && block != Blocks.air
              && block != GSBlock.graveStone
              && block != GSBlock.memorial
              && block.getRenderType() == 0
              && !(block instanceof BlockContainer)
              && !block.hasTileEntity(stack.getItemDamage());
   }

   public static ItemStack getMaterial(TileEntityGSGrave grave) {
      return grave == null ? null : grave.getGraveMaterial();
   }

   public static boolean isBuiltInGraveMaterial(EnumGraves type, ItemStack material) {
      return sameMaterial(material, type == null ? null : DEFAULT_GRAVE_MATERIALS[type.ordinal()]);
   }

   public static boolean isBuiltInMemorialMaterial(EnumMemorials type, ItemStack material) {
      return sameMaterial(material, type == null ? null : DEFAULT_MEMORIAL_MATERIALS[type.ordinal()]);
   }

   public static EnumGraves getBuiltInGraveType(EnumGraves shape, ItemStack material) {
      if (shape == null || material == null) {
         return shape;
      }
      for (EnumGraves candidate : EnumGraves.values()) {
         if (sameShape(candidate.name(), shape.name())
                 && sameMaterial(material, DEFAULT_GRAVE_MATERIALS[candidate.ordinal()])) {
            return candidate;
         }
      }
      return shape;
   }

   public static EnumMemorials getBuiltInMemorialType(EnumMemorials shape, ItemStack material) {
      if (shape == null || material == null) {
         return shape;
      }
      for (EnumMemorials candidate : EnumMemorials.values()) {
         if (sameShape(candidate.name(), shape.name())
                 && sameMaterial(material, DEFAULT_MEMORIAL_MATERIALS[candidate.ordinal()])) {
            return candidate;
         }
      }
      return shape;
   }

   public static void copyFromItemTag(TileEntityGSGrave grave, NBTTagCompound tag) {
      if (grave == null || tag == null || !tag.hasKey(MATERIAL_TAG, 10)) {
         return;
      }
      ItemStack material = ItemStack.loadItemStackFromNBT(tag.getCompoundTag(MATERIAL_TAG));
      if (isOrdinaryBlockMaterial(material)) {
         grave.setGraveMaterial(material);
      }
   }

   public static void writeToItemTag(TileEntityGSGrave grave, NBTTagCompound tag) {
      ItemStack material = getMaterial(grave);
      if (material == null) {
         return;
      }
      NBTTagCompound materialTag = new NBTTagCompound();
      material.writeToNBT(materialTag);
      tag.setTag(MATERIAL_TAG, materialTag);
   }

   private static boolean sameMaterial(ItemStack first, ItemStack second) {
      return first != null && second != null
              && first.getItem() == second.getItem()
              && first.getItemDamage() == second.getItemDamage();
   }

   private static boolean sameShape(String first, String second) {
      return stripMaterialPrefix(first).equals(stripMaterialPrefix(second));
   }

   private static String stripMaterialPrefix(String name) {
      if (name.startsWith("WOODEN_")) {
         return name.substring(7);
      }
      if (name.startsWith("SANDSTONE_")) {
         return name.substring(10);
      }
      if (name.startsWith("MOSSY_")) {
         return name.substring(6);
      }
      if (name.startsWith("GOLDEN_")) {
         return name.substring(7);
      }
      if (name.startsWith("DIAMOND_")) {
         return name.substring(8);
      }
      if (name.startsWith("EMERALD_")) {
         return name.substring(8);
      }
      if (name.startsWith("LAPIS_")) {
         return name.substring(6);
      }
      if (name.startsWith("REDSTONE_")) {
         return name.substring(9);
      }
      if (name.startsWith("OBSIDIAN_")) {
         return name.substring(9);
      }
      if (name.startsWith("QUARTZ_")) {
         return name.substring(7);
      }
      if (name.startsWith("IRON_")) {
         return name.substring(5);
      }
      if (name.startsWith("STONE_")) {
         return name.substring(6);
      }
      if (name.startsWith("ICE_")) {
         return name.substring(4);
      }
      return name;
   }

   private static ItemStack[] createGraveMaterials() {
      EnumGraves[] types = EnumGraves.values();
      ItemStack[] materials = new ItemStack[types.length];
      for (EnumGraves type : types) {
         materials[type.ordinal()] = createMaterialForName(type.name());
      }
      return materials;
   }

   private static ItemStack[] createMemorialMaterials() {
      EnumMemorials[] types = EnumMemorials.values();
      ItemStack[] materials = new ItemStack[types.length];
      for (EnumMemorials type : types) {
         materials[type.ordinal()] = createMaterialForName(type.name());
      }
      return materials;
   }

   private static ItemStack createMaterialForName(String name) {
      if (name.startsWith("WOODEN_")) {
         return new ItemStack(Blocks.planks, 1, 0);
      }
      if (name.startsWith("SANDSTONE_")) {
         return new ItemStack(Blocks.sandstone, 1, 0);
      }
      if (name.startsWith("MOSSY_")) {
         return new ItemStack(Blocks.mossy_cobblestone, 1, 0);
      }
      if (name.startsWith("IRON_")) {
         return new ItemStack(Blocks.iron_block, 1, 0);
      }
      if (name.startsWith("GOLDEN_")) {
         return new ItemStack(Blocks.gold_block, 1, 0);
      }
      if (name.startsWith("DIAMOND_")) {
         return new ItemStack(Blocks.diamond_block, 1, 0);
      }
      if (name.startsWith("EMERALD_")) {
         return new ItemStack(Blocks.emerald_block, 1, 0);
      }
      if (name.startsWith("LAPIS_")) {
         return new ItemStack(Blocks.lapis_block, 1, 0);
      }
      if (name.startsWith("REDSTONE_")) {
         return new ItemStack(Blocks.redstone_block, 1, 0);
      }
      if (name.startsWith("OBSIDIAN_")) {
         return new ItemStack(Blocks.obsidian, 1, 0);
      }
      if (name.startsWith("QUARTZ_")) {
         return new ItemStack(Blocks.quartz_block, 1, 0);
      }
      if (name.startsWith("ICE_")) {
         return new ItemStack(Blocks.ice, 1, 0);
      }
      return new ItemStack(Blocks.stone, 1, 0);
   }

}
