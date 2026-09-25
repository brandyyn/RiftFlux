/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.ResourceLocation
 */
package addonBasic.items.armor;

import addonBasic.RpgBaseAddon;
import addonBasic.models.item.ModelIronThorn;
import addonBasic.models.item.ModelMageBook;
import addonBasic.models.item.ModelShield;
import net.minecraft.util.ResourceLocation;
import rpgInventory.item.armor.ItemRpgInvArmor;
import rpgInventory.models.MainShield;

public class ItemAddonShields
extends ItemRpgInvArmor {
    private ModelIronThorn it = new ModelIronThorn();
    private ModelShield ms = new ModelShield();
    private ModelMageBook bm = new ModelMageBook();
    public static final ResourceLocation mantle = new ResourceLocation("subaraki:jewels/talisman.png");

    public ItemAddonShields(int par4, int maxDamage, String name, String resourcelocation) {
        super(par4, maxDamage, -1, resourcelocation);
    }

    @Override
    public ResourceLocation getMantleTexture() {
        return mantle;
    }

    @Override
    public String bindShieldToArmorClass() {
        if (((Object)((Object)this)).equals(RpgBaseAddon.berserkerShield)) {
            return RpgBaseAddon.CLASSBERSERKER;
        }
        if (((Object)((Object)this)).equals(RpgBaseAddon.archerShield)) {
            return RpgBaseAddon.CLASSARCHER;
        }
        if (((Object)((Object)this)).equals(RpgBaseAddon.talisman)) {
            return RpgBaseAddon.CLASSALCHEMIST;
        }
        return super.bindShieldToArmorClass();
    }

    @Override
    public MainShield getShieldModel() {
        if (((Object)((Object)this)).equals(RpgBaseAddon.berserkerShield)) {
            return this.it;
        }
        if (((Object)((Object)this)).equals(RpgBaseAddon.archerShield)) {
            return this.ms;
        }
        if (((Object)((Object)this)).equals(RpgBaseAddon.talisman)) {
            return this.bm;
        }
        return super.getShieldModel();
    }

    @Override
    public boolean isMantle() {
        return ((Object)((Object)this)).equals(RpgBaseAddon.talisman);
    }

    @Override
    public String shieldClass() {
        if (((Object)((Object)this)).equals(RpgBaseAddon.berserkerShield)) {
            return RpgBaseAddon.CLASSBERSERKERSHIELD;
        }
        if (((Object)((Object)this)).equals(RpgBaseAddon.archerShield)) {
            return RpgBaseAddon.CLASSARCHERSHIELD;
        }
        if (((Object)((Object)this)).equals(RpgBaseAddon.talisman)) {
            return RpgBaseAddon.CLASSALCHEMISTSHIELD;
        }
        return super.shieldClass();
    }

    @Override
    public double getBlockChancePercent() {
        if (((Object)((Object)this)).equals(RpgBaseAddon.berserkerShield)) {
            return configuredBlockChance(14.0D);
        }
        if (((Object)((Object)this)).equals(RpgBaseAddon.archerShield)) {
            return configuredBlockChance(12.0D);
        }
        if (((Object)((Object)this)).equals(RpgBaseAddon.talisman)) {
            return configuredBlockChance(9.0D);
        }
        return super.getBlockChancePercent();
    }

    @Override
    public double getInnateDamageReductionPercent() {
        if (((Object)((Object)this)).equals(RpgBaseAddon.berserkerShield)
                || ((Object)((Object)this)).equals(RpgBaseAddon.archerShield)
                || ((Object)((Object)this)).equals(RpgBaseAddon.talisman)) {
            if (((Object)((Object)this)).equals(RpgBaseAddon.berserkerShield)) {
                return configuredDamageReduction(38.0D);
            }
            if (((Object)((Object)this)).equals(RpgBaseAddon.archerShield)) {
                return configuredDamageReduction(18.0D);
            }
            return configuredDamageReduction(15.0D);
        }
        return super.getInnateDamageReductionPercent();
    }

    @Override
    public double getInnateMeleeDamageReductionPercent() {
        if (((Object)((Object)this)).equals(RpgBaseAddon.berserkerShield)) {
            return configuredMeleeDamageReduction(38.0D);
        }
        if (((Object)((Object)this)).equals(RpgBaseAddon.archerShield)) {
            return configuredMeleeDamageReduction(18.0D);
        }
        if (((Object)((Object)this)).equals(RpgBaseAddon.talisman)) {
            return configuredMeleeDamageReduction(15.0D);
        }
        return super.getInnateMeleeDamageReductionPercent();
    }

    @Override
    public double getInnateRangedDamageReductionPercent() {
        if (((Object)((Object)this)).equals(RpgBaseAddon.berserkerShield)) {
            return configuredRangedDamageReduction(12.0D);
        }
        if (((Object)((Object)this)).equals(RpgBaseAddon.archerShield)) {
            return configuredRangedDamageReduction(42.0D);
        }
        if (((Object)((Object)this)).equals(RpgBaseAddon.talisman)) {
            return configuredRangedDamageReduction(22.0D);
        }
        return super.getInnateRangedDamageReductionPercent();
    }
}
