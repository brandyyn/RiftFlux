package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class OccultAutomaton extends OccultTameable implements IEntityAdditionalSpawnData {
    private final EntityAIFollowOwner follow;
    private final EntityAIWander patrol;
    private boolean guarding;
    private int upgrades;

    OccultAutomaton(World world) {
        super(world);
        setSize(isGuardian() ? 0.8F : 1.1F, isGuardian() ? 1.95F : 0.85F);
        follow = new EntityAIFollowOwner(this, 1, 8, 3);
        patrol = new EntityAIWander(this, 0.8);
        tasks.addTask(1, new EntityAIAttackOnCollide(this, 1, false));
        tasks.addTask(2, follow);
        tasks.addTask(3, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAIOwnerHurtByTarget(this));
        targetTasks.addTask(3, new EntityAIOwnerHurtTarget(this));
        targetTasks.addTask(4, new EntityAINearestAttackableTarget(this, EntityLivingBase.class, 12, true, false,
                new IEntitySelector() {
                    @Override public boolean isEntityApplicable(Entity candidate) {
                        return candidate instanceof IMob;
                    }
                }) {
            @Override public boolean shouldExecute() { return guarding && super.shouldExecute(); }
        });
    }

    private boolean isGuardian() { return this instanceof Guardian; }

    void bind(EntityPlayer owner, boolean shock, boolean blast, int element) {
        setTamed(true);
        func_152115_b(owner.getUniqueID().toString());
        upgrades = (shock ? 4 : 0) | (blast ? 8 : 0) | element;
        setHealth(getMaxHealth());
    }

    private void setGuarding(boolean active) {
        if (guarding == active) return;
        guarding = active;
        if (active) {
            tasks.removeTask(follow);
            if (!isGuardian()) tasks.addTask(2, patrol);
            setHomeArea(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ), 12);
        } else {
            tasks.removeTask(patrol);
            tasks.addTask(2, follow);
            detachHome();
        }
        getNavigator().clearPathEntity();
        setAttackTarget(null);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(isGuardian() ? 100 : 50);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(isGuardian() ? 0.2 : 0.3);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(16);
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override protected boolean canDespawn() { return !isTamed(); }
    @Override public EntityAgeable createChild(EntityAgeable parent) { return null; }
    @Override public int getTotalArmorValue() { return 12; }
    @Override protected String getHurtSound() { return "mob.irongolem.hit"; }
    @Override protected String getDeathSound() { return "mob.irongolem.death"; }

    @Override
    public boolean interact(EntityPlayer player) {
        if (!func_152114_e(player) || player.getHeldItem() != null) return false;
        if (!worldObj.isRemote) {
            setGuarding(player.isSneaking());
            CultStatue.tell(player, guarding ? "robo_forge.guard" : "robo_forge.follow");
            worldObj.playSoundAtEntity(this, guarding ? "tile.piston.in" : "tile.piston.out", 0.8F, 1);
        }
        return true;
    }

    boolean repairWithSteam(EntityPlayer user) {
        if (!func_152114_e(user)) return false;
        extinguish();
        if (getHealth() < getMaxHealth()) heal(1);
        return true;
    }

    @Override
    public boolean attackEntityAsMob(Entity victim) {
        if (!(victim instanceof EntityLivingBase) || !mayAttack((EntityLivingBase) victim)) return false;
        DamageSource damage = DamageSource.causeMobDamage(this);
        if (!victim.attackEntityFrom(damage, (upgrades & 4) != 0 ? 8 : 5)) return false;
        EntityLivingBase target = (EntityLivingBase) victim;
        if ((upgrades & 4) != 0) target.addPotionEffect(new PotionEffect(Potion.blindness.id, 60, 0));
        int element = upgrades & 3;
        if (element == 1) target.setFire(5);
        if (element == 2) target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 100, 2));
        if (element == 3) target.addPotionEffect(new PotionEffect(Potion.poison.id, 100, 1));
        if ((upgrades & 8) != 0) blast(target, damage);
        return true;
    }

    boolean mayAttack(EntityLivingBase target) {
        EntityLivingBase owner = getOwner();
        return target != this && target != owner
                && (owner instanceof EntityPlayer ? OccultElementalField.eligible((EntityPlayer) owner, target)
                        : !(target instanceof EntityPlayer));
    }

    @SuppressWarnings("unchecked")
    private void blast(EntityLivingBase target, DamageSource damage) {
        double x = target.posX, y = target.posY, z = target.posZ;
        List<EntityLivingBase> nearby = worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                AxisAlignedBB.getBoundingBox(x - 2, y - 1, z - 2, x + 2, y + 2, z + 2));
        for (EntityLivingBase bystander : nearby) {
            if (bystander != target && mayAttack(bystander)) bystander.attackEntityFrom(damage, 4);
        }
        ((WorldServer) worldObj).func_147487_a("largeexplode", x, y + 0.5, z, 1, 0, 0, 0, 0);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote && (ticksExisted + getEntityId()) % 9 == 0) {
            worldObj.spawnParticle((upgrades & 4) != 0 ? "magicCrit" : "smoke",
                    posX, posY + height * 0.9, posZ, 0, 0.04, 0);
        }
    }

    @Override
    protected void dropFewItems(boolean playerKill, int looting) {
        dropItem(OccultRoboForge.plate(), isGuardian() ? 14 : 8);
        dropItem(OccultSteam.ironCapsule, 6);
        dropItem(Items.redstone, isGuardian() ? 13 : 5);
        if (isGuardian() || (upgrades & 4) != 0) dropItem(Items.comparator, isGuardian() ? 4 : 1);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("Guarding", guarding);
        tag.setByte("Upgrades", (byte) upgrades);
        if (guarding) {
            tag.setInteger("GuardX", getHomePosition().posX);
            tag.setInteger("GuardY", getHomePosition().posY);
            tag.setInteger("GuardZ", getHomePosition().posZ);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        upgrades = tag.getByte("Upgrades") & 15;
        setGuarding(tag.getBoolean("Guarding"));
        if (guarding) setHomeArea(tag.getInteger("GuardX"), tag.getInteger("GuardY"), tag.getInteger("GuardZ"), 12);
    }

    @Override public void writeSpawnData(ByteBuf data) { data.writeByte(upgrades); }
    @Override public void readSpawnData(ByteBuf data) { upgrades = data.readUnsignedByte() & 15; }

    public static final class Spider extends OccultAutomaton {
        public Spider(World world) { super(world); }
    }

    public static final class Guardian extends OccultAutomaton {
        public Guardian(World world) { super(world); }
    }
}
