/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.block.material.Material
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityCreature
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.IRangedAttackMob
 *  net.minecraft.entity.SharedMonsterAttributes
 *  net.minecraft.entity.ai.EntityAIArrowAttack
 *  net.minecraft.entity.ai.EntityAIAttackOnCollide
 *  net.minecraft.entity.ai.EntityAIBase
 *  net.minecraft.entity.ai.EntityAIHurtByTarget
 *  net.minecraft.entity.ai.EntityAILookIdle
 *  net.minecraft.entity.ai.EntityAIMoveTowardsRestriction
 *  net.minecraft.entity.ai.EntityAINearestAttackableTarget
 *  net.minecraft.entity.ai.EntityAISwimming
 *  net.minecraft.entity.ai.EntityAIWander
 *  net.minecraft.entity.ai.EntityAIWatchClosest
 *  net.minecraft.entity.monster.EntityMob
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityPotion
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.MathHelper
 *  net.minecraft.world.World
 */
package diversity.entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityWorshipper
extends EntityMob
implements IRangedAttackMob {
    private static final Item[] witchDrops = new Item[]{Items.iron_ingot, Items.glass_bottle, Items.gunpowder, Items.stick, Items.stick};
    private int witchAttackTimer;
    private int witchSwordAttackTimer;
    private EntityAIWander aiWander = new EntityAIWander((EntityCreature)this, 0.9);
    private boolean canWander;
    private EntityAIAttackOnCollide aiAttackOnCollide = new EntityAIAttackOnCollide((EntityCreature)this, EntityPlayer.class, 1.0, false);
    private EntityAIArrowAttack aiAttackArrow = new EntityAIArrowAttack((IRangedAttackMob)this, 1.0, 60, 10.0f);
    private EntityAIMoveTowardsRestriction aiMoveTowardsRestriction = new EntityAIMoveTowardsRestriction((EntityCreature)this, 1.0);
    private boolean goToCollide = false;
    private boolean shouldUsePotion = false;
    private boolean choosePotion = true;
    private boolean aggressive;

    public EntityWorshipper(World p_i1744_1_) {
        this(p_i1744_1_, true);
    }

    public EntityWorshipper(World p_i1744_1_, boolean canWander) {
        super(p_i1744_1_);
        this.canWander = canWander;
        this.tasks.addTask(1, (EntityAIBase)new EntityAISwimming((EntityLiving)this));
        if (canWander) {
            this.tasks.addTask(3, (EntityAIBase)this.aiWander);
        }
        this.tasks.addTask(2, (EntityAIBase)this.aiAttackArrow);
        this.tasks.addTask(4, (EntityAIBase)new EntityAIWatchClosest((EntityLiving)this, EntityPlayer.class, 8.0f));
        this.tasks.addTask(4, (EntityAIBase)new EntityAILookIdle((EntityLiving)this));
        this.targetTasks.addTask(1, (EntityAIBase)new EntityAIHurtByTarget((EntityCreature)this, false));
        this.targetTasks.addTask(2, (EntityAIBase)new EntityAINearestAttackableTarget((EntityCreature)this, EntityPlayer.class, 0, true));
    }

    public void writeEntityToNBT(NBTTagCompound p_70014_1_) {
        super.writeEntityToNBT(p_70014_1_);
        p_70014_1_.setBoolean("CanWander", this.canWander);
    }

    public void readEntityFromNBT(NBTTagCompound p_70037_1_) {
        super.readEntityFromNBT(p_70037_1_);
        this.canWander = p_70037_1_.getBoolean("CanWander");
        if (!this.canWander) {
            this.tasks.removeTask((EntityAIBase)this.aiWander);
        }
    }

    protected String getLivingSound() {
        return "mob.witch.idle";
    }

    protected String getHurtSound() {
        return "mob.witch.hurt";
    }

    protected String getDeathSound() {
        return "mob.witch.death";
    }

    public void setAggressive(boolean p_82197_1_) {
        this.aggressive = p_82197_1_;
    }

    public boolean getAggressive() {
        return this.aggressive;
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(26.0);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25);
    }

    public boolean isAIEnabled() {
        return true;
    }

    protected void updateAITick() {
        super.updateAITick();
        if (this.goToCollide) {
            this.tasks.removeTask((EntityAIBase)this.aiAttackArrow);
            this.tasks.addTask(2, (EntityAIBase)this.aiAttackOnCollide);
            this.tasks.addTask(2, (EntityAIBase)this.aiMoveTowardsRestriction);
            this.goToCollide = false;
            this.setCurrentItemOrArmor(0, new ItemStack(Items.iron_sword));
        }
        if (this.shouldUsePotion) {
            this.tasks.removeTask((EntityAIBase)this.aiAttackOnCollide);
            this.tasks.removeTask((EntityAIBase)this.aiMoveTowardsRestriction);
            this.tasks.addTask(2, (EntityAIBase)this.aiAttackArrow);
            this.shouldUsePotion = false;
            this.choosePotion = true;
        }
    }

    public void onLivingUpdate() {
        if (!this.worldObj.isRemote) {
            if (this.choosePotion) {
                if (this.getAggressive()) {
                    if (this.witchAttackTimer-- <= 0) {
                        List<PotionEffect> list;
                        this.setAggressive(false);
                        ItemStack itemstack = this.getHeldItem();
                        this.setCurrentItemOrArmor(0, null);
                        if (itemstack != null && itemstack.getItem() == Items.potionitem && (list = Items.potionitem.getEffects(itemstack)) != null) {
                            for (PotionEffect potioneffect : list) {
                                this.addPotionEffect(new PotionEffect(potioneffect));
                            }
                        }
                        this.tasks.removeTask((EntityAIBase)this.aiAttackOnCollide);
                        this.tasks.addTask(2, (EntityAIBase)this.aiAttackArrow);
                    }
                } else {
                    int short1 = -1;
                    if (this.rand.nextFloat() < 0.15f && this.isInsideOfMaterial(Material.water) && !this.isPotionActive(Potion.waterBreathing)) {
                        short1 = 8237;
                    } else if (this.rand.nextFloat() < 0.15f && this.isBurning() && !this.isPotionActive(Potion.fireResistance)) {
                        short1 = 16307;
                    } else if (this.rand.nextFloat() < 0.05f && this.getHealth() < this.getMaxHealth()) {
                        short1 = 16341;
                    } else if (this.rand.nextFloat() < 0.25f && this.getAttackTarget() != null && !this.isPotionActive(Potion.moveSpeed) && this.getAttackTarget().getDistanceSqToEntity((Entity)this) > 121.0) {
                        short1 = 16274;
                    } else if (this.rand.nextFloat() < 0.25f && this.getAttackTarget() != null && !this.isPotionActive(Potion.moveSpeed) && this.getAttackTarget().getDistanceSqToEntity((Entity)this) > 121.0) {
                        short1 = 16274;
                    }
                    if (short1 > -1) {
                        this.setCurrentItemOrArmor(0, new ItemStack((Item)Items.potionitem, 1, short1));
                        this.witchAttackTimer = this.getHeldItem().getMaxItemUseDuration();
                        this.setAggressive(true);
                    }
                }
                if (this.rand.nextFloat() < 7.5E-4f) {
                    this.worldObj.setEntityState((Entity)this, (byte)15);
                }
            } else if (this.witchSwordAttackTimer-- <= 0) {
                this.shouldUsePotion = true;
            }
        }
        super.onLivingUpdate();
    }

    @SideOnly(value=Side.CLIENT)
    public void handleHealthUpdate(byte p_70103_1_) {
        if (p_70103_1_ == 15) {
            for (int i = 0; i < this.rand.nextInt(35) + 10; ++i) {
                this.worldObj.spawnParticle("witchMagic", this.posX + this.rand.nextGaussian() * (double)0.13f, this.boundingBox.maxY + 0.5 + this.rand.nextGaussian() * (double)0.13f, this.posZ + this.rand.nextGaussian() * (double)0.13f, 0.0, 0.0, 0.0);
            }
        } else {
            super.handleHealthUpdate(p_70103_1_);
        }
    }

    protected float applyPotionDamageCalculations(DamageSource p_70672_1_, float p_70672_2_) {
        p_70672_2_ = super.applyPotionDamageCalculations(p_70672_1_, p_70672_2_);
        if (p_70672_1_.getEntity() == this) {
            p_70672_2_ = 0.0f;
        }
        if (p_70672_1_.isMagicDamage()) {
            p_70672_2_ = (float)((double)p_70672_2_ * 0.15);
        }
        return p_70672_2_;
    }

    protected void dropFewItems(boolean p_70628_1_, int p_70628_2_) {
        int j = this.rand.nextInt(3) + 1;
        for (int k = 0; k < j; ++k) {
            int l = this.rand.nextInt(3);
            Item item = witchDrops[this.rand.nextInt(witchDrops.length)];
            if (p_70628_2_ > 0) {
                l += this.rand.nextInt(p_70628_2_ + 1);
            }
            for (int i1 = 0; i1 < l; ++i1) {
                this.dropItem(item, 1);
            }
        }
    }

    public void attackEntityWithRangedAttack(EntityLivingBase p_82196_1_, float p_82196_2_) {
        if (!this.getAggressive()) {
            EntityPotion entitypotion = new EntityPotion(this.worldObj, (EntityLivingBase)this, 32732);
            entitypotion.rotationPitch -= -20.0f;
            double d0 = p_82196_1_.posX + p_82196_1_.motionX - this.posX;
            double d1 = p_82196_1_.posY + (double)p_82196_1_.getEyeHeight() - (double)1.1f - this.posY;
            double d2 = p_82196_1_.posZ + p_82196_1_.motionZ - this.posZ;
            float f1 = MathHelper.sqrt_double((double)(d0 * d0 + d2 * d2));
            if (this.rand.nextBoolean()) {
                entitypotion.setPotionDamage(16392);
            } else {
                entitypotion.setPotionDamage(16394);
            }
            entitypotion.setThrowableHeading(d0, d1 + (double)(f1 * 0.2f), d2, 0.75f, 8.0f);
            this.worldObj.spawnEntityInWorld((Entity)entitypotion);
            this.goToCollide = true;
            this.choosePotion = false;
            this.witchSwordAttackTimer = 100;
        }
    }

    protected boolean canDespawn() {
        return this.canWander;
    }
}
