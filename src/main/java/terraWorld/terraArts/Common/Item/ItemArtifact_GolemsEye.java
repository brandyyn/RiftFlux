/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  DummyCore.Utils.MathUtils
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 */
package terraWorld.terraArts.Common.Item;

import java.util.Random;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import terraWorld.terraArts.Common.Item.ItemArtifact;
import terraWorld.terraArts.Network.TAPacketHandler;

public class ItemArtifact_GolemsEye
extends ItemArtifact {
    @Override
    public float setDamageOnAttack(ItemStack par1ItemStack, EntityPlayer p, EntityLivingBase base, float am) {
        if (p.worldObj.rand.nextFloat() < 0.3f) {
            for (int i = 0; i < 20; ++i) {
                base.worldObj.spawnParticle("magicCrit", base.posX + (p.getRNG().nextFloat() - 0.5F),
                        base.posY + 1.0D + (p.getRNG().nextFloat() - 0.5F),
                        base.posZ + (p.getRNG().nextFloat() - 0.5F), 0.0D, 0.0D, 0.0D);
            }
            am *= 2.0f;
        }
        return am;
    }
}
