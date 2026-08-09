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
    public int getBlockChance() {
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldWood)) {
            return 75;
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldIron)) {
            return 50;
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldGold)) {
            return 25;
        }
        if (((Object)((Object)this)).equals(RpgVanillaShields.shieldDiamond)) {
            return 10;
        }
        return super.getBlockChance();
    }
}

