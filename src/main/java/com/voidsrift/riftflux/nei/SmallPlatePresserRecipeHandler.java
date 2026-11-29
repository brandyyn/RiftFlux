package com.voidsrift.riftflux.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.pistonpress.SmallPlatePresserLogic;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import org.lwjgl.opengl.GL11;

/** NEI presentation for the optional piston small plate presser. */
public class SmallPlatePresserRecipeHandler extends TemplateRecipeHandler {
    public static final String ID = "riftflux.piston.small_plate_presser";
    private static final int RECIPE_HEIGHT = 65;
    private List<SmallPlatePresserLogic.PressRecipe> displayedRecipes = Collections.emptyList();
    private boolean recipesLoaded;

    @Override
    public String getRecipeName() {
        return net.minecraft.util.StatCollector.translateToLocal("nei.riftflux.small_plate_presser");
    }

    @Override
    public String getRecipeTabName() {
        return net.minecraft.util.StatCollector.translateToLocal("nei.riftflux.small_plate_presser");
    }

    @Override
    public String getOverlayIdentifier() {
        return ID;
    }

    @Override
    public String getGuiTexture() {
        return "riftflux:textures/gui/blankgui.png";
    }

    @Override
    public int recipiesPerPage() {
        return 1;
    }

    @Override
    public int getRecipeHeight(int recipe) {
        int recipeCount = recipesLoaded
                ? displayedRecipes.size()
                : SmallPlatePresserLogic.getRecipes().size();
        return Math.max(RECIPE_HEIGHT, recipeCount * RECIPE_HEIGHT);
    }

    @Override
    public void loadTransferRects() {
        transferRects.add(new RecipeTransferRect(
                new Rectangle(63, 20, 61, Math.max(20, getRecipeHeight(0) - 20)), ID));
    }

    @Override
    public void drawBackground(int recipe) {
        int height = getRecipeHeight(recipe);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GuiDraw.drawRect(0, 0, 166, height, 0xFFC6C6C6);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void drawExtras(int recipe) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(0.35F, 0.35F, 0.35F, 1.0F);
        GL11.glLineWidth(2.0F);
        for (int row = 0; row < displayedRecipes.size(); row++) {
            int y = 29 + row * RECIPE_HEIGHT;
            GL11.glBegin(GL11.GL_LINES);
            GL11.glVertex2f(63.0F, y);
            GL11.glVertex2f(116.0F, y);
            GL11.glVertex2f(107.0F, y - 6.0F);
            GL11.glVertex2f(116.0F, y);
            GL11.glVertex2f(107.0F, y + 6.0F);
            GL11.glVertex2f(116.0F, y);
            GL11.glEnd();
        }
        GL11.glLineWidth(1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
        if (ID.equals(outputId)) {
            addAllRecipes();
        } else if ("item".equals(outputId)
                && results != null
                && results.length > 0
                && results[0] instanceof ItemStack) {
            loadCraftingRecipes((ItemStack)results[0]);
        }
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        if (!ModConfig.enableSmallPlatePresser || result == null || result.getItem() == null) {
            setRecipes(Collections.<SmallPlatePresserLogic.PressRecipe>emptyList());
            return;
        }

        List<SmallPlatePresserLogic.PressRecipe> matchingRecipes =
                new ArrayList<SmallPlatePresserLogic.PressRecipe>();
        for (SmallPlatePresserLogic.PressRecipe recipe : SmallPlatePresserLogic.getRecipes()) {
            if (OreDictionary.itemMatches(recipe.createOutput(), result, false)) {
                matchingRecipes.add(recipe);
            }
        }
        setRecipes(matchingRecipes);
    }

    @Override
    public void loadUsageRecipes(String inputId, Object... ingredients) {
        if ("item".equals(inputId)
                && ingredients != null
                && ingredients.length > 0
                && ingredients[0] instanceof ItemStack) {
            loadUsageRecipes((ItemStack)ingredients[0]);
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        if (ingredient == null
                || ingredient.getItem() != Item.getItemFromBlock(Blocks.piston)) {
            return;
        }
        addAllRecipes();
    }

    private void addAllRecipes() {
        if (!ModConfig.enableSmallPlatePresser) {
            setRecipes(Collections.<SmallPlatePresserLogic.PressRecipe>emptyList());
            return;
        }
        setRecipes(SmallPlatePresserLogic.getRecipes());
    }

    private void setRecipes(List<SmallPlatePresserLogic.PressRecipe> recipes) {
        arecipes.clear();
        recipesLoaded = true;
        displayedRecipes = recipes.isEmpty()
                ? Collections.<SmallPlatePresserLogic.PressRecipe>emptyList()
                : new ArrayList<SmallPlatePresserLogic.PressRecipe>(recipes);
        if (!displayedRecipes.isEmpty()) {
            arecipes.add(new CachedPresserRecipe(displayedRecipes));
        }
    }

    private final class CachedPresserRecipe extends CachedRecipe {
        private final List<PositionedStack> inputs;
        private final List<PositionedStack> outputs;

        private CachedPresserRecipe(List<SmallPlatePresserLogic.PressRecipe> recipes) {
            inputs = new ArrayList<PositionedStack>(recipes.size() * 2);
            outputs = new ArrayList<PositionedStack>(recipes.size());
            for (int row = 0; row < recipes.size(); row++) {
                SmallPlatePresserLogic.PressRecipe recipe = recipes.get(row);
                int y = row * RECIPE_HEIGHT;
                inputs.add(new PositionedStack(new ItemStack(Blocks.piston, 1, 0), 29, y + 2));
                inputs.add(new PositionedStack(recipe.getInputStacks(), 29, y + 21));
                inputs.add(new PositionedStack(recipe.getPressingBlock().getDisplayStack(), 29, y + 39));
                outputs.add(new PositionedStack(recipe.createOutput(), 127, y + 21));
            }
        }

        @Override
        public List<PositionedStack> getIngredients() {
            return inputs;
        }

        @Override
        public PositionedStack getResult() {
            return null;
        }

        @Override
        public List<PositionedStack> getOtherStacks() {
            return outputs;
        }
    }
}
