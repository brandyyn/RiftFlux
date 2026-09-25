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
    public double getBlockChancePercent() {
        if (((Object)((Object)this)).equals(RpgDreadAddon.necroShield)) {
            return configuredBlockChance(8.0D);
        }
        if (((Object)((Object)this)).equals(RpgDreadAddon.paladinShield)) {
            return configuredBlockChance(18.0D);
        }
        return super.getBlockChancePercent();
    }

    @Override
    public double getInnateDamageReductionPercent() {
        if (((Object)((Object)this)).equals(RpgDreadAddon.necroShield)
                || ((Object)((Object)this)).equals(RpgDreadAddon.paladinShield)) {
            return configuredDamageReduction(
                    ((Object)((Object)this)).equals(RpgDreadAddon.necroShield) ? 24.0D : 34.0D);
        }
        return super.getInnateDamageReductionPercent();
    }

    @Override
    public double getInnateMeleeDamageReductionPercent() {
        if (((Object)((Object)this)).equals(RpgDreadAddon.necroShield)) {
            return configuredMeleeDamageReduction(24.0D);
        }
        if (((Object)((Object)this)).equals(RpgDreadAddon.paladinShield)) {
            return configuredMeleeDamageReduction(34.0D);
        }
        return super.getInnateMeleeDamageReductionPercent();
    }

    @Override
    public double getInnateRangedDamageReductionPercent() {
        if (((Object)((Object)this)).equals(RpgDreadAddon.necroShield)) {
            return configuredRangedDamageReduction(20.0D);
        }
        if (((Object)((Object)this)).equals(RpgDreadAddon.paladinShield)) {
            return configuredRangedDamageReduction(30.0D);
        }
        return super.getInnateRangedDamageReductionPercent();
    }
}
