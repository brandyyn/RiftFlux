package rpgInventory.accessory;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.oredict.OreDictionary;
import rpgInventory.RpgInventoryMod;
import rpgInventory.block.te.MoldRecipes;
import zairus.worldexplorer.core.items.WorldExplorerItems;

/** Data-driven accessory recipes, effects, and tooltip text. */
public final class AccessoryRegistry {
    public enum EffectType {
        SPEED,
        MELEE_DAMAGE,
        RANGED_DAMAGE,
        HEALING,
        MINING_SPEED,
        DAMAGE_REDUCTION,
        WATER_BREATHING,
        CLEANSE
    }

    public static final class Effects {
        private double speed;
        private double meleeDamage;
        private double rangedDamage;
        private double healing;
        private double miningSpeed;
        private double damageReduction;
        private double waterBreathing;
        private double cleanse;

        private void add(EffectType type, double amount) {
            switch (type) {
                case SPEED: speed += amount; break;
                case MELEE_DAMAGE: meleeDamage += amount; break;
                case RANGED_DAMAGE: rangedDamage += amount; break;
                case HEALING: healing += amount; break;
                case MINING_SPEED: miningSpeed += amount; break;
                case DAMAGE_REDUCTION: damageReduction += amount; break;
                case WATER_BREATHING: waterBreathing += amount; break;
                case CLEANSE: cleanse += amount; break;
                default: break;
            }
        }

        public double get(EffectType type) {
            switch (type) {
                case SPEED: return speed;
                case MELEE_DAMAGE: return meleeDamage;
                case RANGED_DAMAGE: return rangedDamage;
                case HEALING: return healing;
                case MINING_SPEED: return miningSpeed;
                case DAMAGE_REDUCTION: return damageReduction;
                case WATER_BREATHING: return waterBreathing;
                case CLEANSE: return cleanse;
                default: return 0.0D;
            }
        }
    }

    private static final Map<Item, Effects> EFFECTS = new IdentityHashMap<Item, Effects>();
    private static final Map<Item, String> ALIAS_BY_ITEM = new IdentityHashMap<Item, String>();
    private static boolean initialized;

    private AccessoryRegistry() {
    }

    public static void bootstrap() {
        EFFECTS.clear();
        ALIAS_BY_ITEM.clear();
        registerAliases();
        MoldRecipes.clear();
        loadRecipes(ModConfig.rpgInventoryAccessoryForgeRecipes);
        loadEffects(ModConfig.rpgInventoryAccessoryEffects);
        initialized = true;
    }

    public static boolean isInitialized() {
        return initialized;
    }

    public static double get(ItemStack stack, EffectType type) {
        if (stack == null) {
            return 0.0D;
        }
        Effects effects = EFFECTS.get(stack.getItem());
        return effects == null ? 0.0D : effects.get(type);
    }

    public static void addTooltip(ItemStack stack, List list) {
        if (stack == null) {
            return;
        }
        Effects effects = EFFECTS.get(stack.getItem());
        if (effects == null) {
            return;
        }
        addPositive(list, effects.speed, "% Movement Speed");
        addPositive(list, effects.meleeDamage, " Melee Damage");
        addPositive(list, effects.rangedDamage, " Ranged Damage");
        addPositive(list, effects.healing, "% Healing Speed");
        addPositive(list, effects.miningSpeed, "% Mining Speed");
        if (effects.damageReduction > 0.0D) {
            list.add(EnumChatFormatting.BLUE + format(effects.damageReduction) + "% Damage Reduction");
        }
        if (effects.waterBreathing > 0.0D) {
            list.add(EnumChatFormatting.BLUE + "+" + format(effects.waterBreathing) + " Air/tick Underwater");
        }
        if (effects.cleanse > 0.0D) {
            list.add(EnumChatFormatting.BLUE + "Dispels Negative Effects");
        }
    }

    private static void addPositive(List list, double amount, String label) {
        if (amount > 0.0D) {
            list.add(EnumChatFormatting.BLUE + "+" + format(amount) + label);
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
            MoldRecipes.addRecipe(mold, ingredient, catalyst, output);
        }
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
            EffectType type = parseEffect(parts[1]);
            double amount;
            try {
                amount = Double.parseDouble(parts[2].trim());
            } catch (NumberFormatException ignored) {
                warn("effect", entry);
                continue;
            }
            if (accessory == null || type == null || amount < 0.0D) {
                warn("effect", entry);
                continue;
            }
            Effects effects = EFFECTS.get(accessory.getItem());
            if (effects == null) {
                effects = new Effects();
                EFFECTS.put(accessory.getItem(), effects);
            }
            effects.add(type, amount);
        }
    }

    private static EffectType parseEffect(String text) {
        if (text == null) {
            return null;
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
        alias("gloves", RpgInventoryMod.wantmold);
        alias("speed_ring", RpgInventoryMod.ringgold);
        alias("speed_necklace", RpgInventoryMod.neckgold);
        alias("speed_gloves", RpgInventoryMod.glovesbutter);
        alias("healing_ring", RpgInventoryMod.ringdia);
        alias("healing_necklace", RpgInventoryMod.neckdia);
        alias("healing_gloves", RpgInventoryMod.glovesdia);
        alias("strength_ring", RpgInventoryMod.ringlap);
        alias("strength_necklace", RpgInventoryMod.necklap);
        alias("strength_gloves", RpgInventoryMod.gloveslap);
        alias("emerald_ring", RpgInventoryMod.ringem);
        alias("emerald_necklace", RpgInventoryMod.neckem);
        alias("emerald_gloves", RpgInventoryMod.glovesem);
        alias("ranged_ring", RpgInventoryMod.ringpurple);
        alias("ranged_necklace", RpgInventoryMod.neckpurple);
        alias("ranged_gloves", RpgInventoryMod.glovespurple);
    }

    private static void alias(String name, Item item) {
        if (item != null) {
            ALIAS_BY_ITEM.put(item, name);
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
        for (Map.Entry<Item, String> entry : ALIAS_BY_ITEM.entrySet()) {
            if (entry.getValue().equalsIgnoreCase(spec)) {
                return new ItemStack(entry.getKey());
            }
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
