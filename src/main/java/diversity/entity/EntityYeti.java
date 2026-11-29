/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityCreature
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.SharedMonsterAttributes
 *  net.minecraft.entity.ai.EntityAIAttackOnCollide
 *  net.minecraft.entity.ai.EntityAIBase
 *  net.minecraft.entity.ai.EntityAIHurtByTarget
 *  net.minecraft.entity.ai.EntityAILookIdle
 *  net.minecraft.entity.ai.EntityAIMoveTowardsRestriction
 *  net.minecraft.entity.ai.EntityAINearestAttackableTarget
 *  net.minecraft.entity.ai.EntityAISwimming
 *  net.minecraft.entity.ai.EntityAIWander
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.entity.monster.EntityMob
 *  net.minecraft.entity.monster.EntitySlime
 *  net.minecraft.entity.passive.EntityAnimal
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.pathfinding.PathEntity
 *  net.minecraft.server.management.PreYggdrasilConverter
 *  net.minecraft.util.DamageSource
 *  net.minecraft.world.World
 */
package diversity.entity;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.server.management.PreYggdrasilConverter;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityYeti
extends EntityMob
implements IEntityAdditionalSpawnData {
    private static final byte STATUS_ATTACK = 40;
    Item[] foodItems = new Item[]{Items.porkchop, Items.beef, Items.cooked_beef, Items.cooked_porkchop, Items.chicken, Items.cooked_chicken};
    private int eatingTimer;
    private float hungryAmount;
    private float attackTimer;
    private String ownerUUID = "";

    public EntityYeti(World world) {
        super(world);
        this.setSize(1.7f, 3.0f);
        this.tasks.addTask(0, (EntityAIBase)new EntityAISwimming((EntityLiving)this));
        this.tasks.addTask(1, (EntityAIBase)new EntityAIAttackOnCollide((EntityCreature)this, EntityLivingBase.class, 1.0, false));
        this.tasks.addTask(2, (EntityAIBase)new EntityAIMoveTowardsRestriction((EntityCreature)this, 1.0));
        this.tasks.addTask(3, (EntityAIBase)new EntityAIWander((EntityCreature)this, 1.0));
        this.tasks.addTask(4, (EntityAIBase)new EntityAILookIdle((EntityLiving)this));
        this.targetTasks.addTask(1, (EntityAIBase)new EntityAIHurtByTarget((EntityCreature)this, false));
        this.targetTasks.addTask(2, (EntityAIBase)new EntityAINearestAttackableTarget((EntityCreature)this, EntityLivingBase.class, 0, true));
        this.setHungryAmount(2500.0f);
        this.setOwnerUUID("");
        this.setAttackTimer(20.0f);
        this.eatingTimer = 0;
    }

    protected void attackEntity(Entity p_70785_1_, float p_70785_2_) {
        if (p_70785_1_ != this && this.attackTime <= 0 && p_70785_2_ < 3.5f && p_70785_1_.boundingBox.maxY > this.boundingBox.minY && p_70785_1_.boundingBox.minY < this.boundingBox.maxY) {
            this.attackTime = 20;
            this.attackEntityAsMob(p_70785_1_);
            this.setAttackTimer(0.0f);
            if (!this.worldObj.isRemote) {
                this.worldObj.setEntityState(this, STATUS_ATTACK);
            }
        }
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.8000000041723251);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(100.0);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(10.0);
    }

    protected Entity findPlayerToAttack() {
        EntityPlayer entityplayer;
        if (this.getHungryAmount() > 4500.0f && this.eatingTimer <= 0) {
            EntityPlayer entityplayer2 = this.worldObj.getClosestVulnerablePlayerToEntity((Entity)this, 12.0);
            if (entityplayer2 != null && !entityplayer2.getUniqueID().toString().equals(this.getOwnerUUID())) {
                return entityplayer2 != null && this.canEntityBeSeen((Entity)entityplayer2) ? entityplayer2 : null;
            }
        } else if (this.getHungryAmount() > 2500.0f && this.eatingTimer <= 0 && (entityplayer = this.worldObj.getClosestVulnerablePlayerToEntity((Entity)this, 4.0)) != null && !entityplayer.getUniqueID().toString().equals(this.getOwnerUUID())) {
            return entityplayer != null && this.canEntityBeSeen((Entity)entityplayer) ? entityplayer : null;
        }
        return null;
    }

    protected Entity findEnemyToAttack() {
        List list = this.worldObj.getEntitiesWithinAABBExcludingEntity((Entity)this, this.boundingBox.expand(8.0, 4.0, 8.0));
        for (int i = 0; i < list.size(); ++i) {
            Entity entity = (Entity)list.get(i);
            if (entity == null || !(entity instanceof EntitySlime) && !(entity instanceof EntityMob) && (!(entity instanceof EntityAnimal) || !(this.getHungryAmount() > 4500.0f))) continue;
            this.entityToAttack = entity;
        }
        return null;
    }

    public void onUpdate() {
        super.onUpdate();
        if (this.getAttackTimer() < 20.0f) {
            this.setAttackTimer(this.getAttackTimer() + 1.0f);
        }
        // Food and enemy searches scan an 8-block box and path to the result; once every 10 ticks (staggered per
        // yeti) is plenty for a wandering mob and avoids doing both every tick.
        boolean scan = (this.ticksExisted + this.getEntityId()) % 10 == 0;
        if (this.getHungryAmount() > 2500.0f && this.entityToAttack == null && this.eatingTimer <= 0) {
            EntityItem item = scan ? this.findItemsOnGround(this.foodItems) : null;
            EntityPlayer player = scan ? this.findPlayerWithItems(this.foodItems) : null;
            if (item != null) {
                PathEntity pathToItem = this.worldObj.getPathEntityToEntity((Entity)this, (Entity)item, 16.0f, true, false, false, true);
                this.setPathToEntity(pathToItem);
                if ((double)this.getDistanceToEntity((Entity)item) <= 2.5) {
                    EntityPlayer player1;
                    if (!this.worldObj.isRemote && --item.getEntityItem().stackSize == 0) {
                        item.setDead();
                    }
                    if ((player1 = this.worldObj.getClosestPlayerToEntity((Entity)this, 12.0)) != null) {
                        this.setOwnerUUID(player1.getUniqueID().toString());
                    }
                    this.setCurrentItemOrArmor(0, item.getEntityItem());
                    this.eatingTimer = 50;
                }
            } else if (player != null) {
                if ((double)this.getDistanceToEntity((Entity)player) >= 5.0) {
                    PathEntity pathToPlayer = this.worldObj.getPathEntityToEntity((Entity)this, (Entity)player, 16.0f, true, false, false, true);
                    this.setPathToEntity(pathToPlayer);
                } else {
                    this.setPathToEntity(null);
                }
            }
        } else {
            this.followAndDefendPal(scan);
        }
        if (scan && this.entityToAttack == null) {
            this.findEnemyToAttack();
        }
        if (this.getHungryAmount() < 5000.0f) {
            this.setHungryAmount(this.getHungryAmount() + 1.0f);
        } else {
            this.setHungryAmount(5000.0f);
        }
        if (this.getHungryAmount() > 4500.0f) {
            this.worldObj.spawnParticle("smoke", this.posX + (double)(this.rand.nextFloat() - this.rand.nextFloat()), this.posY + 3.5 + (double)(this.rand.nextFloat() - this.rand.nextFloat()), this.posZ + (double)(this.rand.nextFloat() - this.rand.nextFloat()), 0.0, 0.0, 0.0);
        }
        if (this.eatingTimer > 0 && this.getHeldItem() != null) {
            this.entityToAttack = null;
            --this.eatingTimer;
            String s = "iconcrack_" + Item.getIdFromItem((Item)this.getHeldItem().getItem());
            if (this.getHeldItem().getHasSubtypes()) {
                s = s + "_" + this.getHeldItem().getItemDamage();
            }
            if (this.eatingTimer % 2 == 0) {
                this.worldObj.spawnParticle(s, this.posX, this.posY + 3.5, this.posZ - 1.4, (double)(this.rand.nextFloat() - this.rand.nextFloat()), 0.1, (double)(this.rand.nextFloat() - this.rand.nextFloat()));
                this.playSound("random.eat", 0.5f + 0.5f * (float)this.rand.nextInt(2), (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2f + 1.0f);
            }
            if (this.eatingTimer == 1) {
                this.setHungryAmount(0.0f);
                this.setCurrentItemOrArmor(0, null);
                this.eatingTimer = 0;
                for (int i = 0; i < 8; ++i) {
                    this.worldObj.spawnParticle("heart", this.posX + (double)(this.rand.nextFloat() - this.rand.nextFloat()), this.posY + 3.5 + (double)(this.rand.nextFloat() - this.rand.nextFloat()), this.posZ + (double)(this.rand.nextFloat() - this.rand.nextFloat()), 0.0, 0.0, 0.0);
                }
                this.setHealth(100.0f);
            }
        }
    }

    protected void func_145780_a(int p_145780_1_, int p_145780_2_, int p_145780_3_, Block p_145780_4_) {
        this.playSound("mob.cow.step", 0.15f, 1.0f);
    }

    public EntityPlayer findPlayerWithItems(Item[] items) {
        EntityPlayer player = this.worldObj.getClosestPlayerToEntity((Entity)this, 12.0);
        if (player != null && player.getHeldItem() != null) {
            ItemStack useItem = player.getHeldItem();
            for (int j = 0; j < items.length; ++j) {
                if (useItem.getItem() != items[j]) continue;
                return player;
            }
        }
        return null;
    }

    public void followAndDefendPal() {
        this.followAndDefendPal(true);
    }

    /** Following re-plans its path on the yeti's staggered scan ticks, or at once when it has no path. */
    private void followAndDefendPal(boolean replan) {
        EntityPlayer player = this.worldObj.getClosestPlayerToEntity((Entity)this, 12.0);
        if (player != null && player.getUniqueID().toString().equals(this.getOwnerUUID())) {
            if (player.getLastAttacker() != null) {
                this.entityToAttack = player.getLastAttacker();
            } else if (player.getAITarget() != null) {
                this.entityToAttack = player.getAITarget();
            } else if ((double)this.getDistanceToEntity((Entity)player) >= 3.5) {
                if (replan || !this.hasPath()) {
                    PathEntity pathToPlayer = this.worldObj.getPathEntityToEntity((Entity)this, (Entity)player, 12.0f, true, false, false, true);
                    this.setPathToEntity(pathToPlayer);
                }
            } else {
                this.setPathToEntity(null);
            }
        }
    }

    public EntityItem findItemsOnGround(Item[] items) {
        List list = this.worldObj.getEntitiesWithinAABBExcludingEntity((Entity)this, this.boundingBox.expand(8.0, 4.0, 8.0));
        for (int i = 0; i < list.size(); ++i) {
            Entity entity = (Entity)list.get(i);
            if (entity == null || !(entity instanceof EntityItem) || !(entity instanceof EntityItem)) continue;
            EntityItem item = (EntityItem)entity;
            ItemStack stack = item.getEntityItem();
            for (int j = 0; j < items.length; ++j) {
                if (stack == null || stack.getItem() != items[j]) continue;
                return item;
            }
        }
        return null;
    }

    public boolean interact(EntityPlayer entityplayer) {
        ItemStack itemstack = entityplayer.inventory.getCurrentItem();
        if (itemstack != null && this.getHungryAmount() > 2500.0f) {
            for (int i = 0; i < this.foodItems.length; ++i) {
                if (itemstack.getItem() != this.foodItems[i]) continue;
                if (--itemstack.stackSize == 0) {
                    entityplayer.inventory.setInventorySlotContents(entityplayer.inventory.currentItem, null);
                }
                this.setCurrentItemOrArmor(0, itemstack);
                this.setOwnerUUID(entityplayer.getUniqueID().toString());
                this.eatingTimer = 50;
                this.entityToAttack = null;
                return true;
            }
        }
        return super.interact(entityplayer);
    }

    public boolean attackEntityFrom(DamageSource p_70097_1_, float p_70097_2_) {
        if (super.attackEntityFrom(p_70097_1_, p_70097_2_)) {
            this.motionX *= 0.1;
            this.motionZ *= 0.1;
            return true;
        }
        return false;
    }

    public float getHungryAmount() {
        return this.hungryAmount;
    }

    public void setHungryAmount(float p_152115_1_) {
        this.hungryAmount = p_152115_1_;
    }

    public float getAttackTimer() {
        return this.attackTimer;
    }

    public void setAttackTimer(float p_152115_1_) {
        this.attackTimer = p_152115_1_;
    }

    protected boolean canDespawn() {
        return false;
    }

    protected float getSoundPitch() {
        return (this.rand.nextFloat() - this.rand.nextFloat()) * 0.5f + 0.1f;
    }

    protected String getHurtSound() {
        return "mob.villager.hit";
    }

    protected String getLivingSound() {
        return "mob.villager.idle";
    }

    protected String getDeathSound() {
        return "mob.villager.death";
    }

    public String getOwnerUUID() {
        return this.ownerUUID;
    }

    public void setOwnerUUID(String p_152115_1_) {
        this.ownerUUID = p_152115_1_ == null ? "" : p_152115_1_;
    }

    public void handleHealthUpdate(byte state) {
        if (state == STATUS_ATTACK) {
            this.attackTimer = 0.0F;
        } else {
            super.handleHealthUpdate(state);
        }
    }

    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeFloat(this.hungryAmount);
        buffer.writeFloat(this.attackTimer);
    }

    public void readSpawnData(ByteBuf buffer) {
        this.hungryAmount = buffer.readFloat();
        this.attackTimer = buffer.readFloat();
    }

    public EntityLivingBase getOwner() {
        try {
            UUID uuid = UUID.fromString(this.getOwnerUUID());
            return uuid == null ? null : this.worldObj.func_152378_a(uuid);
        }
        catch (IllegalArgumentException illegalargumentexception) {
            return null;
        }
    }

    public void writeEntityToNBT(NBTTagCompound nbttagcompound) {
        super.writeEntityToNBT(nbttagcompound);
        nbttagcompound.setFloat("Hungry", this.getHungryAmount());
        nbttagcompound.setFloat("Timer", this.getAttackTimer());
        if (this.getOwnerUUID() == null) {
            nbttagcompound.setString("OwnerUUID", "");
        } else {
            nbttagcompound.setString("OwnerUUID", this.getOwnerUUID());
        }
    }

    public void readEntityFromNBT(NBTTagCompound nbttagcompound) {
        super.readEntityFromNBT(nbttagcompound);
        this.setHungryAmount(nbttagcompound.getFloat("Hungry"));
        this.setAttackTimer(nbttagcompound.getFloat("Timer"));
        String var2 = nbttagcompound.getString("Owner");
        String s = "";
        if (nbttagcompound.hasKey("OwnerUUID", 8)) {
            s = nbttagcompound.getString("OwnerUUID");
        } else {
            String s1 = nbttagcompound.getString("Owner");
            s = PreYggdrasilConverter.func_152719_a((String)s1);
        }
        if (s.length() > 0) {
            this.setOwnerUUID(s);
        }
    }
}
