package com.voidsrift.riftflux.morecreeps.item;

/**
 * 1.2.5 Rage Armor, crafted from Raging Bull Hide. Same material values as Zebra Armor; helmet, chest and boots use
 * layer 1, the leggings layer 2.
 */
public class ItemArmorRage extends CreepsItemArmor {
    private static final String[] ITEM_NAMES = {"rage_helmet", "rage_body", "rage_legs", "rage_boots"};
    private static final String[] TEXTURE_NAMES = {"ragehelmet", "ragebody", "ragelegs", "rageboots"};

    /** @param armorType 0 helmet, 1 chest, 2 legs, 3 boots */
    public ItemArmorRage(int armorType) {
        super(ITEM_NAMES[armorType], TEXTURE_NAMES[armorType], CreepsItems.RAGE_ARMOR, 5, armorType, "rage_armor");
    }
}
