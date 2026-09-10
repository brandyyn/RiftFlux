package rpgInventory.item;

import addonArchmage.RpgArchmageAddon;
import addonBasic.RpgBaseAddon;
import addonDread.RpgDreadAddon;
import addonMasters.RpgMastersAddon;
import com.voidsrift.riftflux.ModConfig;
import java.util.List;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.item.Item;
import rpgInventory.item.armor.ItemRpgInvArmor;
import rpgVanillaShields.RpgVanillaShields;
import rpgVanillaShields.ItemRpgInvShields;

public final class RpgInventoryTooltips {
    private static final String[] SET_BERSERKER = {"tooltip.rpginventory.set.berserker.1", "tooltip.rpginventory.set.berserker.2"};
    private static final String[] SET_ARCHER = {"tooltip.rpginventory.set.archer.1", "tooltip.rpginventory.set.archer.2"};
    private static final String[] SET_MAGE = {"tooltip.rpginventory.set.mage.1"};
    private static final String[] SET_ARCHMAGE = {"tooltip.rpginventory.set.archmage.1"};
    private static final String[] SET_NECROMANCER = {"tooltip.rpginventory.set.necromancer.1", "tooltip.rpginventory.set.necromancer.2"};
    private static final String[] SET_PALADIN = {"tooltip.rpginventory.set.paladin.1", "tooltip.rpginventory.set.paladin.2"};
    private static final String[] SET_BEASTMASTER = {"tooltip.rpginventory.set.beastmaster.1"};
    private static final String[] SET_ROGUE = {"tooltip.rpginventory.set.rogue.1"};

    private static final String[] SHIELD_WOOD = {"tooltip.rpginventory.shield.wood.1"};
    private static final String[] SHIELD_IRON = {"tooltip.rpginventory.shield.iron.1"};
    private static final String[] SHIELD_GOLD = {"tooltip.rpginventory.shield.gold.1"};
    private static final String[] SHIELD_DIAMOND = {"tooltip.rpginventory.shield.diamond.1"};
    private static final String[] SHIELD_BERSERKER = {"tooltip.rpginventory.shield.berserker.1", "tooltip.rpginventory.shield.berserker.2"};
    private static final String[] SHIELD_ARCHER = {"tooltip.rpginventory.shield.archer.1", "tooltip.rpginventory.shield.archer.2", "tooltip.rpginventory.shield.archer.3"};
    private static final String[] SHIELD_MAGE = {"tooltip.rpginventory.shield.mage.1", "tooltip.rpginventory.shield.mage.2"};
    private static final String[] SHIELD_ARCHMAGE = {"tooltip.rpginventory.shield.archmage.1", "tooltip.rpginventory.shield.archmage.2", "tooltip.rpginventory.shield.archmage.3"};
    private static final String[] SHIELD_NECROMANCER = {"tooltip.rpginventory.shield.necromancer.1"};
    private static final String[] SHIELD_PALADIN = {"tooltip.rpginventory.shield.paladin.1"};
    private static final String[] SHIELD_BEASTMASTER = {"tooltip.rpginventory.shield.beastmaster.1"};
    private static final String[] SHIELD_ROGUE = {"tooltip.rpginventory.shield.rogue.1"};

    private static final String[] WEAPON_ELM_BOW = {
            "tooltip.rpginventory.weapon.elmBow.effects.1",
            "tooltip.rpginventory.weapon.elmBow.effects.2",
            "tooltip.rpginventory.weapon.elmBow.effects.3"
    };
    private static final String[] WEAPON_RAGE_BREAKER = {
            "tooltip.rpginventory.weapon.rageBreaker.effects.1",
            "tooltip.rpginventory.weapon.rageBreaker.effects.2"
    };
    private static final String[] WEAPON_PALADIN_PRIDE = {
            "tooltip.rpginventory.weapon.paladinPride.effects.1",
            "tooltip.rpginventory.weapon.paladinPride.effects.2",
            "tooltip.rpginventory.weapon.paladinPride.effects.3",
            "tooltip.rpginventory.weapon.paladinPride.effects.4"
    };
    private static final String[] WEAPON_SKULL = {
            "tooltip.rpginventory.weapon.Skull.effects.1",
            "tooltip.rpginventory.weapon.Skull.effects.2",
            "tooltip.rpginventory.weapon.Skull.effects.3"
    };
    private static final String[] WEAPON_FOREST_AXE = {
            "tooltip.rpginventory.weapon.forestAxe.effects.1",
            "tooltip.rpginventory.weapon.forestAxe.effects.2"
    };
    private static final String[] WEAPON_DAGGER = {
            "tooltip.rpginventory.weapon.dagger.effects.1",
            "tooltip.rpginventory.weapon.dagger.effects.2"
    };

    private RpgInventoryTooltips() {
    }

    public static void addClassSetBonus(List list, String className) {
        String[] keys = null;
        String title = null;
        String abilityName = null;
        String abilityDescription = null;
        if (RpgBaseAddon.CLASSBERSERKER.equals(className)) {
            keys = SET_BERSERKER;
            title = "tooltip.rpginventory.set.berserker.title";
            abilityName = "tooltip.rpginventory.ability.berserker.name";
            abilityDescription = "tooltip.rpginventory.ability.berserker.description";
        } else if (RpgBaseAddon.CLASSARCHER.equals(className)) {
            keys = SET_ARCHER;
            title = "tooltip.rpginventory.set.archer.title";
            abilityName = "tooltip.rpginventory.ability.archer.name";
            abilityDescription = "tooltip.rpginventory.ability.archer.description";
        } else if (RpgBaseAddon.CLASSALCHEMIST.equals(className)) {
            keys = SET_MAGE;
            title = "tooltip.rpginventory.set.mage.title";
            abilityName = "tooltip.rpginventory.ability.mage.name";
            abilityDescription = "tooltip.rpginventory.ability.mage.description";
        } else if (RpgArchmageAddon.CLASSARCHMAGE.equals(className)) {
            keys = SET_ARCHMAGE;
            title = "tooltip.rpginventory.set.archmage.title";
            abilityName = "tooltip.rpginventory.ability.archmage.name";
            abilityDescription = "tooltip.rpginventory.ability.archmage.description";
        } else if (RpgDreadAddon.CLASSNECRO.equals(className)) {
            keys = SET_NECROMANCER;
            title = "tooltip.rpginventory.set.necromancer.title";
            abilityName = "tooltip.rpginventory.ability.necromancer.name";
            abilityDescription = "tooltip.rpginventory.ability.necromancer.description";
        } else if (RpgDreadAddon.CLASSPALADIN.equals(className)) {
            keys = SET_PALADIN;
            title = "tooltip.rpginventory.set.paladin.title";
            abilityName = "tooltip.rpginventory.ability.paladin.name";
            abilityDescription = "tooltip.rpginventory.ability.paladin.description";
        } else if (RpgMastersAddon.CLASSBEASTMASTER.equals(className)) {
            keys = SET_BEASTMASTER;
            title = "tooltip.rpginventory.set.beastmaster.title";
            abilityName = "tooltip.rpginventory.ability.beastmaster.name";
            abilityDescription = "tooltip.rpginventory.ability.beastmaster.description";
        } else if (RpgMastersAddon.CLASSROGUE.equals(className)) {
            keys = SET_ROGUE;
            title = "tooltip.rpginventory.set.rogue.title";
            abilityName = "tooltip.rpginventory.ability.rogue.name";
            abilityDescription = "tooltip.rpginventory.ability.rogue.description";
        }
        if (title != null) {
            list.add(EnumChatFormatting.BLUE + StatCollector.translateToLocal(title));
            list.add(EnumChatFormatting.DARK_AQUA + StatCollector.translateToLocal("tooltip.rpginventory.set.requirement"));
            list.add(EnumChatFormatting.AQUA + StatCollector.translateToLocal("tooltip.rpginventory.set.passive"));
        }
        if (keys != null) {
            for (String key : keys) {
                String line;
                if ("tooltip.rpginventory.set.mage.1".equals(key)) {
                    line = translateFormatted(key,
                            formatNumber(ModConfig.rpgInventoryMageLegendGearManaDiscountPercent),
                            formatNumber(ModConfig.rpgInventoryMageLegendGearSpellDamage));
                } else if ("tooltip.rpginventory.set.archmage.1".equals(key)) {
                    line = translateFormatted(key,
                            formatNumber(ModConfig.rpgInventoryArchmageLegendGearManaDiscountPercent),
                            formatNumber(ModConfig.rpgInventoryArchmageLegendGearSpellDamage));
                } else {
                    line = StatCollector.translateToLocal(key);
                }
                list.add(EnumChatFormatting.GRAY + "- " + line);
            }
        }
        if (abilityName != null && abilityDescription != null) {
            list.add(EnumChatFormatting.LIGHT_PURPLE
                    + StatCollector.translateToLocal("tooltip.rpginventory.set.ability"));
            list.add(EnumChatFormatting.GRAY + "- "
                    + StatCollector.translateToLocal(abilityName) + ": "
                    + StatCollector.translateToLocal(abilityDescription));
            list.add(EnumChatFormatting.DARK_GRAY
                    + StatCollector.translateToLocal("tooltip.rpginventory.set.activation"));
        }
    }

    /** Adds the precise explanation registered for an RPGInventory weapon. */
    public static void addWeaponInformation(List list, Item item) {
        if (item == null) {
            return;
        }
        String name = item.getUnlocalizedName();
        int separator = name.lastIndexOf('.');
        addWeaponInformation(list, name.substring(separator + 1));
    }

    private static void addWeaponInformation(List list, String weaponName) {
        String prefix = "tooltip.rpginventory.weapon." + weaponName;
        String requirement = StatCollector.translateToLocal(prefix + ".requirement");
        String effects = StatCollector.translateToLocal("tooltip.rpginventory.weapon.effects");
        String usage = StatCollector.translateToLocal("tooltip.rpginventory.weapon.use");
        String[] effectKeys = getWeaponEffectKeys(weaponName);
        if (effectKeys == null || requirement.equals(prefix + ".requirement")) {
            return;
        }
        list.add(EnumChatFormatting.DARK_AQUA + requirement);
        list.add(EnumChatFormatting.AQUA + effects);
        addLines(list, effectKeys, EnumChatFormatting.GRAY, "- ");
        list.add(EnumChatFormatting.LIGHT_PURPLE + usage);
        list.add(EnumChatFormatting.DARK_GRAY + "- "
                + StatCollector.translateToLocal(prefix + ".use"));
    }

    private static String[] getWeaponEffectKeys(String weaponName) {
        if ("elmBow".equals(weaponName)) return WEAPON_ELM_BOW;
        if ("rageBreaker".equals(weaponName)) return WEAPON_RAGE_BREAKER;
        if ("paladinPride".equals(weaponName)) return WEAPON_PALADIN_PRIDE;
        if ("Skull".equals(weaponName)) return WEAPON_SKULL;
        if ("forestAxe".equals(weaponName)) return WEAPON_FOREST_AXE;
        if ("dagger".equals(weaponName)) return WEAPON_DAGGER;
        return null;
    }

    public static void addShieldInformation(List list, ItemRpgInvArmor shield) {
        if (!(shield instanceof ItemRpgInvShields)) {
            list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(
                    "tooltip.rpginventory.shield.innateClassProtection"));
        }
        int fullBlockDenominator = shield.getBlockChance();
        if (fullBlockDenominator > 0) {
            list.add(EnumChatFormatting.GRAY + translateFormatted(
                    "tooltip.rpginventory.shield.blocking", Integer.toString(fullBlockDenominator)));
        }
        if (shield == RpgMastersAddon.daggers) {
            addWeaponInformation(list, "dagger");
        }
        addLines(list, getShieldKeys(shield), EnumChatFormatting.GOLD);
        String boundClass = shield.bindShieldToArmorClass();
        if (boundClass != null && !"none".equals(boundClass)) {
            addClassSetBonus(list, boundClass);
        }
    }

    private static String[] getShieldKeys(ItemRpgInvArmor shield) {
        if (shield == RpgVanillaShields.shieldWood) return SHIELD_WOOD;
        if (shield == RpgVanillaShields.shieldIron) return SHIELD_IRON;
        if (shield == RpgVanillaShields.shieldGold) return SHIELD_GOLD;
        if (shield == RpgVanillaShields.shieldDiamond) return SHIELD_DIAMOND;
        if (shield == RpgBaseAddon.berserkerShield) return SHIELD_BERSERKER;
        if (shield == RpgBaseAddon.archerShield) return SHIELD_ARCHER;
        if (shield == RpgBaseAddon.talisman) return SHIELD_MAGE;
        if (shield == RpgArchmageAddon.archBook) return SHIELD_ARCHMAGE;
        if (shield == RpgDreadAddon.necroShield) return SHIELD_NECROMANCER;
        if (shield == RpgDreadAddon.paladinShield) return SHIELD_PALADIN;
        if (shield == RpgMastersAddon.beastShield) return SHIELD_BEASTMASTER;
        if (shield == RpgMastersAddon.daggers) return SHIELD_ROGUE;
        return null;
    }

    private static void addLines(List list, String[] keys, EnumChatFormatting color) {
        addLines(list, keys, color, "");
    }

    private static void addLines(List list, String[] keys, EnumChatFormatting color, String prefix) {
        if (keys == null) {
            return;
        }
        for (String key : keys) {
            list.add(color + prefix + StatCollector.translateToLocal(key));
        }
    }

    private static String formatNumber(float value) {
        return value == (int)value ? Integer.toString((int)value) : Float.toString(value);
    }

    /** Formats the small RPG/Hexxit tooltip templates without Minecraft's fragile formatter. */
    public static String translateFormatted(String key, String... values) {
        String text = StatCollector.translateToLocal(key);
        if (values != null) {
            for (String value : values) {
                int marker = text.indexOf("%s");
                if (marker < 0) {
                    break;
                }
                String replacement = value == null ? "" : value;
                text = text.substring(0, marker) + replacement + text.substring(marker + 2);
            }
        }
        return text.replace("%%", "%");
    }
}
