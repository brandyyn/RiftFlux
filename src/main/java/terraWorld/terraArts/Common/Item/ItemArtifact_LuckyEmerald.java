/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 */
package terraWorld.terraArts.Common.Item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import terraWorld.terraArts.Common.Item.ItemArtifact;

public class ItemArtifact_LuckyEmerald
extends ItemArtifact {
    @Override
    public float setDamageOnAttack(ItemStack par1ItemStack, EntityPlayer p, EntityLivingBase base, float am) {
        if (p.worldObj.rand.nextFloat() < 0.05f) {
            Item emerald = Items.emerald;
            p.dropItem(emerald, 1);
        }
        return am;
    }
}

