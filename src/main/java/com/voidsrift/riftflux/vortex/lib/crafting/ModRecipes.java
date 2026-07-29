package com.voidsrift.riftflux.vortex.lib.crafting;

import com.voidsrift.riftflux.vortex.block.ModBlocks;
import cpw.mods.fml.common.registry.GameRegistry;
import invmod.common.mod_Invasion;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;

public class ModRecipes {
   public static final void init() {
      CraftingManager.getInstance().getRecipeList().add(new RecipeBackpackDyes());
      if (ModBlocks.voidFlux != null && mod_Invasion.itemRiftFlux != null) {
         GameRegistry.addShapelessRecipe(
                 new ItemStack(ModBlocks.voidFlux),
                 Blocks.obsidian,
                 mod_Invasion.itemRiftFlux
         );
      }
   }
}
