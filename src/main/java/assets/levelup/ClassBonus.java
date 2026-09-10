package assets.levelup;

import net.minecraft.util.StatCollector;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class ClassBonus {
    public static final String SKILL_ID = "LevelUpSkills";
    public static final String[] skillNames = new String[]{"Mining", "Sword", "Defense", "WoodCutting", "Smelting", "Archery", "Athletics", "Cooking", "Sneaking", "Farming", "Fishing", "Digging", "XP"};
    private static final String[] BUILT_IN_NAMES = new String[]{"None", "Miner", "Warrior", "Artisan", "Spelunker", "Scout", "Farmer", "Archaeologist", "Assassin", "Lumberjack", "Hermit", "Zealot", "Fisherman", "Freelancer"};
    private static int bonusPoints = 20;
    private static int maxSkillPoints = 50;
    private static String[] classNames = new String[]{"None"};
    private static String[] classTooltipNames = new String[]{""};
    private static int[] bonusSources = new int[]{0};
    private static float[][] bonusMultipliers = new float[][]{{1.0F, 1.0F, 1.0F}};
    private static int[] restrictedSkills = new int[]{0};
    private static int[][] configuredBonuses = new int[1][skillNames.length];

    static {
        configureBonuses(new String[]{
                "Miner=Bonus:Mining,Mining:10,Digging:5,Smelting:5",
                "Warrior=Bonus:Combat,Sword:10,Defense:5,Archery:5",
                "Artisan=Bonus:Crafting,Smelting:10,WoodCutting:5,Cooking:5",
                "Spelunker=Bonus:Mining,Defense:10,Athletics:5,Mining:5",
                "Scout=Bonus:Combat,Archery:10,Sneaking:5,Athletics:5",
                "Farmer=Bonus:Crafting,Farming:10,Fishing:5,WoodCutting:5",
                "Archaeologist=Bonus:Mining,Digging:10,WoodCutting:5,Mining:5",
                "Assassin=Bonus:Combat,Sneaking:10,Sword:5,Archery:5",
                "Lumberjack=Bonus:Crafting,WoodCutting:10,Defense:5,Athletics:5",
                "Hermit=Bonus:Mining,Cooking:10,Digging:5,Mining:5",
                "Zealot=Bonus:Combat,Athletics:10,Sword:5,Defense:5",
                "Fisherman=Bonus:Crafting,Fishing:10,Cooking:5,WoodCutting:5",
                "Freelancer=Bonus:None,XP:20",
                "Rift Explorer=Bonus:None,Athletics:10,Sword:5,Defense:5,XP:5",
                "Rift Demon=Bonus:None,XP:33",
                "Adventurer=Bonus:Mining+Combat+Crafting,Mining:5,Sword:5",
                "Blacksmith=Bonus:Mining+Crafting,Smelting:10,Mining:5,Defense:5",
                "Treasure Hunter=Bonus:Mining+Combat,Digging:10,Sneaking:5,Athletics:5",
                "Corsair=Bonus:Combat+Crafting,Sword:10,Fishing:5,Athletics:5",
                "Survivalist=Bonus:Mining+Crafting,WoodCutting:5,Cooking:5,Fishing:5,Defense:5",
                "Alchemist=Bonus:Crafting,Smelting:10,Cooking:5,Farming:5"
        });
    }

    private ClassBonus() {
    }

    public static int getBonusPoints() {
        return bonusPoints;
    }

    public static void setBonusPoints(int value) {
        if (value >= 0) {
            bonusPoints = Math.min(value, maxSkillPoints * 2);
        }
    }

    public static int getMaxSkillPoints() {
        return maxSkillPoints;
    }

    public static void setSkillMax(int value) {
        if (value > 0) {
            maxSkillPoints = value;
        }
    }

    public static void addBonusToSkill(PlayerExtendedProperties properties, String name, int bonus, boolean isNew) {
        properties.addToSkill(name, bonus * (isNew ? 1 : -1));
    }

    private static void applyBonus(PlayerExtendedProperties properties, byte playerClass, boolean isNew) {
        int classIndex = getClassIndex(playerClass);
        if (classIndex <= 0) {
            return;
        }
        for (int skillIndex = 0; skillIndex < skillNames.length; ++skillIndex) {
            int bonus = getAppliedBonus(classIndex, skillIndex);
            if (bonus != 0) {
                addBonusToSkill(properties, skillNames[skillIndex], bonus, isNew);
            }
        }
    }

    public static void applyBonus(PlayerExtendedProperties properties, byte oldClass, byte newClass) {
        applyBonus(properties, oldClass, false);
        applyBonus(properties, newClass, true);
    }

    public static void configureBonuses(String[] profiles) {
        List<String> names = new ArrayList<String>();
        List<String> tooltipNames = new ArrayList<String>();
        List<int[]> bonusesByClass = new ArrayList<int[]>();
        int[] sources = new int[Byte.MAX_VALUE];
        float[][] multipliers = new float[Byte.MAX_VALUE][3];
        int[] restrictions = new int[Byte.MAX_VALUE];
        names.add("None");
        tooltipNames.add("");
        bonusesByClass.add(new int[skillNames.length]);
        for (int sourceIndex = 0; sourceIndex < multipliers[0].length; ++sourceIndex) {
            multipliers[0][sourceIndex] = 1.0F;
        }

        if (profiles != null) {
            for (String profile : profiles) {
                if (profile == null || names.size() >= Byte.MAX_VALUE) {
                    continue;
                }
                int equals = profile.indexOf('=');
                if (equals <= 0 || equals >= profile.length() - 1) {
                    continue;
                }
                String name = profile.substring(0, equals).trim();
                if (name.length() == 0 || findName(names, name) >= 0) {
                    continue;
                }
                int[] bonuses = new int[skillNames.length];
                String tooltipName = "";
                int classBonusSources = defaultBuiltInBonus(name).getMask();
                int classIndex = names.size();
                Arrays.fill(multipliers[classIndex], 1.0F);
                boolean explicitBonusSources = false;
                String[] entries = profile.substring(equals + 1).split(",");
                for (String entry : entries) {
                    int colon = entry.indexOf(':');
                    if (colon <= 0 || colon >= entry.length() - 1) {
                        continue;
                    }
                    String key = entry.substring(0, colon);
                    String value = entry.substring(colon + 1).trim();
                    if (normalize(key).equals("tooltip") || normalize(key).equals("tooltipname")) {
                        tooltipName = value;
                        continue;
                    }
                    if (normalize(key).equals("bonus")) {
                        if (!explicitBonusSources) {
                            classBonusSources = 0;
                            explicitBonusSources = true;
                        }
                        classBonusSources |= parseBonusSpec(value, multipliers[classIndex]);
                        continue;
                    }
                    if (normalize(key).equals("restrict") || normalize(key).equals("restriction")
                            || normalize(key).equals("restrictions") || normalize(key).equals("blocked")
                            || normalize(key).equals("blockedskills")) {
                        restrictions[classIndex] |= parseRestrictionMask(value);
                        continue;
                    }
                    int skillIndex = findSkillIndex(key);
                    if (skillIndex < 0) {
                        continue;
                    }
                    try {
                        bonuses[skillIndex] = Math.max(0, Integer.parseInt(value));
                    } catch (NumberFormatException ignored) {
                    }
                }
                names.add(name);
                tooltipNames.add(tooltipName);
                sources[classIndex] = classBonusSources;
                bonusesByClass.add(bonuses);
            }
        }

        classNames = names.toArray(new String[names.size()]);
        classTooltipNames = tooltipNames.toArray(new String[tooltipNames.size()]);
        bonusSources = Arrays.copyOf(sources, names.size());
        bonusMultipliers = Arrays.copyOf(multipliers, names.size());
        restrictedSkills = Arrays.copyOf(restrictions, names.size());
        configuredBonuses = bonusesByClass.toArray(new int[bonusesByClass.size()][]);
    }

    public static void setConfiguredClasses(String[] names, String[] tooltipNames, int[] sources,
                                            float[][] multipliers, int[] restrictions, int[][] values) {
        int count = Math.min(Byte.MAX_VALUE, Math.min(names == null ? 0 : names.length, values == null ? 0 : values.length));
        if (count <= 0) {
            return;
        }
        classNames = new String[count];
        classTooltipNames = new String[count];
        bonusSources = new int[count];
        bonusMultipliers = new float[count][3];
        restrictedSkills = new int[count];
        configuredBonuses = new int[count][skillNames.length];
        classNames[0] = "None";
        classTooltipNames[0] = "";
        Arrays.fill(bonusMultipliers[0], 1.0F);
        for (int classIndex = 1; classIndex < count; ++classIndex) {
            classNames[classIndex] = names[classIndex] == null || names[classIndex].trim().length() == 0 ? "Class " + classIndex : names[classIndex];
            classTooltipNames[classIndex] = tooltipNames != null && classIndex < tooltipNames.length && tooltipNames[classIndex] != null
                    ? tooltipNames[classIndex]
                    : "";
            bonusSources[classIndex] = sources != null && classIndex < sources.length ? sources[classIndex] & BonusType.ALL_MASK : 0;
            Arrays.fill(bonusMultipliers[classIndex], 1.0F);
            if (multipliers != null && classIndex < multipliers.length && multipliers[classIndex] != null) {
                for (int sourceIndex = 0; sourceIndex < bonusMultipliers[classIndex].length
                        && sourceIndex < multipliers[classIndex].length; ++sourceIndex) {
                    float multiplier = multipliers[classIndex][sourceIndex];
                    bonusMultipliers[classIndex][sourceIndex] = Float.isNaN(multiplier) || Float.isInfinite(multiplier)
                            ? 1.0F : Math.max(0.0F, multiplier);
                }
            }
            restrictedSkills[classIndex] = restrictions != null && classIndex < restrictions.length
                    ? restrictions[classIndex] : 0;
            if (values[classIndex] == null) {
                continue;
            }
            for (int skillIndex = 0; skillIndex < skillNames.length && skillIndex < values[classIndex].length; ++skillIndex) {
                configuredBonuses[classIndex][skillIndex] = Math.max(0, values[classIndex][skillIndex]);
            }
        }
    }

    public static int getConfiguredBonus(int classIndex, int skillIndex) {
        if (classIndex < 0 || classIndex >= configuredBonuses.length || skillIndex < 0 || skillIndex >= skillNames.length) {
            return 0;
        }
        return configuredBonuses[classIndex][skillIndex];
    }

    public static int getClassCount() {
        return configuredBonuses.length;
    }

    public static boolean isValidClass(byte playerClass) {
        int index = playerClass;
        return index > 0 && index < getClassCount();
    }

    public static String getClassName(int classIndex) {
        if (classIndex < 0 || classIndex >= classNames.length) {
            return "";
        }
        if (classIndex == 0) {
            return StatCollector.translateToLocal("class0.name");
        }
        if (isBuiltInClass(classIndex)) {
            return StatCollector.translateToLocal("class" + classIndex + ".name");
        }
        return classNames[classIndex];
    }

    public static String getClassTooltipName(int classIndex) {
        if (classIndex <= 0 || classIndex >= classNames.length) {
            return "";
        }
        if (classIndex < classTooltipNames.length && classTooltipNames[classIndex] != null
                && classTooltipNames[classIndex].trim().length() > 0) {
            return classTooltipNames[classIndex];
        }
        if (isBuiltInClass(classIndex)) {
            String localizedTooltip = StatCollector.translateToLocal("class" + classIndex + ".tooltip");
            int separator = localizedTooltip.indexOf(':');
            if (separator < 0) {
                separator = localizedTooltip.indexOf('\uFF1A');
            }
            if (separator > 0) {
                return localizedTooltip.substring(0, separator).trim();
            }
        }
        return getClassName(classIndex);
    }

    public static String getRawClassName(int classIndex) {
        return classIndex >= 0 && classIndex < classNames.length ? classNames[classIndex] : "";
    }

    public static String getRawClassTooltipName(int classIndex) {
        if (classIndex < 0 || classIndex >= classTooltipNames.length || classTooltipNames[classIndex] == null) {
            return "";
        }
        return classTooltipNames[classIndex];
    }

    private static boolean isBuiltInClass(int classIndex) {
        return classIndex > 0 && classIndex < BUILT_IN_NAMES.length
                && (normalize(BUILT_IN_NAMES[classIndex]).equals(normalize(classNames[classIndex]))
                || classIndex == 13 && normalize(classNames[classIndex]).equals("freelance"));
    }

    public static int getBonusSources(int classIndex) {
        return classIndex >= 0 && classIndex < bonusSources.length ? bonusSources[classIndex] : 0;
    }

    public static boolean hasBonusSource(int classIndex, BonusType type) {
        return type != null && type != BonusType.NONE && (getBonusSources(classIndex) & type.getMask()) != 0;
    }

    public static float getBonusMultiplier(int classIndex, BonusType type) {
        if (type == null || type == BonusType.NONE || classIndex < 0 || classIndex >= bonusMultipliers.length) {
            return 1.0F;
        }
        int sourceIndex = type.getIndex();
        if (sourceIndex < 0 || sourceIndex >= bonusMultipliers[classIndex].length) {
            return 1.0F;
        }
        return bonusMultipliers[classIndex][sourceIndex];
    }

    public static int getScaledBonusExperience(byte playerClass, BonusType type, int baseExperience) {
        if (!hasBonusSource(playerClass, type) || baseExperience <= 0) {
            return 0;
        }
        float scaled = baseExperience * getBonusMultiplier(playerClass, type);
        if (scaled <= 0.0F || Float.isNaN(scaled)) {
            return 0;
        }
        if (scaled >= Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return Math.round(scaled);
    }

    public static boolean isSkillRestricted(byte playerClass, int skillIndex) {
        int classIndex = getClassIndex(playerClass);
        return skillIndex >= 0 && skillIndex < skillNames.length && classIndex < restrictedSkills.length
                && (restrictedSkills[classIndex] & (1 << skillIndex)) != 0;
    }

    public static int getRestrictedSkillMask(int classIndex) {
        return classIndex >= 0 && classIndex < restrictedSkills.length ? restrictedSkills[classIndex] : 0;
    }

    private static int parseBonusSpec(String value, float[] multipliers) {
        int sources = 0;
        if (value == null) {
            return sources;
        }
        for (String token : value.split("\\+")) {
            String sourceName = token.trim();
            float multiplier = 1.0F;
            int star = sourceName.indexOf('*');
            if (star >= 0) {
                String multiplierText = sourceName.substring(star + 1).trim();
                sourceName = sourceName.substring(0, star).trim();
                try {
                    multiplier = Float.parseFloat(multiplierText);
                } catch (NumberFormatException ignored) {
                    multiplier = 1.0F;
                }
            }
            BonusType type = BonusType.fromName(sourceName);
            if (type == BonusType.NONE) {
                continue;
            }
            sources |= type.getMask();
            if (!Float.isNaN(multiplier) && !Float.isInfinite(multiplier)) {
                multipliers[type.getIndex()] = Math.max(0.0F, multiplier);
            }
        }
        return sources;
    }

    private static int parseRestrictionMask(String value) {
        int mask = 0;
        if (value != null) {
            for (String skill : value.split("\\+")) {
                int skillIndex = findSkillIndex(skill);
                if (skillIndex >= 0) {
                    mask |= 1 << skillIndex;
                }
            }
        }
        return mask;
    }

    public static String getLocalizedBonuses(int classIndex) {
        int sources = getBonusSources(classIndex);
        if (sources == 0) {
            return BonusType.NONE.getLocalizedName();
        }
        StringBuilder names = new StringBuilder();
        for (BonusType type : BonusType.values()) {
            if (type == BonusType.NONE || (sources & type.getMask()) == 0) {
                continue;
            }
            if (names.length() > 0) {
                names.append(" + ");
            }
            names.append(StatCollector.translateToLocal(type.sourceLangKey));
            float multiplier = getBonusMultiplier(classIndex, type);
            if (multiplier != 1.0F) {
                names.append(" x").append(formatMultiplier(multiplier));
            }
        }
        return StatCollector.translateToLocalFormatted("gui.class.bonus.multiple", names.toString());
    }

    private static String formatMultiplier(float multiplier) {
        String formatted = String.format(Locale.ROOT, "%.3f", multiplier);
        int end = formatted.length();
        while (end > 0 && formatted.charAt(end - 1) == '0') {
            --end;
        }
        if (end > 0 && formatted.charAt(end - 1) == '.') {
            --end;
        }
        return formatted.substring(0, end);
    }

    public static int getTotalBonus(byte playerClass) {
        int classIndex = getClassIndex(playerClass);
        int total = 0;
        for (int skillIndex = 0; classIndex > 0 && skillIndex < skillNames.length; ++skillIndex) {
            total += getAppliedBonus(classIndex, skillIndex);
        }
        return total;
    }

    private static int getAppliedBonus(int classIndex, int skillIndex) {
        int value = getConfiguredBonus(classIndex, skillIndex);
        return skillIndex == skillNames.length - 1 ? value : Math.min(value, maxSkillPoints);
    }

    private static int getClassIndex(byte playerClass) {
        int classIndex = playerClass;
        return classIndex >= 0 && classIndex < configuredBonuses.length ? classIndex : 0;
    }

    private static int findName(List<String> names, String name) {
        String normalized = normalize(name);
        for (int index = 0; index < names.size(); ++index) {
            if (normalize(names.get(index)).equals(normalized)) {
                return index;
            }
        }
        return -1;
    }

    private static int findSkillIndex(String name) {
        String normalized = normalize(name);
        for (int skillIndex = 0; skillIndex < skillNames.length; ++skillIndex) {
            if (normalize(skillNames[skillIndex]).equals(normalized)) {
                return skillIndex;
            }
        }
        return -1;
    }

    private static BonusType defaultBuiltInBonus(String name) {
        String normalized = normalize(name);
        if (normalized.equals("miner") || normalized.equals("spelunker") || normalized.equals("archaeologist") || normalized.equals("hermit")) {
            return BonusType.MINING;
        }
        if (normalized.equals("warrior") || normalized.equals("scout") || normalized.equals("assassin") || normalized.equals("zealot")) {
            return BonusType.COMBAT;
        }
        if (normalized.equals("artisan") || normalized.equals("farmer") || normalized.equals("lumberjack") || normalized.equals("fisherman")) {
            return BonusType.CRAFTING;
        }
        return BonusType.NONE;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.replace("_", "").replace(" ", "").trim().toLowerCase(Locale.ROOT);
    }

    public enum BonusType {
        NONE(0, -1, "gui.class.bonus.none", ""),
        MINING(1, 0, "gui.class.bonus.mining", "gui.class.bonus.source.mining"),
        COMBAT(2, 1, "gui.class.bonus.combat", "gui.class.bonus.source.combat"),
        CRAFTING(4, 2, "gui.class.bonus.crafting", "gui.class.bonus.source.crafting");

        private static final int ALL_MASK = MINING.mask | COMBAT.mask | CRAFTING.mask;
        private final int mask;
        private final int index;
        private final String langKey;
        private final String sourceLangKey;

        BonusType(int mask, int index, String langKey, String sourceLangKey) {
            this.mask = mask;
            this.index = index;
            this.langKey = langKey;
            this.sourceLangKey = sourceLangKey;
        }

        public int getMask() {
            return mask;
        }

        public int getIndex() {
            return index;
        }

        public String getLocalizedName() {
            return StatCollector.translateToLocal(langKey);
        }

        public static BonusType fromName(String name) {
            String normalized = normalize(name);
            if (normalized.equals("mining")) {
                return MINING;
            }
            if (normalized.equals("combat") || normalized.equals("fighting")) {
                return COMBAT;
            }
            if (normalized.equals("crafting") || normalized.equals("craft")) {
                return CRAFTING;
            }
            return NONE;
        }

        public static int parseMask(String names) {
            int mask = 0;
            if (names != null) {
                for (String name : names.split("\\+")) {
                    mask |= fromName(name).mask;
                }
            }
            return mask & ALL_MASK;
        }
    }
}
