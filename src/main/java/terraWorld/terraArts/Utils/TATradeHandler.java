/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.registry.VillagerRegistry$IVillageTradeHandler
 *  net.minecraft.entity.passive.EntityVillager
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemStack
 *  net.minecraft.village.MerchantRecipe
 *  net.minecraft.village.MerchantRecipeList
 */
package terraWorld.terraArts.Utils;

import cpw.mods.fml.common.registry.VillagerRegistry;
import java.util.Random;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import terraWorld.terraArts.Common.Registry.BlockRegistry;

public class TATradeHandler
implements VillagerRegistry.IVillageTradeHandler {
    public void manipulateTradesForVillager(EntityVillager villager, MerchantRecipeList recipeList, Random random) {
        int profession = villager.getProfession();
        if (random.nextFloat() <= 1.0f) {
            recipeList.add((Object)new MerchantRecipe(new ItemStack(Items.emerald, 10 + random.nextInt(30), 0), new ItemStack(BlockRegistry.tt, 1, 0)));
        }
    }
}

