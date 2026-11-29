package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigItemRules;
import com.voidsrift.riftflux.util.ConfigResolver;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Config lists of the NotEnoughPets module, resolved once after item registration and read without allocation. */
public final class NepRules {
    private static final Logger LOG = LogManager.getLogger("RiftFlux/NotEnoughPets");

    static ConfigItemRules parrotTaming;
    static ConfigItemRules parrotHealing;
    static ConfigItemRules crowTaming;
    static ConfigItemRules crowHealing;
    private static ConfigItemRules catTaming;
    private static ConfigItemRules catHealing;
    private static ConfigItemRules dogTaming;
    private static ConfigItemRules dogHealing;
    private static Mimic[] mimicEntries = new Mimic[0];

    /** The configured mimic sound of each entity class (its own row or its nearest listed superclass), or NONE. */
    private static final ClassValue<Mimic> MIMIC_BY_CLASS = new ClassValue<Mimic>() {
        @Override
        protected Mimic computeValue(Class<?> type) {
            for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Mimic mimic : mimicEntries) {
                    if (ConfigResolver.matchesConfiguredEntityClass(c, mimic.entity)) return mimic;
                }
            }
            return Mimic.NONE;
        }
    };

    private NepRules() {
    }

    static void resolve() {
        parrotTaming = ConfigItemRules.parse(ModConfig.nepParrotTamingItems, 1.0D, true, LOG, "notenoughpets.ParrotTamingItems");
        parrotHealing = ConfigItemRules.parse(ModConfig.nepParrotHealingItems, 0.0D, false, LOG, "notenoughpets.ParrotHealingItems");
        crowTaming = ConfigItemRules.parse(ModConfig.nepCrowTamingItems, 1.0D, true, LOG, "notenoughpets.CrowTamingItems");
        crowHealing = ConfigItemRules.parse(ModConfig.nepCrowHealingItems, 0.0D, false, LOG, "notenoughpets.CrowHealingItems");
        catTaming = ConfigItemRules.parse(ModConfig.nepCatTamingItems, 1.0D, true, LOG, "notenoughpets.CatTamingItems");
        catHealing = ConfigItemRules.parse(ModConfig.nepCatHealingItems, 0.0D, false, LOG, "notenoughpets.CatHealingItems");
        dogTaming = ConfigItemRules.parse(ModConfig.nepDogTamingItems, 1.0D, true, LOG, "notenoughpets.DogTamingItems");
        dogHealing = ConfigItemRules.parse(ModConfig.nepDogHealingItems, 0.0D, false, LOG, "notenoughpets.DogHealingItems");
        List<Mimic> mimics = new ArrayList<Mimic>();
        if (ModConfig.nepParrotMimicSounds != null) {
            for (String raw : ModConfig.nepParrotMimicSounds) {
                String[] parts = raw == null ? new String[0] : raw.split("\\|");
                if (parts.length < 2 || parts[0].trim().isEmpty() || parts[1].trim().isEmpty()) {
                    LOG.warn("notenoughpets.ParrotMimicSounds: ignoring malformed entry '{}'", raw);
                    continue;
                }
                float pitch = 1.8F;
                if (parts.length > 2) {
                    try {
                        pitch = Float.parseFloat(parts[2].trim());
                    } catch (NumberFormatException invalid) {
                        LOG.warn("notenoughpets.ParrotMimicSounds: bad pitch in '{}', using 1.8", raw);
                    }
                }
                mimics.add(new Mimic(parts[0].trim(), parts[1].trim(), MathHelper.clamp_float(pitch, 0.4F, 2.0F)));
            }
        }
        mimicEntries = mimics.toArray(new Mimic[0]);
        PetBreeds.resolve(ModConfig.nepDisabledCatBreeds, ModConfig.nepDisabledDogBreeds, ModConfig.nepDisabledWolfColours,
                ModConfig.nepDisabledParrotVariants, ModConfig.nepDisabledCrowVariants);
    }

    /** Chance (0-1) that {@code stack} tames, or a negative value when it is not a taming item. */
    static double tameChance(ConfigItemRules rules, ItemStack stack) {
        return rules == null || stack == null ? -1.0D : rules.valueOf(stack);
    }

    /** Health {@code stack} restores, or a negative value when it is not a healing item. */
    static float healAmount(ConfigItemRules rules, ItemStack stack, float defaultAmount) {
        double value = rules == null || stack == null ? -1.0D : rules.valueOf(stack);
        if (value < 0.0D) return -1.0F;
        if (value > 0.0D) return (float) value;
        return stack.getItem() instanceof ItemFood ? ((ItemFood) stack.getItem()).func_150905_g(stack) : defaultAmount;
    }

    public static double catTameChance(ItemStack stack) {
        return tameChance(catTaming, stack);
    }

    public static float catHealAmount(ItemStack stack) {
        return healAmount(catHealing, stack, ModConfig.nepCatHealDefault);
    }

    public static double dogTameChance(ItemStack stack) {
        return tameChance(dogTaming, stack);
    }

    public static float dogHealAmount(ItemStack stack) {
        return healAmount(dogHealing, stack, ModConfig.nepDogHealDefault);
    }

    /**
     * Sets a newborn's owner by rule: 0 wild, 1 the parent's owner (vanilla), 2 the player who bred the parents
     * (either parent's), else the parent's owner. Only babies of tamed parents are touched, as in vanilla.
     */
    public static void applyNewbornOwner(EntityTameable parent, EntityAgeable otherParent, EntityTameable baby, int rule) {
        if (baby == null || !parent.isTamed()) return;
        if (rule == 0) {
            baby.setTamed(false);
            baby.func_152115_b("");
            return;
        }
        String owner = parent.func_152113_b();
        if (rule == 2) {
            EntityPlayer breeder = parent.func_146083_cb();
            if (breeder == null && otherParent instanceof EntityAnimal) breeder = ((EntityAnimal) otherParent).func_146083_cb();
            if (breeder != null) owner = breeder.getUniqueID().toString();
        }
        if (owner != null && !owner.trim().isEmpty()) {
            baby.func_152115_b(owner);
            baby.setTamed(true);
        }
    }

    /** Uses one of the held item, as vanilla feeding does. */
    public static void consumeHeld(EntityPlayer player, ItemStack stack) {
        if (player.capabilities.isCreativeMode) return;
        if (--stack.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }

    static Mimic mimicFor(Entity entity) {
        return MIMIC_BY_CLASS.get(entity.getClass());
    }

    static Mimic randomMimic(java.util.Random random) {
        return mimicEntries.length == 0 ? null : mimicEntries[random.nextInt(mimicEntries.length)];
    }

    static final class Mimic {
        static final Mimic NONE = new Mimic("", "", 1.0F);
        final String entity;
        final String sound;
        final float pitch;

        Mimic(String entity, String sound, float pitch) {
            this.entity = entity;
            this.sound = sound;
            this.pitch = pitch;
        }
    }
}
