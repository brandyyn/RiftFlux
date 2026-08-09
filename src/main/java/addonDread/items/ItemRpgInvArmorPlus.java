/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  addonDread.RpgDreadAddon
 */
package addonDread.items;

import addonDread.RpgDreadAddon;
import addonDread.models.NecroShield;
import addonDread.models.PalaShield;
import rpgInventory.item.armor.ItemRpgInvArmor;
import rpgInventory.models.MainShield;

public class ItemRpgInvArmorPlus
extends ItemRpgInvArmor {
    private NecroShield nec = new NecroShield();
    private PalaShield pala = new PalaShield();

    public ItemRpgInvArmorPlus(int par4, int maxDamage, String name, String loc) {
        super(par4, maxDamage, -1, loc);
    }

    @Override
    public String bindShieldToArmorClass() {
        if (((Object)((Object)this)).equals(RpgDreadAddon.necroShield)) {
            return RpgDreadAddon.CLASSNECRO;
        }
        if (((Object)((Object)this)).equals(RpgDreadAddon.paladinShield)) {
            return RpgDreadAddon.CLASSPALADIN;
        }
        return super.bindShieldToArmorClass();
    }

    @Override
    public MainShield getShieldModel() {
        if (((Object)((Object)this)).equals(RpgDreadAddon.necroShield)) {
            return this.nec;
        }
        if (((Object)((Object)this)).equals(RpgDreadAddon.paladinShield)) {
            return this.pala;
        }
        return super.getShieldModel();
    }

    @Override
    public String shieldClass() {
        if (((Object)((Object)this)).equals(RpgDreadAddon.necroShield)) {
            return RpgDreadAddon.CLASSNECROSHIELD;
        }
        if (((Object)((Object)this)).equals(RpgDreadAddon.paladinShield)) {
            return RpgDreadAddon.CLASSPALADINSHIELD;
        }
        return super.shieldClass();
    }

    @Override
    public int getBlockChance() {
        if (((Object)((Object)this)).equals(RpgDreadAddon.necroShield)) {
            return 45;
        }
        if (((Object)((Object)this)).equals(RpgDreadAddon.paladinShield)) {
            return 45;
        }
        return super.getBlockChance();
    }
}


