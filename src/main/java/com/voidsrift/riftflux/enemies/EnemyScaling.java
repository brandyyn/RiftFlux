package com.voidsrift.riftflux.enemies;

import com.voidsrift.riftflux.morecreeps.util.ICreepsScalable;
import com.voidsrift.riftflux.pets.PetRosterService;
import com.voidsrift.riftflux.util.ConfigResolver;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.UUID;

/**
 * Mob health and armor (defense) multipliers ({@link EnemyScalingConfig}): global x group (boss, hostile, passive),
 * or an exact per-mob override. Never players or owned pets.
 */
public final class EnemyScaling {
    private static final UUID HEALTH_MODIFIER_ID = UUID.fromString("8e3b2c71-4f1d-4a2e-9b6c-3d5f7a1e0c42");
    private static final Logger LOG = LogManager.getLogger("RiftFlux/EnemyScaling");

    /** Multipliers depend only on the mob class (group and override entries), so they are resolved once per class. */
    private static final ClassValue<Slot> SLOTS = new ClassValue<Slot>() {
        @Override
        protected Slot computeValue(Class<?> type) {
            return new Slot();
        }
    };

    private static volatile Overrides overrides;

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.world.isRemote || !EnemyScalingConfig.healthActive
                || !(event.entity instanceof EntityLivingBase) || event.entity instanceof EntityPlayer) {
            return;
        }
        EntityLivingBase mob = (EntityLivingBase) event.entity;
        // Mobs read from saved data keep what they were saved with (a boosted mob saves its modifier).
        if (mob instanceof ICreepsScalable && ((ICreepsScalable) mob).riftflux$wasLoadedFromSave()) {
            return;
        }
        IAttributeInstance maxHealth = mob.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        if (maxHealth == null || maxHealth.getModifier(HEALTH_MODIFIER_ID) != null) {
            return;
        }
        double multiplier = resolve(mob).health;
        if (multiplier == 1.0D || PetRosterService.isOwnedPet(mob)) {
            return;
        }
        maxHealth.applyModifier(new AttributeModifier(HEALTH_MODIFIER_ID, "RiftFlux mob health", multiplier - 1.0D, 1));
        mob.setHealth(mob.getMaxHealth());
    }

    /** Pets use pets.petHealthMultiplier / petMaxHealth instead; drops the boost a wild mob spawned with. */
    public static void removeGlobalHealth(EntityLivingBase pet) {
        IAttributeInstance maxHealth = pet.getEntityAttribute(SharedMonsterAttributes.maxHealth);
        AttributeModifier modifier = maxHealth == null ? null : maxHealth.getModifier(HEALTH_MODIFIER_ID);
        if (modifier != null) {
            maxHealth.removeModifier(modifier);
            if (pet.getHealth() > pet.getMaxHealth()) {
                pet.setHealth(pet.getMaxHealth());
            }
        }
    }

    /**
     * The armor value a mob's damage reduction uses ((25 - armor) / 25): its own total, times its defense multiplier,
     * capped so it never blocks more than MobArmorCap (80% = 20 points).
     */
    public static int getArmorValue(EntityLivingBase entity, int armor) {
        if (armor <= 0) {
            return armor;
        }
        if (EnemyScalingConfig.defenseActive && !(entity instanceof EntityPlayer)) {
            double multiplier = resolve(entity).defense;
            if (multiplier != 1.0D && !PetRosterService.isOwnedPet(entity)) {
                armor = (int) Math.round(armor * multiplier);
            }
        }
        return Math.min(armor, (int) (com.voidsrift.riftflux.ModConfig.mobArmorCap * 25.0F));
    }

    private static Resolved resolve(EntityLivingBase mob) {
        Slot slot = SLOTS.get(mob.getClass());
        Resolved resolved = slot.resolved;
        int generation = EnemyScalingConfig.generation;
        if (resolved == null || resolved.generation != generation) {
            resolved = compute(mob, generation);
            slot.resolved = resolved;
        }
        return resolved;
    }

    private static Resolved compute(EntityLivingBase mob, int generation) {
        Overrides current = overrides;
        if (current == null || current.generation != generation) {
            current = new Overrides(generation);
            overrides = current;
        }
        double health;
        double defense;
        if (mob instanceof IBossDisplayData) {
            health = EnemyScalingConfig.healthMultiplierBoss;
            defense = EnemyScalingConfig.defenseMultiplierBoss;
        } else if (mob instanceof IMob || com.voidsrift.riftflux.morecreeps.MoreCreepsContent
                .getCreatureType(mob.getClass()) == EnumCreatureType.monster) {
            // More Creeps hostiles are not IMob; their spawn table lists them as monsters.
            health = EnemyScalingConfig.healthMultiplierHostile;
            defense = EnemyScalingConfig.defenseMultiplierHostile;
        } else {
            health = EnemyScalingConfig.healthMultiplierPassive;
            defense = EnemyScalingConfig.defenseMultiplierPassive;
        }
        health *= EnemyScalingConfig.healthMultiplier;
        defense *= EnemyScalingConfig.defenseMultiplier;
        health = override(current.healthFilters, current.healthValues, mob, health);
        defense = override(current.defenseFilters, current.defenseValues, mob, defense);
        return new Resolved(generation, health, defense);
    }

    private static double override(ConfigResolver.CompiledEntityFilter[] filters, double[] values,
                                   EntityLivingBase mob, double fallback) {
        for (int i = 0; i < filters.length; i++) {
            if (filters[i].matches(mob)) {
                return values[i];
            }
        }
        return fallback;
    }

    private static final class Slot {
        volatile Resolved resolved;
    }

    private static final class Resolved {
        final int generation;
        final double health;
        final double defense;

        Resolved(int generation, double health, double defense) {
            this.generation = generation;
            this.health = health;
            this.defense = defense;
        }
    }

    /** Compiled mob|multiplier override lists for one config generation. */
    private static final class Overrides {
        final int generation;
        ConfigResolver.CompiledEntityFilter[] healthFilters;
        double[] healthValues;
        ConfigResolver.CompiledEntityFilter[] defenseFilters;
        double[] defenseValues;

        Overrides(int generation) {
            this.generation = generation;
            String[] health = EnemyScalingConfig.healthMultiplierOverrides;
            String[] defense = EnemyScalingConfig.defenseMultiplierOverrides;
            healthFilters = new ConfigResolver.CompiledEntityFilter[health.length];
            healthValues = new double[health.length];
            int healthCount = compile(health, "HealthMultiplierOverrides", healthFilters, healthValues);
            healthFilters = java.util.Arrays.copyOf(healthFilters, healthCount);
            healthValues = java.util.Arrays.copyOf(healthValues, healthCount);
            defenseFilters = new ConfigResolver.CompiledEntityFilter[defense.length];
            defenseValues = new double[defense.length];
            int defenseCount = compile(defense, "DefenseMultiplierOverrides", defenseFilters, defenseValues);
            defenseFilters = java.util.Arrays.copyOf(defenseFilters, defenseCount);
            defenseValues = java.util.Arrays.copyOf(defenseValues, defenseCount);
        }

        private static int compile(String[] entries, String key, ConfigResolver.CompiledEntityFilter[] outFilters,
                                   double[] outValues) {
            int count = 0;
            for (String raw : entries) {
                String text = raw == null ? "" : raw.trim();
                int bar = text.lastIndexOf('|');
                if (bar <= 0) {
                    if (!text.isEmpty()) {
                        LOG.warn("{}: expected mob|multiplier, got \"{}\"", key, raw);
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
                    LOG.warn("{}: multiplier must be a number above 0 in \"{}\"", key, raw);
                }
            }
            return count;
        }
    }
}
