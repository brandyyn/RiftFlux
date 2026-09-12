package com.voidsrift.riftflux.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import org.lwjgl.opengl.GL11;
import com.voidsrift.riftflux.ModConfig;
import rpgInventory.block.te.MoldRecipes;
import rpgInventory.block.te.GuiMF;

public class RpgInventoryForgeRecipeHandler extends TemplateRecipeHandler {
    private static final String ID = "rpginventory.hellforge";

    public RpgInventoryForgeRecipeHandler() {
        super();
        // The live GuiMF receives NEI's default (5,11) coordinate offset.
        // Keep its hitbox separate from the recipe-page coordinates so the
        // tooltip lands on the rendered arrow in both screens.
        RecipeTransferRectHandler.registerRectsToGuis(
                Collections.<Class<? extends GuiContainer>>singletonList(GuiMF.class),
                Collections.<RecipeTransferRect>singletonList(
                        new RecipeTransferRect(new Rectangle(109, 31, 20, 13), ID)));
    }

    @Override
    public String getRecipeName() {
        return "Hellforge";
    }

    @Override
    public String getRecipeTabName() {
        return "Hellforge";
    }

    @Override
    public String getOverlayIdentifier() {
        return ID;
    }

    @Override
    public String getGuiTexture() {
        return "rpginventorymod:textures/gui/Forge.png";
    }

    @Override
    public Class<? extends GuiContainer> getGuiClass() {
        return GuiMF.class;
    }

    @Override
    public List<Class<? extends GuiContainer>> getRecipeTransferRectGuis() {
        // Registered explicitly in the constructor with GuiMF's offset-aware
        // coordinates; transferRects remains dedicated to the NEI recipe page.
        return null;
    }

    @Override
    public int recipiesPerPage() {
        return 1;
    }

    @Override
    public void loadTransferRects() {
        // The transfer target covers the rendered arrow shaft and head, not
        // the animated cable strip or the output slot.  These are handler-
        // local NEI coordinates; the top is one pixel above the glyph.
        transferRects.add(new RecipeTransferRect(new Rectangle(109, 42, 20, 13), ID));
    }

    @Override
    public void drawBackground(int recipe) {
        GuiDraw.changeTexture(getGuiTexture());
        int tint = ModConfig.rpgInventoryHellforgeGuiColor;
        GL11.glColor4f((float)(tint >> 16 & 255) / 255.0F,
                (float)(tint >> 8 & 255) / 255.0F,
                (float)(tint & 255) / 255.0F, 1.0F);
        // Match the original NEI recipe viewport: crop the 5px texture border
        // and keep the full 100px preview area inside the handler bounds.
        GuiDraw.drawTexturedModalRect(0, 0, 5, 0, 166, 100);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void drawExtras(int recipe) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        drawProgressBar(28, 58, 176, 0, 45, 33, 100, 1);
        drawProgressBar(73, 43, 176, 33, 60, 15, 800, 0);
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
        if (ID.equals(outputId)) {
            addAll();
        } else if ("item".equals(outputId) && results != null && results.length > 0
                && results[0] instanceof ItemStack) {
            loadCraftingRecipes((ItemStack)results[0]);
        }
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        if (result == null) return;
        for (MoldRecipes.Recipe recipe : MoldRecipes.getRecipes()) {
            if (matches(recipe.getOutput(), result)) {
                arecipes.add(new CachedForgeRecipe(recipe));
            }
        }
    }

    @Override
    public void loadUsageRecipes(String inputId, Object... ingredients) {
        if ("item".equals(inputId) && ingredients != null && ingredients.length > 0
                && ingredients[0] instanceof ItemStack) {
            loadUsageRecipes((ItemStack)ingredients[0]);
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        if (ingredient == null) return;
        for (MoldRecipes.Recipe recipe : MoldRecipes.getRecipes()) {
            if (matches(recipe.getMold(), ingredient)
                    || matches(recipe.getIngredient(), ingredient)
                    || matches(recipe.getCatalyst(), ingredient)
                    || ingredient.getItem() == Items.coal) {
                arecipes.add(new CachedForgeRecipe(recipe));
            }
        }
    }

    private void addAll() {
        for (MoldRecipes.Recipe recipe : MoldRecipes.getRecipes()) {
            arecipes.add(new CachedForgeRecipe(recipe));
        }
    }

    private static boolean matches(ItemStack expected, ItemStack actual) {
        return expected.getItem() == actual.getItem()
                && (expected.getItemDamage() == actual.getItemDamage()
                        || expected.getItemDamage() == OreDictionary.WILDCARD_VALUE
                        || actual.getItemDamage() == OreDictionary.WILDCARD_VALUE);
    }

    private final class CachedForgeRecipe extends CachedRecipe {
        private final List<PositionedStack> inputs = new ArrayList<PositionedStack>(4);
        private final PositionedStack output;

        private CachedForgeRecipe(MoldRecipes.Recipe recipe) {
            // Exact MoldContainer slot coordinates, shifted five pixels with the cropped GUI.
            inputs.add(new PositionedStack(new ItemStack(Items.coal), 43, 72));
            inputs.add(new PositionedStack(recipe.getCatalyst(), 43, 32));
            inputs.add(new PositionedStack(recipe.getMold(), 91, 51));
            inputs.add(new PositionedStack(recipe.getIngredient(), 91, 32));
            output = new PositionedStack(recipe.getOutput(), 131, 40);
        }

        @Override
        public List<PositionedStack> getIngredients() {
            return inputs;
        }

        @Override
        public PositionedStack getResult() {
            return output;
        }
    }
}
