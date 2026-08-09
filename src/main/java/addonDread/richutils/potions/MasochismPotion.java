/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.potion.Potion
 */
package addonDread.richutils.potions;

import net.minecraft.potion.Potion;

public class MasochismPotion
extends Potion {
    public boolean regen2 = false;

    public MasochismPotion(int id) {
        super(id, false, 0x440404);
        this.setIconIndex(7, 0);
        this.setPotionName("potion.masochism");
        this.setEffectiveness(0.25);
    }
}

