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
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import rpgInventory.accessory.AccessoryRegistry;
import rpgInventory.block.te.MoldRecipes;
import rpgInventory.block.te.TEMold;
import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;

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
        if (ModConfig.rpgInventoryHellforgeCatalystItems != null) {
            for (String spec : ModConfig.rpgInventoryHellforgeCatalystItems) {
                ItemStack catalyst = AccessoryRegistry.resolveConfigStack(spec);
                if (catalyst != null) {
                    MoldRecipes.addCatalystItem(catalyst);
                } else {
                    FMLLog.warning("[RiftFlux] Ignoring invalid Hellforge catalyst: %s", spec);
                }
            }
        }
        TEMold.clearFuels();
        if (ModConfig.rpgInventoryHellforgeFuels == null) {
            return;
        }
        for (String entry : ModConfig.rpgInventoryHellforgeFuels) {
            String[] parts = entry == null ? null : entry.split("\\|", -1);
            if (parts == null || parts.length != 2) {
                FMLLog.warning("[RiftFlux] Ignoring invalid Hellforge fuel: %s", entry);
                continue;
            }
            ItemStack fuel = AccessoryRegistry.resolveConfigStack(parts[0]);
            int ticks;
            try {
                ticks = Integer.parseInt(parts[1].trim());
            } catch (NumberFormatException ignored) {
                ticks = 0;
            }
            if (fuel == null || ticks <= 0) {
                FMLLog.warning("[RiftFlux] Ignoring invalid Hellforge fuel: %s", entry);
                continue;
            }
            TEMold.addFuelItem(fuel.getItem(), ticks);
        }
    }
}
