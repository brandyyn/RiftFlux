/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  DummyCore.Utils.MathUtils
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 */
package terraWorld.terraArts.Common.Item;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import terraWorld.terraArts.API.IArtifact;
import terraWorld.terraArts.Common.Entity.EntityFallingStar;
import terraWorld.terraArts.Common.Inventory.AccessoryLoadout;
import terraWorld.terraArts.Common.Item.ItemArtifact;
import terraWorld.terraArts.Utils.TAUtils;

public class ItemArtifact_StarCloak
extends ItemArtifact {
    @Override
    public float setDamage(ItemStack par1ItemStack, EntityPlayer p, float am) {
        boolean shouldWork = !TAUtils.getInventory(p).getLoadout().has(AccessoryLoadout.STAR_VEIL);
        if (shouldWork) {
            for (int i = 0; i < 1 + p.worldObj.rand.nextInt(5); ++i) {
                EntityFallingStar star = new EntityFallingStar(p.worldObj, (EntityLivingBase)p);
                star.setPositionAndRotation(p.posX + (p.worldObj.rand.nextDouble() * 2.0D - 1.0D) * 4.0D,
                        p.posY + 32.0D, p.posZ + (p.worldObj.rand.nextDouble() * 2.0D - 1.0D) * 4.0D, 0.0F, 0.0F);
                if (!p.worldObj.isRemote) {
                    p.worldObj.spawnEntityInWorld((Entity)star);
                }
                star.motionX = 0.0;
                star.motionZ = 0.0;
            }
        }
        return am;
    }
}
