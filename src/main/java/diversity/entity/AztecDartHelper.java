package diversity.entity;

import com.voidsrift.riftflux.diversity.DiversityConfig;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import zairus.worldexplorer.archery.items.DartEffectHelper;
import zairus.worldexplorer.archery.items.WEArcheryItems;

/** Creates the same configurable dart stacks players can make in Rift Explorer. */
public final class AztecDartHelper {
    private static ItemStack[] validPotions;
    private static int validPotionCap = -1;

    private AztecDartHelper() {
    }

    public static ItemStack createDart(Random random) {
        if (WEArcheryItems.dart == null) {
            return null;
        }

        ItemStack baseDart = new ItemStack(WEArcheryItems.dart, 1, 0);
        if (random == null || DiversityConfig.aztecSpecialDartChance <= 0
                || random.nextInt(100) >= DiversityConfig.aztecSpecialDartChance) {
            return baseDart;
        }

        ItemStack[] potions = getValidPotions(DiversityConfig.aztecDartEffectMax);
        if (potions.length == 0) {
            return baseDart;
        }
        int minimumEffects = Math.max(0, DiversityConfig.aztecDartEffectMin);
        int maximumEffects = Math.max(minimumEffects, DiversityConfig.aztecDartEffectMax);
        int targetEffects = minimumEffects;
        if (maximumEffects > minimumEffects) {
            targetEffects += random.nextInt(maximumEffects - minimumEffects + 1);
        }

        ItemStack output = baseDart;
        int effectCount = 0;
        int attempts = Math.max(potions.length * 2, maximumEffects * 4);
        for (int i = 0; i < attempts && effectCount < targetEffects; i++) {
            ItemStack infused = DartEffectHelper.applyPotion(
                    output,
                    potions[random.nextInt(potions.length)],
                    maximumEffects
            );
            if (infused == null) {
                continue;
            }
            int newEffectCount = DartEffectHelper.getExtraEffectCount(infused);
            if (newEffectCount <= effectCount) {
                continue;
            }
            output = infused;
            effectCount = newEffectCount;
        }
        return output;
    }

    private static ItemStack[] getValidPotions(int maxExtraEffects) {
        if (validPotions != null && validPotionCap == maxExtraEffects) {
            return validPotions;
        }

        ArrayList<ItemStack> creativePotions = new ArrayList<ItemStack>();
        ArrayList<ItemStack> accepted = new ArrayList<ItemStack>();
        Items.potionitem.getSubItems(Items.potionitem, CreativeTabs.tabBrewing, creativePotions);
        ItemStack baseDart = new ItemStack(WEArcheryItems.dart, 1, 0);
        for (int i = 0; i < creativePotions.size(); i++) {
            ItemStack potion = creativePotions.get(i);
            if (potion == null || potion.getItem() != Items.potionitem
                    || DartEffectHelper.applyPotion(baseDart, potion, maxExtraEffects) == null) {
                continue;
            }
            accepted.add(potion.copy());
        }
        validPotions = accepted.toArray(new ItemStack[accepted.size()]);
        validPotionCap = maxExtraEffects;
        return validPotions;
    }
}
