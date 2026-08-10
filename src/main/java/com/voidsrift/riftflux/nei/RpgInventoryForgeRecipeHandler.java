package com.voidsrift.riftflux.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import org.lwjgl.opengl.GL11;
import rpgInventory.block.te.MoldRecipes;
import rpgInventory.block.te.GuiMF;
import com.voidsrift.riftflux.ModConfig;

public class RpgInventoryForgeRecipeHandler extends TemplateRecipeHandler {
    private static final String ID = "rpginventory.hellforge";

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
    public int recipiesPerPage() {
        return 1;
    }

    @Override
    public void loadTransferRects() {
        transferRects.add(new RecipeTransferRect(new Rectangle(106, 38, 25, 24), ID));
    }

    @Override
    public void drawBackground(int recipe) {
        int color = 0xFF000000 | ModConfig.rpgInventoryHellforgeGuiColor;
        Minecraft minecraft = Minecraft.getMinecraft();
        int pageHeight = new ScaledResolution(
                minecraft, minecraft.displayWidth, minecraft.displayHeight).getScaledHeight();
        GuiDraw.drawRect(0, 0, 166, pageHeight, color);
        GuiDraw.changeTexture(getGuiTexture());
        int tint = ModConfig.rpgInventoryHellforgeGuiColor;
        GL11.glColor4f((float)(tint >> 16 & 255) / 255.0F,
                (float)(tint >> 8 & 255) / 255.0F,
                (float)(tint & 255) / 255.0F, 1.0F);
        GuiDraw.drawTexturedModalRect(0, 0, 5, 0, 166, 84);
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
