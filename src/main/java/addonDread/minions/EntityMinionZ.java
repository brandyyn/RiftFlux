/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.command.IEntitySelector
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityAgeable
 *  net.minecraft.entity.EntityCreature
 *  net.minecraft.entity.EntityLiving
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.EnumCreatureAttribute
 *  net.minecraft.entity.ai.EntityAIAttackOnCollide
 *  net.minecraft.entity.ai.EntityAIBase
 *  net.minecraft.entity.ai.EntityAIFollowOwner
 *  net.minecraft.entity.ai.EntityAIHurtByTarget
 *  net.minecraft.entity.ai.EntityAILeapAtTarget
 *  net.minecraft.entity.ai.EntityAILookIdle
 *  net.minecraft.entity.ai.EntityAINearestAttackableTarget
 *  net.minecraft.entity.ai.EntityAIOwnerHurtByTarget
 *  net.minecraft.entity.ai.EntityAIOwnerHurtTarget
 *  net.minecraft.entity.ai.EntityAISwimming
 *  net.minecraft.entity.ai.EntityAIWander
 *  net.minecraft.entity.ai.EntityAIWatchClosest
 *  net.minecraft.entity.monster.IMob
 *  net.minecraft.entity.passive.EntityAnimal
 *  net.minecraft.entity.passive.EntityTameable
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.pathfinding.PathEntity
 *  net.minecraft.util.DamageSource
 *  net.minecraft.world.World
 */
package addonDread.minions;

import addonDread.minions.CustomMinionEntitySelector;
import addonDread.minions.IMinion;
import addonDread.minions.MinionRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityMinionZ
extends EntityTameable
implements IMob,
IMinion {
    private EntityPlayer player;
    boolean invulnerable = false;

    public EntityMinionZ(World var1) {
        super(var1);
        this.Following();
        this.getNavigator().setAvoidsWater(true);
        this.setPathToEntity(null);
        this.setAttackTarget((EntityLivingBase)((EntityLiving)null));
        this.tasks.addTask(1, (EntityAIBase)new EntityAISwimming((EntityLiving)this));
        this.tasks.addTask(2, (EntityAIBase)new EntityAIFollowOwner((EntityTameable)this, (double)0.32f, 10.0f, 2.0f));
        this.tasks.addTask(3, (EntityAIBase)new EntityAIWander((EntityCreature)this, (double)0.32f));
        this.tasks.addTask(4, (EntityAIBase)new EntityAILeapAtTarget((EntityLiving)this, 0.4f));
        this.tasks.addTask(5, (EntityAIBase)new EntityAIAttackOnCollide((EntityCreature)this, (double)0.32f, true));
        this.tasks.addTask(6, (EntityAIBase)new EntityAIWatchClosest((EntityLiving)this, Entity.class, 8.0f));
        this.tasks.addTask(7, (EntityAIBase)new EntityAILookIdle((EntityLiving)this));
        this.targetTasks.addTask(1, (EntityAIBase)new EntityAIOwnerHurtByTarget((EntityTameable)this));
        this.targetTasks.addTask(2, (EntityAIBase)new EntityAIOwnerHurtTarget((EntityTameable)this));
        this.targetTasks.addTask(3, (EntityAIBase)new EntityAIHurtByTarget((EntityCreature)this, true));
        this.tasks.addTask(2, (EntityAIBase)this.aiSit);
        this.player = this.worldObj.getPlayerEntityByName(this.func_152113_b());
        this.setSize(0.7f, 1.7f);
    }

    public EntityMinionZ(World var1, EntityPlayer player) {
        this(var1);
        List<IMinion> list;
        this.player = player;
        this.setSize(1.0f, 1.0f);
        this.targetTasks.addTask(2, (EntityAIBase)new EntityAINearestAttackableTarget((EntityCreature)this, EntityLiving.class, 0, true, false, (IEntitySelector)new CustomMinionEntitySelector(player)));
        if (!MinionRegistry.playerMinions.containsKey(player.getDisplayName())) {
            MinionRegistry.playerMinions.put(player.getDisplayName(), new ArrayList());
        }
        if (!(list = MinionRegistry.playerMinions.get(player.getDisplayName())).contains(this)) {
            list.add(this);
        }
    }

    public boolean attackEntityAsMob(Entity par1Entity) {
        int var2 = this.isTamed() ? 4 : 2;
        return par1Entity.attackEntityFrom(DamageSource.causeMobDamage((EntityLivingBase)this), (float)var2);
    }

    public boolean attackEntityFrom(DamageSource par1DamageSource, int par2) {
        Entity var3 = par1DamageSource.getEntity();
        if (var3 != null && !(var3 instanceof EntityPlayer) && !(var3 instanceof EntityArrow)) {
            par2 = (par2 + 1) / 2;
        }
        return super.attackEntityFrom(par1DamageSource, (float)par2);
    }

    protected boolean canDespawn() {
        return false;
    }

    public EntityAgeable createChild(EntityAgeable var1) {
        return null;
    }

    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(20, (Object)new Integer(0));
    }

    private void Following() {
        float var1 = 18.0f;
        if (this.player != null) {
            var1 = this.getDistanceToEntity((Entity)this.player);
            if (var1 > 5.0f && var1 < 18.0f) {
                PathEntity var2 = this.worldObj.getPathEntityToEntity((Entity)this, (Entity)this.player, 16.0f, true, false, false, true);
                this.setPathToEntity(var2);
            } else {
                this.setPathToEntity(null);
            }
        }
    }

    public int getAge() {
        return this.dataWatcher.getWatchableObjectInt(20);
    }

    public EnumCreatureAttribute getCreatureAttribute() {
        return EnumCreatureAttribute.UNDEAD;
    }

    protected int getDropItemId() {
        return -1;
    }

    @Override
    public EntityPlayer getMaster() {
        return this.player;
    }

    @Override
    public void Harvest() {
        this.damageEntity(DamageSource.magic, this.getHealth());
        if (this.player.getHealth() + 2.0f <= this.player.getMaxHealth()) {
            this.player.heal(1.0f);
        } else {
            this.player.setHealth(this.player.getMaxHealth());
        }
    }

    public boolean interact(EntityPlayer par1EntityPlayer) {
        return false;
    }

    public boolean isAIEnabled() {
        return true;
    }

    public boolean isEntityInvulnerable() {
        return this.invulnerable;
    }

    public void onDeath(DamageSource par1DamageSource) {
        List<IMinion> list;
        if (this.player != null && MinionRegistry.playerMinions.containsKey(this.player.getDisplayName()) && (list = MinionRegistry.playerMinions.get(this.player.getDisplayName())).contains(this)) {
            list.remove(this);
        }
        super.onDeath(par1DamageSource);
    }

    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (this.player != null) {
            int age = this.getAge();
            if (age >= 0 && age < 200 + this.player.experienceLevel * 8) {
                this.setAge(++age);
            } else if (age >= 200 + this.player.experienceLevel * 8) {
                this.attackEntityFrom(DamageSource.outOfWorld, this.getHealth());
                boolean bl = false;
            }
        } else {
            this.attackEntityFrom(DamageSource.outOfWorld, this.getHealth());
            this.setAge(0);
        }
    }

    public void readEntityFromNBT(NBTTagCompound var1) {
        super.readEntityFromNBT(var1);
    }

    public void setAge(int par1) {
        this.dataWatcher.updateObject(20, (Object)par1);
    }

    @Override
    public void setInvulnerable(boolean val) {
        this.invulnerable = val;
    }

    public EntityAnimal spawnBabyAnimal(EntityAnimal var1) {
        return null;
    }

    public void writeEntityToNBT(NBTTagCompound var1) {
        super.writeEntityToNBT(var1);
    }
}


