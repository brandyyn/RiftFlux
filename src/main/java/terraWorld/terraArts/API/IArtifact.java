/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 */
package terraWorld.terraArts.API;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface IArtifact {
    public void onUpdate(ItemStack var1, World var2, Entity var3, int var4, boolean var5);

    public String getSpeedModifierName(ItemStack var1);

    public float getSpeedModifierValue(ItemStack var1);

    public float setDamage(ItemStack var1, EntityPlayer var2, float var3);

    public float setFallDistance(ItemStack var1, EntityPlayer var2, float var3);

    public void setJump(ItemStack var1, EntityPlayer var2);

    public void onArtUpdate(ItemStack var1, EntityPlayer var2);

    public float setDamageOnAttack(ItemStack var1, EntityPlayer var2, EntityLivingBase var3, float var4);

    public float getKnockbackModifierValue(ItemStack var1);

    public boolean performJump(ItemStack var1, EntityPlayer var2);

    public boolean holdJump(ItemStack var1, EntityPlayer var2);
}

