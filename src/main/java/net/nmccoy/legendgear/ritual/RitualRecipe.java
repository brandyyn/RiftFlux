/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.init.Blocks
 */
package net.nmccoy.legendgear.ritual;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.init.Blocks;
import net.nmccoy.legendgear.ritual.RecipeComponent;

public class RitualRecipe {
    public Object2IntOpenHashMap<RecipeComponent> ingredients = new Object2IntOpenHashMap<RecipeComponent>();

    public boolean accepts(RitualRecipe other) {
        ObjectOpenHashSet<RecipeComponent> requirements = new ObjectOpenHashSet<RecipeComponent>();
        requirements.addAll(this.ingredients.keySet());
        ObjectOpenHashSet<RecipeComponent> supply = new ObjectOpenHashSet<RecipeComponent>();
        supply.addAll(other.ingredients.keySet());
        if (requirements.size() != supply.size()) {
            return false;
        }
        for (RecipeComponent check : this.ingredients.keySet()) {
            boolean fulfilled = false;
            for (RecipeComponent input : other.ingredients.keySet()) {
                if (!check.isMetBy(input)) continue;
                requirements.remove(check);
                supply.remove(input);
                fulfilled = true;
                break;
            }
            if (fulfilled) continue;
            return false;
        }
        return requirements.isEmpty() && supply.isEmpty();
    }

    public RitualRecipe add(RecipeComponent toAdd) {
        if (this.ingredients.containsKey(toAdd)) {
            this.ingredients.addTo(toAdd, 1);
        } else {
            this.ingredients.put(toAdd, 1);
        }
        return this;
    }

    public int count(RecipeComponent toCount) {
        if (!this.ingredients.containsKey(toCount)) {
            return 0;
        }
        return this.ingredients.getInt(toCount);
    }

    public int getCharacteristicColor() {
        if (this.count(new RecipeComponent(Blocks.redstone_block)) > 0) {
            return 0xFF2211;
        }
        if (this.count(new RecipeComponent(Blocks.emerald_block)) > 0) {
            return 0x22FF11;
        }
        if (this.count(new RecipeComponent(Blocks.gold_block)) > 0) {
            return 0xFFEE11;
        }
        if (this.count(new RecipeComponent(Blocks.lapis_block)) > 0) {
            return 0x1122FF;
        }
        if (this.count(new RecipeComponent(Blocks.diamond_block)) > 0) {
            return 0x11EEFF;
        }
        return 0xFFFFFF;
    }

    public RitualRecipe generic() {
        RitualRecipe flattened = new RitualRecipe();
        for (RecipeComponent ingredient : this.ingredients.keySet()) {
            RecipeComponent generic = ingredient.generic();
            for (int i = 0; i < this.ingredients.getInt(ingredient); ++i) {
                flattened.add(generic);
            }
        }
        return flattened;
    }

    public String toString() {
        String output = "Recipe:\n";
        for (RecipeComponent comp : this.ingredients.keySet()) {
            output = output + comp + " x" + this.ingredients.getInt(comp) + "\n";
        }
        if (this.ingredients.size() == 0) {
            output = output + "(nothing)\n";
        }
        return output;
    }
}
