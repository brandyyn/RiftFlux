/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityAgeable
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.IRangedAttackMob
 *  net.minecraft.entity.ai.EntityAIArrowAttack
 *  net.minecraft.entity.ai.EntityAIBase
 *  net.minecraft.entity.passive.EntityVillager
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 */
package diversity.entity;

import diversity.entity.EntityGlobalVillager;
import diversity.suppliers.EnumTribe;
import diversity.suppliers.EnumVillager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityApache
extends EntityGlobalVillager
implements IRangedAttackMob {
    private EntityAIArrowAttack aiArrowAttack = new EntityAIArrowAttack((IRangedAttackMob)this, 1.0, 20, 60, 15.0f);

    public EntityApache(World world) {
        this(world, EnumTribe.APACHE.getRandomVillager());
    }

    public EntityApache(World world, EnumVillager type) {
        super(world, type);
        if (this.rand.nextBoolean()) {
            this.setCurrentItemOrArmor(0, new ItemStack((Item)Items.bow));
        } else {
            this.setCurrentItemOrArmor(0, new ItemStack(Items.stone_axe));
        }
    }

    public EntityVillager createChild(EntityAgeable p_90011_1_) {
        EntityApache entityvillager = new EntityApache(this.worldObj);
        entityvillager.onSpawnWithEgg(null);
        return entityvillager;
    }

    @Override
    protected boolean canAskForHelp() {
        return this.getProfession() == EnumVillager.APACHE_CHIEF.profession;
    }

    @Override
    public boolean canDefend() {
        return this.getProfession() == EnumVillager.APACHE_WARRIOR.profession;
    }

    @Override
    public void updateTasks(EnumVillager type) {
        if (this.aiArrowAttack != null) {
            if (this.canDefend() && !this.isChild() && this.getHeldItem() != null && this.getHeldItem().getItem().equals(Items.bow)) {
                this.tasks.addTask(1, (EntityAIBase)this.aiArrowAttack);
                this.tasks.removeTask(this.attackOnCollide);
                this.tasks.removeTask((EntityAIBase)this.aiMoveTowardsRestriction);
            } else {
                this.tasks.removeTask((EntityAIBase)this.aiArrowAttack);
            }
        }
        super.updateTasks(type);
    }

    public void attackEntityWithRangedAttack(EntityLivingBase p_82196_1_, float p_82196_2_) {
        EntityArrow entityArrow = new EntityArrow(this.worldObj, (EntityLivingBase)this, p_82196_1_, 1.6f, (float)(14 - this.worldObj.difficultySetting.getDifficultyId() * 4));
        entityArrow.setDamage((double)(p_82196_2_ * 2.0f) + this.rand.nextGaussian() * 0.25 + (double)((float)this.worldObj.difficultySetting.getDifficultyId() * 0.11f));
        this.playSound("random.bow", 1.0f, 1.0f / (this.getRNG().nextFloat() * 0.4f + 0.8f));
        this.worldObj.spawnEntityInWorld((Entity)entityArrow);
    }
}

