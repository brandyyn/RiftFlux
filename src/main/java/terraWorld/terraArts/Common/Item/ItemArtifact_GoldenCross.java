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

public class ItemArtifact_GoldenCross
extends ItemArtifact {
    @Override
    public float setDamage(ItemStack par1ItemStack, EntityPlayer p, float am) {
        p.hurtResistantTime = 60;
        p.hurtTime = 60;
        return am;
    }
}

