/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.ResourceLocation
 */
package addonArchmage;

import addonArchmage.RpgArchmageAddon;
import addonBasic.models.item.ModelMageBook;
import net.minecraft.util.ResourceLocation;
import rpgInventory.item.armor.ItemRpgInvArmor;
import rpgInventory.models.MainShield;

public class ItemMageShield
extends ItemRpgInvArmor {
    private ModelMageBook book = new ModelMageBook();
    public static final ResourceLocation mantle = new ResourceLocation("subaraki:jewels/magemantle.png");

    public ItemMageShield(int par4, int maxDamage, String name, String resourcelocation) {
        super(par4, maxDamage, -1, resourcelocation);
    }

    @Override
    public String bindShieldToArmorClass() {
        return RpgArchmageAddon.CLASSARCHMAGE;
    }

    @Override
    public ResourceLocation getMantleTexture() {
        return mantle;
    }

    @Override
    public MainShield getShieldModel() {
        if (((Object)((Object)this)).equals(RpgArchmageAddon.archBook)) {
            return this.book;
        }
        return super.getShieldModel();
    }

    @Override
    public boolean isMantle() {
        return true;
    }

    @Override
    public String shieldClass() {
        return RpgArchmageAddon.CLASSARCHMAGESHIELD;
    }

    @Override
    public double getBlockChancePercent() {
        return configuredBlockChance(11.0D);
    }

    @Override
    public double getInnateDamageReductionPercent() {
        return configuredDamageReduction(22.0D);
    }

    @Override
    public double getInnateMeleeDamageReductionPercent() {
        return configuredMeleeDamageReduction(22.0D);
    }

    @Override
    public double getInnateRangedDamageReductionPercent() {
        return configuredRangedDamageReduction(35.0D);
    }
}
