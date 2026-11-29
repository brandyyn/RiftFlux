/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.IEntityLivingData
 *  net.minecraft.entity.SharedMonsterAttributes
 *  net.minecraft.entity.monster.EntitySpider
 *  net.minecraft.entity.monster.EntitySpider$GroupData
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.MathHelper
 *  net.minecraft.world.EnumDifficulty
 *  net.minecraft.world.World
 */
package diversity.entity;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityDarkSpider
extends EntitySpider
implements IEntityAdditionalSpawnData {
    private static final byte STATUS_PHASE_0 = 40;
    private static final byte STATUS_PHASE_1 = 41;
    private static final byte STATUS_PHASE_2 = 42;
    private int phase;
    public float squishb;
    public float squishc;
    public float squishd;
    public float squishe;
    public float squishh;

    public EntityDarkSpider(World p_i1743_1_) {
        super(p_i1743_1_);
        this.setSize(2.8f, 1.8f);
        this.squishb = 0.0f;
        this.squishc = 0.0f;
        this.squishh = 1.0f;
        this.setPhase(0);
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(120.0);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(10.0);
    }

    public void onUpdate() {
        super.onUpdate();
        if (this.getPhase() != 2) {
            this.squishe = this.squishb;
            this.squishd = this.squishc;
            this.squishc = (float)((double)this.squishc + 0.8);
            if (this.squishc < 0.0f) {
                this.squishc = 0.0f;
            }
            if (this.squishc > 0.2f) {
                this.squishc = 0.2f;
            }
            if (this.squishh < 0.2f) {
                this.squishh = 0.2f;
            }
            this.squishh = (float)((double)this.squishh * 0.2);
            this.squishb += this.squishh * 1.5f;
        }
        if (this.getPhase() == 0) {
            if (this.getHealth() < 80.0f) {
                this.spawnSpiders();
                this.setPhase(1);
            }
        } else if (this.getPhase() == 1) {
            if (this.getHealth() < 60.0f) {
                this.spawnSpiders();
                this.setPhase(2);
            }
        } else if (this.getPhase() == 2) {
            this.squishb = 0.0f;
            this.squishc = 0.0f;
            this.squishd = 0.0f;
            this.squishe = 0.0f;
            this.squishh = 1.0f;
        }
        // Cheap target checks first; the 8-block spider search only runs while a target is close.
        if ((this.getAttackTarget() != null && this.getAttackTarget().getDistanceSqToEntity((Entity)this) < 100.0 || this.getEntityToAttack() != null && this.getEntityToAttack().getDistanceSqToEntity((Entity)this) < 100.0) && this.findSpiders(8.0) == null) {
            this.spawnSpiders();
        }
    }

    protected void attackEntity(Entity p_70785_1_, float p_70785_2_) {
        if (this.getPhase() == 2) {
            if (p_70785_2_ > 2.0f && p_70785_2_ < 6.0f && this.rand.nextInt(10) == 0) {
                if (this.onGround) {
                    double d0 = p_70785_1_.posX - this.posX;
                    double d1 = p_70785_1_.posZ - this.posZ;
                    float f2 = MathHelper.sqrt_double((double)(d0 * d0 + d1 * d1));
                    this.motionX = d0 / (double)f2 * 0.5 * (double)0.8f + this.motionX * (double)0.2f;
                    this.motionZ = d1 / (double)f2 * 0.5 * (double)0.8f + this.motionZ * (double)0.2f;
                    this.motionY = 0.4f;
                }
            } else if (this.attackTime <= 0 && p_70785_2_ < 3.6f && p_70785_1_.boundingBox.maxY > this.boundingBox.minY && p_70785_1_.boundingBox.minY < this.boundingBox.maxY) {
                this.attackTime = 20;
                this.attackEntityAsMob(p_70785_1_);
            }
        }
    }

    public boolean isMovementCeased() {
        return this.getPhase() != 2;
    }

    public void spawnSpiders() {
        for (int i = 0; i < this.rand.nextInt(3) + 2; ++i) {
            if (!this.worldObj.isRemote) {
                EntitySpider entity = new EntitySpider(this.worldObj);
                entity.setLocationAndAngles(this.posX + this.rand.nextDouble(), this.posY, this.posZ + this.rand.nextDouble(), this.rotationYaw, 0.0f);
                if (this.getAttackTarget() != null) {
                    entity.setAttackTarget(this.getAttackTarget());
                }
                if (this.getEntityToAttack() != null) {
                    if (this.getEntityToAttack() instanceof EntityPlayer) {
                        entity.attackEntityFrom(DamageSource.causeMobDamage((EntityLivingBase)((EntityPlayer)this.getEntityToAttack())), 0.0f);
                    } else if (this.getEntityToAttack() instanceof EntityLivingBase) {
                        entity.attackEntityFrom(DamageSource.causeMobDamage((EntityLivingBase)((EntityLivingBase)this.getEntityToAttack())), 0.0f);
                    }
                }
                this.worldObj.spawnEntityInWorld((Entity)entity);
            }
            for (int j = 0; j < 12; ++j) {
                this.worldObj.spawnParticle("cloud", this.posX + (double)(this.rand.nextFloat() - this.rand.nextFloat()), this.posY + 1.0 + (double)(this.rand.nextFloat() - this.rand.nextFloat()), this.posZ + (double)(this.rand.nextFloat() - this.rand.nextFloat()), 0.0, 0.0, 0.0);
            }
        }
    }

    public EntitySpider findSpiders(double d) {
        List list = this.worldObj.getEntitiesWithinAABBExcludingEntity((Entity)this, this.boundingBox.expand(d, 4.0, d));
        for (int i = 0; i < list.size(); ++i) {
            Entity entity = (Entity)list.get(i);
            if (entity == null || !(entity instanceof EntitySpider)) continue;
            EntitySpider entityspider = (EntitySpider)entity;
            return entityspider;
        }
        return null;
    }

    public boolean canBePushed() {
        return false;
    }

    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    public int getPhase() {
        return this.phase;
    }

    public void setPhase(int par1) {
        int newPhase = Math.max(0, Math.min(2, par1));
        if (this.phase == newPhase) {
            return;
        }
        this.phase = newPhase;
        if (!this.worldObj.isRemote) {
            this.worldObj.setEntityState(this, (byte)(STATUS_PHASE_0 + newPhase));
        }
    }

    public void handleHealthUpdate(byte state) {
        if (state >= STATUS_PHASE_0 && state <= STATUS_PHASE_2) {
            this.phase = state - STATUS_PHASE_0;
        } else {
            super.handleHealthUpdate(state);
        }
    }

    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeByte(this.phase);
    }

    public void readSpawnData(ByteBuf buffer) {
        this.phase = Math.max(0, Math.min(2, buffer.readUnsignedByte()));
    }

    protected boolean canDespawn() {
        return false;
    }

    public void writeEntityToNBT(NBTTagCompound nbttagcompound) {
        super.writeEntityToNBT(nbttagcompound);
        nbttagcompound.setInteger("Phase", this.getPhase());
    }

    public void readEntityFromNBT(NBTTagCompound nbttagcompound) {
        super.readEntityFromNBT(nbttagcompound);
        this.phase = Math.max(0, Math.min(2, nbttagcompound.getInteger("Phase")));
    }

    public IEntityLivingData onSpawnWithEgg(IEntityLivingData p_110161_1_) {
        int i;
        IEntityLivingData p_110161_1_1 = super.onSpawnWithEgg(p_110161_1_);
        if (p_110161_1_1 == null) {
            p_110161_1_1 = new EntitySpider.GroupData();
            if (this.worldObj.difficultySetting == EnumDifficulty.HARD && this.worldObj.rand.nextFloat() < 0.1f * this.worldObj.func_147462_b(this.posX, this.posY, this.posZ)) {
                ((EntitySpider.GroupData)p_110161_1_1).func_111104_a(this.worldObj.rand);
            }
        }
        if (p_110161_1_1 instanceof EntitySpider.GroupData && (i = ((EntitySpider.GroupData)p_110161_1_1).field_111105_a) > 0 && Potion.potionTypes[i] != null) {
            this.addPotionEffect(new PotionEffect(i, Integer.MAX_VALUE));
        }
        return p_110161_1_1;
    }
}
