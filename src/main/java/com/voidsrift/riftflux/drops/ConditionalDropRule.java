package com.voidsrift.riftflux.drops;

import com.voidsrift.riftflux.util.ConfigResolver;
import net.minecraft.entity.Entity;
import com.voidsrift.riftflux.mixinhooks.ISpawnerOrigin;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraftforge.oredict.OreDictionary;

import java.util.Random;

/**
 * One parsed ConditionalDropRules entry. Fields are assigned only by the parser and never
 * change after the rule is published to the event handler.
 */
final class ConditionalDropRule {
    static final int MODE_ONLY = 0;
    static final int MODE_DENY = 1;
    static final int MODE_ADD = 2;
    static final int MODE_REPLACE = 3;
    static final int MODE_XP = 4;

    static final int CAUSE_EXPLOSION = 1;
    static final int CAUSE_FIRE = 1 << 1;
    static final int CAUSE_PROJECTILE = 1 << 2;
    static final int CAUSE_MAGIC = 1 << 3;

    /** Tri-state for baby=, named= and spawned= conditions. */
    static final int FLAG_ANY = -1;
    static final int FLAG_NO = 0;
    static final int FLAG_YES = 1;

    String[] victims;
    /** True when the mob list contains "*": every non-player living entity. */
    boolean anyVictim;
    int mode = -1;
    /** Null matches every item (only/deny/replace with "any"). */
    Item item;
    /** Ore dictionary members for an ore:name item, copied once at load; null otherwise. */
    ItemStack[] oreStacks;
    /** -1 matches every metadata value for only/deny/replace. */
    int meta = -1;
    int minCount = 1;
    int maxCount = 1;
    double chancePercent = 100.0D;
    /** Up to this many extra items per Looting level for mode=add. */
    int lootingPerLevel;
    /** Replacement item for mode=replace; the original stack size is kept. */
    Item replaceItem;
    int replaceMeta;
    /** Display name/lore built once at parse time; copied onto add and replace outputs. Null when unused. */
    NBTTagCompound outputTag;
    /** Multiplier for mode=xp; several matching xp rules multiply together. */
    float xpMultiplier = 1.0F;

    boolean killerPlayer;
    boolean killerNone;
    /** Null when the rule names no killer entities; config names are matched once per class. */
    ClassValue<Boolean> killerClasses;
    int causeFlags;
    /** Exact DamageSource.damageType values; compared with equals, no normalization at death time. */
    String[] causeTypes = new String[0];
    boolean requireRecentlyHit;
    int baby = FLAG_ANY;
    int named = FLAG_ANY;
    /** FLAG_YES: spawned by a mob spawner block; FLAG_NO: any other origin. */
    int spawner = FLAG_ANY;
    /** Null when the rule has no dimension condition. */
    int[] dimensions;

    private boolean hasKillerCondition;
    private boolean hasCauseCondition;

    void setKillerEntities(final String[] killerEntities) {
        this.killerClasses = killerEntities.length == 0 ? null : new ClassValue<Boolean>() {
            @Override
            protected Boolean computeValue(Class<?> type) {
                return ConfigResolver.matchesConfiguredEntityClass(type, killerEntities);
            }
        };
    }

    /** Called once by the parser after every field is assigned. */
    void finish() {
        this.hasKillerCondition = this.killerPlayer || this.killerNone || this.killerClasses != null;
        this.hasCauseCondition = this.causeFlags != 0 || this.causeTypes.length > 0;
    }

    /** Cheapest checks first: field reads, then killer class lookup, then damage source. */
    boolean conditionMatches(EntityLivingBase victim, DamageSource source, Entity killer, boolean recentlyHit) {
        if (this.requireRecentlyHit && !recentlyHit) {
            return false;
        }
        if (this.baby != FLAG_ANY && victim.isChild() != (this.baby == FLAG_YES)) {
            return false;
        }
        if (this.named != FLAG_ANY && isNamed(victim) != (this.named == FLAG_YES)) {
            return false;
        }
        if (this.spawner != FLAG_ANY && isFromSpawner(victim) != (this.spawner == FLAG_YES)) {
            return false;
        }
        if (this.dimensions != null && !this.dimensionMatches(victim.dimension)) {
            return false;
        }
        if (this.hasKillerCondition && !this.killerMatches(killer)) {
            return false;
        }
        return !this.hasCauseCondition || this.causeMatches(source);
    }

    private static boolean isNamed(EntityLivingBase victim) {
        return victim instanceof EntityLiving && ((EntityLiving) victim).hasCustomNameTag();
    }

    /** Without the spawner-origin mixin (no rule uses spawned=), nothing implements the hook. */
    private static boolean isFromSpawner(EntityLivingBase victim) {
        return victim instanceof ISpawnerOrigin && ((ISpawnerOrigin) victim).riftflux$isFromSpawner();
    }

    /** New output stack with the rule's display tag, if any. */
    ItemStack createOutput(Item outputItem, int count, int outputMeta) {
        ItemStack stack = new ItemStack(outputItem, count, outputMeta);
        if (this.outputTag != null) {
            stack.setTagCompound((NBTTagCompound) this.outputTag.copy());
        }
        return stack;
    }

    private boolean dimensionMatches(int dimension) {
        for (int allowed : this.dimensions) {
            if (allowed == dimension) {
                return true;
            }
        }
        return false;
    }

    private boolean killerMatches(Entity killer) {
        if (killer == null) {
            return this.killerNone;
        }
        if (this.killerPlayer && killer instanceof EntityPlayer) {
            return true;
        }
        return this.killerClasses != null && this.killerClasses.get(killer.getClass());
    }

    private boolean causeMatches(DamageSource source) {
        if (source == null) {
            return false;
        }
        int flags = this.causeFlags;
        if ((flags & CAUSE_EXPLOSION) != 0 && source.isExplosion()
                || (flags & CAUSE_FIRE) != 0 && source.isFireDamage()
                || (flags & CAUSE_PROJECTILE) != 0 && source.isProjectile()
                || (flags & CAUSE_MAGIC) != 0 && source.isMagicDamage()) {
            return true;
        }
        String type = source.getDamageType();
        for (String causeType : this.causeTypes) {
            if (causeType.equals(type)) {
                return true;
            }
        }
        return false;
    }

    /** Rolls chance=; a rule at 100% never consumes a random number. */
    boolean rollChance(Random random) {
        return this.chancePercent >= 100.0D || random.nextDouble() * 100.0D < this.chancePercent;
    }

    boolean itemMatches(ItemStack stack) {
        if (this.oreStacks != null) {
            Item stackItem = stack.getItem();
            int damage = stack.getItemDamage();
            for (ItemStack ore : this.oreStacks) {
                if (ore.getItem() == stackItem
                        && (ore.getItemDamage() == OreDictionary.WILDCARD_VALUE || ore.getItemDamage() == damage)) {
                    return true;
                }
            }
            return false;
        }
        if (this.item == null) {
            return true;
        }
        return stack.getItem() == this.item && (this.meta < 0 || stack.getItemDamage() == this.meta);
    }
}
