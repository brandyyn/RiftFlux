package com.voidsrift.riftflux.nei;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import com.voidsrift.riftflux.fairylights.FairyLights;
import com.voidsrift.riftflux.fairylights.FairyLightsContent;
import com.voidsrift.riftflux.fairylights.item.LightVariant;
import com.voidsrift.riftflux.fairylights.item.crafting.RecipeDyeColorNBT;
import com.voidsrift.riftflux.fairylights.proxy.CommonProxy;
import com.voidsrift.riftflux.fairylights.util.DyeOreDictHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/**
 * NEI crafting and usage recipe handler for all dynamic Fairy Lights recipes:
 * <ul>
 *   <li>All 16 {@link LightVariant} lights (with synchronized dye color &rarr; NBT color preview)</li>
 *   <li>Tinsel Garland (with synchronized dye color &rarr; NBT color preview)</li>
 *   <li>Fairy Lights strings: hanging, uncurved (tight), twinkling, and pattern rewriting</li>
 * </ul>
 * Vine Garland is a standard {@code ShapedOreRecipe} and is already shown by NEI's built-in shaped handler.
 */
public class FairyLightsRecipeHandler extends TemplateRecipeHandler {
    private static final int SLOT_X = 25;
    private static final int SLOT_Y = 6;
    private static final int SLOT_STEP = 18;
    private static final int RESULT_X = 119;
    private static final int RESULT_Y = 24;

    @Override
    public String getRecipeName() {
        return StatCollector.translateToLocal("nei.riftflux.fairy_lights");
    }

    @Override
    public String getOverlayIdentifier() {
        return "crafting";
    }

    @Override
    public String getGuiTexture() {
        return "textures/gui/container/crafting_table.png";
    }

    @Override
    public Class<? extends GuiContainer> getGuiClass() {
        return GuiCrafting.class;
    }

    @Override
    public void loadTransferRects() {
        transferRects.add(new RecipeTransferRect(new Rectangle(84, 23, 24, 18), "crafting"));
    }

    @Override
    public int recipiesPerPage() {
        return 2;
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
        if (!FairyLightsContent.isActive() || outputId == null) {
            return;
        }
        if ("item".equals(outputId)) {
            if (results != null && results.length > 0 && results[0] instanceof ItemStack) {
                loadCraftingRecipes((ItemStack) results[0]);
            }
            return;
        }
        if (!"crafting".equals(outputId)) {
            return;
        }
        List<RecipeDyeColorNBT> dyeRecipes = CommonProxy.getRegisteredDyeRecipes();
        for (int i = 0; i < dyeRecipes.size(); i++) {
            CachedDyeColorRecipe cached = buildDyeRecipe(dyeRecipes.get(i), -1);
            if (cached != null) {
                arecipes.add(cached);
            }
        }
        addAllStringRecipes(null);
    }

    @Override
    public void loadCraftingRecipes(ItemStack result) {
        if (!FairyLightsContent.isActive() || result == null || result.getItem() == null) {
            return;
        }
        Item item = result.getItem();
        if (item == FairyLights.fairyLights) {
            ItemStack previewLight = extractPreviewLightFromString(result);
            addAllStringRecipes(previewLight);
            return;
        }

        int lockedColor = -1;
        if (result.hasTagCompound() && result.getTagCompound().hasKey("color", 99)) {
            lockedColor = result.getTagCompound().getInteger("color") & 15;
        }

        List<RecipeDyeColorNBT> dyeRecipes = CommonProxy.getRegisteredDyeRecipes();
        for (int i = 0; i < dyeRecipes.size(); i++) {
            RecipeDyeColorNBT recipe = dyeRecipes.get(i);
            ItemStack base = recipe.getBaseOutput();
            if (base == null || base.getItem() != item) {
                continue;
            }
            if (item == FairyLights.light && base.getItemDamage() != result.getItemDamage()) {
                continue;
            }
            int colorToShow = recipe.hasGenericDyeSlot() ? lockedColor : recipe.getDefaultColor();
            CachedDyeColorRecipe cached = buildDyeRecipe(recipe, colorToShow);
            if (cached != null) {
                arecipes.add(cached);
            }
        }
    }

    @Override
    public void loadUsageRecipes(String inputId, Object... ingredients) {
        if (!FairyLightsContent.isActive() || inputId == null) {
            return;
        }
        if ("item".equals(inputId) && ingredients != null && ingredients.length > 0 && ingredients[0] instanceof ItemStack) {
            loadUsageRecipes((ItemStack) ingredients[0]);
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        if (!FairyLightsContent.isActive() || ingredient == null || ingredient.getItem() == null) {
            return;
        }
        int dyeMeta = DyeOreDictHelper.getDyeMetadata(ingredient);
        List<RecipeDyeColorNBT> dyeRecipes = CommonProxy.getRegisteredDyeRecipes();
        for (int i = 0; i < dyeRecipes.size(); i++) {
            RecipeDyeColorNBT recipe = dyeRecipes.get(i);
            int colorLock = -1;
            boolean matches = false;
            Object[] items = recipe.getRecipeItems();
            for (int slot = 0; slot < items.length; slot++) {
                if (recipe.isGenericDyeSlot(slot)) {
                    if (dyeMeta >= 0) {
                        matches = true;
                        colorLock = dyeMeta;
                        break;
                    }
                } else if (matchesRecipeSlot(items[slot], ingredient)) {
                    matches = true;
                    break;
                }
            }
            if (matches) {
                CachedDyeColorRecipe cached = buildDyeRecipe(recipe, recipe.hasGenericDyeSlot() ? colorLock : recipe.getDefaultColor());
                if (cached != null) {
                    arecipes.add(cached);
                }
            }
        }

        // Fairy Lights string usages
        Item item = ingredient.getItem();
        if (item == FairyLights.light) {
            ItemStack lockedLight = ensureColoredLight(ingredient);
            addAllStringRecipes(lockedLight);
            return;
        }
        if (item == FairyLights.fairyLights) {
            ItemStack previewLight = extractPreviewLightFromString(ingredient);
            arecipes.add(buildRewriteStringRecipe(previewLight, false));
            arecipes.add(buildRewriteStringRecipe(previewLight, true));
            return;
        }
        if (item == Items.glowstone_dust) {
            arecipes.add(buildStandardStringRecipe(false, true, null));
            arecipes.add(buildStandardStringRecipe(true, true, null));
            arecipes.add(buildRewriteStringRecipe(null, true));
            return;
        }
        if (item == Items.string) {
            arecipes.add(buildStandardStringRecipe(false, false, null));
            arecipes.add(buildStandardStringRecipe(false, true, null));
            return;
        }
        if (matchesOre("stickWood", ingredient)) {
            arecipes.add(buildStandardStringRecipe(true, false, null));
            arecipes.add(buildStandardStringRecipe(true, true, null));
            return;
        }
        if (matchesOre("ingotIron", ingredient)) {
            arecipes.add(buildStandardStringRecipe(false, false, null));
            arecipes.add(buildStandardStringRecipe(true, false, null));
            arecipes.add(buildStandardStringRecipe(false, true, null));
            arecipes.add(buildStandardStringRecipe(true, true, null));
        }
    }

    @Override
    public void drawExtras(int recipe) {
        if (recipe < 0 || recipe >= arecipes.size()) {
            return;
        }
        CachedRecipe cached = arecipes.get(recipe);
        if (cached instanceof CachedFairyLightsStringRecipe) {
            String subtitle = ((CachedFairyLightsStringRecipe) cached).subtitle;
            if (subtitle != null && !subtitle.isEmpty()) {
                Minecraft.getMinecraft().fontRenderer.drawString(subtitle, 6, 56, 0x404040, false);
            }
        }
    }

    private void addAllStringRecipes(ItemStack lockedLight) {
        arecipes.add(buildStandardStringRecipe(false, false, lockedLight));
        arecipes.add(buildStandardStringRecipe(true, false, lockedLight));
        arecipes.add(buildStandardStringRecipe(false, true, lockedLight));
        arecipes.add(buildStandardStringRecipe(true, true, lockedLight));
        arecipes.add(buildRewriteStringRecipe(lockedLight, false));
    }

    private CachedDyeColorRecipe buildDyeRecipe(RecipeDyeColorNBT recipe, int lockedColor) {
        int width = recipe.getRecipeWidth();
        int height = recipe.getRecipeHeight();
        Object[] items = recipe.getRecipeItems();
        List<PositionedStack> staticIngredients = new ArrayList<PositionedStack>(items.length);
        List<PositionedStack> dyeSlots = new ArrayList<PositionedStack>(1);
        List<ItemStack>[] perColorDyes = null;

        boolean cycleColors = recipe.hasGenericDyeSlot() && lockedColor < 0;
        if (cycleColors) {
            @SuppressWarnings("unchecked")
            List<ItemStack>[] dyeLists = new List[16];
            for (int c = 0; c < 16; c++) {
                dyeLists[c] = getValidDyeStacks(c);
            }
            perColorDyes = dyeLists;
        }

        for (int idx = 0; idx < items.length; idx++) {
            Object entry = items[idx];
            if (entry == null) {
                continue;
            }
            int col = idx % width;
            int row = idx / width;
            int px = SLOT_X + col * SLOT_STEP;
            int py = SLOT_Y + row * SLOT_STEP;

            if (recipe.isGenericDyeSlot(idx)) {
                if (cycleColors) {
                    ItemStack[] previewDyes = new ItemStack[16];
                    for (int c = 0; c < 16; c++) {
                        previewDyes[c] = perColorDyes[c].get(0);
                    }
                    PositionedStack ps = new PositionedStack(previewDyes, px, py, false);
                    dyeSlots.add(ps);
                } else {
                    List<ItemStack> lockedDyes = getValidDyeStacks(lockedColor);
                    staticIngredients.add(new PositionedStack(lockedDyes, px, py, true));
                }
            } else {
                PositionedStack ps = toPositionedStack(entry, px, py);
                if (ps == null) {
                    return null;
                }
                staticIngredients.add(ps);
            }
        }

        if (cycleColors) {
            ItemStack[] outputs = new ItemStack[16];
            for (int c = 0; c < 16; c++) {
                outputs[c] = withColor(recipe.getBaseOutput(), c);
            }
            return new CachedDyeColorRecipe(staticIngredients, dyeSlots, new PositionedStack(outputs, RESULT_X, RESULT_Y, false), true);
        }

        int finalColor = lockedColor >= 0 ? lockedColor : recipe.getDefaultColor();
        ItemStack output = withColor(recipe.getBaseOutput(), finalColor);
        return new CachedDyeColorRecipe(staticIngredients, dyeSlots, new PositionedStack(output, RESULT_X, RESULT_Y, false), false);
    }

    private CachedFairyLightsStringRecipe buildStandardStringRecipe(boolean tight, boolean twinkle, ItemStack lockedLight) {
        List<PositionedStack> staticIngredients = new ArrayList<PositionedStack>(4);
        List<ItemStack> irons = nonEmptyOrFallback(OreDictionary.getOres("ingotIron"), new ItemStack(Items.iron_ingot));
        staticIngredients.add(new PositionedStack(irons, SLOT_X, SLOT_Y, true));
        if (tight) {
            List<ItemStack> sticks = nonEmptyOrFallback(OreDictionary.getOres("stickWood"), new ItemStack(Items.stick));
            staticIngredients.add(new PositionedStack(sticks, SLOT_X + SLOT_STEP, SLOT_Y, true));
        } else {
            staticIngredients.add(new PositionedStack(new ItemStack(Items.string), SLOT_X + SLOT_STEP, SLOT_Y, false));
        }
        staticIngredients.add(new PositionedStack(irons, SLOT_X + 2 * SLOT_STEP, SLOT_Y, true));

        if (twinkle) {
            staticIngredients.add(new PositionedStack(new ItemStack(Items.glowstone_dust), SLOT_X + SLOT_STEP, SLOT_Y + SLOT_STEP, false));
        }

        ItemStack[] lightChoices = buildLightChoices(lockedLight);
        ItemStack[] outputs = new ItemStack[lightChoices.length];
        for (int i = 0; i < lightChoices.length; i++) {
            outputs[i] = buildFairyLightStringStack(2, tight, twinkle, lightChoices[i]);
        }
        PositionedStack lightSlot = new PositionedStack(lightChoices, SLOT_X, SLOT_Y + SLOT_STEP, false);
        PositionedStack resultSlot = new PositionedStack(outputs, RESULT_X, RESULT_Y, false);

        String subtitleKey = (tight && twinkle)
                ? "nei.riftflux.fairy_lights.tight_twinkle"
                : (twinkle
                        ? "nei.riftflux.fairy_lights.twinkle"
                        : (tight ? "nei.riftflux.fairy_lights.tight" : "nei.riftflux.fairy_lights.hanging"));
        return new CachedFairyLightsStringRecipe(
                staticIngredients,
                lightSlot,
                resultSlot,
                StatCollector.translateToLocal(subtitleKey));
    }

    private CachedFairyLightsStringRecipe buildRewriteStringRecipe(ItemStack lockedLight, boolean twinkle) {
        List<PositionedStack> staticIngredients = new ArrayList<PositionedStack>(2);
        ItemStack baseString = buildFairyLightStringStack(1, false, false, withColor(new ItemStack(FairyLights.light, 1, 0), 11));
        staticIngredients.add(new PositionedStack(baseString, SLOT_X, SLOT_Y, false));
        if (twinkle) {
            staticIngredients.add(new PositionedStack(new ItemStack(Items.glowstone_dust), SLOT_X + 2 * SLOT_STEP, SLOT_Y, false));
        }

        ItemStack[] lightChoices = buildLightChoices(lockedLight);
        ItemStack[] outputs = new ItemStack[lightChoices.length];
        for (int i = 0; i < lightChoices.length; i++) {
            outputs[i] = buildFairyLightStringStack(1, false, twinkle, lightChoices[i]);
        }
        PositionedStack lightSlot = new PositionedStack(lightChoices, SLOT_X + SLOT_STEP, SLOT_Y, false);
        PositionedStack resultSlot = new PositionedStack(outputs, RESULT_X, RESULT_Y, false);

        String subtitleKey = twinkle ? "nei.riftflux.fairy_lights.twinkle" : "nei.riftflux.fairy_lights.rewrite";
        return new CachedFairyLightsStringRecipe(
                staticIngredients,
                lightSlot,
                resultSlot,
                StatCollector.translateToLocal(subtitleKey));
    }

    private static ItemStack[] buildLightChoices(ItemStack lockedLight) {
        if (lockedLight != null) {
            return new ItemStack[] { ensureColoredLight(lockedLight) };
        }
        // Representative cycle through all 16 light variants with varied colors so the preview cycles cleanly.
        LightVariant[] variants = LightVariant.all();
        ItemStack[] choices = new ItemStack[variants.length];
        for (int i = 0; i < variants.length; i++) {
            int color = (i == LightVariant.LUXO_BALL.ordinal()) ? 11 : ((i * 5 + 11) & 15);
            choices[i] = withColor(new ItemStack(FairyLights.light, 1, i), color);
        }
        return choices;
    }

    private static ItemStack ensureColoredLight(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.stackSize = 1;
        if (!copy.hasTagCompound() || !copy.getTagCompound().hasKey("color", 3)) {
            copy.setTagInfo("color", new NBTTagInt(11));
        }
        return copy;
    }

    private static ItemStack extractPreviewLightFromString(ItemStack stringStack) {
        if (stringStack == null || !stringStack.hasTagCompound()) {
            return null;
        }
        NBTTagCompound tag = stringStack.getTagCompound();
        if (!tag.hasKey("pattern", 9)) {
            return null;
        }
        NBTTagList list = tag.getTagList("pattern", 10);
        if (list.tagCount() <= 0) {
            return null;
        }
        NBTTagCompound first = list.getCompoundTagAt(0);
        int variant = first.getInteger("light");
        int color = first.getByte("color") & 15;
        return withColor(new ItemStack(FairyLights.light, 1, variant), color);
    }

    private static ItemStack buildFairyLightStringStack(int count, boolean tight, boolean twinkle, ItemStack lightStack) {
        ItemStack out = new ItemStack(FairyLights.fairyLights, count);
        NBTTagCompound tag = new NBTTagCompound();
        NBTTagList pattern = new NBTTagList();
        NBTTagCompound entry = new NBTTagCompound();
        entry.setInteger("light", lightStack.getItemDamage());
        int color = lightStack.hasTagCompound() ? (lightStack.getTagCompound().getInteger("color") & 15) : 11;
        entry.setByte("color", (byte) color);
        pattern.appendTag(entry);
        tag.setTag("pattern", pattern);
        tag.setBoolean("twinkle", twinkle);
        tag.setBoolean("tight", tight);
        out.setTagCompound(tag);
        return out;
    }

    private static ItemStack withColor(ItemStack base, int color) {
        ItemStack out = base.copy();
        out.setTagInfo("color", new NBTTagInt(color & 15));
        return out;
    }

    private static List<ItemStack> getValidDyeStacks(int dyeDamage) {
        List<ItemStack> ores = DyeOreDictHelper.getOresForDye(dyeDamage);
        if (ores != null && !ores.isEmpty()) {
            return ores;
        }
        List<ItemStack> fallback = new ArrayList<ItemStack>(1);
        fallback.add(new ItemStack(Items.dye, 1, dyeDamage & 15));
        return fallback;
    }

    private static List<ItemStack> nonEmptyOrFallback(List<ItemStack> ores, ItemStack fallback) {
        if (ores != null && !ores.isEmpty()) {
            return ores;
        }
        List<ItemStack> list = new ArrayList<ItemStack>(1);
        list.add(fallback);
        return list;
    }

    @SuppressWarnings("unchecked")
    private static PositionedStack toPositionedStack(Object entry, int x, int y) {
        if (entry instanceof ItemStack) {
            return new PositionedStack(((ItemStack) entry).copy(), x, y, true);
        }
        if (entry instanceof List) {
            List<ItemStack> list = (List<ItemStack>) entry;
            if (list.isEmpty()) {
                return null;
            }
            return new PositionedStack(list, x, y, true);
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static boolean matchesRecipeSlot(Object entry, ItemStack candidate) {
        if (entry instanceof ItemStack) {
            return NEIServerUtils.areStacksSameTypeCrafting((ItemStack) entry, candidate);
        }
        if (entry instanceof List) {
            List<ItemStack> list = (List<ItemStack>) entry;
            for (int i = 0; i < list.size(); i++) {
                if (NEIServerUtils.areStacksSameTypeCrafting(list.get(i), candidate)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean matchesOre(String oreName, ItemStack candidate) {
        List<ItemStack> ores = OreDictionary.getOres(oreName);
        for (int i = 0; i < ores.size(); i++) {
            if (NEIServerUtils.areStacksSameTypeCrafting(ores.get(i), candidate)) {
                return true;
            }
        }
        return false;
    }

    private final class CachedDyeColorRecipe extends CachedRecipe {
        private final List<PositionedStack> staticIngredients;
        private final List<PositionedStack> dyeSlots;
        private final List<PositionedStack> allIngredients;
        private final PositionedStack result;
        private final boolean syncCycle;

        CachedDyeColorRecipe(List<PositionedStack> staticIngredients, List<PositionedStack> dyeSlots, PositionedStack result, boolean syncCycle) {
            this.staticIngredients = staticIngredients;
            this.dyeSlots = dyeSlots;
            this.allIngredients = new ArrayList<PositionedStack>(staticIngredients.size() + dyeSlots.size());
            this.allIngredients.addAll(staticIngredients);
            this.allIngredients.addAll(dyeSlots);
            this.result = result;
            this.syncCycle = syncCycle;
        }

        @Override
        public List<PositionedStack> getIngredients() {
            int cycle = cycleticks / 20;
            getCycledIngredients(cycle, staticIngredients);
            if (syncCycle && !dyeSlots.isEmpty()) {
                for (int i = 0; i < dyeSlots.size(); i++) {
                    PositionedStack ps = dyeSlots.get(i);
                    ps.setPermutationToRender(cycle % ps.items.length);
                }
            }
            return allIngredients;
        }

        @Override
        public PositionedStack getResult() {
            if (syncCycle && result.items.length > 1) {
                result.setPermutationToRender((cycleticks / 20) % result.items.length);
            }
            return result;
        }
    }

    private final class CachedFairyLightsStringRecipe extends CachedRecipe {
        private final List<PositionedStack> staticIngredients;
        private final PositionedStack lightSlot;
        private final List<PositionedStack> allIngredients;
        private final PositionedStack result;
        final String subtitle;

        CachedFairyLightsStringRecipe(List<PositionedStack> staticIngredients, PositionedStack lightSlot, PositionedStack result, String subtitle) {
            this.staticIngredients = staticIngredients;
            this.lightSlot = lightSlot;
            this.allIngredients = new ArrayList<PositionedStack>(staticIngredients.size() + 1);
            this.allIngredients.addAll(staticIngredients);
            this.allIngredients.add(lightSlot);
            this.result = result;
            this.subtitle = subtitle;
        }

        @Override
        public List<PositionedStack> getIngredients() {
            int cycle = cycleticks / 20;
            getCycledIngredients(cycle, staticIngredients);
            if (lightSlot.items.length > 1) {
                lightSlot.setPermutationToRender(cycle % lightSlot.items.length);
            }
            return allIngredients;
        }

        @Override
        public PositionedStack getResult() {
            if (result.items.length > 1) {
                result.setPermutationToRender((cycleticks / 20) % result.items.length);
            }
            return result;
        }
    }
}
