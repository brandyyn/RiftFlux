package rpgInventory.accessory;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;
import rpgInventory.RpgInventoryMod;
import rpgInventory.block.te.MoldRecipes;
import zairus.worldexplorer.core.items.WorldExplorerItems;

/** Data-driven accessory recipes, effects, and tooltip text. */
public final class AccessoryRegistry {
    private static final int DEFAULT_TOOL_REPAIR_INTERVAL_TICKS = 400;

    public enum EffectType {
        SPEED,
        MELEE_DAMAGE,
        RANGED_DAMAGE,
        SPELL_DAMAGE,
        DODGE_CHANCE,
        MANA_REGEN,
        MANA_COST_REDUCTION,
        HEALING,
        MINING_SPEED,
        DAMAGE_REDUCTION,
        WATER_BREATHING,
        CLEANSE,
        SELF_REPAIR,
        NIGHT_REPAIR,
        DAY_REPAIR,
        SKY_NIGHT_REPAIR,
        SKY_DAY_REPAIR,
        TOOL_REPAIR
    }

    public static final class Effects {
        private double speed;
        private double meleeDamage;
        private double rangedDamage;
        private double spellDamage;
        private double dodgeChance;
        private double manaRegen;
        private double manaCostReduction;
        private double healing;
        private double miningSpeed;
        private double damageReduction;
        private double waterBreathing;
        private double cleanse;
        private double selfRepair;
        private double nightRepair;
        private double dayRepair;
        private double skyNightRepair;
        private double skyDayRepair;
        private int toolRepairIntervalTicks = DEFAULT_TOOL_REPAIR_INTERVAL_TICKS;
        private boolean hasConfiguredToolRepairInterval;

        private void add(EffectType type, double amount) {
            switch (type) {
                case SPEED: speed += amount; break;
                case MELEE_DAMAGE: meleeDamage += amount; break;
                case RANGED_DAMAGE: rangedDamage += amount; break;
                case SPELL_DAMAGE: spellDamage += amount; break;
                case DODGE_CHANCE: dodgeChance += amount; break;
                case MANA_REGEN: manaRegen += amount; break;
                case MANA_COST_REDUCTION: manaCostReduction += amount; break;
                case HEALING: healing += amount; break;
                case MINING_SPEED: miningSpeed += amount; break;
                case DAMAGE_REDUCTION: damageReduction += amount; break;
                case WATER_BREATHING: waterBreathing += amount; break;
                case CLEANSE: cleanse += amount; break;
                case SELF_REPAIR: selfRepair += amount; break;
                case NIGHT_REPAIR: nightRepair += amount; break;
                case DAY_REPAIR: dayRepair += amount; break;
                case SKY_NIGHT_REPAIR: skyNightRepair += amount; break;
                case SKY_DAY_REPAIR: skyDayRepair += amount; break;
                default: break;
            }
        }

        private boolean setToolRepairIntervalTicks(int intervalTicks) {
            if (hasConfiguredToolRepairInterval && toolRepairIntervalTicks != intervalTicks) {
                return false;
            }
            toolRepairIntervalTicks = intervalTicks;
            hasConfiguredToolRepairInterval = true;
            return true;
        }

        public double get(EffectType type) {
            switch (type) {
                case SPEED: return speed;
                case MELEE_DAMAGE: return meleeDamage;
                case RANGED_DAMAGE: return rangedDamage;
                case SPELL_DAMAGE: return spellDamage;
                case DODGE_CHANCE: return dodgeChance;
                case MANA_REGEN: return manaRegen;
                case MANA_COST_REDUCTION: return manaCostReduction;
                case HEALING: return healing;
                case MINING_SPEED: return miningSpeed;
                case DAMAGE_REDUCTION: return damageReduction;
                case WATER_BREATHING: return waterBreathing;
                case CLEANSE: return cleanse;
                case SELF_REPAIR: return selfRepair;
                case NIGHT_REPAIR: return nightRepair;
                case DAY_REPAIR: return dayRepair;
                case SKY_NIGHT_REPAIR: return skyNightRepair;
                case SKY_DAY_REPAIR: return skyDayRepair;
                case TOOL_REPAIR:
                    return selfRepair + nightRepair + dayRepair + skyNightRepair + skyDayRepair;
                default: return 0.0D;
            }
        }
    }

    private static final Map<Item, Effects> EFFECTS = new IdentityHashMap<Item, Effects>();
    /** Built-in values keep newly added accessories functional when an existing
     *  config predates that accessory's config entries.  Explicit config lines
     *  still take precedence through EFFECTS. */
    private static final Map<Item, Effects> DEFAULT_EFFECTS = new IdentityHashMap<Item, Effects>();
    private static final Map<String, Item> ITEM_BY_ALIAS = new Object2ObjectOpenHashMap<String, Item>();
    private static boolean initialized;
    /** Whether any accessory repairs tools; when none does, wearers are never scanned for it. */
    private static boolean anyToolRepair;

    private AccessoryRegistry() {
    }

    public static void bootstrap() {
        EFFECTS.clear();
        DEFAULT_EFFECTS.clear();
        ITEM_BY_ALIAS.clear();
        registerAliases();
        registerDefaultEffects();
        MoldRecipes.clear();
        // Keep normal Hellforge accessory recipes available.  The toggle only
        // removes the special recipes that create a mold using an iron block.
        loadRecipes(ModConfig.rpgInventoryAccessoryForgeRecipes);
        loadEffects(ModConfig.rpgInventoryAccessoryEffects);
        anyToolRepair = computeAnyToolRepair();
        initialized = true;
    }

    public static boolean anyToolRepair() {
        return anyToolRepair;
    }

    private static boolean computeAnyToolRepair() {
        for (Effects effects : EFFECTS.values()) {
            if (effects.get(EffectType.TOOL_REPAIR) > 0.0D) {
                return true;
            }
        }
        for (Map.Entry<Item, Effects> entry : DEFAULT_EFFECTS.entrySet()) {
            if (!EFFECTS.containsKey(entry.getKey()) && entry.getValue().get(EffectType.TOOL_REPAIR) > 0.0D) {
                return true;
            }
        }
        return false;
    }

    public static boolean isInitialized() {
        return initialized;
    }

    public static double get(ItemStack stack, EffectType type) {
        Effects effects = getEffects(stack);
        return effects == null ? 0.0D : effects.get(type);
    }

    public static double getToolRepairAmount(ItemStack stack, boolean daytime, boolean seesSky) {
        Effects effects = getEffects(stack);
        if (effects == null) {
            return 0.0D;
        }
        double amount = effects.get(EffectType.SELF_REPAIR)
                + effects.get(daytime ? EffectType.DAY_REPAIR : EffectType.NIGHT_REPAIR);
        if (seesSky) {
            amount += effects.get(daytime ? EffectType.SKY_DAY_REPAIR : EffectType.SKY_NIGHT_REPAIR);
        }
        return amount;
    }

    public static int getToolRepairIntervalTicks(ItemStack stack) {
        Effects effects = getEffects(stack);
        return effects == null ? DEFAULT_TOOL_REPAIR_INTERVAL_TICKS : effects.toolRepairIntervalTicks;
    }

    private static Effects getEffects(ItemStack stack) {
        if (stack == null) {
            return null;
        }
        Effects effects = EFFECTS.get(stack.getItem());
        if (effects == null) {
            effects = DEFAULT_EFFECTS.get(stack.getItem());
        }
        return effects;
    }

    public static void addTooltip(ItemStack stack, List list) {
        if (stack == null) {
            return;
        }
        String setTooltipKey = getSetTooltipKey(stack.getItem());
        if (setTooltipKey != null) {
            list.add(EnumChatFormatting.BLUE + StatCollector.translateToLocal(setTooltipKey));
        }
        Effects effects = EFFECTS.get(stack.getItem());
        if (effects == null) {
            effects = DEFAULT_EFFECTS.get(stack.getItem());
        }
        if (effects == null) {
            return;
        }
        addPositive(list, effects.speed, "tooltip.riftflux.accessory.movement_speed");
        addPositive(list, effects.meleeDamage, "tooltip.riftflux.accessory.melee_damage");
        addPositive(list, effects.rangedDamage, "tooltip.riftflux.accessory.ranged_damage");
        addPositive(list, effects.spellDamage, "tooltip.riftflux.accessory.spell_damage");
        addPositive(list, effects.dodgeChance, "tooltip.riftflux.accessory.dodge_chance");
        addPositive(list, effects.manaRegen, "tooltip.riftflux.accessory.mana_regen");
        addManaCostReduction(list, effects.manaCostReduction);
        addPositive(list, effects.healing, "tooltip.riftflux.accessory.healing_speed");
        addPositive(list, effects.miningSpeed, "tooltip.riftflux.accessory.mining_speed");
        if (effects.damageReduction > 0.0D) {
            list.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.s_s_damage_reduction", EnumChatFormatting.BLUE, format(effects.damageReduction)));
        }
        if (effects.waterBreathing > 0.0D) {
            list.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.s_s_air_tick_underwater", EnumChatFormatting.BLUE, format(effects.waterBreathing)));
        }
        if (effects.cleanse > 0.0D) {
            list.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.sdispels_negative_effects", EnumChatFormatting.BLUE));
        }
        double toolRepair = effects.get(EffectType.TOOL_REPAIR);
        if (toolRepair > 0.0D) {
            list.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.s_s_tool_durability_repaired_interval", EnumChatFormatting.BLUE, format(toolRepair)));
        }
    }

    /** Returns the localized set label for a jewelry item, if it belongs to a set. */
    private static String getSetTooltipKey(Item item) {
        if (item == RpgInventoryMod.ringgold || item == RpgInventoryMod.neckgold
                || item == RpgInventoryMod.glovesbutter) {
            return "tooltip.rpginventory.accessory.set.hermes";
        }
        if (item == RpgInventoryMod.ringdia || item == RpgInventoryMod.neckdia
                || item == RpgInventoryMod.glovesdia) {
            return "tooltip.rpginventory.accessory.set.sovereign";
        }
        if (item == RpgInventoryMod.ringlap || item == RpgInventoryMod.necklap
                || item == RpgInventoryMod.gloveslap) {
            return "tooltip.rpginventory.accessory.set.strength";
        }
        if (item == RpgInventoryMod.ringem || item == RpgInventoryMod.neckem
                || item == RpgInventoryMod.glovesem) {
            return "tooltip.rpginventory.accessory.set.verdant";
        }
        if (item == RpgInventoryMod.ringpurple || item == RpgInventoryMod.neckpurple
                || item == RpgInventoryMod.glovespurple) {
            return "tooltip.rpginventory.accessory.set.amethyst";
        }
        if (item == RpgInventoryMod.ringspell || item == RpgInventoryMod.neckspell
                || item == RpgInventoryMod.glovesspell) {
            return "tooltip.rpginventory.accessory.set.spellcaster";
        }
        if (item == RpgInventoryMod.ringopalescent || item == RpgInventoryMod.neckopalescent
                || item == RpgInventoryMod.glovesopalescent) {
            return "tooltip.rpginventory.accessory.set.opalescent";
        }
        if (item == RpgInventoryMod.ringradiant || item == RpgInventoryMod.neckradiant
                || item == RpgInventoryMod.glovesradiant) {
            return "tooltip.rpginventory.accessory.set.radiant";
        }
        return null;
    }

    /** Registers the shipped accessory values once per bootstrap. */
    private static void registerDefaultEffects() {
        addDefault(RpgInventoryMod.ringgold, EffectType.SPEED, 12.5D);
        addDefault(RpgInventoryMod.neckgold, EffectType.SPEED, 12.5D);
        addDefault(RpgInventoryMod.glovesbutter, EffectType.SPEED, 12.5D);

        addDefault(RpgInventoryMod.ringdia, EffectType.HEALING, 15.0D);
        addDefault(RpgInventoryMod.neckdia, EffectType.HEALING, 15.0D);
        addDefault(RpgInventoryMod.glovesdia, EffectType.HEALING, 15.0D);

        addDefault(RpgInventoryMod.ringlap, EffectType.MELEE_DAMAGE, 0.5D);
        addDefault(RpgInventoryMod.necklap, EffectType.MELEE_DAMAGE, 1.5D);
        addDefault(RpgInventoryMod.gloveslap, EffectType.MELEE_DAMAGE, 1.0D);

        addDefault(RpgInventoryMod.ringem, EffectType.MINING_SPEED, 50.0D);
        addDefault(RpgInventoryMod.ringem, EffectType.CLEANSE, 1.0D);
        addDefault(RpgInventoryMod.neckem, EffectType.WATER_BREATHING, 1.0D);
        addDefault(RpgInventoryMod.glovesem, EffectType.DAMAGE_REDUCTION, 20.0D);

        addDefault(RpgInventoryMod.ringpurple, EffectType.RANGED_DAMAGE, 0.5D);
        addDefault(RpgInventoryMod.neckpurple, EffectType.RANGED_DAMAGE, 1.5D);
        addDefault(RpgInventoryMod.glovespurple, EffectType.RANGED_DAMAGE, 1.0D);

        addDefault(RpgInventoryMod.ringspell, EffectType.SPELL_DAMAGE, 0.5D);
        addDefault(RpgInventoryMod.neckspell, EffectType.SPELL_DAMAGE, 1.0D);
        addDefault(RpgInventoryMod.glovesspell, EffectType.SPELL_DAMAGE, 1.0D);

        addDefault(RpgInventoryMod.ringopalescent, EffectType.DODGE_CHANCE, 5.0D);
        addDefault(RpgInventoryMod.neckopalescent, EffectType.DODGE_CHANCE, 10.0D);
        addDefault(RpgInventoryMod.glovesopalescent, EffectType.DODGE_CHANCE, 10.0D);

        addDefault(RpgInventoryMod.ringradiant, EffectType.DODGE_CHANCE, 5.0D);
        addDefault(RpgInventoryMod.ringradiant, EffectType.MANA_REGEN, 10.0D);
        addDefault(RpgInventoryMod.ringradiant, EffectType.MANA_COST_REDUCTION, 10.0D);
        addDefault(RpgInventoryMod.neckradiant, EffectType.DODGE_CHANCE, 5.0D);
        addDefault(RpgInventoryMod.neckradiant, EffectType.MANA_REGEN, 10.0D);
        addDefault(RpgInventoryMod.neckradiant, EffectType.MANA_COST_REDUCTION, 10.0D);
        addDefault(RpgInventoryMod.glovesradiant, EffectType.DODGE_CHANCE, 5.0D);
        addDefault(RpgInventoryMod.glovesradiant, EffectType.MANA_REGEN, 10.0D);
        addDefault(RpgInventoryMod.glovesradiant, EffectType.MANA_COST_REDUCTION, 10.0D);
    }

    private static void addDefault(Item item, EffectType type, double amount) {
        if (item == null) {
            return;
        }
        Effects effects = DEFAULT_EFFECTS.get(item);
        if (effects == null) {
            effects = new Effects();
            DEFAULT_EFFECTS.put(item, effects);
        }
        effects.add(type, amount);
    }

    private static void addPositive(List list, double amount, String langKey) {
        if (amount > 0.0D) {
            list.add(EnumChatFormatting.BLUE + StatCollector.translateToLocalFormatted(langKey, format(amount)));
        }
    }

    private static void addManaCostReduction(List list, double amount) {
        if (amount > 0.0D) {
            list.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.s_s_mana_cost", EnumChatFormatting.BLUE, format(amount)));
        }
    }

    private static String format(double value) {
        long whole = (long)value;
        if (value == (double)whole) {
            return Long.toString(whole);
        }
        String text = String.format(Locale.ROOT, "%.2f", value);
        int end = text.length();
        while (end > 0 && text.charAt(end - 1) == '0') {
            --end;
        }
        return text.substring(0, end);
    }

    private static void loadRecipes(String[] entries) {
        if (entries == null) {
            return;
        }
        for (String entry : entries) {
            String[] parts = entry == null ? null : entry.split("\\|", -1);
            if (parts == null || parts.length != 4) {
                warn("recipe", entry);
                continue;
            }
            ItemStack mold = resolveStack(parts[0]);
            ItemStack ingredient = resolveStack(parts[1]);
            ItemStack catalyst = resolveStack(parts[2]);
            ItemStack output = resolveStack(parts[3]);
            if (mold == null || ingredient == null || catalyst == null || output == null) {
                warn("recipe", entry);
                continue;
            }
            // Amethyst accessories use Et Futurum's amethyst shard. Never
            // silently fall back to the old fire-charge ranged recipe.
            if (isAmethystAccessory(output) && ingredient.getItem() == Items.fire_charge) {
                continue;
            }
            if (ModConfig.rpgInventoryDisableMoldRecipes && isMoldCraftingRecipe(output, catalyst)) {
                continue;
            }
            MoldRecipes.addRecipe(mold, ingredient, catalyst, output);
            // RiftFlux amethyst shards of any colour work wherever Et Futurum shards do (see AmethystEtFuturumRecipes);
            // mold recipes match exact items, so an Et Futurum shard ingredient gets a RiftFlux shard twin.
            ItemStack riftShard = riftFluxShardTwin(ingredient);
            if (riftShard != null) {
                MoldRecipes.addRecipe(mold, riftShard, catalyst, output);
            }
        }
    }

    private static ItemStack riftFluxShardTwin(ItemStack ingredient) {
        if (com.voidsrift.riftflux.amethyst.AmethystContent.shard == null) {
            return null;
        }
        cpw.mods.fml.common.registry.GameRegistry.UniqueIdentifier id =
                cpw.mods.fml.common.registry.GameRegistry.findUniqueIdentifierFor(ingredient.getItem());
        if (id == null || !"etfuturum".equals(id.modId) || !"amethyst_shard".equals(id.name)) {
            return null;
        }
        return new ItemStack(com.voidsrift.riftflux.amethyst.AmethystContent.shard, ingredient.stackSize,
                net.minecraftforge.oredict.OreDictionary.WILDCARD_VALUE);
    }

    private static boolean isMoldCraftingRecipe(ItemStack output, ItemStack catalyst) {
        if (output == null || catalyst == null || catalyst.getItem() != Item.getItemFromBlock(Blocks.iron_block)) {
            return false;
        }
        Item outputItem = output.getItem();
        return outputItem == RpgInventoryMod.ringmold
                || outputItem == RpgInventoryMod.colmold
                || outputItem == RpgInventoryMod.wantmold;
    }

    private static boolean isAmethystAccessory(ItemStack stack) {
        Item item = stack.getItem();
        return item == RpgInventoryMod.ringpurple
                || item == RpgInventoryMod.neckpurple
                || item == RpgInventoryMod.glovespurple;
    }

    private static void loadEffects(String[] entries) {
        if (entries == null) {
            return;
        }
        for (String entry : entries) {
            String[] parts = entry == null ? null : entry.split("\\|", -1);
            if (parts == null || parts.length != 3) {
                warn("effect", entry);
                continue;
            }
            ItemStack accessory = resolveStack(parts[0]);
            String effectName = parts[1] == null ? "" : parts[1].trim();
            boolean hasRepairInterval = false;
            int repairIntervalTicks = DEFAULT_TOOL_REPAIR_INTERVAL_TICKS;
            int optionsStart = effectName.indexOf('(');
            if (optionsStart >= 0) {
                int optionsEnd = effectName.indexOf(')', optionsStart + 1);
                if (optionsStart == 0 || optionsStart != effectName.lastIndexOf('(')
                        || optionsEnd != effectName.length() - 1
                        || optionsStart == optionsEnd - 1
                        || effectName.substring(0, optionsStart).indexOf(')') >= 0) {
                    warn("effect", entry);
                    continue;
                }
                String intervalOption = effectName.substring(optionsStart + 1, optionsEnd).trim();
                int separator = intervalOption.indexOf('=');
                if (separator <= 0 || separator != intervalOption.lastIndexOf('=')
                        || !"interval".equalsIgnoreCase(intervalOption.substring(0, separator).trim())) {
                    warn("effect", entry);
                    continue;
                }
                try {
                    repairIntervalTicks = Integer.parseInt(intervalOption.substring(separator + 1).trim());
                } catch (NumberFormatException ignored) {
                    warn("effect", entry);
                    continue;
                }
                if (repairIntervalTicks < 1) {
                    warn("effect", entry);
                    continue;
                }
                effectName = effectName.substring(0, optionsStart).trim();
                hasRepairInterval = true;
            }
            EffectType type = parseEffect(effectName);
            if (hasRepairInterval && !isToolRepairEffect(type)) {
                warn("effect", entry);
                continue;
            }
            double amount;
            try {
                amount = Double.parseDouble(parts[2].trim());
            } catch (NumberFormatException ignored) {
                warn("effect", entry);
                continue;
            }
            if (accessory == null || type == null || amount < 0.0D
                    || isToolRepairEffect(type)
                    && (Double.isInfinite(amount) || Double.isNaN(amount) || amount != Math.floor(amount))) {
                warn("effect", entry);
                continue;
            }
            Effects effects = EFFECTS.get(accessory.getItem());
            if (effects == null) {
                effects = new Effects();
                EFFECTS.put(accessory.getItem(), effects);
            }
            if (isToolRepairEffect(type) && hasRepairInterval
                    && !effects.setToolRepairIntervalTicks(repairIntervalTicks)) {
                warn("effect", entry);
                continue;
            }
            effects.add(type, amount);
        }
    }

    private static boolean isToolRepairEffect(EffectType type) {
        if (type == null) {
            return false;
        }
        switch (type) {
            case SELF_REPAIR:
            case NIGHT_REPAIR:
            case DAY_REPAIR:
            case SKY_NIGHT_REPAIR:
            case SKY_DAY_REPAIR:
                return true;
            default:
                return false;
        }
    }

    private static EffectType parseEffect(String text) {
        if (text == null) {
            return null;
        }
        switch (text.trim().toLowerCase(Locale.ROOT)) {
            case "selfrepair":
            case "tool_repair":
                return EffectType.SELF_REPAIR;
            case "nightrepair":
                return EffectType.NIGHT_REPAIR;
            case "dayrepair":
                return EffectType.DAY_REPAIR;
            case "skynightrepair":
                return EffectType.SKY_NIGHT_REPAIR;
            case "skydayrepair":
                return EffectType.SKY_DAY_REPAIR;
            default:
                break;
        }
        try {
            return EffectType.valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static void registerAliases() {
        alias("ring", RpgInventoryMod.ringmold);
        alias("necklace", RpgInventoryMod.colmold);
        alias("amulet", RpgInventoryMod.colmold);
        alias("gloves", RpgInventoryMod.wantmold);
        alias("gauntlets", RpgInventoryMod.wantmold);
        alias("hermes_ring", RpgInventoryMod.ringgold);
        alias("hermes_necklace", RpgInventoryMod.neckgold);
        alias("hermes_gloves", RpgInventoryMod.glovesbutter);
        alias("hermes_amulet", RpgInventoryMod.neckgold);
        alias("hermes_gauntlets", RpgInventoryMod.glovesbutter);
        alias("speed_ring", RpgInventoryMod.ringgold);
        alias("speed_necklace", RpgInventoryMod.neckgold);
        alias("speed_gloves", RpgInventoryMod.glovesbutter);
        alias("sovereign_ring", RpgInventoryMod.ringdia);
        alias("sovereign_necklace", RpgInventoryMod.neckdia);
        alias("sovereign_gloves", RpgInventoryMod.glovesdia);
        alias("sovereign_amulet", RpgInventoryMod.neckdia);
        alias("sovereign_gauntlets", RpgInventoryMod.glovesdia);
        alias("healing_ring", RpgInventoryMod.ringdia);
        alias("healing_necklace", RpgInventoryMod.neckdia);
        alias("healing_gloves", RpgInventoryMod.glovesdia);
        alias("strength_ring", RpgInventoryMod.ringlap);
        alias("strength_necklace", RpgInventoryMod.necklap);
        alias("strength_gloves", RpgInventoryMod.gloveslap);
        alias("verdant_ring", RpgInventoryMod.ringem);
        alias("verdant_necklace", RpgInventoryMod.neckem);
        alias("verdant_gloves", RpgInventoryMod.glovesem);
        alias("verdant_amulet", RpgInventoryMod.neckem);
        alias("verdant_gauntlets", RpgInventoryMod.glovesem);
        alias("emerald_ring", RpgInventoryMod.ringem);
        alias("emerald_necklace", RpgInventoryMod.neckem);
        alias("emerald_gloves", RpgInventoryMod.glovesem);
        alias("ranged_ring", RpgInventoryMod.ringpurple);
        alias("ranged_necklace", RpgInventoryMod.neckpurple);
        alias("ranged_gloves", RpgInventoryMod.glovespurple);
        alias("amethyst_ring", RpgInventoryMod.ringpurple);
        alias("amethyst_amulet", RpgInventoryMod.neckpurple);
        alias("amethyst_gauntlets", RpgInventoryMod.glovespurple);
        alias("amethyst_necklace", RpgInventoryMod.neckpurple);
        alias("amethyst_gloves", RpgInventoryMod.glovespurple);
        alias("spell_ring", RpgInventoryMod.ringspell);
        alias("spell_necklace", RpgInventoryMod.neckspell);
        alias("spell_gloves", RpgInventoryMod.glovesspell);
        alias("spellcaster_ring", RpgInventoryMod.ringspell);
        alias("spellcaster_amulet", RpgInventoryMod.neckspell);
        alias("spellcaster_gauntlets", RpgInventoryMod.glovesspell);
        alias("opalescent_ring", RpgInventoryMod.ringopalescent);
        alias("opalescent_amulet", RpgInventoryMod.neckopalescent);
        alias("opalescent_gauntlets", RpgInventoryMod.glovesopalescent);
        alias("radiant_ring", RpgInventoryMod.ringradiant);
        alias("radiant_amulet", RpgInventoryMod.neckradiant);
        alias("radiant_gauntlets", RpgInventoryMod.glovesradiant);
    }

    private static void alias(String name, Item item) {
        if (item != null) {
            ITEM_BY_ALIAS.put(name.toLowerCase(Locale.ROOT), item);
        }
    }

    public static ItemStack resolveConfigStack(String raw) {
        return resolveStack(raw);
    }

    private static ItemStack resolveStack(String raw) {
        if (raw == null) {
            return null;
        }
        String spec = raw.trim();
        Item alias = ITEM_BY_ALIAS.get(spec.toLowerCase(Locale.ROOT));
        if (alias != null) {
            return new ItemStack(alias);
        }
        if ("worldexplorer:raregem".equalsIgnoreCase(spec) && WorldExplorerItems.raregem != null) {
            return new ItemStack(WorldExplorerItems.raregem);
        }

        int metadata = 0;
        int lastColon = spec.lastIndexOf(':');
        int firstColon = spec.indexOf(':');
        if (lastColon > firstColon) {
            String suffix = spec.substring(lastColon + 1);
            try {
                metadata = "*".equals(suffix) ? OreDictionary.WILDCARD_VALUE : Integer.parseInt(suffix);
                spec = spec.substring(0, lastColon);
            } catch (NumberFormatException ignored) {
                metadata = 0;
            }
        }
        firstColon = spec.indexOf(':');
        if (firstColon <= 0 || firstColon == spec.length() - 1) {
            return null;
        }
        Item item = GameRegistry.findItem(spec.substring(0, firstColon), spec.substring(firstColon + 1));
        return item == null ? null : new ItemStack(item, 1, metadata);
    }

    private static void warn(String kind, String entry) {
        FMLLog.warning("[RiftFlux] Ignoring invalid RPGInventory accessory %s: %s", kind, entry);
    }
}
