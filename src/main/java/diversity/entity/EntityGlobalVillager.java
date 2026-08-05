/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.registry.VillagerRegistry
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityCreature
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.IEntityLivingData
 *  net.minecraft.entity.SharedMonsterAttributes
 *  net.minecraft.entity.ai.EntityAIAttackOnCollide
 *  net.minecraft.entity.ai.EntityAIAvoidEntity
 *  net.minecraft.entity.ai.EntityAIBase
 *  net.minecraft.entity.ai.EntityAIFollowGolem
 *  net.minecraft.entity.ai.EntityAIHurtByTarget
 *  net.minecraft.entity.ai.EntityAILookAtTradePlayer
 *  net.minecraft.entity.ai.EntityAIMoveIndoors
 *  net.minecraft.entity.ai.EntityAIMoveTowardsRestriction
 *  net.minecraft.entity.ai.EntityAIOpenDoor
 *  net.minecraft.entity.ai.EntityAIPlay
 *  net.minecraft.entity.ai.EntityAIRestrictOpenDoor
 *  net.minecraft.entity.ai.EntityAISwimming
 *  net.minecraft.entity.ai.EntityAITradePlayer
 *  net.minecraft.entity.ai.EntityAIVillagerMate
 *  net.minecraft.entity.ai.EntityAIWander
 *  net.minecraft.entity.ai.EntityAIWatchClosest
 *  net.minecraft.entity.ai.EntityAIWatchClosest2
 *  net.minecraft.entity.ai.attributes.IAttributeInstance
 *  net.minecraft.entity.monster.EntityCreeper
 *  net.minecraft.entity.monster.EntityGhast
 *  net.minecraft.entity.monster.EntityZombie
 *  net.minecraft.entity.passive.EntityHorse
 *  net.minecraft.entity.passive.EntityVillager
 *  net.minecraft.entity.passive.EntityWolf
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.IIcon
 *  net.minecraft.util.MathHelper
 *  net.minecraft.village.MerchantRecipeList
 *  net.minecraft.village.Village
 *  net.minecraft.world.World
 */
package diversity.entity;

import cpw.mods.fml.common.registry.VillagerRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.Diversity;
import diversity.configurations.ConfigVillager;
import diversity.entity.ai.EntityAIChiefHurtByTarget;
import diversity.entity.ai.EntityAIOpenGate;
import diversity.item.ItemSpear;
import diversity.suppliers.EnumTribe;
import diversity.suppliers.EnumVillager;
import diversity.utils.VillageData;
import java.util.Random;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFollowGolem;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookAtTradePlayer;
import net.minecraft.entity.ai.EntityAIMoveIndoors;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAIOpenDoor;
import net.minecraft.entity.ai.EntityAIPlay;
import net.minecraft.entity.ai.EntityAIRestrictOpenDoor;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITradePlayer;
import net.minecraft.entity.ai.EntityAIVillagerMate;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAIWatchClosest2;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.village.Village;
import net.minecraft.world.World;

public abstract class EntityGlobalVillager
extends EntityVillager {
    private Village villageObj;
    public final EnumTribe tribe;
    private int randomTickDivider;
    private EntityAIBase askForHelp = new EntityAIHurtByTarget((EntityCreature)this, true);
    protected EntityAIBase attackOnCollide = new EntityAIAttackOnCollide((EntityCreature)this, 1.0, false);
    protected EntityAIMoveTowardsRestriction aiMoveTowardsRestriction = new EntityAIMoveTowardsRestriction((EntityCreature)this, 1.0);
    private EntityAIBase chiefHurt = new EntityAIChiefHurtByTarget(this);
    private EntityAIBase entityHurt = new EntityAIHurtByTarget((EntityCreature)this, true);
    private EntityAITradePlayer aiTradePlayer = new EntityAITradePlayer((EntityVillager)this);
    private EntityAILookAtTradePlayer aiLookAtTradePlayer = new EntityAILookAtTradePlayer((EntityVillager)this);

    public EntityGlobalVillager(World world) {
        this(world, EnumVillager.SETTLED_VILLAGER);
    }

    public EntityGlobalVillager(World world, EnumVillager type) {
        super(world, type.profession);
        this.tasks.taskEntries.clear();
        this.tasks.addTask(0, (EntityAIBase)new EntityAISwimming((EntityLiving)this));
        this.tasks.addTask(2, (EntityAIBase)new EntityAIAvoidEntity((EntityCreature)this, EntityZombie.class, 8.0f, 0.6, 0.6));
        this.tasks.addTask(2, (EntityAIBase)this.aiTradePlayer);
        this.tasks.addTask(2, (EntityAIBase)this.aiLookAtTradePlayer);
        this.tasks.addTask(3, (EntityAIBase)new EntityAIMoveIndoors((EntityCreature)this));
        this.tasks.addTask(4, (EntityAIBase)new EntityAIRestrictOpenDoor((EntityCreature)this));
        this.tasks.addTask(5, (EntityAIBase)new EntityAIOpenDoor((EntityLiving)this, true));
        this.tasks.addTask(7, (EntityAIBase)new EntityAIVillagerMate((EntityVillager)this));
        this.tasks.addTask(8, (EntityAIBase)new EntityAIFollowGolem((EntityVillager)this));
        this.tasks.addTask(9, (EntityAIBase)new EntityAIPlay((EntityVillager)this, 0.32));
        this.tasks.addTask(10, (EntityAIBase)new EntityAIWatchClosest2((EntityLiving)this, EntityPlayer.class, 3.0f, 1.0f));
        this.tasks.addTask(10, (EntityAIBase)new EntityAIWatchClosest2((EntityLiving)this, EntityVillager.class, 5.0f, 0.02f));
        this.tasks.addTask(10, (EntityAIBase)new EntityAIWander((EntityCreature)this, 0.6));
        this.tasks.addTask(11, (EntityAIBase)new EntityAIWatchClosest((EntityLiving)this, EntityLiving.class, 8.0f));
        this.tasks.addTask(5, (EntityAIBase)new EntityAIOpenGate((EntityLiving)this, true));
        this.tribe = type.tribe;
        this.updateTasks(type);
    }

    public void updateTasks(EnumVillager type) {
        this.targetTasks.removeTask(this.askForHelp);
        this.tasks.removeTask(this.attackOnCollide);
        this.tasks.removeTask(this.aiMoveTowardsRestriction);
        this.targetTasks.removeTask(this.chiefHurt);
        this.targetTasks.removeTask(this.entityHurt);
        this.tasks.removeTask(this.aiTradePlayer);
        this.tasks.removeTask(this.aiLookAtTradePlayer);

        if (this.canAskForHelp() && !this.isChild()) {
            this.targetTasks.addTask(1, this.askForHelp);
        }
        if (this.canDefend() && !this.isChild()) {
            this.tasks.addTask(1, this.attackOnCollide);
            this.tasks.addTask(1, (EntityAIBase)this.aiMoveTowardsRestriction);
            this.targetTasks.addTask(2, this.chiefHurt);
            this.targetTasks.addTask(3, this.entityHurt);
        } else {
            this.tasks.addTask(2, (EntityAIBase)this.aiTradePlayer);
            this.tasks.addTask(2, (EntityAIBase)this.aiLookAtTradePlayer);
        }
        this.setCustomNameTag(Diversity.proxy.getI18format(type));
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        IAttributeInstance attribute = this.getEntityAttribute(SharedMonsterAttributes.attackDamage);
        if (attribute != null) {
            attribute.setBaseValue(2.0);
        } else {
            this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
        }
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.36000001192092895);
    }

    protected abstract boolean canAskForHelp();

    public abstract boolean canDefend();

    public boolean isChief() {
        return EnumVillager.findEnum((int)this.getProfession()).isChief;
    }

    public void setChief() {
        EnumVillager villager = EnumVillager.findEnum((int)this.getProfession()).tribe.findChief();
        if (villager != null && villager.isChief) {
            this.setProfession(villager.profession);
            this.updateTasks(villager);
        }
    }

    public IEntityLivingData onSpawnWithEgg(IEntityLivingData p_110161_1_) {
        p_110161_1_ = super.onSpawnWithEgg(p_110161_1_);
        this.setRandomProfession();
        return p_110161_1_;
    }

    private void setRandomProfession() {
        do {
            this.setProfession(this.getEnumTribe().getRandomVillager().profession);
        } while (this.isChief());
        this.updateTasks(EnumVillager.findEnum(this.getProfession()));
    }

    private EnumTribe getEnumTribe() {
        return EnumTribe.getEnumTribe(this);
    }

    protected void updateAITick() {
        super.updateAITick();
        if (--this.randomTickDivider <= 0) {
            this.randomTickDivider = 70 + this.rand.nextInt(50);
            this.villageObj = this.worldObj.villageCollectionObj.findNearestVillage(MathHelper.floor_double((double)this.posX), MathHelper.floor_double((double)this.posY), MathHelper.floor_double((double)this.posZ), 32);
            if (this.villageObj != null) {
                if (this.villageObj.isAnnihilated()) {
                    VillageData.onAnihilated(this.villageObj);
                    return;
                }
                EntityGlobalVillager chief = (EntityGlobalVillager)this.getChief();
                if (this.isChief()) {
                    if (chief == null) {
                        VillageData.addChief(this.villageObj, this);
                    } else if (!chief.equals((Object)this)) {
                        this.setRandomProfession();
                    }
                } else {
                    if (chief == null && this.rand.nextInt(
                            ConfigVillager.TICK_UNTIL_RANDOM_VILLAGER_BECOMES_CHIEF.getIntegerConfig()) == 0) {
                        VillageData.addChief(this.villageObj, this);
                        if (this.isChief()) {
                            this.getRecipes(null).clear();
                            VillagerRegistry.manageVillagerTrades((MerchantRecipeList)this.getRecipes(null), (EntityVillager)this, (int)this.getProfession(), (Random)this.rand);
                            this.worldObj.spawnParticle("reddust", this.posX, this.posY + 1.666, this.posZ, 1.0, 1.0, 1.0);
                            this.worldObj.spawnParticle("reddust", this.posX - 0.5, this.posY + 1.666, this.posZ, 1.0, 1.0, 1.0);
                            this.worldObj.spawnParticle("reddust", this.posX + 0.5, this.posY + 1.666, this.posZ, 1.0, 1.0, 1.0);
                            this.worldObj.spawnParticle("reddust", this.posX, this.posY + 1.666, this.posZ - 0.5, 1.0, 1.0, 1.0);
                            this.worldObj.spawnParticle("reddust", this.posX, this.posY + 1.666, this.posZ + 0.5, 1.0, 1.0, 1.0);
                        }
                    }
                }
            }
        }
    }

    protected void attackEntity(Entity p_70785_1_, float p_70785_2_) {
        if (this.attackTime <= 0 && p_70785_2_ < 2.0f && p_70785_1_.boundingBox.maxY > this.boundingBox.minY && p_70785_1_.boundingBox.minY < this.boundingBox.maxY) {
            this.attackTime = 20;
            this.attackEntityAsMob(p_70785_1_);
        }
    }

    public boolean attackEntityAsMob(Entity p_70652_1_) {
        float f = (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
        int i = 0;
        if (p_70652_1_ instanceof EntityLivingBase) {
            f += EnchantmentHelper.getEnchantmentModifierLiving((EntityLivingBase)this, (EntityLivingBase)((EntityLivingBase)p_70652_1_));
            i += EnchantmentHelper.getKnockbackModifier((EntityLivingBase)this, (EntityLivingBase)((EntityLivingBase)p_70652_1_));
        }
        boolean flag = p_70652_1_.attackEntityFrom(DamageSource.causeMobDamage((EntityLivingBase)this), f);
        return flag;
    }

    protected void onDeathUpdate() {
        if (this.isChief()) {
            this.villageObj = this.worldObj.villageCollectionObj.findNearestVillage(MathHelper.floor_double((double)this.posX), MathHelper.floor_double((double)this.posY), MathHelper.floor_double((double)this.posZ), 32);
            VillageData.onDeadChief(this.villageObj);
        }
        super.onDeathUpdate();
    }

    protected Item getDropItem() {
        return Items.gold_nugget;
    }

    protected void dropFewItems(boolean p_70628_1_, int p_70628_2_) {
        if (!this.canDefend() && !this.isChild()) {
            this.dropItem(Items.gold_nugget, 2 + this.rand.nextInt(4));
        }
    }

    protected void dropEquipment(boolean p_82160_1_, int p_82160_2_) {
        if (this.canDefend() && !this.isChild()) {
            super.dropEquipment(p_82160_1_, p_82160_2_);
        }
    }

    public boolean func_142018_a(EntityLivingBase p_142018_1_, EntityLivingBase p_142018_2_) {
        if (!(p_142018_1_ instanceof EntityCreeper) && !(p_142018_1_ instanceof EntityGhast)) {
            EntityWolf entitywolf;
            if (p_142018_1_ instanceof EntityWolf && (entitywolf = (EntityWolf)p_142018_1_).isTamed() && entitywolf.getOwner() == p_142018_2_) {
                return false;
            }
            return p_142018_1_ instanceof EntityPlayer && p_142018_2_ instanceof EntityGlobalVillager ? false : !(p_142018_1_ instanceof EntityHorse) || !((EntityHorse)p_142018_1_).isTame();
        }
        return false;
    }

    public boolean interact(EntityPlayer p_70085_1_) {
        if (!this.canDefend()) {
            return super.interact(p_70085_1_);
        }
        return false;
    }

    public EntityLivingBase getChief() {
        if (this.villageObj != null) {
            return VillageData.getChief(this.villageObj);
        }
        return null;
    }

    public boolean hasCustomNameTag() {
        return false;
    }

    public ItemStack getHeldItem() {
        return this.canDefend() && !this.isChild() ? super.getHeldItem() : null;
    }

    @SideOnly(value=Side.CLIENT)
    public IIcon getItemIcon(ItemStack p_70620_1_, int p_70620_2_) {
        if (p_70620_1_.getItem() instanceof ItemSpear) {
            return ((ItemSpear)p_70620_1_.getItem()).getIcon(p_70620_1_, 0);
        }
        return p_70620_1_.getItem().requiresMultipleRenderPasses() ? p_70620_1_.getItem().getIconFromDamageForRenderPass(p_70620_1_.getItemDamage(), p_70620_2_) : p_70620_1_.getIconIndex();
    }
}
