package com.voidsrift.riftflux.mixin.late.thaumcraft;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.CrucibleRecipe;
import thaumcraft.common.lib.crafting.ThaumcraftCraftingManager;

@Mixin(value = ThaumcraftCraftingManager.class, remap = false)
public abstract class MixinThaumcraftCraftingManager_DisableCrucibleDuplication {
    @Redirect(
            method = "findMatchingCrucibleRecipe",
            at = @At(
                    value = "INVOKE",
                    target = "Lthaumcraft/api/crafting/CrucibleRecipe;matches(Lthaumcraft/api/aspects/AspectList;Lnet/minecraft/item/ItemStack;)Z"
            ),
            remap = false
    )
    private static boolean riftflux$disableMultipleOutputRecipe(
            CrucibleRecipe recipe,
            AspectList aspects,
            ItemStack catalyst
    ) {
        if (ModConfig.thaumcraftDisableCrucibleDuplication) {
            ItemStack output = recipe.getRecipeOutput();
            if (output != null && output.stackSize > 1) {
                return false;
            }
        }
        return recipe.matches(aspects, catalyst);
    }
}
