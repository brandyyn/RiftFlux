/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.item.EntityExpBottle
 *  net.minecraft.entity.item.EntityXPOrb
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.world.World
 */
package addonMasters.entity;

import addonMasters.entity.EntityPetXP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityPetXPBottle
extends EntityExpBottle {
    public EntityPetXPBottle(World par1World) {
        super(par1World);
    }

    public EntityPetXPBottle(World par1World, double par2, double par4, double par6) {
        super(par1World, par2, par4, par6);
    }

    public EntityPetXPBottle(World par1World, EntityLivingBase par2EntityLiving) {
        super(par1World, par2EntityLiving);
    }

    protected void onImpact(MovingObjectPosition par1MovingObjectPosition) {
        if (!this.worldObj.isRemote) {
            int j;
            this.worldObj.playAuxSFX(2002, (int)Math.round(this.posX), (int)Math.round(this.posY), (int)Math.round(this.posZ), 0);
            for (int i = 3 + this.worldObj.rand.nextInt(5) + this.worldObj.rand.nextInt(5); i > 0; i -= j) {
                j = EntityXPOrb.getXPSplit((int)i);
                this.worldObj.spawnEntityInWorld((Entity)new EntityPetXP(this.worldObj, this.posX, this.posY, this.posZ, j));
            }
            this.setDead();
        }
    }
}

