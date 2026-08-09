/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.potion.Potion
 */
package addonDread.richutils.potions;

import net.minecraft.potion.Potion;

public class DecomposePotion
extends Potion {
    public DecomposePotion(int id) {
        super(id, true, 0);
        this.setIconIndex(3, 1);
        this.setPotionName("potion.decompose");
    }
}

