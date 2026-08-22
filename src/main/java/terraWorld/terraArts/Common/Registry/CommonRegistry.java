/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.IWorldGenerator
 *  cpw.mods.fml.common.registry.GameRegistry
 *  cpw.mods.fml.common.registry.VillagerRegistry
 *  cpw.mods.fml.common.registry.VillagerRegistry$IVillageTradeHandler
 *  net.minecraft.entity.passive.EntityVillager
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.crafting.IRecipe
 *  net.minecraft.util.Tuple
 *  net.minecraftforge.oredict.ShapedOreRecipe
 */
package terraWorld.terraArts.Common.Registry;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.VillagerRegistry;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.Tuple;
import net.minecraftforge.oredict.ShapedOreRecipe;
import terraWorld.terraArts.Common.Registry.BlockRegistry;
import terraWorld.terraArts.Common.Registry.EntityRegistry;
import terraWorld.terraArts.Common.Registry.ItemRegistry;
import terraWorld.terraArts.Common.Registry.TileRegistry;
import terraWorld.terraArts.Utils.TATradeHandler;
import terraWorld.terraArts.Utils.TAWorldGen;

public class CommonRegistry {
    public static void register() {
        VillagerRegistry.instance().registerVillagerId(8);
        VillagerRegistry.instance().registerVillageTradeHandler(8, (VillagerRegistry.IVillageTradeHandler)new TATradeHandler());
        EntityVillager.blacksmithSellingList.put(BlockRegistry.tt, new Tuple((Object)3, (Object)4));
        GameRegistry.registerWorldGenerator((IWorldGenerator)new TAWorldGen(), (int)0);
        addKeyRecipes(0, "ingotIron");
        addKeyRecipes(1, "ingotGold");
        addKeyRecipes(2, "gemDiamond");
    }

    /**
     * Craft a metal key from five matching material items.  Shaped recipes are
     * registered in both orientations so the key shape remains usable even on
     * crafting implementations that do not mirror shaped recipes themselves.
     */
    private static void addKeyRecipes(int metadata, String materialOreName) {
        ItemStack result = new ItemStack(ItemRegistry.key, 1, metadata);
        GameRegistry.addRecipe((IRecipe)new ShapedOreRecipe(result,
                new Object[]{"XX ", "XXX", "   ", Character.valueOf('X'), materialOreName}));
        GameRegistry.addRecipe((IRecipe)new ShapedOreRecipe(result,
                new Object[]{" XX", "XXX", "   ", Character.valueOf('X'), materialOreName}));
    }
}
