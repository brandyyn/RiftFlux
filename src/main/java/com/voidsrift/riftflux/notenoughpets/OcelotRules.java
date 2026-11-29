package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigResolver;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAITargetNonTamed;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Wild ocelot and stray cat behaviour options. An ocelot is a "cat" when it wears a cat breed (tame skin above 0);
 * the plain ocelot uses the Ocelot* options. Tamed ones are pets and are left to the pet systems.
 */
public final class OcelotRules {
    private static final byte OCELOT_PREY = 1;
    private static final byte CAT_PREY = 2;

    /** Which hunter lists name each class (its own entry or a listed superclass). Config is fixed after load. */
    private static final ClassValue<Byte> PREY_BY_CLASS = new ClassValue<Byte>() {
        @Override
        protected Byte computeValue(Class<?> type) {
            byte bits = 0;
            for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
                if (ConfigResolver.matchesConfiguredEntityClass(c, ModConfig.nepOcelotPrey)) bits |= OCELOT_PREY;
                if (ConfigResolver.matchesConfiguredEntityClass(c, ModConfig.nepCatPrey)) bits |= CAT_PREY;
            }
            return Byte.valueOf(bits);
        }
    };

    private OcelotRules() {
    }

    public static boolean isCat(EntityOcelot ocelot) {
        return ocelot.getTameSkin() != PetBreeds.Cat.OCELOT.ordinal();
    }

    static boolean isPrey(EntityOcelot hunter, Entity target) {
        byte bits = PREY_BY_CLASS.get(target.getClass()).byteValue();
        return (bits & (isCat(hunter) ? CAT_PREY : OCELOT_PREY)) != 0;
    }

    public static boolean retaliates(EntityOcelot ocelot) {
        return isCat(ocelot) ? ModConfig.nepCatRetaliate : ModConfig.nepOcelotRetaliate;
    }

    public static boolean breedsWild(EntityOcelot ocelot) {
        return isCat(ocelot) ? ModConfig.nepCatWildBreeding : ModConfig.nepOcelotWildBreeding;
    }

    /** Kittens to spawn with a newly spawned wild ocelot or stray cat, by the configured chance; 0 for none. */
    public static int rollKittens(EntityOcelot ocelot) {
        boolean cat = isCat(ocelot);
        int chance = cat ? ModConfig.nepCatKittenChance : ModConfig.nepOcelotKittenChance;
        if (chance <= 0 || ocelot.getRNG().nextInt(100) >= chance) return 0;
        int min = cat ? ModConfig.nepCatKittenMin : ModConfig.nepOcelotKittenMin;
        int max = Math.max(min, cat ? ModConfig.nepCatKittenMax : ModConfig.nepOcelotKittenMax);
        return min + ocelot.getRNG().nextInt(max - min + 1);
    }

    /**
     * Replaces the vanilla chicken hunt: untamed ocelots target any living mob on their configured prey list. The
     * search runs on the hunt chance roll only; the per-class lookup is cached.
     */
    public static final class PreyTarget extends EntityAITargetNonTamed {
        private final EntityOcelot ocelot;

        public PreyTarget(EntityOcelot ocelot) {
            super(ocelot, EntityLiving.class, 1, false);
            this.ocelot = ocelot;
        }

        @Override
        public boolean shouldExecute() {
            if (ocelot.isTamed()) return false;
            int chance = isCat(ocelot) ? ModConfig.nepCatHuntChance : ModConfig.nepOcelotHuntChance;
            return ocelot.getRNG().nextInt(chance) == 0 && super.shouldExecute();
        }

        @Override
        protected boolean isSuitableTarget(EntityLivingBase target, boolean ignoreDisabledDamage) {
            return isPrey(ocelot, target) && super.isSuitableTarget(target, ignoreDisabledDamage);
        }
    }

    /** Untamed ocelots and stray cats turn on whatever hurt them, when their FightBack option is on. */
    public static final class WildRetaliate extends EntityAIHurtByTarget {
        private final EntityOcelot ocelot;

        public WildRetaliate(EntityOcelot ocelot) {
            super(ocelot, false);
            this.ocelot = ocelot;
        }

        @Override
        public boolean shouldExecute() {
            return !ocelot.isTamed() && retaliates(ocelot) && super.shouldExecute();
        }
    }

    /**
     * The vanilla flee-from-players task, held back while the ocelot is fighting a player. Prey never includes
     * players, so a player attack target always comes from WildRetaliate; the target clears when the fight ends.
     */
    public static final class WaryAvoid extends EntityAIAvoidEntity {
        private final EntityCreature creature;

        public WaryAvoid(EntityCreature creature, Class<?> avoid, float distance, double farSpeed, double nearSpeed) {
            super(creature, avoid, distance, farSpeed, nearSpeed);
            this.creature = creature;
        }

        @Override
        public boolean shouldExecute() {
            EntityLivingBase target = creature.getAttackTarget();
            if (target instanceof EntityPlayer && target.isEntityAlive()) return false;
            return super.shouldExecute();
        }
    }

}
