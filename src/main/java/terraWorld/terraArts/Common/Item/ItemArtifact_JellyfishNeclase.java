/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.block.material.Material
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 */
package terraWorld.terraArts.Common.Item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import terraWorld.terraArts.Common.Item.ItemArtifact;

public class ItemArtifact_JellyfishNeclase
extends ItemArtifact {
    @Override
    public void onArtUpdate(ItemStack par1ItemStack, EntityPlayer p) {
        Block b = p.worldObj.getBlock((int)p.posX, (int)p.posY + 1, (int)p.posZ);
        if (p.isInsideOfMaterial(Material.water)) {
            p.addPotionEffect(new PotionEffect(Potion.nightVision.id, 20, 0, true));
        }
    }
}

