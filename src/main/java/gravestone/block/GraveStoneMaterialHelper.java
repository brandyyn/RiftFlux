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
import net.minecraft.util.IIcon;

/** Material capture and validation for model-shaped graves. */
public final class GraveStoneMaterialHelper {
   public static final String MATERIAL_TAG = "GraveMaterial";
   private static final ItemStack[] DEFAULT_GRAVE_MATERIALS = createGraveMaterials();
   private static final ItemStack[] DEFAULT_MEMORIAL_MATERIALS = createMemorialMaterials();
   private static final int[][] GRAVE_SHAPE_VARIANTS = createShapeVariants(EnumGraves.values());
   private static final int[][] MEMORIAL_SHAPE_VARIANTS = createShapeVariants(EnumMemorials.values());

   private GraveStoneMaterialHelper() {
   }

   public static boolean isOrdinaryBlockMaterial(ItemStack stack) {
      if (stack == null || !(stack.getItem() instanceof ItemBlock)) {
         return false;
      }
      Block block = Block.getBlockFromItem(stack.getItem());
      try {
         if (block == null
                 || block == Blocks.air
                 || block == GSBlock.graveStone
                 || block == GSBlock.memorial
                 || block.getRenderType() != 0
                 || block instanceof BlockContainer) {
            return false;
         }

         // ItemBlock metadata is not always the same as the block metadata.
         // In particular, wildcard and multi-variant items can pass values
         // that a third-party block does not expect. Normalize it before
         // asking the optional tile-entity hook; malformed third-party hooks
         // are rejected as material instead of taking down recipe
         // matching/rendering.
         int blockMetadata = ((ItemBlock)stack.getItem()).getMetadata(stack.getItemDamage());
         return !block.hasTileEntity(blockMetadata);
      } catch (RuntimeException ignored) {
         return false;
      }
   }

   /**
    * Returns the icon registered by the material item.  Calling the item API
    * preserves custom ItemBlock metadata handling; calling Block#getIcon
    * directly bypasses that and crashes on a number of modded blocks.
    */
   public static IIcon getMaterialIcon(ItemStack stack) {
      if (!isOrdinaryBlockMaterial(stack)) {
         return null;
      }
      ItemBlock itemBlock = (ItemBlock)stack.getItem();
      int itemDamage = stack.getItemDamage();
      try {
         IIcon icon = itemBlock.getIconFromDamage(itemDamage);
         if (isUsableIcon(icon)) {
            return icon;
         }
      } catch (RuntimeException ignored) {
         // Try the normalized block metadata below.  Some ItemBlocks expose
         // only their placement metadata through the icon hook.
      }
      try {
         int blockMetadata = itemBlock.getMetadata(itemDamage);
         return blockMetadata == itemDamage ? null : usableIcon(itemBlock.getIconFromDamage(blockMetadata));
      } catch (RuntimeException ignored) {
         // A broken third-party icon implementation must not crash a grave
         // renderer.  The caller will use the shape's normal texture instead.
         return null;
      }
   }

   private static IIcon usableIcon(IIcon icon) {
      return isUsableIcon(icon) ? icon : null;
   }

   private static boolean isUsableIcon(IIcon icon) {
      if (icon == null) {
         return false;
      }
      try {
         // TextureMap's missingno sprite is a valid IIcon object but would
         // turn into a purple checkerboard grave texture.
         return !"missingno".equals(icon.getIconName());
      } catch (RuntimeException ignored) {
         return false;
      }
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
      for (int candidate : GRAVE_SHAPE_VARIANTS[shape.ordinal()]) {
         if (sameMaterial(material, DEFAULT_GRAVE_MATERIALS[candidate])) {
            return EnumGraves.getByID(candidate);
         }
      }
      return shape;
   }

   public static EnumMemorials getBuiltInMemorialType(EnumMemorials shape, ItemStack material) {
      if (shape == null || material == null) {
         return shape;
      }
      for (int candidate : MEMORIAL_SHAPE_VARIANTS[shape.ordinal()]) {
         if (sameMaterial(material, DEFAULT_MEMORIAL_MATERIALS[candidate])) {
            return EnumMemorials.getByID(candidate);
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

   private static int[][] createShapeVariants(Enum<?>[] types) {
      String[] shapes = new String[types.length];
      int[][] variants = new int[types.length][];
      for (int i = 0; i < types.length; ++i) {
         shapes[i] = stripMaterialPrefix(types[i].name());
      }
      for (int i = 0; i < types.length; ++i) {
         for (int previous = 0; previous < i; ++previous) {
            if (shapes[i].equals(shapes[previous])) {
               variants[i] = variants[previous];
               break;
            }
         }
         if (variants[i] != null) continue;
         int count = 0;
         for (String shape : shapes) {
            if (shapes[i].equals(shape)) ++count;
         }
         int[] candidates = new int[count];
         int next = 0;
         // Preserve enum order so ambiguous materials choose the same variant.
         for (int candidate = 0; candidate < types.length; ++candidate) {
            if (shapes[i].equals(shapes[candidate])) candidates[next++] = candidate;
         }
         variants[i] = candidates;
      }
      return variants;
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
