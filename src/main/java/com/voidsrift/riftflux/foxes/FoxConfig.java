package com.voidsrift.riftflux.foxes;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigItemRules;
import com.voidsrift.riftflux.util.ConfigResolver;
import java.util.Locale;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Fox config lists, resolved once after item registration (FoxesContent.init) and read without allocation. */
final class FoxConfig {
    private static final Logger LOG = LogManager.getLogger("RiftFlux/Foxes");

    private static ConfigItemRules breedingItems;
    private static ConfigItemRules tamingItems;
    private static ConfigItemRules mouthItems;
    private static int mouthWeightTotal;
    private static ConfigResolver.CompiledEntityFilter rabbits;
    private static EntityFox.AbilityMode abilityMode = EntityFox.AbilityMode.NORMAL;

    private FoxConfig() {
    }

    static void resolve() {
        breedingItems = ConfigItemRules.parse(ModConfig.foxBreedingItems, 1.0D, false, LOG, "foxes.BreedingItems");
        if (breedingItems.isEmpty()) {
            breedingItems = ConfigItemRules.parse(new String[]{ModConfig.foxBreedingFallbackItem}, 1.0D, false, LOG,
                    "foxes.BreedingFallbackItem");
        }
        tamingItems = ConfigItemRules.parse(ModConfig.foxTamingItems, 1.0D, true, LOG, "foxes.TamingItems");
        mouthItems = ConfigItemRules.parse(ModConfig.foxMouthItems, 1.0D, false, LOG, "foxes.MouthItems");
        int total = 0;
        for (int i = 0; i < mouthItems.size(); i++) {
            if (mouthItems.item(i) != null) {
                total += Math.max(0, (int) mouthItems.value(i));
            }
        }
        mouthWeightTotal = total;
        rabbits = ConfigResolver.compileEntityFilter(ModConfig.foxRabbitEntities);
        try {
            abilityMode = EntityFox.AbilityMode.valueOf(ModConfig.foxAbilityMode.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException invalid) {
            LOG.warn("foxes.AbilityMode: unknown mode {}, using NORMAL", ModConfig.foxAbilityMode);
            abilityMode = EntityFox.AbilityMode.NORMAL;
        }
    }

    static boolean isBreedingItem(ItemStack stack) {
        return breedingItems != null && breedingItems.matches(stack);
    }

    /** Chance (0-1) that feeding {@code stack} to a wild fox tames it, or a negative value when it is not a taming item. */
    static double tameChance(ItemStack stack) {
        return tamingItems == null ? -1.0D : tamingItems.valueOf(stack);
    }

    static boolean isRabbit(Entity entity) {
        return rabbits != null && rabbits.matches(entity);
    }

    /** A weighted random stack for a freshly spawned fox's mouth (ore entries are skipped), or null. */
    static ItemStack randomMouthItem(Random random) {
        if (mouthWeightTotal <= 0) {
            return null;
        }
        int roll = random.nextInt(mouthWeightTotal);
        for (int i = 0; i < mouthItems.size(); i++) {
            if (mouthItems.item(i) == null) {
                continue;
            }
            roll -= Math.max(0, (int) mouthItems.value(i));
            if (roll < 0) {
                return new ItemStack(mouthItems.item(i), 1, Math.max(0, mouthItems.meta(i)));
            }
        }
        return null;
    }

    static EntityFox.AbilityMode abilityMode() {
        return abilityMode;
    }

    static float expModifier() {
        return ModConfig.foxExpModifier;
    }
}
