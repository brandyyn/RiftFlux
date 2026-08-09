/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.registry.IEntityAdditionalSpawnData
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityThrowable
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.MovingObjectPosition$MovingObjectType
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.World
 */
package addonArchmage;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityElementalBlock
extends EntityThrowable
implements IEntityAdditionalSpawnData {
    public String owner;
    public int size = 0;
    public int type = 1;
    public int contacts = 0;
    public int sizeLimit = 10;
    public int step = 0;

    public EntityElementalBlock(World world) {
        super(world);
    }

    public EntityElementalBlock(World par1World, double par2, double par4, double par6, double par8, double par10, double par12) {
        super(par1World, par2, par4, par6);
    }

    public EntityElementalBlock(World w, EntityLivingBase e, float p, int type, int sizeLimit) {
        super(w, e);
        this.sizeLimit = sizeLimit;
        this.type = type;
        this.noClip = true;
    }

    public float getGravityVelocity() {
        return 0.0f;
    }

    public float getRadius() {
        return (float)this.size * 0.3f;
    }

    protected void onImpact(MovingObjectPosition var1) {
        this.specialAttack(var1, this.type);
    }

    public void onUpdate() {
        super.onUpdate();
        ++this.size;
        if (this.size >= this.sizeLimit) {
            MovingObjectPosition pos = new MovingObjectPosition((int)this.posX, (int)this.posY, (int)this.posZ, 4, Vec3.createVectorHelper((double)this.posX, (double)this.posY, (double)this.posZ));
            this.onImpact(pos);
            this.setDead();
        }
        this.setSize(this.getRadius(), this.getRadius());
    }

    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        this.size = nbt.getInteger("size_");
        this.sizeLimit = nbt.getInteger("sizeLimit_");
    }

    public void readSpawnData(ByteBuf data) {
        this.size = data.readInt();
        this.type = data.readInt();
        this.step = data.readInt();
        this.sizeLimit = data.readInt();
    }

    public void specialAttack(MovingObjectPosition var1, int type) {
        EntityLivingBase p = this.getThrower();
        if (p == null) {
            this.setDead();
            return;
        }
        switch (type) {
            case 1: {
                AxisAlignedBB pool = AxisAlignedBB.getBoundingBox((double)(var1.hitVec.xCoord - (double)this.getRadius()), (double)(var1.hitVec.yCoord - (double)this.getRadius()), (double)(var1.hitVec.zCoord - (double)this.getRadius()), (double)(var1.hitVec.xCoord + (double)this.getRadius()), (double)(var1.hitVec.yCoord + (double)this.getRadius()), (double)(var1.hitVec.zCoord + (double)this.size));
                List<EntityLivingBase> entl = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, pool);
                if (entl != null && entl.size() > 0) {
                    for (EntityLivingBase el : entl) {
                        if (el == null || el == p) continue;
                        el.setFire(30);
                        if (this.getThrower() instanceof EntityPlayer) {
                            el.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)((EntityPlayer)this.getThrower())), 1.0f);
                            el.attackEntityFrom(DamageSource.onFire, 2.0f);
                            continue;
                        }
                        el.attackEntityFrom(DamageSource.onFire, 2.0f);
                    }
                }
                if (var1.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK || var1.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY || !(var1.entityHit instanceof EntityLivingBase) || var1.entityHit == p) break;
                var1.entityHit.setFire(30);
                if (p instanceof EntityPlayer) {
                    var1.entityHit.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)((EntityPlayer)p)), 1.0f);
                    var1.entityHit.attackEntityFrom(DamageSource.onFire, 2.0f);
                    break;
                }
                var1.entityHit.attackEntityFrom(DamageSource.onFire, 2.0f);
                break;
            }
            case 2: {
                if (this.worldObj.isRemote) break;
                AxisAlignedBB pool1 = AxisAlignedBB.getBoundingBox((double)(var1.hitVec.xCoord - (double)this.getRadius()), (double)(var1.hitVec.yCoord - (double)this.getRadius()), (double)(var1.hitVec.zCoord - (double)this.getRadius()), (double)(var1.hitVec.xCoord + (double)this.getRadius()), (double)(var1.hitVec.yCoord + (double)this.getRadius()), (double)(var1.hitVec.zCoord + (double)this.size));
                List<EntityLivingBase> entl1 = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, pool1);
                if (entl1 != null && entl1.size() > 0) {
                    for (EntityLivingBase el : entl1) {
                        if (el == null || el == p) continue;
                        if (el.isEntityUndead()) {
                            el.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 120, 2));
                            el.attackEntityFrom(DamageSource.magic, 4.0f);
                        } else {
                            el.addPotionEffect(new PotionEffect(Potion.poison.id, 120, 2));
                            el.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 120, 2));
                        }
                        el.addPotionEffect(new PotionEffect(Potion.weakness.id, 120, 5));
                        if (p instanceof EntityPlayer) {
                            el.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)((EntityPlayer)p)), 1.0f);
                            el.attackEntityFrom(DamageSource.drown, 2.0f);
                            continue;
                        }
                        el.attackEntityFrom(DamageSource.drown, 2.0f);
                    }
                }
                if (var1.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK || var1.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY || var1.entityHit == p || !(var1.entityHit instanceof EntityLivingBase)) break;
                EntityLivingBase el = (EntityLivingBase)var1.entityHit;
                if (el.isEntityUndead()) {
                    if (!this.worldObj.isRemote) {
                        el.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 120, 2));
                        el.attackEntityFrom(DamageSource.magic, 4.0f);
                    }
                } else if (!this.worldObj.isRemote) {
                    el.addPotionEffect(new PotionEffect(Potion.poison.id, 120, 2));
                    el.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 120, 2));
                }
                if (!this.worldObj.isRemote) {
                    el.addPotionEffect(new PotionEffect(Potion.weakness.id, 120, 5));
                }
                if (p instanceof EntityPlayer) {
                    el.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)((EntityPlayer)p)), 1.0f);
                    el.attackEntityFrom(DamageSource.drown, 2.0f);
                    break;
                }
                el.attackEntityFrom(DamageSource.drown, 2.0f);
                break;
            }
            case 3: {
                EntityLivingBase el;
                int dmg = (int)(5.0 + Math.floor(this.getRadius()));
                AxisAlignedBB pool = AxisAlignedBB.getBoundingBox((double)(var1.hitVec.xCoord - (double)this.getRadius()), (double)(var1.hitVec.yCoord - (double)this.getRadius()), (double)(var1.hitVec.zCoord - (double)this.getRadius()), (double)(var1.hitVec.xCoord + (double)this.getRadius()), (double)(var1.hitVec.yCoord + (double)this.getRadius()), (double)(var1.hitVec.zCoord + (double)this.size));
                List<EntityLivingBase> entl = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, pool);
                if (entl != null && entl.size() > 0) {
                    for (EntityLivingBase el2 : entl) {
                        if (el2 == null || el2 == p) continue;
                        if (p instanceof EntityPlayer) {
                            el2.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)((EntityPlayer)p)), (float)dmg);
                        } else {
                            el2.attackEntityFrom(DamageSource.anvil, (float)dmg);
                        }
                        if (this.worldObj.isRemote) continue;
                        el2.addPotionEffect(new PotionEffect(Potion.blindness.id, 120, 2));
                    }
                }
                if (var1.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY || !(var1.entityHit instanceof EntityLivingBase) || (el = (EntityLivingBase)var1.entityHit) == null || el == p) break;
                if (p instanceof EntityPlayer) {
                    el.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)((EntityPlayer)p)), (float)dmg);
                } else {
                    el.attackEntityFrom(DamageSource.anvil, (float)dmg);
                }
                if (this.worldObj.isRemote) break;
                el.addPotionEffect(new PotionEffect(Potion.blindness.id, 120, 2));
                break;
            }
            case 4: {
                EntityPlayer pl;
                AxisAlignedBB pool = AxisAlignedBB.getBoundingBox((double)(var1.hitVec.xCoord - (double)this.getRadius()), (double)(var1.hitVec.yCoord - (double)this.getRadius()), (double)(var1.hitVec.zCoord - (double)this.getRadius()), (double)(var1.hitVec.xCoord + (double)this.getRadius()), (double)(var1.hitVec.yCoord + (double)this.getRadius()), (double)(var1.hitVec.zCoord + (double)this.size));
                List<EntityLivingBase> entl = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, pool);
                if (entl != null && entl.size() > 0) {
                    for (EntityLivingBase el : entl) {
                        if (el == null || el == p) continue;
                        try {
                            double xdir = el.posX - this.getThrower().posX;
                            double zdir = el.posZ - this.getThrower().posZ;
                            el.motionX = xdir * (double)0.1f;
                            el.motionY = 0.1f;
                            el.motionZ = zdir * (double)0.1f;
                        }
                        catch (Throwable ex) {}
                    }
                }
                if (var1.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
                    if (!(var1.entityHit instanceof EntityLivingBase)) break;
                    EntityLivingBase el = (EntityLivingBase)var1.entityHit;
                    if (el != null && el != p) {
                        try {
                            double xdir = el.posX - this.getThrower().posX;
                            double zdir = el.posZ - this.getThrower().posZ;
                            el.motionX = xdir * (double)0.1f;
                            el.motionY = 0.1f;
                            el.motionZ = zdir * (double)0.1f;
                        }
                        catch (Throwable ex) {
                            // empty catch block
                        }
                    }
                }
                if (p == null || !(p instanceof EntityPlayer) || !((pl = (EntityPlayer)p).getDistanceToEntity((Entity)this) < 3.0f) || !(pl.rotationPitch > 70.0f) || !(pl.rotationPitch < 110.0f)) break;
                System.out.println("wee");
                double ydir = pl.posY - this.posY;
                pl.motionX *= 5.0;
                pl.motionY = ydir * 0.5;
                pl.motionZ *= 5.0;
                if (pl.motionX < -5.0) {
                    pl.motionX = -4.0;
                }
                if (pl.motionX > 5.0) {
                    pl.motionX = 4.0;
                }
                if (pl.motionY < -5.0) {
                    pl.motionY = -4.0;
                }
                if (pl.motionY > 5.0) {
                    pl.motionY = 4.0;
                }
                if (pl.motionZ < -5.0) {
                    pl.motionZ = -4.0;
                }
                if (!(pl.motionZ > 5.0)) break;
                pl.motionZ = 4.0;
                break;
            }
            case 5: {
                this.specialAttack(var1, 1);
                this.specialAttack(var1, 2);
                this.specialAttack(var1, 3);
                this.specialAttack(var1, 4);
                break;
            }
        }
        this.setDead();
    }

    public void writeSpawnData(ByteBuf data) {
        data.writeInt(this.size);
        data.writeInt(this.type);
        data.writeInt(this.step);
        data.writeInt(this.sizeLimit);
    }

    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setString("creator", this.owner);
        nbt.setInteger("size_", this.size);
        nbt.setInteger("sizeLimit_", this.sizeLimit);
    }
}
