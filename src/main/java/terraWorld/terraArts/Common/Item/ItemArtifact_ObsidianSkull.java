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

public class ItemArtifact_ObsidianSkull
extends ItemArtifact {
    @Override
    public void onArtUpdate(ItemStack par1ItemStack, EntityPlayer p) {
        if (p.isBurning()) {
            p.extinguish();
        }
    }
}

