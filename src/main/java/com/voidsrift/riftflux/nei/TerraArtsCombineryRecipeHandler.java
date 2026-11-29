package com.voidsrift.riftflux.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;
import org.lwjgl.opengl.GL11;
import terraWorld.terraArts.API.CombineryRecipe;
import terraWorld.terraArts.API.TAApi;
import terraWorld.terraArts.Client.GUI.GuiCombinery;

/** NEI presentation for Terra Arts Tinker's Table combinations. */
public final class TerraArtsCombineryRecipeHandler extends TemplateRecipeHandler {
    public static final String ID = "terraarts.tinkers_table";
    private static final ResourceLocation EXPERIENCE_ORB_TEXTURE =
            new ResourceLocation("minecraft", "textures/entity/experience_orb.png");
    private static final int RECIPE_WIDTH = 166;
    private static final int RECIPE_HEIGHT = 82;
    private static final int LIVE_GUI_X_CROP = 5;

    public TerraArtsCombineryRecipeHandler() {
        RecipeTransferRectHandler.registerRectsToGuis(
            Collections.<Class<? extends GuiContainer>>singletonList(GuiCombinery.class),
            Arrays.asList(
                // RecipeTransferRectHandler subtracts NEI's default (5,11)
                // offset from the mouse position before testing these rects.
                // Register the live arrow coordinates minus that offset so the
                // final hitboxes land on GuiCombinery's arrows at (56,22) and
                // (98,22), not on the Combine button below them.
                new RecipeTransferRect(new Rectangle(51, 11, 24, 17), ID),
                new RecipeTransferRect(new Rectangle(93, 11, 24, 17), ID)));
    }

    @Override
    public String getRecipeName() {
        return net.minecraft.util.StatCollector.translateToLocal("nei.riftflux.tinkers_table");
    }

    @Override
    public String getRecipeTabName() {
        return net.minecraft.util.StatCollector.translateToLocal("nei.riftflux.tinkers_table");
    }

    @Override
    public String getOverlayIdentifier() {
        return ID;
    }

    @Override
    public String getGuiTexture() {
        return "minecraft:textures/gui/container/dispenser.png";
    }

    @Override
    public Class<? extends GuiContainer> getGuiClass() {
        return GuiCombinery.class;
    }

    @Override
    public List<Class<? extends GuiContainer>> getRecipeTransferRectGuis() {
        // Registered explicitly above with the live GUI's 176px coordinates.
        return null;
    }

    @Override
    public int recipiesPerPage() {
        return 1;
    }

    @Override
    public int getRecipeHeight(int recipe) {
        return RECIPE_HEIGHT;
    }

    @Override
    public void loadTransferRects() {
        // This screen is already the recipe browser. Do not add NEI transfer
        // rectangles here, or hovering the rendered arrows shows a redundant
        // "Recipes" tooltip over the current recipe page.
    }

    @Override
    public void drawBackground(int recipe) {
        applyTableClothTint();
        GuiDraw.changeTexture(getGuiTexture());
        // Crop the 176px live GUI to NEI's centered 166px recipe viewport.
        GuiDraw.drawTexturedModalRect(0, 0, 5, 0, RECIPE_WIDTH, RECIPE_HEIGHT);

        // Match GuiCombinery's masking, arrows, and slot-frame pass.
        GuiDraw.drawTexturedModalRect(55, 16, 6, 6, 28, 54);
        GuiDraw.drawTexturedModalRect(83, 16, 6, 6, 28, 54);
        GuiDraw.changeTexture("minecraft:textures/gui/container/furnace.png");
        GuiDraw.drawTexturedModalRect(51, 22, 176, 14, 24, 17);
        drawMirroredArrow(93, 22);
        GuiDraw.changeTexture(getGuiTexture());
        GuiDraw.drawTexturedModalRect(20, 22, 7, 83, 18, 18);
        GuiDraw.drawTexturedModalRect(130, 22, 7, 83, 18, 18);
        GuiDraw.drawTexturedModalRect(75, 22, 7, 83, 18, 18);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void drawExtras(int recipe) {
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.fontRenderer.drawString(net.minecraft.util.StatCollector.translateToLocal("text.riftflux.tinker_s_table"), 47, 4, 0xFFFFFF);
        if (recipe >= 0 && recipe < arecipes.size()
                && arecipes.get(recipe) instanceof CachedCombineryRecipe) {
            CachedCombineryRecipe cached = (CachedCombineryRecipe) arecipes.get(recipe);
            drawExperienceOrb(minecraft);
            String cost = StatCollector.translateToLocalFormatted(
                    "gui.terraarts.combiner.levels", cached.recipe.recCost);
            int x = GuiCombinery.LEVEL_TEXT_X - LIVE_GUI_X_CROP;
            int color = GuiCombinery.getExperienceTextColor(
                    minecraft.thePlayer == null ? 0.0F : minecraft.thePlayer.ticksExisted);
            minecraft.fontRenderer.drawStringWithShadow(cost, x, GuiCombinery.LEVEL_TEXT_Y, color);
        }
    }

    private static void drawExperienceOrb(Minecraft minecraft) {
        float phase = minecraft.thePlayer == null ? 0.0F : minecraft.thePlayer.ticksExisted / 2.0F;
        float red = (MathHelper.sin(phase) + 1.0F) * 0.5F;
        float blue = (MathHelper.sin(phase + 4.1887903F) + 1.0F) * 0.1F;
        minecraft.getTextureManager().bindTexture(EXPERIENCE_ORB_TEXTURE);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, 1.0F);
        GL11.glScalef(0.25F, 0.25F, 0.25F);
        GL11.glColor3f(red, 1.0F, blue);
        GuiDraw.drawTexturedModalRect(
                (GuiCombinery.EXPERIENCE_ORB_X - LIVE_GUI_X_CROP) * 4,
                GuiCombinery.EXPERIENCE_ORB_Y * 4,
                0, 64, 64, 64);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void applyTableClothTint() {
        int color = GuiCombinery.TABLE_CLOTH_COLOR;
        GL11.glColor4f(
                (color >> 16 & 255) / 255.0F,
                (color >> 8 & 255) / 255.0F,
                (color & 255) / 255.0F,
                1.0F
        );
    }

    private void drawMirroredArrow(int x, int y) {
        final float scale = 1.0F / 256.0F;
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + 17, 0.0D, 200.0F * scale, 31.0F * scale);
        tessellator.addVertexWithUV(x + 24, y + 17, 0.0D, 176.0F * scale, 31.0F * scale);
        tessellator.addVertexWithUV(x + 24, y, 0.0D, 176.0F * scale, 14.0F * scale);
        tessellator.addVertexWithUV(x, y, 0.0D, 200.0F * scale, 14.0F * scale);
        tessellator.draw();
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
        if (ID.equals(outputId)) {
            addAllRecipes();
        } else if ("item".equals(outputId)
                && results != null
                && results.length > 0
                && results[0] instanceof ItemStack) {
            loadCraftingRecipes((ItemStack) results[0]);
        }
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        arecipes.clear();
        if (result == null) {
            return;
        }
        for (CombineryRecipe recipe : TAApi.combineryRecipes) {
            if (OreDictionary.itemMatches(recipe.result, result, false)) {
                arecipes.add(new CachedCombineryRecipe(recipe));
            }
        }
    }

    @Override
    public void loadUsageRecipes(String inputId, Object... ingredients) {
        if ("item".equals(inputId)
                && ingredients != null
                && ingredients.length > 0
                && ingredients[0] instanceof ItemStack) {
            loadUsageRecipes((ItemStack) ingredients[0]);
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        arecipes.clear();
        if (ingredient == null) {
            return;
        }
        for (CombineryRecipe recipe : TAApi.combineryRecipes) {
            if (OreDictionary.itemMatches(recipe.recipeItems[0], ingredient, false)
                    || OreDictionary.itemMatches(recipe.recipeItems[1], ingredient, false)) {
                arecipes.add(new CachedCombineryRecipe(recipe));
            }
        }
    }

    private void addAllRecipes() {
        arecipes.clear();
        for (CombineryRecipe recipe : TAApi.combineryRecipes) {
            arecipes.add(new CachedCombineryRecipe(recipe));
        }
    }

    private final class CachedCombineryRecipe extends CachedRecipe {
        private final CombineryRecipe recipe;
        private final PositionedStack left;
        private final PositionedStack right;
        private final PositionedStack output;

        private CachedCombineryRecipe(CombineryRecipe recipe) {
            this.recipe = recipe;
            left = new PositionedStack(recipe.recipeItems[0], 21, 23);
            right = new PositionedStack(recipe.recipeItems[1], 131, 23);
            output = new PositionedStack(recipe.result, 76, 23);
        }

        @Override
        public List<PositionedStack> getIngredients() {
            List<PositionedStack> ingredients = new ArrayList<PositionedStack>(2);
            ingredients.add(left);
            ingredients.add(right);
            return ingredients;
        }

        @Override
        public PositionedStack getResult() {
            return output;
        }
    }
}
