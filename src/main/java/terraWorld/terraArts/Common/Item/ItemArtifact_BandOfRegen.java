/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 */
package terraWorld.terraArts.Common.Item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import terraWorld.terraArts.Common.Item.ItemArtifact;

public class ItemArtifact_BandOfRegen
extends ItemArtifact {
    @Override
    public void onArtUpdate(ItemStack par1ItemStack, EntityPlayer p) {
        int ticks = p.ticksExisted % 120;
        if (ticks == 0 && p.getHealth() < p.getMaxHealth()) {
            p.heal(1.0f);
        }
    }
}

