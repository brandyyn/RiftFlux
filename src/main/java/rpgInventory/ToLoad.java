/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.registry.GameRegistry
 *  net.minecraft.block.Block
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 */
package rpgInventory;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import rpgInventory.RpgInventoryMod;
import rpgInventory.utils.RpgUtility;

public class ToLoad {
    public static void loadGameRecipes() {
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakWhite, 1), (Object[])new Object[]{"SS", "II", "II", Character.valueOf('I'), new ItemStack(Blocks.wool, 1, 0), Character.valueOf('S'), Items.string});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakBlack, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 0)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakRed, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 1)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakGreen, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 2)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakBrown, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 3)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakBlue, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 4)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakPurple, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 5)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakCyan, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 6)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakSilver, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 7)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakGray, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 8)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakPink, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 9)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakLime, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 10)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakYellow, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 11)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakLightblue, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 12)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakMagenta, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 13)});
        GameRegistry.addRecipe((ItemStack)new ItemStack(RpgInventoryMod.cloakOrange, 1), (Object[])new Object[]{"PPP", "PCP", "PPP", Character.valueOf('C'), RpgInventoryMod.cloakWhite, Character.valueOf('P'), new ItemStack(Items.dye, 1, 14)});
    }

    public static void loadMoldRecipes() {
        RpgUtility.addFuel(new ItemStack(Items.coal), 100);
        RpgUtility.addFuel(new ItemStack(Items.lava_bucket), 3200);
        RpgUtility.addFuel(new ItemStack(Items.blaze_rod), 1600);
        RpgUtility.addFuel(new ItemStack(Blocks.coal_block), 800);
    }
}
