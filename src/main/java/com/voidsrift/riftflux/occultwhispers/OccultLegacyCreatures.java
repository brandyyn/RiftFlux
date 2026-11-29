package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.riftflux;
import java.util.List;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultLegacyCreatures {
    private OccultLegacyCreatures() {}

    static void register() {
        OccultEntityRegistry.registerModEntity(Titan.class, "occultwhispers.titan", riftflux.instance, 96, 3, true);
        OccultEntityRegistry.registerModEntity(Underghost.class, "occultwhispers.underghost", riftflux.instance, 64, 3, true);
        OccultEntityRegistry.registerModEntity(Berserker.class, "occultwhispers.zombie_berserker",
                riftflux.instance, 64, 3, true);
    }

    public static final class Titan extends EntityMob implements IRangedAttackMob {
        public Titan(World world) {
            super(world);
            setSize(1.35F, 3.1F);
            tasks.addTask(0, new EntityAISwimming(this));
            tasks.addTask(1, new EntityAIArrowAttack(this, 0.85, 60, 18));
            tasks.addTask(2, new EntityAILookIdle(this));
            targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
            targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 10, true));
        }

        @Override protected boolean isAIEnabled() { return true; }
        @Override protected Item getDropItem() { return OccultFairyContent.jotunnBlood; }
        @Override protected String getHurtSound() { return "mob.irongolem.hit"; }

        @Override
        protected void applyEntityAttributes() {
            super.applyEntityAttributes();
            getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(60);
            getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35);
            getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40);
            getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1);
        }

        @Override
        @SuppressWarnings("unchecked")
        public void attackEntityWithRangedAttack(EntityLivingBase target, float distance) {
            if (worldObj.isRemote) return;
            double x = target.posX, y = target.posY, z = target.posZ;
            List<EntityLivingBase> victims = worldObj.getEntitiesWithinAABB(EntityLivingBase.class,
                    AxisAlignedBB.getBoundingBox(x - 3, y - 2, z - 3, x + 3, y + 2, z + 3));
            DamageSource attack = DamageSource.causeMobDamage(this);
            for (EntityLivingBase victim : victims) {
                if (victim instanceof Titan || victim.getDistanceSq(x, y, z) > 9) continue;
                if (victim.attackEntityFrom(attack, 7)) victim.addVelocity(0, 0.46, 0);
            }
            ((WorldServer) worldObj).func_147487_a("blockcrack_1_0", x, y + 0.5, z, 24, 1.5, 0.5, 1.5, 0.08);
        }
    }

    public static final class Underghost extends EntityMob {
        public Underghost(World world) {
            super(world);
            setSize(0.65F, 1.75F);
            isImmuneToFire = true;
            tasks.addTask(1, new EntityAIAttackOnCollide(this, 1, true));
            tasks.addTask(2, new EntityAILookIdle(this));
            targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
            targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 10, true));
        }

        @Override protected boolean isAIEnabled() { return true; }
        @Override public EnumCreatureAttribute getCreatureAttribute() { return EnumCreatureAttribute.UNDEAD; }
        @Override protected void fall(float distance) {}

        @Override
        protected void applyEntityAttributes() {
            super.applyEntityAttributes();
            getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30);
            getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3);
        }

        @Override
        public boolean attackEntityAsMob(Entity target) {
            if (!(target instanceof EntityLivingBase) || !target.attackEntityFrom(DamageSource.causeMobDamage(this), 4)) return false;
            Potion.harm.affectEntity(this, (EntityLivingBase) target, 0, 0.5);
            return true;
        }
    }

    public static final class Berserker extends EntityMob {
        private long expiresAt;

        public Berserker(World world) {
            super(world);
            expiresAt = world.getTotalWorldTime() + 1200;
            tasks.addTask(0, new EntityAISwimming(this));
            tasks.addTask(1, new EntityAIAttackOnCollide(this, 1, true));
            tasks.addTask(2, new EntityAILookIdle(this));
            targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
            targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityMob.class, 14, true,
                    false, new IEntitySelector() {
                        @Override public boolean isEntityApplicable(Entity target) {
                            return !(target instanceof Berserker);
                        }
                    }));
        }

        @Override protected boolean isAIEnabled() { return true; }
        @Override public EnumCreatureAttribute getCreatureAttribute() { return EnumCreatureAttribute.UNDEAD; }
        @Override public int getTotalArmorValue() { return 17; }

        @Override
        protected void applyEntityAttributes() {
            super.applyEntityAttributes();
            getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30);
            getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.22);
        }

        @Override
        public boolean attackEntityAsMob(Entity target) {
            if (!(target instanceof EntityLivingBase) || !target.attackEntityFrom(DamageSource.causeMobDamage(this), 8)) return false;
            ((EntityLivingBase) target).addPotionEffect(new PotionEffect(Potion.wither.id, 65, 0));
            return true;
        }

        @Override
        public void onLivingUpdate() {
            if (!worldObj.isRemote && worldObj.getTotalWorldTime() >= expiresAt) setDead();
            else super.onLivingUpdate();
        }

        @Override public void readEntityFromNBT(NBTTagCompound tag) {
            super.readEntityFromNBT(tag);
            if (tag.hasKey("ExpiresAt", 4)) expiresAt = tag.getLong("ExpiresAt");
        }
        @Override public void writeEntityToNBT(NBTTagCompound tag) {
            super.writeEntityToNBT(tag);
            tag.setLong("ExpiresAt", expiresAt);
        }
    }
}
