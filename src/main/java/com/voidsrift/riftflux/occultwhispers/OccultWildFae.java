package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import com.voidsrift.riftflux.riftflux;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public final class OccultWildFae {
    private OccultWildFae() {}

    static void register() {
        OccultEntityRegistry.registerModEntity(OccultBoggart.class, "occultwhispers.boggart", riftflux.instance, 64, 3, true);
        OccultEntityRegistry.registerModEntity(Spriggan.class, "occultwhispers.spriggan", riftflux.instance, 64, 3, true);
        OccultEntityRegistry.registerModEntity(Warlock.class, "occultwhispers.warlock", riftflux.instance, 64, 3, true);
    }

    public static final class Spriggan extends EntityCreature implements IMob, IRangedAttackMob {
        public Spriggan(World world) {
            super(world);
            getNavigator().setAvoidsWater(true);
            tasks.addTask(0, new EntityAISwimming(this));
            tasks.addTask(1, new EntityAIArrowAttack(this, 1, 48, 18));
            tasks.addTask(2, new EntityAIWander(this, 0.8));
            tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 10));
            tasks.addTask(4, new EntityAILookIdle(this));
            targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
            targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 10, true));
        }

        @Override protected boolean isAIEnabled() { return true; }
        @Override public int getTotalArmorValue() { return 4; }
        @Override protected String getHurtSound() { return "mob.blaze.hit"; }
        @Override protected String getDeathSound() { return "mob.blaze.death"; }
        @Override protected void fall(float distance) {}

        @Override
        protected void applyEntityAttributes() {
            super.applyEntityAttributes();
            getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(26);
            getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3);
            getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(24);
        }

        @Override
        public void onLivingUpdate() {
            if (!worldObj.isRemote && worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
                setDead();
                return;
            }
            super.onLivingUpdate();
            if (worldObj.isRemote && (ticksExisted + getEntityId()) % 7 == 0) {
                worldObj.spawnParticle("mobSpell", posX, posY + height * 0.65, posZ, 0.2, 0.45, 0.1);
            }
        }

        @Override public boolean isPotionApplicable(PotionEffect effect) {
            return effect.getPotionID() != Potion.poison.id && super.isPotionApplicable(effect);
        }

        @Override public boolean getCanSpawnHere() {
            return worldObj.difficultySetting != EnumDifficulty.PEACEFUL && super.getCanSpawnHere();
        }

        @Override
        public void attackEntityWithRangedAttack(EntityLivingBase target, float range) {
            if (worldObj.isRemote || !target.isEntityAlive()) return;
            double dx = target.posX - posX, dz = target.posZ - posZ;
            double distance = Math.max(0.01, Math.sqrt(dx * dx + dz * dz));
            if (target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 6)) {
                target.addVelocity(dx / distance * 1.1, 0.32, dz / distance * 1.1);
            }
            ((WorldServer) worldObj).func_147487_a("cloud", target.posX, target.posY + 0.8, target.posZ, 14, 0.4, 0.5, 0.4, 0.1);
            worldObj.playSoundAtEntity(this, "random.fizz", 0.65F, 1.1F);
        }
    }

    public static final class Warlock extends EntityWitch {
        private int lessons;
        private int element;

        public Warlock(World world) {
            super(world);
            setSize(0.6F, 1.8F);
        }

        @Override
        protected void applyEntityAttributes() {
            super.applyEntityAttributes();
            getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30);
            getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.15);
        }

        @Override
        public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
            lessons = rand.nextInt(15);
            element = rand.nextInt(3);
            return super.onSpawnWithEgg(data);
        }

        @Override
        public boolean interact(EntityPlayer player) {
            ItemStack held = player.getHeldItem();
            if (held != null && held.getItem() != Items.emerald) return super.interact(player);
            if (!worldObj.isRemote) {
                if (held != null && lessons > 0) {
                    CultStatue.consume(player, held, 1);
                    OccultWhispersPlayerData.get(player).learnHalfPoint();
                    lessons--;
                    worldObj.playSoundAtEntity(this, "mob.villager.yes", 0.9F, 1);
                }
                CultStatue.tell(player, "warlock.lessons", lessons);
            }
            return true;
        }

        @Override
        public void attackEntityWithRangedAttack(EntityLivingBase target, float distance) {
            if (worldObj.isRemote || getAggressive()) return;
            if (element == 1) {
                OccultDemonFireball spark = new OccultDemonFireball(worldObj, this, 4);
                spark.setThrowableHeading(target.posX - spark.posX, target.posY + target.height * 0.5 - spark.posY,
                        target.posZ - spark.posZ, 1.4F, 2);
                worldObj.spawnEntityInWorld(spark);
                return;
            }
            if (target.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this, this), 4)) {
                target.addPotionEffect(new PotionEffect(element == 0 ? Potion.weakness.id : Potion.moveSlowdown.id, 100, 1));
            }
            ((WorldServer) worldObj).func_147487_a(element == 0 ? "smoke" : "snowballpoof",
                    target.posX, target.posY + 0.8, target.posZ, 12, 0.4, 0.4, 0.4, 0.06);
        }

        @Override protected String getHurtSound() { return "mob.villager.hit"; }
        @Override protected String getDeathSound() { return "mob.villager.death"; }

        @Override
        public void readEntityFromNBT(NBTTagCompound saved) {
            super.readEntityFromNBT(saved);
            lessons = MathHelper.clamp_int(saved.getInteger("Lessons"), 0, 14);
            element = MathHelper.clamp_int(saved.getByte("Element"), 0, 2);
        }

        @Override
        public void writeEntityToNBT(NBTTagCompound saved) {
            super.writeEntityToNBT(saved);
            saved.setInteger("Lessons", lessons);
            saved.setByte("Element", (byte) element);
        }
    }
}
