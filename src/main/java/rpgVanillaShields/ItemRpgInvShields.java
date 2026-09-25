/*
 * Decompiled with CFR 0.152.
 */
package rpgVanillaShields;

import rpgInventory.item.armor.ItemRpgInvArmor;
import rpgInventory.models.MainShield;
import rpgVanillaShields.RpgVanillaShields;
import rpgVanillaShields.VanillaShield;

public class ItemRpgInvShields
extends ItemRpgInvArmor {
    private VanillaShield van = new VanillaShield();

    public ItemRpgInvShields(int par4, int maxDamage, String name, String resourcelocation) {
        super(par4, maxDamage, 17, resourcelocation);
    }

    @Override
    public String bindShieldToArmorClass() {
        return "none";
    }

    @Override
    public MainShield getShieldModel() {
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldDiamond) || ((Object)((Object)this)).equals(RpgVanillaShields.shieldGold) || ((Object)((Object)this)).equals(RpgVanillaShields.shieldIron) || ((Object)((Object)this)).equals(RpgVanillaShields.shieldWood)) {
            return this.van;
        }
        return new MainShield();
    }

    @Override
    public String shieldClass() {
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldWood)) {
            return RpgVanillaShields.WOODENSHIELD;
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldIron)) {
            return RpgVanillaShields.IRONSHIELD;
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldGold)) {
            return RpgVanillaShields.GOLDENSHIELD;
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldDiamond)) {
            return RpgVanillaShields.DIAMONDSHIELD;
        }
        return super.shieldClass();
    }

    @Override
    public double getBlockChancePercent() {
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldWood)) {
            return configuredBlockChance(4.0D);
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldIron)) {
            return configuredBlockChance(7.0D);
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldGold)) {
            return configuredBlockChance(10.0D);
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldDiamond)) {
            return configuredBlockChance(16.0D);
        }
        return super.getBlockChancePercent();
    }

    @Override
    public double getInnateDamageReductionPercent() {
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldWood)) {
            return configuredDamageReduction(12.0D);
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldIron)) {
            return configuredDamageReduction(20.0D);
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldGold)) {
            return configuredDamageReduction(14.0D);
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldDiamond)) {
            return configuredDamageReduction(32.0D);
        }
        return super.getInnateDamageReductionPercent();
    }

    @Override
    public double getInnateMeleeDamageReductionPercent() {
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldWood)) {
            return configuredMeleeDamageReduction(12.0D);
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldIron)) {
            return configuredMeleeDamageReduction(20.0D);
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldGold)) {
            return configuredMeleeDamageReduction(14.0D);
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldDiamond)) {
            return configuredMeleeDamageReduction(32.0D);
        }
        return super.getInnateMeleeDamageReductionPercent();
    }

    @Override
    public double getInnateRangedDamageReductionPercent() {
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldWood)) {
            return configuredRangedDamageReduction(8.0D);
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldIron)) {
            return configuredRangedDamageReduction(14.0D);
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldGold)) {
            return configuredRangedDamageReduction(25.0D);
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldDiamond)) {
            return configuredRangedDamageReduction(28.0D);
        }
        return super.getInnateRangedDamageReductionPercent();
    }
}
