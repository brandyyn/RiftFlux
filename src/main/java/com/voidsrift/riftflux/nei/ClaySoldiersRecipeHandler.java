package com.voidsrift.riftflux.nei;

import codechicken.nei.PositionedStack;
import de.sanandrew.mods.claysoldiers.crafting.RecipeSoldiers;
import de.sanandrew.mods.claysoldiers.util.RegistryRecipes;
import codechicken.nei.recipe.TemplateRecipeHandler;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * NEI handler for Clay Soldiers
 *
 * Clay Soldiers contains several dynamic recipes (team/material dependent) which often don't show up in NEI.
 * This handler generates display recipes using the integrated Clay Soldiers APIs.
 */
public class ClaySoldiersRecipeHandler extends TemplateRecipeHandler {

    private static final int SLOT_X = 25;
    private static final int SLOT_Y = 6;
    private static final int SLOT_SIZE = 18;

    private List<CachedRecipe> cachedAll;

    @Override
    public String getRecipeName() {
        return net.minecraft.util.StatCollector.translateToLocal("nei.riftflux.clay_soldiers");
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
    public int recipiesPerPage() {
        return 2;
    }

    @Override
    public void loadCraftingRecipes(String outputId, Object... results) {
    if (outputId == null) {
        return;
    }

    if ("item".equals(outputId)) {
        if (results != null && results.length > 0 && results[0] instanceof ItemStack) {
            this.loadCraftingRecipes((ItemStack) results[0]);
        }
        return;
    }

    if (!"crafting".equals(outputId)) {
        return;
    }

    List<CachedRecipe> all = buildAllRecipes();
    this.arecipes.addAll(all);
}


    @Override
    public void loadCraftingRecipes(ItemStack result) {
        if (result == null) {
            return;
        }
        // For Clay Soldiers dolls, the "team" is stored in NBT and the stack can also carry
        // other upgrade NBT. We match by team name (not full NBT) so pressing R on a specific
        // colored doll shows the correct recipe even if it has extra tags.
        String wantTeam = getTeamNameForStack(result);
        Item dollSoldier = de.sanandrew.mods.claysoldiers.util.RegistryItems.dollSoldier;

        // Always show the base Clay Soldiers recipe (Soul Sand + Clay Block -> 4x clay soldiers)
        // even when pressing R on a specific dyed/team-colored doll.
        if (dollSoldier != null && result.getItem() == dollSoldier) {
            if (wantTeam == null || !"clay".equals(wantTeam)) {
                CachedRecipe base = buildBaseClaySoldiersRecipe(dollSoldier);
                if (base != null) {
                    this.arecipes.add(base);
                }
            }
        }


        for (CachedRecipe r : buildAllRecipes()) {
            PositionedStack psOut = r.getResult();
            ItemStack out = psOut != null ? psOut.item : null;
            if (out == null) continue;

            // soldier dolls are dyed/team-colored via NBT, not item damage.
            if (dollSoldier != null && out.getItem() == dollSoldier && result.getItem() == dollSoldier) {
                String outTeam = getTeamNameForStack(out);
                if (wantTeam != null && outTeam != null && wantTeam.equals(outTeam)) {
                    this.arecipes.add(r);
                }
                continue;
            }

            // For mounts and other outputs, require an exact match including NBT so pressing R on
            // a specific variant doesn't show all variants.
            if (areStacksEquivalentStrict(out, result)) {
                this.arecipes.add(r);
            }
        }
    }

    @Override
    public void loadUsageRecipes(ItemStack ingredient) {
        if (ingredient == null) {
            return;
        }
        for (CachedRecipe r : buildAllRecipes()) {
            for (PositionedStack ps : r.getIngredients()) {
                if (ps != null && ps.items != null) {
                    for (ItemStack is : ps.items) {
                        if (is != null && areStacksEquivalentLoose(is, ingredient)) {
                            this.arecipes.add(r);
                            break;
                        }
                    }
                }
            }
        }
    }

@Override
public void loadUsageRecipes(String inputId, Object... ingredients) {
    if (inputId == null) return;

    if ("item".equals(inputId)) {
        if (ingredients != null && ingredients.length > 0 && ingredients[0] instanceof ItemStack) {
            this.loadUsageRecipes((ItemStack) ingredients[0]);
        }
    }
}


    private static boolean areStacksEquivalentLoose(ItemStack a, ItemStack b) {
        if (a == null || b == null) return false;
        if (a.getItem() != b.getItem()) return false;
        int da = a.getItemDamage();
        int db = b.getItemDamage();
        return da == db || da == OreDictionary.WILDCARD_VALUE || db == OreDictionary.WILDCARD_VALUE;
    }

    private static boolean areStacksEquivalentStrict(ItemStack a, ItemStack b) {
        if (a == null || b == null) return false;
        if (a.getItem() != b.getItem()) return false;
        if (a.getItemDamage() != b.getItemDamage()) return false;
        if (a.hasTagCompound() != b.hasTagCompound()) return false;
        if (!a.hasTagCompound()) return true;
        return net.minecraft.item.ItemStack.areItemStackTagsEqual(a, b);
    }

    private List<CachedRecipe> buildAllRecipes() {
        if (this.cachedAll != null) {
            return this.cachedAll;
        }

        if (!isClaySoldiersPresent()) {
            this.cachedAll = Collections.emptyList();
            return this.cachedAll;
        }

        List<CachedRecipe> out = new ArrayList<CachedRecipe>();

        add(out, buildShapeless(
                setTeamForItem("clay", stack(de.sanandrew.mods.claysoldiers.util.RegistryItems.dollSoldier, 4, 0)),
                stack(Blocks.clay, 1, 0),
                stack(Blocks.soul_sand, 1, 0)
        ));

        add(out, buildShapeless(stack(de.sanandrew.mods.claysoldiers.util.RegistryItems.shearBlade, 2, 0),
                stack(Items.shears, 1, 0)));

        add(out, buildShapeless(stack(Items.shears, 1, 0),
                stack(de.sanandrew.mods.claysoldiers.util.RegistryItems.shearBlade, 1, OreDictionary.WILDCARD_VALUE),
                stack(de.sanandrew.mods.claysoldiers.util.RegistryItems.shearBlade, 1, OreDictionary.WILDCARD_VALUE)));

        add(out, buildShaped(stack(de.sanandrew.mods.claysoldiers.util.RegistryItems.disruptor, 1, 0),
                new ItemStack[]{
                        stack(Blocks.clay, 1, 0), stack(Items.stick, 1, 0), stack(Blocks.clay, 1, 0),
                        stack(Blocks.clay, 1, 0), stack(Items.redstone, 1, 0), stack(Blocks.clay, 1, 0),
                        null, null, null
                }));

        add(out, buildShaped(stack(de.sanandrew.mods.claysoldiers.util.RegistryItems.disruptorHardened, 1, 0),
                new ItemStack[]{
                        stack(Blocks.hardened_clay, 1, OreDictionary.WILDCARD_VALUE), stack(Items.stick, 1, 0), stack(Blocks.hardened_clay, 1, OreDictionary.WILDCARD_VALUE),
                        stack(Blocks.hardened_clay, 1, OreDictionary.WILDCARD_VALUE), stack(Items.redstone, 1, 0), stack(Blocks.hardened_clay, 1, OreDictionary.WILDCARD_VALUE),
                        null, null, null
                }));

        add(out, buildShaped(stack(de.sanandrew.mods.claysoldiers.util.RegistryItems.statDisplay, 1, 0),
                new ItemStack[]{
                        stack(Blocks.clay, 1, 0), stack(Blocks.glass, 1, 0), stack(Blocks.clay, 1, 0),
                        stack(Blocks.clay, 1, 0), stack(Items.redstone, 1, 0), stack(Blocks.clay, 1, 0),
                        null, null, null
                }));

        add(out, buildShaped(stack(de.sanandrew.mods.claysoldiers.util.RegistryItems.statDisplay, 1, 0),
                new ItemStack[]{
                        stack(Blocks.clay, 1, 0), stack(Blocks.stained_glass, 1, OreDictionary.WILDCARD_VALUE), stack(Blocks.clay, 1, 0),
                        stack(Blocks.clay, 1, 0), stack(Items.redstone, 1, 0), stack(Blocks.clay, 1, 0),
                        null, null, null
                }));

        add(out, buildShaped(stack(de.sanandrew.mods.claysoldiers.util.RegistryBlocks.clayNexus, 1, 0),
                new ItemStack[]{
                        stack(Items.clay_ball, 1, 0), stack(Items.diamond, 1, 0), stack(Items.clay_ball, 1, 0),
                        stack(Blocks.soul_sand, 1, 0), stack(Blocks.obsidian, 1, 0), stack(Blocks.soul_sand, 1, 0),
                        stack(Blocks.obsidian, 1, 0), stack(Blocks.obsidian, 1, 0), stack(Blocks.obsidian, 1, 0)
                }));

        addSoldierDyeRecipes(out);
        addBunnyRecipes(out);
        addGeckoRecipes(out);
        addHorseRecipes(out);
        addTurtleRecipes(out);

        this.cachedAll = out;
        return this.cachedAll;
    }

    private CachedRecipe buildBaseClaySoldiersRecipe(Item dollSoldier) {
        if (dollSoldier == null) {
            return null;
        }

        // Soul Sand + Clay Block -> 4x Clay Soldiers (team: clay)
        ItemStack out = new ItemStack(dollSoldier, 4, 0);
        out = setTeamForItem("clay", out);

        ItemStack soulSand = new ItemStack(Blocks.soul_sand, 1, 0);
        ItemStack clayBlock = new ItemStack(Blocks.clay, 1, 0);

        return buildShapeless(out, soulSand, clayBlock);
    }

    private void addSoldierDyeRecipes(List<CachedRecipe> out) {
        Item dollSoldier = de.sanandrew.mods.claysoldiers.util.RegistryItems.dollSoldier;

        if (dollSoldier == null) return;

        ItemStack baseDoll = stack(dollSoldier, 1, OreDictionary.WILDCARD_VALUE);

        for (ItemStack mat : expandDollMaterials()) {
            String teamName = teamNameForMaterial(mat);
            if (teamName == null) continue;

            ItemStack result = setTeamForItem(teamName, stack(dollSoldier, 1, 0));
            if (result == null) continue;

            add(out, buildShapeless(result, baseDoll, mat));
        }
    }

    private void addBunnyRecipes(List<CachedRecipe> out) {
    Item bunny = de.sanandrew.mods.claysoldiers.util.RegistryItems.dollBunnyMount;
    if (bunny == null) return;

    Object recipe = new de.sanandrew.mods.claysoldiers.crafting.RecipeBunnies();
    if (recipe == null) return;

    for (int meta = 0; meta < 16; meta++) {
        ItemStack wool = stack(Blocks.wool, 1, meta);

        ItemStack[] grid = new ItemStack[]{
                wool, stack(Blocks.soul_sand, 1, 0), wool,
                null, null, null,
                null, null, null
        };
        if (!simulateMatches(recipe, grid)) continue;

        ItemStack res = simulateCraftingResult(recipe, grid);
        if (res == null || res.getItem() == null) continue;
        add(out, buildShaped(res, grid));
    }
}

    private void addGeckoRecipes(List<CachedRecipe> out) {
    Item gecko = de.sanandrew.mods.claysoldiers.util.RegistryItems.dollGeckoMount;
    if (gecko == null) return;

    Object recipe = new de.sanandrew.mods.claysoldiers.crafting.RecipeGeckos();
    if (recipe == null) return;

    for (int metaA = 0; metaA <= 5; metaA++) {
        for (int metaB = 0; metaB <= 5; metaB++) {
            ItemStack sapA = stack(Blocks.sapling, 1, metaA);
            ItemStack sapB = stack(Blocks.sapling, 1, metaB);

            ItemStack[] grid = new ItemStack[]{
                    sapA, null, null,
                    stack(Blocks.soul_sand, 1, 0), null, null,
                    sapB, null, null
            };
            if (!simulateMatches(recipe, grid)) continue;

            ItemStack res = simulateCraftingResult(recipe, grid);
            if (res == null || res.getItem() == null) continue;
            add(out, buildShaped(res, grid));
        }
    }
}

    private void addHorseRecipes(List<CachedRecipe> out) {
    Item horse = de.sanandrew.mods.claysoldiers.util.RegistryItems.dollHorseMount;
    if (horse == null) return;

    Object recipe = new de.sanandrew.mods.claysoldiers.crafting.RecipeHorses();
    if (recipe == null) return;

    de.sanandrew.mods.claysoldiers.util.mount.EnumHorseType[] types = de.sanandrew.mods.claysoldiers.util.mount.EnumHorseType.VALUES;
    if (types.length == 0) return;

    for (Object type : types) {
        ItemStack typeItem = getEnumTypeItemStack(type);
        if (typeItem == null) continue;

        ItemStack[] gridNormal = new ItemStack[]{
                typeItem, stack(Blocks.soul_sand, 1, 0), typeItem,
                typeItem, null, typeItem,
                null, null, null
        };
        if (simulateMatches(recipe, gridNormal)) {
            ItemStack res = simulateCraftingResult(recipe, gridNormal);
            if (res != null && res.getItem() != null) {
                add(out, buildShaped(res, gridNormal));
            }
        }

        ItemStack[] gridPegasus = new ItemStack[]{
                null, stack(Items.feather, 1, 0), null,
                typeItem, stack(Blocks.soul_sand, 1, 0), typeItem,
                typeItem, null, typeItem
        };
        if (simulateMatches(recipe, gridPegasus)) {
            ItemStack res = simulateCraftingResult(recipe, gridPegasus);
            if (res != null && res.getItem() != null) {
                add(out, buildShaped(res, gridPegasus));
            }
        }
    }
}

    private void addTurtleRecipes(List<CachedRecipe> out) {
    Item turtle = de.sanandrew.mods.claysoldiers.util.RegistryItems.dollTurtleMount;
    if (turtle == null) return;

    Object recipe = new de.sanandrew.mods.claysoldiers.crafting.RecipeTurtles();
    if (recipe == null) return;

    de.sanandrew.mods.claysoldiers.util.mount.EnumTurtleType[] types = de.sanandrew.mods.claysoldiers.util.mount.EnumTurtleType.VALUES;
    if (types.length == 0) return;

    for (Object type : types) {
        ItemStack typeItem = getEnumTypeItemStack(type);
        if (typeItem == null) continue;

        // Pattern (2-row): [empty, type, type] / [soul, soul, type]
        ItemStack[] grid = new ItemStack[]{
                null, typeItem, typeItem,
                stack(Blocks.soul_sand, 1, 0), stack(Blocks.soul_sand, 1, 0), typeItem,
                null, null, null
        };
        if (!simulateMatches(recipe, grid)) continue;

        ItemStack res = simulateCraftingResult(recipe, grid);
        if (res == null || res.getItem() == null) continue;
        add(out, buildShaped(res, grid));
    }
}

    private void add(List<CachedRecipe> list, CachedRecipe r) {
        if (r != null && r.getResult() != null && r.getResult().item != null) {
            list.add(r);
        }
    }

    // -----------------------------
// Recipe simulation helpers (no hard dependency on Clay Soldiers types)
// -----------------------------

private static net.minecraft.inventory.InventoryCrafting makeInv(ItemStack[] grid9) {
    net.minecraft.inventory.InventoryCrafting inv = new net.minecraft.inventory.InventoryCrafting(new DummyContainer(), 3, 3);
    for (int i = 0; i < 9 && i < grid9.length; i++) {
        inv.setInventorySlotContents(i, grid9[i]);
    }
    return inv;
}

private static ItemStack simulateCraftingResult(Object recipe, ItemStack[] grid9) {
    return recipe instanceof net.minecraft.item.crafting.IRecipe
            ? ((net.minecraft.item.crafting.IRecipe) recipe).getCraftingResult(makeInv(grid9)) : null;
}

private static boolean simulateMatches(Object recipe, ItemStack[] grid9) {
    return recipe instanceof net.minecraft.item.crafting.IRecipe
            && ((net.minecraft.item.crafting.IRecipe) recipe).matches(makeInv(grid9), null);
}
private static class DummyContainer extends net.minecraft.inventory.Container {
    @Override
    public boolean canInteractWith(net.minecraft.entity.player.EntityPlayer player) {
        return false;
    }
}


// -----------------------------
    // Integrated recipe helpers
    // -----------------------------

    private static boolean isClaySoldiersPresent() {
        return com.voidsrift.riftflux.ModConfig.enableClaySoldiersModule;
    }


    private static ItemStack stack(Object itemOrBlock, int size, int meta) {
        if (itemOrBlock == null) return null;
        if (itemOrBlock instanceof Item) {
            return new ItemStack((Item) itemOrBlock, size, meta);
        }
        if (itemOrBlock instanceof net.minecraft.block.Block) {
            return new ItemStack((net.minecraft.block.Block) itemOrBlock, size, meta);
        }
        return null;
    }

    private static ItemStack setTeamForItem(String team, ItemStack stack) {
        return stack == null || team == null ? stack : de.sanandrew.mods.claysoldiers.item.ItemClayManDoll.setTeamForItem(team, stack);
    }
    private static String teamNameForMaterial(ItemStack material) {
        if (material == null) return null;
        de.sanandrew.mods.claysoldiers.util.soldier.ClaymanTeam team = de.sanandrew.mods.claysoldiers.util.soldier.ClaymanTeam.getTeam(material);
        return team == null ? null : team.getTeamName();
    }
    private static String getTeamNameForStack(ItemStack stack) {
        if (stack == null) {
            return null;
        }

        // Dolls store team in NBT as a simple string in most Clay Soldiers builds.
        // Use this first so upgraded dolls (extra NBT) still resolve to the correct team.
        try {
            if (stack.hasTagCompound() && stack.getTagCompound().hasKey("team", 8)) {
                String t = stack.getTagCompound().getString("team");
                if (t != null && !t.isEmpty()) {
                    return t;
                }
            }
        } catch (Throwable ignored) {
        }

        // Fallback to Clay Soldiers' own team resolver (works for materials + some doll stacks).
        return teamNameForMaterial(stack);
    }


    private static ItemStack getEnumTypeItemStack(Object type) {
        if (type instanceof de.sanandrew.mods.claysoldiers.util.mount.EnumHorseType) return ((de.sanandrew.mods.claysoldiers.util.mount.EnumHorseType) type).item;
        if (type instanceof de.sanandrew.mods.claysoldiers.util.mount.EnumTurtleType) return ((de.sanandrew.mods.claysoldiers.util.mount.EnumTurtleType) type).item;
        return null;
    }
    private static List<ItemStack> expandDollMaterials() {
    // Prefer the real material list from Clay Soldiers' RegistryRecipes.recipeSoldiers (if available),
    // so we only show recipes that actually exist in the installed Clay Soldiers build.
    List<ItemStack> fromRecipe = getRecipeSoldierMaterials();
    if (!fromRecipe.isEmpty()) {
        return expandWildcardMaterials(fromRecipe);
    }
    // Fallback (very old builds): dyes only (0..15)
    List<ItemStack> mats = new ArrayList<ItemStack>();
    for (int i = 0; i < 16; i++) {
        mats.add(stack(Items.dye, 1, i));
    }
    return mats;
}

private static List<ItemStack> getRecipeSoldierMaterials() {    RecipeSoldiers recipe = RegistryRecipes.recipeSoldiers;    return recipe == null ? Collections.<ItemStack>emptyList() : recipe.getDollMaterials();}

private static List<ItemStack> expandWildcardMaterials(List<ItemStack> raw) {
    List<ItemStack> out = new ArrayList<ItemStack>();
    for (ItemStack s : raw) {
        if (s == null) continue;
        int meta = s.getItemDamage();
        int wc = OreDictionary.WILDCARD_VALUE;

        // Many Clay Soldiers builds use WILDCARD_VALUE / Short.MAX_VALUE to mean "any color".
        if (meta == wc || meta == Short.MAX_VALUE) {
            Item it = s.getItem();
            if (it == Items.dye) {
                for (int i = 0; i < 16; i++) out.add(stack(Items.dye, 1, i));
                continue;
            }
            // Common "colorable" inputs across builds (only expanded if the recipe actually listed them).
            if (it == Item.getItemFromBlock(Blocks.wool)) {
                for (int i = 0; i < 16; i++) out.add(stack(Blocks.wool, 1, i));
                continue;
            }
            if (it == Item.getItemFromBlock(Blocks.stained_hardened_clay)) {
                for (int i = 0; i < 16; i++) out.add(stack(Blocks.stained_hardened_clay, 1, i));
                continue;
            }
            if (it == Item.getItemFromBlock(Blocks.stained_glass)) {
                for (int i = 0; i < 16; i++) out.add(stack(Blocks.stained_glass, 1, i));
                continue;
            }
            if (it == Item.getItemFromBlock(Blocks.hardened_clay)) {
                out.add(stack(Blocks.hardened_clay, 1, 0));
                continue;
            }

            // Unknown wildcard item - keep wildcard (better than inventing variants).
            out.add(s);
        } else {
            out.add(s);
        }
    }
    return out;
}

    // -----------------------------
    // Recipe builders
    // -----------------------------

    private CachedRecipe buildShaped(ItemStack output, ItemStack[] grid9) {
        if (output == null || grid9 == null || grid9.length != 9) {
            return null;
        }
        List<PositionedStack> in = new ArrayList<PositionedStack>();
        for (int i = 0; i < 9; i++) {
            ItemStack is = grid9[i];
            if (is != null) {
                int col = i % 3;
                int row = i / 3;
                in.add(new PositionedStack(is, SLOT_X + col * SLOT_SIZE, SLOT_Y + row * SLOT_SIZE));
            }
        }
        return new SimpleCachedRecipe(in, new PositionedStack(output, 119, 24));
    }

    private CachedRecipe buildShapeless(ItemStack output, ItemStack... inputs) {
        if (output == null || inputs == null) return null;
        List<PositionedStack> in = new ArrayList<PositionedStack>();
        int idx = 0;
        for (ItemStack is : inputs) {
            if (is == null) continue;
            int col = idx % 3;
            int row = idx / 3;
            in.add(new PositionedStack(is, SLOT_X + col * SLOT_SIZE, SLOT_Y + row * SLOT_SIZE));
            idx++;
        }
        return new SimpleCachedRecipe(in, new PositionedStack(output, 119, 24));
    }

    private class SimpleCachedRecipe extends CachedRecipe {
        private final List<PositionedStack> inputs;
        private final PositionedStack output;

        private SimpleCachedRecipe(List<PositionedStack> inputs, PositionedStack output) {
            this.inputs = inputs;
            this.output = output;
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
