package rpgInventory.item;

import addonArchmage.RpgArchmageAddon;
import addonBasic.RpgBaseAddon;
import addonDread.RpgDreadAddon;
import addonMasters.RpgMastersAddon;
import java.util.List;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import rpgInventory.item.armor.ItemRpgInvArmor;
import rpgVanillaShields.RpgVanillaShields;

public final class RpgInventoryTooltips {
    private static final String[] SET_BERSERKER = {"tooltip.rpginventory.set.berserker.1", "tooltip.rpginventory.set.berserker.2"};
    private static final String[] SET_ARCHER = {"tooltip.rpginventory.set.archer.1", "tooltip.rpginventory.set.archer.2"};
    private static final String[] SET_MAGE = {"tooltip.rpginventory.set.mage.1", "tooltip.rpginventory.set.mage.2"};
    private static final String[] SET_ARCHMAGE = {"tooltip.rpginventory.set.archmage.1", "tooltip.rpginventory.set.archmage.2"};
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

    private RpgInventoryTooltips() {
    }

    public static void addClassSetBonus(List list, String className) {
        String[] keys = null;
        if (RpgBaseAddon.CLASSBERSERKER.equals(className)) {
            keys = SET_BERSERKER;
        } else if (RpgBaseAddon.CLASSARCHER.equals(className)) {
            keys = SET_ARCHER;
        } else if (RpgBaseAddon.CLASSALCHEMIST.equals(className)) {
            keys = SET_MAGE;
        } else if (RpgArchmageAddon.CLASSARCHMAGE.equals(className)) {
            keys = SET_ARCHMAGE;
        } else if (RpgDreadAddon.CLASSNECRO.equals(className)) {
            keys = SET_NECROMANCER;
        } else if (RpgDreadAddon.CLASSPALADIN.equals(className)) {
            keys = SET_PALADIN;
        } else if (RpgMastersAddon.CLASSBEASTMASTER.equals(className)) {
            keys = SET_BEASTMASTER;
        } else if (RpgMastersAddon.CLASSROGUE.equals(className)) {
            keys = SET_ROGUE;
        }
        addLines(list, keys, EnumChatFormatting.AQUA);
    }

    public static void addShieldInformation(List list, ItemRpgInvArmor shield) {
        int fullBlockDenominator = shield.getBlockChance();
        if (fullBlockDenominator > 0) {
            list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted(
                    "tooltip.rpginventory.shield.blocking", fullBlockDenominator));
        }
        addLines(list, getShieldKeys(shield), EnumChatFormatting.GOLD);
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
        if (keys == null) {
            return;
        }
        for (String key : keys) {
            list.add(color + StatCollector.translateToLocal(key));
        }
    }
}
