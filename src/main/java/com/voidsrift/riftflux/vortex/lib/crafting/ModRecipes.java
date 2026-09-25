package com.voidsrift.riftflux.vortex.lib.crafting;

import com.voidsrift.riftflux.vortex.block.ModBlocks;
import com.voidsrift.riftflux.vortex.item.ModItems;
import cpw.mods.fml.common.registry.GameRegistry;
import invmod.common.mod_Invasion;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.nmccoy.legendgear.LegendGear2;
import net.nmccoy.legendgear.legacy.LegendGear;

public class ModRecipes {
   private static boolean starmetalRecipesInitialized;

   public static final void init() {
      CraftingManager.getInstance().getRecipeList().add(new RecipeCarrierDyes());
      if (ModBlocks.voidFlux != null && mod_Invasion.itemRiftFlux != null) {
         GameRegistry.addShapelessRecipe(
                 new ItemStack(ModBlocks.voidFlux),
                 Blocks.obsidian,
                 mod_Invasion.itemRiftFlux
         );
      }
   }

   public static final void postInit() {
      if (starmetalRecipesInitialized) {
         return;
      }
      starmetalRecipesInitialized = true;
      if (ModItems.starmetalIngot == null
              || LegendGear2.starDust == null
              || LegendGear.itemMagicPowder == null) {
         return;
      }

      ItemStack metal = new ItemStack(ModItems.starmetalIngot);
      ItemStack powder = new ItemStack(LegendGear.itemMagicPowder);
      ItemStack handle = new ItemStack(LegendGear2.starDust, 1, 4);
      GameRegistry.addRecipe(
              new ItemStack(ModItems.starmetalSword),
              "M", "M", "H",
              Character.valueOf('M'), metal,
              Character.valueOf('H'), handle
      );
      GameRegistry.addRecipe(
              new ItemStack(ModItems.starmetalShovel),
              "M", "P", "H",
              Character.valueOf('M'), metal,
              Character.valueOf('P'), powder,
              Character.valueOf('H'), handle
      );
      GameRegistry.addRecipe(
              new ItemStack(ModItems.starmetalPickaxe),
              "MMM", " P ", " H ",
              Character.valueOf('M'), metal,
              Character.valueOf('P'), powder,
              Character.valueOf('H'), handle
      );
      GameRegistry.addRecipe(
              new ItemStack(ModItems.starmetalAxe),
              "MM ", "MP ", " H ",
              Character.valueOf('M'), metal,
              Character.valueOf('P'), powder,
              Character.valueOf('H'), handle
      );
      GameRegistry.addRecipe(
              new ItemStack(ModItems.starmetalHoe),
              "MM ", " P ", " H ",
              Character.valueOf('M'), metal,
              Character.valueOf('P'), powder,
              Character.valueOf('H'), handle
      );
   }
}
