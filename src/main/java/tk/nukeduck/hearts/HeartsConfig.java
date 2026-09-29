/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraftforge.common.config.Configuration
 */
package tk.nukeduck.hearts;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.RiftFluxConfigSafety;
import com.voidsrift.riftflux.util.ConfiguredPotionEffectHelper;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.common.config.Configuration;

public class HeartsConfig {
    private static final String[] DEFAULT_GENERATION_COLOR_CHANCES = new String[]{
            "BLUE=0.001",
            "GREEN=0.001",
            "PURPLE=0.001",
            "ORANGE=0.001",
            "YELLOW=0.001",
            "CYAN=0.001",
            "MAGENTA=0.001",
            "WHITE=0.001",
            "BLACK=0.001",
            "GRAY=0.001",
            "LIME=0.001",
            "GOLD=0.001"
    };
    public Configuration config;
    private int maxHearts;
    private int heartsPerCrystal;
    private int miningLevel;
    private int genHeight;
    private int genChunkRarity;
    private float keptRate;
    private boolean oldModel;
    private boolean enchantmentGlint;
    private int[] generationColors = new int[0];
    private float[] generationColorChances = new float[0];
    private boolean heartLanternAuraEnabled;
    private float heartLanternAuraRadius;
    private String[] heartLanternAuraEffects = new String[0];
    private boolean starLanternAuraEnabled;
    private float starLanternAuraRadius;
    private String[] starLanternAuraEffects = new String[0];

    public HeartsConfig(File file) {
        RiftFluxConfigSafety.prepare(file);
        this.config = new Configuration(file);
    }

    public HeartsConfig load() {
        if (ModConfig.config != null) {
            this.maxHearts = ModConfig.heartCrystalMaxHearts;
            this.heartsPerCrystal = Math.max(1, ModConfig.heartCrystalHeartsPerCrystal);
            this.miningLevel = Math.max(0, ModConfig.heartCrystalMiningLevel);
            this.genHeight = ModConfig.heartCrystalGenHeight;
            this.genChunkRarity = ModConfig.heartCrystalGenChunkRarity;
            this.oldModel = ModConfig.heartCrystalOldModel;
            this.enchantmentGlint = ModConfig.heartCrystalEnchantmentGlint;
            this.generationColors = ModConfig.heartCrystalGenerationColors != null
                    ? ModConfig.heartCrystalGenerationColors.clone()
                    : new int[0];
            this.generationColorChances = ModConfig.heartCrystalGenerationColorChances != null
                    ? ModConfig.heartCrystalGenerationColorChances.clone()
                    : new float[0];
            this.heartLanternAuraEnabled = ModConfig.heartLanternAuraEnabled;
            this.heartLanternAuraRadius = Math.max(0.0f, ModConfig.heartLanternAuraRadius);
            this.heartLanternAuraEffects = ModConfig.heartLanternAuraEffects;
            this.starLanternAuraEnabled = ModConfig.starLanternAuraEnabled;
            this.starLanternAuraRadius = Math.max(0.0f, ModConfig.starLanternAuraRadius);
            this.starLanternAuraEffects = ModConfig.starLanternAuraEffects;
            return this;
        }

        RiftFluxConfigSafety.prepare(this.config);
        this.config.load();
        this.maxHearts = this.config.getInt("maxHearts", "general", 10, 0, Integer.MAX_VALUE, "Sets how many extra hearts a player can gain");
        this.heartsPerCrystal = this.config.getInt("heartsPerCrystal", "general", 2, 1, 20, "Sets how many hearts one consumed heart crystal grants");
        this.miningLevel = this.config.getInt("miningLevel", "general", 2, 0, 10, "Sets required pickaxe harvest level for heart crystal blocks. 2 = iron.");
        this.genHeight = this.config.getInt("genHeight", "general", 45, 1, 256, "Sets the height of heart crystal generation, from 0 (inclusive) to X (exclusive)");
        this.genChunkRarity = this.config.getInt("genChunkRarity", "general", 33, 0, 100000, "One heart crystal generation attempt per X chunks on average. Set to 0 for no spawning");
        this.keptRate = this.config.getFloat("keptRate", "general", 0.0f, 0.0f, 1.0f, "Sets the chance of retaining individual hearts upon death. 0.0F to always drop hearts, 1.0F to always keep them.");
        this.oldModel = this.config.getBoolean("oldModel", "general", false, "Enable this to use the old 3D model for heart crystals.");
        this.enchantmentGlint = this.config.getBoolean("enchantmentGlint", "general", true, "Show the enchantment glint on Heart Crystals and inside Heart Lanterns.");
        this.parseGenerationColorChances(this.config.getStringList(
                "generationColorChances",
                "general",
                DEFAULT_GENERATION_COLOR_CHANCES,
                "Alternate natural-generation colours. Format: colour=chance, where chance is 0.0-1.0; remaining chance stays red."
        ));
        this.heartLanternAuraEnabled = this.config.getBoolean("heartLanternAuraEnabled", "general", false, "If true, heart lanterns apply configurable potion effects in a radius.");
        this.heartLanternAuraRadius = this.config.getFloat("heartLanternAuraRadius", "general", 6.0f, 0.0f, 64.0f, "Radius around a heart lantern that receives the configured aura effects.");
        this.heartLanternAuraEffects = this.config.getStringList("heartLanternAuraEffects", "general", new String[]{"regeneration,2,4"}, "Format per entry: potionNameOrId,level,durationSeconds");
        this.starLanternAuraEnabled = this.config.getBoolean("starLanternAuraEnabled", "general", true, "If true, star lanterns apply configurable potion effects in a radius.");
        this.starLanternAuraRadius = this.config.getFloat("starLanternAuraRadius", "general", 6.0f, 0.0f, 64.0f, "Radius around a star lantern that receives the configured aura effects.");
        this.starLanternAuraEffects = this.config.getStringList("starLanternAuraEffects", "general", new String[]{"legendgearManaRegen,1,4"}, "Format per entry: potionNameOrId,level,durationSeconds");
        ModConfig.saveConfig();
        return this;
    }

    public int getMaxHearts() {
        return this.maxHearts;
    }

    public int getHeartsPerCrystal() {
        return this.heartsPerCrystal;
    }

    public int getMiningLevel() {
        return this.miningLevel;
    }

    public int getGenHeight() {
        return this.genHeight;
    }

    public int getGenChunkRarity() {
        return this.genChunkRarity;
    }

    public float getKeptRate() {
        return this.keptRate;
    }

    public boolean getOldModel() {
        return this.oldModel;
    }

    public boolean isEnchantmentGlintEnabled() {
        return this.enchantmentGlint;
    }

    public int getGeneratedHeartColor(Random random) {
        if (random == null || this.generationColors.length == 0) {
            return HeartColorData.NO_TINT;
        }
        float roll = random.nextFloat();
        float cumulative = 0.0F;
        int count = Math.min(this.generationColors.length, this.generationColorChances.length);
        for (int i = 0; i < count; i++) {
            cumulative += this.generationColorChances[i];
            if (roll < cumulative) {
                return this.generationColors[i];
            }
        }
        return HeartColorData.NO_TINT;
    }

    public boolean isHeartLanternAuraEnabled() {
        return this.heartLanternAuraEnabled;
    }

    public float getHeartLanternAuraRadius() {
        return this.heartLanternAuraRadius;
    }

    public List<LanternAuraEffect> getHeartLanternAuraEffects() {
        return this.parseLanternAuraEffects(this.heartLanternAuraEffects);
    }

    public boolean isStarLanternAuraEnabled() {
        return this.starLanternAuraEnabled;
    }

    public float getStarLanternAuraRadius() {
        return this.starLanternAuraRadius;
    }

    public List<LanternAuraEffect> getStarLanternAuraEffects() {
        return this.parseLanternAuraEffects(this.starLanternAuraEffects);
    }

    private List<LanternAuraEffect> parseLanternAuraEffects(String[] entries) {
        ArrayList<LanternAuraEffect> parsed = new ArrayList<LanternAuraEffect>();
        for (PotionEffect effect : ConfiguredPotionEffectHelper.parseEffects(entries)) {
            parsed.add(new LanternAuraEffect(
                    effect.getPotionID(),
                    effect.getAmplifier(),
                    effect.getDuration()
            ));
        }
        if (parsed.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(parsed);
    }

    private void parseGenerationColorChances(String[] entries) {
        IntArrayList colors = new IntArrayList();
        FloatArrayList chances = new FloatArrayList();
        float totalChance = 0.0F;
        if (entries != null) {
            for (String raw : entries) {
                if (raw == null) {
                    continue;
                }
                int separator = raw.lastIndexOf('=');
                if (separator <= 0 || separator >= raw.length() - 1) {
                    continue;
                }
                Integer color = ModConfig.parseRgbColorOrNull(raw.substring(0, separator));
                float chance;
                try {
                    chance = Float.parseFloat(raw.substring(separator + 1).trim());
                } catch (NumberFormatException ignored) {
                    continue;
                }
                if (color == null || Float.isNaN(chance) || Float.isInfinite(chance) || chance <= 0.0F) {
                    continue;
                }
                colors.add(color.intValue() & 0xFFFFFF);
                chances.add(Math.min(1.0F, chance));
                totalChance += Math.min(1.0F, chance);
            }
        }
        if (totalChance > 1.0F) {
            for (int i = 0; i < chances.size(); i++) {
                chances.set(i, chances.getFloat(i) / totalChance);
            }
        }
        this.generationColors = colors.toIntArray();
        this.generationColorChances = chances.toFloatArray();
    }

    public static final class LanternAuraEffect {
        private final int potionId;
        private final int amplifier;
        private final int durationTicks;

        public LanternAuraEffect(int potionId, int amplifier, int durationTicks) {
            this.potionId = potionId;
            this.amplifier = amplifier;
            this.durationTicks = Math.max(1, durationTicks);
        }

        public int getPotionId() {
            return this.potionId;
        }

        public int getAmplifier() {
            return this.amplifier;
        }

        public int getDurationTicks() {
            return this.durationTicks;
        }
    }
}
