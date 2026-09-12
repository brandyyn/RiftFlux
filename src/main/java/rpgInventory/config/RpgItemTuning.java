package rpgInventory.config;

import addonArchmage.RpgArchmageAddon;
import addonBasic.RpgBaseAddon;
import addonDread.RpgDreadAddon;
import addonMasters.RpgMastersAddon;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.hexxitgear.item.HexxitGearItems;
import com.voidsrift.riftflux.vortex.hexxitgear.item.ItemHexxitArmor;
import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.objects.Object2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Locale;
import net.minecraft.item.Item;
import rpgInventory.RpgInventoryMod;
import rpgVanillaShields.RpgVanillaShields;

/** Applies data-driven durability and base-damage tuning after all RPG items exist. */
public final class RpgItemTuning {
    private static final Object2IntOpenHashMap<String> DURABILITIES = new Object2IntOpenHashMap<String>();
    private static final Object2DoubleOpenHashMap<String> DAMAGES = new Object2DoubleOpenHashMap<String>();
    private static final Object2DoubleOpenHashMap<Item> DAMAGE_ADJUSTMENTS = new Object2DoubleOpenHashMap<Item>();

    static {
        DURABILITIES.defaultReturnValue(-1);
        DAMAGES.defaultReturnValue(Double.NaN);
        DAMAGE_ADJUSTMENTS.defaultReturnValue(0.0D);
    }

    private RpgItemTuning() {
    }

    public static void applyConfiguredValues() {
        DURABILITIES.clear();
        DAMAGES.clear();
        DAMAGE_ADJUSTMENTS.clear();
        loadInts(ModConfig.rpgInventoryEquipmentDurabilities, DURABILITIES, "durability");
        loadDoubles(ModConfig.rpgInventoryItemDamageAmounts, DAMAGES, "damage");
        apply(RpgInventoryMod.instance == null ? null : RpgInventoryMod.instance.allItems);
        apply(new Item[]{RpgBaseAddon.elfbow, RpgBaseAddon.hammer, RpgBaseAddon.berserkerShield, RpgBaseAddon.archerShield,
                RpgBaseAddon.talisman, RpgBaseAddon.alchemisthood, RpgBaseAddon.alchemistgown,
                RpgBaseAddon.alchemistpants, RpgBaseAddon.alchemistboots, RpgBaseAddon.archerhood,
                RpgBaseAddon.archerchest, RpgBaseAddon.archerpants, RpgBaseAddon.archerboots,
                RpgBaseAddon.berserkerHood, RpgBaseAddon.berserkerChest, RpgBaseAddon.berserkerLegs,
                RpgBaseAddon.berserkerBoots});
        apply(new Item[]{RpgArchmageAddon.archBook, RpgArchmageAddon.archmageHood, RpgArchmageAddon.archmageChest,
                RpgArchmageAddon.archmageLegs, RpgArchmageAddon.archMageBoots});
        apply(RpgDreadAddon.allItems);
        apply(RpgMastersAddon.allItems);
        apply(new Item[]{HexxitGearItems.tribalHelmet, HexxitGearItems.tribalChest,
                HexxitGearItems.tribalLeggings, HexxitGearItems.tribalBoots,
                HexxitGearItems.thiefHelmet, HexxitGearItems.thiefChest,
                HexxitGearItems.thiefLeggings, HexxitGearItems.thiefBoots,
                HexxitGearItems.scaleHelmet, HexxitGearItems.scaleChest,
                HexxitGearItems.scaleLeggings, HexxitGearItems.scaleBoots,
                HexxitGearItems.magicHelmet, HexxitGearItems.magicChest,
                HexxitGearItems.magicLeggings, HexxitGearItems.magicBoots});
        apply(new Item[]{RpgVanillaShields.shieldWood, RpgVanillaShields.shieldIron,
                RpgVanillaShields.shieldGold, RpgVanillaShields.shieldDiamond});
    }

    public static double getDamageAdjustment(Item item) {
        return item == null ? 0.0D : DAMAGE_ADJUSTMENTS.getDouble(item);
    }

    private static void apply(Item[] items) {
        if (items == null) {
            return;
        }
        for (Item item : items) {
            if (item == null) continue;
            String alias = alias(item);
            String key = alias.toLowerCase(Locale.ROOT);
            int durability = DURABILITIES.getInt(key);
            if (durability >= 0) {
                item.setMaxDamage(durability);
            }
            double configuredDamage = DAMAGES.getDouble(key);
            double defaultDamage = defaultDamage(alias);
            if (!Double.isNaN(configuredDamage) && !Double.isNaN(defaultDamage)) {
                DAMAGE_ADJUSTMENTS.put(item, configuredDamage - defaultDamage);
            }
        }
    }

    private static String alias(Item item) {
        if (item instanceof ItemHexxitArmor) {
            String registryName = Item.itemRegistry.getNameForObject(item);
            if (registryName != null) {
                return registryName;
            }
        }
        String name = item.getUnlocalizedName();
        return name.startsWith("item.") ? name.substring(5) : name;
    }

    private static double defaultDamage(String alias) {
        if ("elmBow".equals(alias)) return 3.0D;
        if ("rageBreaker".equals(alias)) return 6.0D;
        if ("paladinPride".equals(alias)) return 4.0D;
        if ("Skull".equals(alias)) return 5.0D;
        if ("forestAxe".equals(alias)) return 7.0D;
        return Double.NaN;
    }

    private static void loadInts(String[] entries, Object2IntOpenHashMap<String> output, String kind) {
        if (entries == null) return;
        for (String entry : entries) {
            String[] parts = split(entry);
            try {
                int value = parts == null ? -1 : Integer.parseInt(parts[1].trim());
                if (value < 0) throw new NumberFormatException();
                output.put(parts[0].trim().toLowerCase(Locale.ROOT), value);
            } catch (RuntimeException ignored) {
                FMLLog.warning("[RiftFlux] Ignoring invalid RPGInventory %s entry: %s", kind, entry);
            }
        }
    }

    private static void loadDoubles(String[] entries, Object2DoubleOpenHashMap<String> output, String kind) {
        if (entries == null) return;
        for (String entry : entries) {
            String[] parts = split(entry);
            try {
                double value = parts == null ? -1.0D : Double.parseDouble(parts[1].trim());
                if (value < 0.0D || Double.isNaN(value) || Double.isInfinite(value)) throw new NumberFormatException();
                output.put(parts[0].trim().toLowerCase(Locale.ROOT), value);
            } catch (RuntimeException ignored) {
                FMLLog.warning("[RiftFlux] Ignoring invalid RPGInventory %s entry: %s", kind, entry);
            }
        }
    }

    private static String[] split(String entry) {
        if (entry == null) return null;
        String[] parts = entry.split("\\|", -1);
        return parts.length == 2 && !parts[0].trim().isEmpty() ? parts : null;
    }
}
