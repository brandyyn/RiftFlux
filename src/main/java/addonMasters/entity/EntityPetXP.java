/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.block.material.Material
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.item.EntityXPOrb
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Blocks
 *  net.minecraft.util.MathHelper
 *  net.minecraft.world.World
 */
package addonMasters.entity;

import addonMasters.entity.IPet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityPetXP
extends EntityXPOrb {
    IPet closestPet;

    public EntityPetXP(World par1World) {
        super(par1World);
    }

    public EntityPetXP(World par1World, double x, double y, double z, int amount) {
        super(par1World, x, y, z, amount);
    }

    public IPet getClosestPet(World world, double par1, double par3, double par5) {
        double oldDistance = -1.0;
        double searchdistance = 20.0;
        IPet var11 = null;
        List<IPet> pets = world.getEntitiesWithinAABB(IPet.class, this.boundingBox.expand(14.0, 14.0, 14.0));
        for (IPet thisPet : pets) {
            double newDistance = ((EntityLiving)thisPet).getDistanceSq(par1, par3, par5);
            if (!(searchdistance < 0.0) && !(newDistance < searchdistance * searchdistance) || oldDistance != -1.0 && !(newDistance < oldDistance)) continue;
            oldDistance = newDistance;
            var11 = thisPet;
        }
        return var11;
    }

    public void onCollideWithPlayer(EntityPlayer par1EntityPlayer) {
    }

    public void onUpdate() {
        double var7;
        double var5;
        double var3;
        double var9;
        double var11;
        this.xpColor = 0xFF2222;
        if (this.field_70532_c > 0) {
            --this.field_70532_c;
        }
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.motionY -= (double)0.03f;
        if (this.worldObj.getBlock(MathHelper.floor_double((double)this.posX), MathHelper.floor_double((double)this.posY), MathHelper.floor_double((double)this.posZ)).getMaterial() == Material.lava) {
            this.motionY = 0.2f;
            this.motionX = (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2f;
            this.motionZ = (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2f;
            this.playSound("random.fizz", 0.4f, 2.0f + this.rand.nextFloat() * 0.4f);
        }
        double var1 = 8.0;
        if (this.closestPet == null || ((EntityLiving)this.closestPet).getDistanceSqToEntity((Entity)this) > var1 * var1) {
            this.closestPet = this.getClosestPet(this.worldObj, this.posX, this.posY, this.posZ);
        }
        if (this.closestPet != null && (var11 = 1.0 - (var9 = Math.sqrt((var3 = (((EntityLiving)this.closestPet).posX - this.posX) / var1) * var3 + (var5 = (((EntityLiving)this.closestPet).posY + (double)((EntityLiving)this.closestPet).getEyeHeight() - this.posY) / var1) * var5 + (var7 = (((EntityLiving)this.closestPet).posZ - this.posZ) / var1) * var7))) > 0.0) {
            var11 *= var11;
            this.motionX += var3 / var9 * var11 * 0.4;
            this.motionY += var5 / var9 * var11 * 0.1;
            this.motionZ += var7 / var9 * var11 * 0.4;
        }
        this.moveEntity(this.motionX, this.motionY, this.motionZ);
        float var13 = 0.98f;
        if (this.onGround) {
            var13 = 0.58800006f;
            Block var4 = this.worldObj.getBlock(MathHelper.floor_double((double)this.posX), MathHelper.floor_double((double)this.boundingBox.minY) - 1, MathHelper.floor_double((double)this.posZ));
            if (var4 != Blocks.air) {
                var13 = var4.slipperiness * 0.98f;
            }
        }
        this.motionX *= (double)var13;
        this.motionY *= (double)0.98f;
        this.motionZ *= (double)var13;
        if (this.onGround) {
            this.motionY *= (double)-0.9f;
        }
        ++this.xpColor;
        ++this.xpOrbAge;
        if (this.xpOrbAge >= 6000) {
            this.setDead();
        }
    }
}
