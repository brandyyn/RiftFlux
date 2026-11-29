package com.voidsrift.riftflux.blessings;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import com.voidsrift.riftflux.ModConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class BlessingHelper {
    public static final String NBT_BLESSING = "Blessing";
    public static final String NBT_BLESSING_ACTIVE = "BlessingActive";
    public static final String NBT_BLESSING_COOLDOWN = "BlessingCooldownEnd";
    public static final String NBT_BLESSING_COUNTER = "BlessingCounter";
    public static final String NBT_BLESSING_TIMER = "BlessingActiveSince";
    public static final String NBT_NINJA_INVIS_COOLDOWN = "BlessingNinjaInvisCooldownEnd";
    public static final String NBT_NINJA_DAMAGE_BOOST_TICK = "BlessingNinjaDamageBoostTick";
    public static final String NBT_BLESSING_PILLAR_X = "BlessingPillarX";
    public static final String NBT_BLESSING_PILLAR_Y = "BlessingPillarY";
    public static final String NBT_BLESSING_PILLAR_Z = "BlessingPillarZ";
    public static final String NBT_BLESSING_PILLAR_DIM = "BlessingPillarDim";
    public static final String NBT_STARTING_BLESSING_PROCESSED = "StartingBlessingProcessed";

    public static final String[] BLESSINGS = new String[] {
            "Miner",
            "Lumberjack",
            "Warrior",
            "Hunter",
            "Swamp",
            "Thief",
            "Gambler",
            "Drunk",
            "Ninja",
            "Mechanic",
            "Alchemist",
            "Scout",
            "Guardian",
            "Vampire",
            "Inferno",
            "Diver",
            "Berserker",
            "Rogue",
            "Panther",
            "Porcupine"
    };

    private BlessingHelper() {
    }

    public static String getBlessing(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        NBTTagCompound tag = player.getEntityData();
        if (!tag.hasKey(NBT_BLESSING)) {
            NBTTagCompound persisted = getPersisted(player, false);
            if (persisted != null && persisted.hasKey(NBT_BLESSING)) {
                String persistedBlessing = persisted.getString(NBT_BLESSING);
                if (persistedBlessing != null && !persistedBlessing.isEmpty()) {
                    tag.setString(NBT_BLESSING, persistedBlessing);
                    copyPersistedSource(persisted, tag);
                } else {
                    return null;
                }
            } else {
                return null;
            }
        }
        String blessing = tag.getString(NBT_BLESSING);
        if ("Loner".equals(blessing)) {
            blessing = "Rogue";
            tag.setString(NBT_BLESSING, blessing);
        }
        return blessing;
    }

    public static String getPersistedBlessing(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        NBTTagCompound persisted = getPersisted(player, false);
        if (persisted == null || !persisted.hasKey(NBT_BLESSING)) {
            return null;
        }
        String blessing = persisted.getString(NBT_BLESSING);
        if (blessing == null || blessing.isEmpty()) {
            return null;
        }
        if ("Loner".equals(blessing)) {
            blessing = "Rogue";
        }
        return blessing;
    }

    public static boolean isBlessingEnabled(String blessing) {
        return ModConfig.isBlessingEnabled(blessing);
    }

    public static boolean hasBlessing(EntityPlayer player) {
        return getBlessing(player) != null;
    }

    public static void setBlessing(EntityPlayer player, String blessing) {
        if (player == null || blessing == null) {
            return;
        }
        if ("Loner".equals(blessing)) {
            blessing = "Rogue";
        }
        player.getEntityData().setString(NBT_BLESSING, blessing);
        NBTTagCompound persisted = getPersisted(player, true);
        if (persisted != null) {
            persisted.setString(NBT_BLESSING, blessing);
        }
        // After both copies are written: the in-memory mirror re-reads them.
        BlessingEvents.onBlessingChanged(player);
    }

    public static void clearBlessing(EntityPlayer player) {
        if (player == null) {
            return;
        }
        player.getEntityData().removeTag(NBT_BLESSING);
        NBTTagCompound persisted = getPersisted(player, false);
        if (persisted != null) {
            persisted.removeTag(NBT_BLESSING);
        }
        // After both copies are removed, or the mirror would fall back to the persisted copy and keep the old blessing.
        BlessingEvents.onBlessingChanged(player);
    }

    public static void resetBlessingState(EntityPlayer player) {
        if (player == null) {
            return;
        }
        setActive(player, false);
        setCooldown(player, 0);
        setCounter(player, 0);
        setTimer(player, 0);
    }

    public static void setBlessingSource(EntityPlayer player, int x, int y, int z, int dim) {
        if (player == null) {
            return;
        }
        NBTTagCompound tag = player.getEntityData();
        tag.setInteger(NBT_BLESSING_PILLAR_X, x);
        tag.setInteger(NBT_BLESSING_PILLAR_Y, y);
        tag.setInteger(NBT_BLESSING_PILLAR_Z, z);
        tag.setInteger(NBT_BLESSING_PILLAR_DIM, dim);
        NBTTagCompound persisted = getPersisted(player, true);
        if (persisted != null) {
            persisted.setInteger(NBT_BLESSING_PILLAR_X, x);
            persisted.setInteger(NBT_BLESSING_PILLAR_Y, y);
            persisted.setInteger(NBT_BLESSING_PILLAR_Z, z);
            persisted.setInteger(NBT_BLESSING_PILLAR_DIM, dim);
        }
    }

    public static void clearBlessingSource(EntityPlayer player) {
        if (player == null) {
            return;
        }
        NBTTagCompound tag = player.getEntityData();
        tag.removeTag(NBT_BLESSING_PILLAR_X);
        tag.removeTag(NBT_BLESSING_PILLAR_Y);
        tag.removeTag(NBT_BLESSING_PILLAR_Z);
        tag.removeTag(NBT_BLESSING_PILLAR_DIM);
        NBTTagCompound persisted = getPersisted(player, false);
        if (persisted != null) {
            persisted.removeTag(NBT_BLESSING_PILLAR_X);
            persisted.removeTag(NBT_BLESSING_PILLAR_Y);
            persisted.removeTag(NBT_BLESSING_PILLAR_Z);
            persisted.removeTag(NBT_BLESSING_PILLAR_DIM);
        }
    }

    public static boolean hasBlessingSource(EntityPlayer player) {
        if (player == null) {
            return false;
        }
        NBTTagCompound tag = player.getEntityData();
        return tag.hasKey(NBT_BLESSING_PILLAR_X)
                && tag.hasKey(NBT_BLESSING_PILLAR_Y)
                && tag.hasKey(NBT_BLESSING_PILLAR_Z)
                && tag.hasKey(NBT_BLESSING_PILLAR_DIM);
    }

    public static boolean isBlessingSource(EntityPlayer player, int x, int y, int z, int dim) {
        if (!hasBlessingSource(player)) {
            return false;
        }
        NBTTagCompound tag = player.getEntityData();
        return tag.getInteger(NBT_BLESSING_PILLAR_X) == x
                && tag.getInteger(NBT_BLESSING_PILLAR_Y) == y
                && tag.getInteger(NBT_BLESSING_PILLAR_Z) == z
                && tag.getInteger(NBT_BLESSING_PILLAR_DIM) == dim;
    }

    public static boolean isActive(EntityPlayer player) {
        if (player == null) {
            return false;
        }
        return player.getEntityData().getBoolean(NBT_BLESSING_ACTIVE);
    }

    public static void setActive(EntityPlayer player, boolean active) {
        if (player == null) {
            return;
        }
        NBTTagCompound tag = player.getEntityData();
        if (!tag.hasKey(NBT_BLESSING_ACTIVE) || tag.getBoolean(NBT_BLESSING_ACTIVE) != active) {
            tag.setBoolean(NBT_BLESSING_ACTIVE, active);
        }
    }

    /** Remaining blessing cooldown. Stored as the world tick it ends, so nothing counts it down. */
    public static int getCooldown(EntityPlayer player) {
        return remainingTicks(player, NBT_BLESSING_COOLDOWN);
    }

    public static void setCooldown(EntityPlayer player, int ticks) {
        setDeadline(player, NBT_BLESSING_COOLDOWN, ticks);
    }

    /** Remaining Ninja invisibility cooldown, stored as the world tick it ends. */
    public static int getNinjaCooldown(EntityPlayer player) {
        return remainingTicks(player, NBT_NINJA_INVIS_COOLDOWN);
    }

    public static void setNinjaCooldown(EntityPlayer player, int ticks) {
        setDeadline(player, NBT_NINJA_INVIS_COOLDOWN, ticks);
    }

    private static int remainingTicks(EntityPlayer player, String key) {
        if (player == null) {
            return 0;
        }
        long remaining = player.getEntityData().getLong(key) - player.worldObj.getTotalWorldTime();
        return remaining > 0L ? (int) Math.min(Integer.MAX_VALUE, remaining) : 0;
    }

    /** Stores now + ticks; 0 clears it. Rewriting the same remaining time leaves the stored tick unchanged. */
    private static void setDeadline(EntityPlayer player, String key, int ticks) {
        if (player == null) {
            return;
        }
        NBTTagCompound tag = player.getEntityData();
        if (ticks <= 0) {
            if (tag.hasKey(key)) {
                tag.removeTag(key);
            }
            return;
        }
        long end = player.worldObj.getTotalWorldTime() + ticks;
        if (tag.getLong(key) != end) {
            tag.setLong(key, end);
        }
    }

    public static int getCounter(EntityPlayer player) {
        if (player == null) {
            return 0;
        }
        return player.getEntityData().getInteger(NBT_BLESSING_COUNTER);
    }

    public static void setCounter(EntityPlayer player, int counter) {
        if (player == null) {
            return;
        }
        int value = Math.max(0, counter);
        NBTTagCompound tag = player.getEntityData();
        if (!tag.hasKey(NBT_BLESSING_COUNTER) || tag.getInteger(NBT_BLESSING_COUNTER) != value) {
            tag.setInteger(NBT_BLESSING_COUNTER, value);
        }
    }

    /**
     * Ticks the blessing has been active, counting the tick it started as 1. Stored as the start tick, so it is
     * written once when the blessing activates instead of every tick.
     */
    public static int getTimer(EntityPlayer player) {
        if (player == null || !player.getEntityData().hasKey(NBT_BLESSING_TIMER)) {
            return 0;
        }
        return (int) (player.worldObj.getTotalWorldTime() - player.getEntityData().getLong(NBT_BLESSING_TIMER) + 1L);
    }

    /** 0 stops the timer; a positive value starts it if it is not already running (a running timer keeps its start). */
    public static void setTimer(EntityPlayer player, int timer) {
        if (player == null) {
            return;
        }
        NBTTagCompound tag = player.getEntityData();
        if (timer <= 0) {
            if (tag.hasKey(NBT_BLESSING_TIMER)) {
                tag.removeTag(NBT_BLESSING_TIMER);
            }
        } else if (!tag.hasKey(NBT_BLESSING_TIMER)) {
            tag.setLong(NBT_BLESSING_TIMER, player.worldObj.getTotalWorldTime() - timer + 1L);
        }
    }

    public static void ensureBlessingState(EntityPlayer player) {
        if (player == null) {
            return;
        }
        NBTTagCompound tag = player.getEntityData();
        if (!tag.hasKey(NBT_BLESSING_ACTIVE)) {
            tag.setBoolean(NBT_BLESSING_ACTIVE, false);
        }
        if (!tag.hasKey(NBT_BLESSING_COUNTER)) {
            tag.setInteger(NBT_BLESSING_COUNTER, 0);
        }
    }

    public static void ensurePersistedBlessing(EntityPlayer player) {
        if (player == null) {
            return;
        }
        NBTTagCompound tag = player.getEntityData();
        if (!tag.hasKey(NBT_BLESSING)) {
            return;
        }
        String blessing = tag.getString(NBT_BLESSING);
        if (blessing == null || blessing.isEmpty()) {
            return;
        }
        NBTTagCompound persisted = getPersisted(player, true);
        if (!persisted.hasKey(NBT_BLESSING)) {
            persisted.setString(NBT_BLESSING, blessing);
        }
        if (tag.hasKey(NBT_BLESSING_PILLAR_X)) {
            persisted.setInteger(NBT_BLESSING_PILLAR_X, tag.getInteger(NBT_BLESSING_PILLAR_X));
        }
        if (tag.hasKey(NBT_BLESSING_PILLAR_Y)) {
            persisted.setInteger(NBT_BLESSING_PILLAR_Y, tag.getInteger(NBT_BLESSING_PILLAR_Y));
        }
        if (tag.hasKey(NBT_BLESSING_PILLAR_Z)) {
            persisted.setInteger(NBT_BLESSING_PILLAR_Z, tag.getInteger(NBT_BLESSING_PILLAR_Z));
        }
        if (tag.hasKey(NBT_BLESSING_PILLAR_DIM)) {
            persisted.setInteger(NBT_BLESSING_PILLAR_DIM, tag.getInteger(NBT_BLESSING_PILLAR_DIM));
        }
    }

    public static boolean hasProcessedStartingBlessing(EntityPlayer player) {
        if (player == null) {
            return false;
        }
        NBTTagCompound persisted = getPersisted(player, false);
        return persisted != null && persisted.getBoolean(NBT_STARTING_BLESSING_PROCESSED);
    }

    public static void markStartingBlessingProcessed(EntityPlayer player) {
        if (player == null) {
            return;
        }
        NBTTagCompound persisted = getPersisted(player, true);
        if (persisted != null) {
            persisted.setBoolean(NBT_STARTING_BLESSING_PROCESSED, true);
        }
        player.getEntityData().setBoolean(NBT_STARTING_BLESSING_PROCESSED, true);
    }

    public static boolean isLikelyFirstJoin(EntityPlayer player) {
        if (player == null) {
            return false;
        }
        NBTTagCompound persisted = getPersisted(player, false);
        if (persisted == null) {
            return true;
        }
        return persisted.func_150296_c().isEmpty();
    }

    private static NBTTagCompound getPersisted(EntityPlayer player, boolean create) {
        if (player == null) {
            return null;
        }
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
            if (!create) {
                return null;
            }
            data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        }
        return data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    private static void copyPersistedSource(NBTTagCompound persisted, NBTTagCompound target) {
        if (persisted.hasKey(NBT_BLESSING_PILLAR_X)) {
            target.setInteger(NBT_BLESSING_PILLAR_X, persisted.getInteger(NBT_BLESSING_PILLAR_X));
        }
        if (persisted.hasKey(NBT_BLESSING_PILLAR_Y)) {
            target.setInteger(NBT_BLESSING_PILLAR_Y, persisted.getInteger(NBT_BLESSING_PILLAR_Y));
        }
        if (persisted.hasKey(NBT_BLESSING_PILLAR_Z)) {
            target.setInteger(NBT_BLESSING_PILLAR_Z, persisted.getInteger(NBT_BLESSING_PILLAR_Z));
        }
        if (persisted.hasKey(NBT_BLESSING_PILLAR_DIM)) {
            target.setInteger(NBT_BLESSING_PILLAR_DIM, persisted.getInteger(NBT_BLESSING_PILLAR_DIM));
        }
    }

    public static String getRandomBlessing(Random rand, boolean allowInferno) {
        if (rand == null) {
            rand = new Random();
        }
        if (BLESSINGS.length == 0) {
            return null;
        }
        List<String> allowed = new ArrayList<String>();
        for (String blessing : BLESSINGS) {
            if (!allowInferno && "Inferno".equals(blessing)) {
                continue;
            }
            if (!isBlessingEnabled(blessing)) {
                continue;
            }
            allowed.add(blessing);
        }
        if (allowed.isEmpty()) {
            return null;
        }
        return allowed.get(rand.nextInt(allowed.size()));
    }

    public static int getBlessingIndex(String blessing) {
        if (blessing == null) {
            return -1;
        }
        for (int i = 0; i < BLESSINGS.length; i++) {
            if (blessing.equals(BLESSINGS[i])) {
                return i;
            }
        }
        return -1;
    }

    public static String getNameKey(String blessing) {
        String suffix = toBlessingKeySuffix(blessing);
        if (suffix.isEmpty()) {
            return "";
        }
        return "blessing.riftflux.name." + suffix;
    }

    public static String getDescriptionKey(String blessing) {
        String suffix = toBlessingKeySuffix(blessing);
        if (suffix.isEmpty()) {
            return "";
        }
        return "blessing.riftflux.desc." + suffix;
    }

    public static String getDisplayName(String blessing) {
        if (blessing == null || blessing.isEmpty()) {
            return "";
        }
        String key = getNameKey(blessing);
        if (key.isEmpty()) {
            return blessing;
        }
        String translated = StatCollector.translateToLocal(key);
        if (translated == null || translated.isEmpty() || key.equals(translated)) {
            return blessing;
        }
        return translated;
    }

    public static String getLocalizedTitle(String blessing) {
        if (blessing == null || blessing.isEmpty()) {
            return "";
        }
        String localizedName = getDisplayName(blessing);
        String key = "blessing.riftflux.title";
        return StatCollector.translateToLocalFormatted(key, localizedName);
    }

    public static String getDescription(String blessing) {
        if ("Mechanic".equals(blessing)) {
            String key = getDescriptionKey(blessing);
            String translated = StatCollector.translateToLocalFormatted(
                    key,
                    formatPercent(ModConfig.blessingMechanicExplosionDamageReductionPercent)
            );
            if (translated != null && !translated.isEmpty() && !key.equals(translated)) {
                return translated;
            }
            return "";
        }
        if ("Vampire".equals(blessing)) {
            String key = getDescriptionKey(blessing);
            String translated = StatCollector.translateToLocalFormatted(key, formatPercent(ModConfig.blessingVampireHealPercent));
            if (translated != null && !translated.isEmpty() && !key.equals(translated)) {
                return translated;
            }
            return "";
        }
        String key = getDescriptionKey(blessing);
        if (!key.isEmpty()) {
            String translated = StatCollector.translateToLocal(key);
            if (translated != null && !translated.isEmpty() && !key.equals(translated)) {
                return translated;
            }
        }
        return "";
    }

    private static String formatPercent(float value) {
        if (value == (long) value) {
            return String.format(Locale.ROOT, "%d", (long) value);
        }
        String out = String.format(Locale.ROOT, "%.2f", value);
        while (out.endsWith("0")) {
            out = out.substring(0, out.length() - 1);
        }
        if (out.endsWith(".")) {
            out = out.substring(0, out.length() - 1);
        }
        return out;
    }

    private static String toBlessingKeySuffix(String blessing) {
        if (blessing == null) {
            return "";
        }
        String normalized = blessing.trim().toLowerCase(Locale.ROOT);
        if (normalized.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder(normalized.length());
        for (int i = 0; i < normalized.length(); i++) {
            char c = normalized.charAt(i);
            if (c >= 'a' && c <= 'z') {
                out.append(c);
            } else if (c >= '0' && c <= '9') {
                out.append(c);
            } else {
                out.append('_');
            }
        }
        return out.toString();
    }
}
