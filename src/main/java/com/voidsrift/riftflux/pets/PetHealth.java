package com.voidsrift.riftflux.pets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigResolver;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.UUID;

/**
 * Pet max health (pets.petHealthMultiplier / pets.petMaxHealth). Applied once, when a mob first becomes a roster
 * pet, as a max-health attribute modifier: modifiers are saved with the mob and survive code that resets the base
 * value (a tamed wolf sets its base to 20 on every load).
 */
public final class PetHealth {
    private static final UUID MODIFIER_ID = UUID.fromString("5d2f7f1e-8a41-4a8c-9d57-6f0b1c3e2a91");
    private static final Logger LOG = LogManager.getLogger("RiftFlux/PetHealth");

    private static ConfigResolver.CompiledEntityFilter[] filters;
    private static double[] healthValues;

    private PetHealth() {
    }

    /** Adds the pet health modifier unless the pet already has it; a newly boosted pet is healed to full. */
    public static void apply(EntityLivingBase pet) {
        IAttributeInstance maxHealth = pet.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        if (maxHealth == null) {
            return;
        }
        com.voidsrift.riftflux.enemies.EnemyScaling.removeGlobalHealth(pet);
        if (maxHealth.getModifier(MODIFIER_ID) != null) {
            return;
        }
        double base = maxHealth.getBaseValue();
        double exact = configuredHealth(pet);
        AttributeModifier modifier;
        if (exact > 0.0D) {
            modifier = new AttributeModifier(MODIFIER_ID, "RiftFlux pet health", exact - base, 0);
        } else {
            double multiplier = ModConfig.petHealthMultiplier;
            if (multiplier == 1.0D) {
                return;
            }
            modifier = new AttributeModifier(MODIFIER_ID, "RiftFlux pet health", multiplier - 1.0D, 1);
        }
        maxHealth.applyModifier(modifier);
        pet.setHealth(pet.getMaxHealth());
    }

    private static double configuredHealth(EntityLivingBase pet) {
        if (filters == null) {
            compile();
        }
        for (int i = 0; i < filters.length; i++) {
            if (filters[i].matches(pet)) {
                return healthValues[i];
            }
        }
        return -1.0D;
    }

    private static synchronized void compile() {
        String[] entries = ModConfig.petMaxHealth == null ? new String[0] : ModConfig.petMaxHealth;
        ConfigResolver.CompiledEntityFilter[] outFilters = new ConfigResolver.CompiledEntityFilter[entries.length];
        double[] outValues = new double[entries.length];
        int count = 0;
        for (String raw : entries) {
            String text = raw == null ? "" : raw.trim();
            int bar = text.lastIndexOf('|');
            if (bar <= 0) {
                if (!text.isEmpty()) {
                    LOG.warn("pets.petMaxHealth: expected mob|health, got \"{}\"", raw);
                }
                continue;
            }
            try {
                double value = Double.parseDouble(text.substring(bar + 1).trim());
                if (value <= 0.0D) {
                    throw new NumberFormatException();
                }
                outFilters[count] = ConfigResolver.compileEntityFilter(new String[]{text.substring(0, bar).trim()});
                outValues[count] = value;
                count++;
            } catch (NumberFormatException e) {
                LOG.warn("pets.petMaxHealth: health must be a number above 0 in \"{}\"", raw);
            }
        }
        healthValues = java.util.Arrays.copyOf(outValues, count);
        filters = java.util.Arrays.copyOf(outFilters, count);
    }
}
