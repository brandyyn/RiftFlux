/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.projectile.EntityThrowable
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.world.World
 */
package terraWorld.terraArts.Common.Entity;

import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityFallingStar
extends EntityThrowable {
    public EntityFallingStar(World par1World) {
        super(par1World);
        this.setSize(0.25f, 0.25f);
    }

    public EntityFallingStar(World par1World, EntityLivingBase par2EntityLivingBase) {
        super(par1World, par2EntityLivingBase);
    }

    public void onUpdate() {
        List elb;
        super.onUpdate();
        this.motionY -= 0.1;
        if (this.worldObj.rand.nextFloat() < 0.2f) {
            this.worldObj.playSound(this.posX, this.posY, this.posZ, "fireworks.launch", 10.0f, 0.1f, true);
        }
        if (!(elb = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox((double)(this.posX - 2.0), (double)(this.posY - 2.0), (double)(this.posZ - 2.0), (double)(this.posX + 2.0), (double)(this.posY + 2.0), (double)(this.posZ + 2.0)))).isEmpty()) {
            for (int i = 0; i < elb.size(); ++i) {
                EntityLivingBase base = (EntityLivingBase)elb.get(i);
                if (base.equals((Object)this.getThrower())) continue;
                base.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 5.0F);
                this.setDead();
                break;
            }
        }
    }

    protected void onImpact(MovingObjectPosition movingobjectposition) {
        this.setDead();
    }
}
