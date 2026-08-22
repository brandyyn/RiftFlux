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

public class ItemArtifact_ShinyRedBaloon
extends ItemArtifact {
    @Override
    public void setJump(ItemStack par1ItemStack, EntityPlayer p) {
        p.motionY += (double)0.2f;
    }

    @Override
    public float setFallDistance(ItemStack par1ItemStack, EntityPlayer p, float am) {
        if (am > 2.0f) {
            am -= 2.0f;
        }
        return am;
    }
}

