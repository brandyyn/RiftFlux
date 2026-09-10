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

import diversity.entity.EntityGlobalVillager;
import diversity.suppliers.EnumItem;
import diversity.suppliers.EnumTribe;
import diversity.suppliers.EnumVillager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import zairus.worldexplorer.archery.entity.EntityDart;
import zairus.worldexplorer.archery.items.WEArcheryItems;

public class EntityAztec
extends EntityGlobalVillager
implements IRangedAttackMob {
    private EntityAIArrowAttack aiArrowAttack = new EntityAIArrowAttack((IRangedAttackMob)this, 1.0, 20, 60, 15.0f);
    private ItemStack combatDart;

    public EntityAztec(World world) {
        this(world, EnumTribe.AZTEC.getRandomVillager());
    }

    public EntityAztec(World world, EnumVillager type) {
        super(world, type);
        switch (this.rand.nextInt(3)) {
            case 0: {
                if (this.canDefend() && WEArcheryItems.blowpipe != null) {
                    this.setCurrentItemOrArmor(0, new ItemStack(WEArcheryItems.blowpipe));
                } else {
                    this.setCurrentItemOrArmor(0, new ItemStack(Items.stone_axe));
                }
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
            if (this.isBlowpipeUser()) {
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
        ItemStack ammo = this.getCombatDart();
        if (ammo == null) {
            return;
        }
        EntityDart entityDart = new EntityDart(this.worldObj, this, 1.6f, ammo);
        entityDart.canBePickedUp = 0;
        this.playSound("worldexplorer:blowpipe_blow" + (this.rand.nextInt(3) + 1), 1.0f,
                1.0f / (this.getRNG().nextFloat() * 0.4f + 0.8f));
        this.worldObj.spawnEntityInWorld((Entity)entityDart);
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        super.dropFewItems(recentlyHit, looting);
        if (!this.isBlowpipeUser()) {
            return;
        }
        ItemStack dart = this.getCombatDart();
        if (dart == null) {
            return;
        }
        int minimum = Math.max(0, com.voidsrift.riftflux.diversity.DiversityConfig.aztecDartDropMin);
        int maximum = Math.max(minimum, com.voidsrift.riftflux.diversity.DiversityConfig.aztecDartDropMax);
        int count = minimum + (maximum == minimum ? 0 : this.rand.nextInt(maximum - minimum + 1));
        for (int i = 0; i < count; i++) {
            ItemStack drop = dart.copy();
            drop.stackSize = 1;
            this.entityDropItem(drop, 0.0f);
        }
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        IEntityLivingData spawned = super.onSpawnWithEgg(data);
        if (this.isBlowpipeUser()) {
            this.getCombatDart();
        }
        return spawned;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (this.combatDart != null && this.combatDart.getItem() == WEArcheryItems.dart) {
            NBTTagCompound dartTag = new NBTTagCompound();
            this.combatDart.writeToNBT(dartTag);
            tag.setTag("AztecCombatDart", dartTag);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.combatDart = null;
        if (tag.hasKey("AztecCombatDart", 10)) {
            ItemStack loaded = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("AztecCombatDart"));
            if (loaded != null && loaded.getItem() == WEArcheryItems.dart) {
                loaded.stackSize = 1;
                this.combatDart = loaded;
            }
        }
    }

    private boolean isBlowpipeUser() {
        return this.canDefend() && !this.isChild() && this.getHeldItem() != null
                && this.getHeldItem().getItem() == WEArcheryItems.blowpipe;
    }

    private ItemStack getCombatDart() {
        if (this.combatDart == null || this.combatDart.getItem() != WEArcheryItems.dart) {
            this.combatDart = AztecDartHelper.createDart(this.rand);
        }
        return this.combatDart == null ? null : this.combatDart.copy();
    }
}
