/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 */
package terraWorld.terraArts.Common.Item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import terraWorld.terraArts.Common.Item.ItemArtifact;

public class ItemArtifact_SunStone
extends ItemArtifact {
    @Override
    public void onArtUpdate(ItemStack par1ItemStack, EntityPlayer p) {
        if (p.worldObj.isDaytime()) {
            p.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 10, 0, true));
            p.addPotionEffect(new PotionEffect(Potion.field_76444_x.id, 100, 0, true));
        }
    }

    @Override
    public float setDamage(ItemStack par1ItemStack, EntityPlayer p, float am) {
        return p.worldObj.isDaytime() ? am / 1.5f : am;
    }
}

