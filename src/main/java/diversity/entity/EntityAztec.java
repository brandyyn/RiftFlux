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
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 */
package diversity.entity;

import diversity.entity.EntityDart;
import diversity.entity.EntityGlobalVillager;
import diversity.suppliers.EnumItem;
import diversity.suppliers.EnumTribe;
import diversity.suppliers.EnumVillager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityAztec
extends EntityGlobalVillager
implements IRangedAttackMob {
    private EntityAIArrowAttack aiArrowAttack = new EntityAIArrowAttack((IRangedAttackMob)this, 1.0, 20, 60, 15.0f);

    public EntityAztec(World world) {
        this(world, EnumTribe.AZTEC.getRandomVillager());
    }

    public EntityAztec(World world, EnumVillager type) {
        super(world, type);
        switch (this.rand.nextInt(3)) {
            case 0: {
                this.setCurrentItemOrArmor(0, new ItemStack(EnumItem.blowgun.item));
                break;
            }
            case 1: {
                this.setCurrentItemOrArmor(0, new ItemStack(Items.stone_axe));
                break;
            }
            case 2: {
                this.setCurrentItemOrArmor(0, new ItemStack(EnumItem.wooden_spear.item));
            }
        }
    }

    public EntityVillager createChild(EntityAgeable p_90011_1_) {
        EntityAztec entityvillager = new EntityAztec(this.worldObj);
        entityvillager.onSpawnWithEgg(null);
        return entityvillager;
    }

    @Override
    protected boolean canAskForHelp() {
        return this.getProfession() == EnumVillager.AZTEC_CHIEF.profession;
    }

    @Override
    public boolean canDefend() {
        return this.getProfession() == EnumVillager.AZTEC_HUNTER.profession;
    }

    @Override
    public void updateTasks(EnumVillager type) {
        if (this.aiArrowAttack != null) {
            if (this.canDefend() && !this.isChild() && this.getHeldItem() != null && this.getHeldItem().getItem().equals(EnumItem.blowgun.item)) {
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
        EntityDart entityDart = new EntityDart(this.worldObj, (EntityLivingBase)this, p_82196_1_, 1.6f, 14 - this.worldObj.difficultySetting.getDifficultyId() * 4);
        entityDart.setDamage((double)(p_82196_2_ * 2.0f) + this.rand.nextGaussian() * 0.25 + (double)((float)this.worldObj.difficultySetting.getDifficultyId() * 0.11f));
        this.playSound("random.bow", 1.0f, 1.0f / (this.getRNG().nextFloat() * 0.4f + 0.8f));
        this.worldObj.spawnEntityInWorld((Entity)entityDart);
    }
}

