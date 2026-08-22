/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.MathHelper
 */
package terraWorld.terraArts.Common.Item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import terraWorld.terraArts.Common.Item.ItemArtifact;

public class ItemArtifact_TitansGlove
extends ItemArtifact {
    @Override
    public float setDamageOnAttack(ItemStack par1ItemStack, EntityPlayer p, EntityLivingBase base, float am) {
        float i = 1.7f;
        base.addVelocity((double)(-MathHelper.sin((float)(p.rotationYaw * (float)Math.PI / 180.0f)) * i * 0.5f), 0.1, (double)(MathHelper.cos((float)(p.rotationYaw * (float)Math.PI / 180.0f)) * i * 0.5f));
        return am;
    }
}

