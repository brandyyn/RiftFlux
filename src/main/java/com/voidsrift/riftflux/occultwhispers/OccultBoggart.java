package com.voidsrift.riftflux.occultwhispers;

import net.minecraft.potion.Potion;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public final class OccultBoggart extends EntityCreature implements IEntityAdditionalSpawnData {
    private long fedUntil;
    private long nextMischief;
    private long expiresAt;
    private boolean shapeshifter;
    private boolean horse;

    public OccultBoggart(World world) {
        super(world);
        setHorse(false);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAIAttackOnCollide(this, 1, true));
        tasks.addTask(2, new EntityAIWander(this, 0.8));
        tasks.addTask(3, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLivingBase.class, 14, true, false,
                new IEntitySelector() {
                    @Override public boolean isEntityApplicable(Entity target) {
                        if (worldObj.difficultySetting == EnumDifficulty.PEACEFUL) return false;
                        if (isHungry() || hasCustomNameTag()) {
                            return target instanceof EntityPlayer || target instanceof EntityVillager;
                        }
                        return target instanceof EntityAnimal && !(target instanceof OccultTameable);
                    }
                }));
    }

    @Override protected boolean isAIEnabled() { return true; }
    @Override public int getTotalArmorValue() { return 10; }
    @Override protected String getHurtSound() { return horse ? "mob.horse.hit" : "mob.zombie.hurt"; }
    @Override protected String getDeathSound() { return horse ? "mob.horse.death" : "mob.zombie.death"; }
    public boolean isHorse() { return horse; }

    void temporary(long lifetime) {
        expiresAt = worldObj.getTotalWorldTime() + lifetime;
        fedUntil = expiresAt - lifetime;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(25);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(20);
        getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(0.4);
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        shapeshifter = rand.nextInt(4) == 1;
        fedUntil = worldObj.getTotalWorldTime() + 1200 + rand.nextInt(1200);
        return super.onSpawnWithEgg(data);
    }

    private boolean isHungry() { return worldObj.getTotalWorldTime() >= fedUntil; }

    private void setHorse(boolean form) {
        horse = form;
        setSize(form ? 1.4F : 0.6F, form ? 1.55F : 0.8F);
    }

    private void disguise(boolean form) {
        if (horse != form) {
            setHorse(form);
            worldObj.setEntityState(this, form ? (byte) 66 : (byte) 67);
        }
    }

    @Override
    public void handleHealthUpdate(byte state) {
        if (state == 66 || state == 67) setHorse(state == 66);
        else super.handleHealthUpdate(state);
    }

    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote) {
            long now = worldObj.getTotalWorldTime();
            if (expiresAt != 0 && now >= expiresAt) {
                setDead();
                return;
            }
            if (now >= nextMischief) {
                // Physical mischief has no event for a nearby idle mob. Sample one small loaded area on a deadline.
                nextMischief = now + 100 + rand.nextInt(60);
                if (worldObj.difficultySetting != EnumDifficulty.PEACEFUL && isHungry() && getAttackTarget() != null) {
                    if (shapeshifter) disguise(true);
                    else addPotionEffect(new PotionEffect(Potion.invisibility.id, 70, 0));
                } else if (riddenByEntity == null) {
                    disguise(false);
                    if (getAttackTarget() == null && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) mischief();
                }
            }
        }
        super.onLivingUpdate();
    }

    @Override
    public boolean attackEntityAsMob(Entity victim) {
        if (!(victim instanceof EntityLivingBase) || worldObj.difficultySetting == EnumDifficulty.PEACEFUL) return false;
        EntityLivingBase target = (EntityLivingBase) victim;
        if (target instanceof EntityAnimal && !isHungry()) {
            target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 400 + rand.nextInt(600), rand.nextInt(3)));
            setAttackTarget(null);
        } else if (horse && isHungry() && (target instanceof EntityPlayer || target instanceof EntityVillager)
                && riddenByEntity == null && target.ridingEntity == null) {
            target.mountEntity(this);
        }
        return target.attackEntityFrom(DamageSource.causeMobDamage(this), hasCustomNameTag() ? 10 : 5);
    }

    @Override
    public void onKillEntity(EntityLivingBase victim) {
        super.onKillEntity(victim);
        if (victim instanceof EntityPlayer || victim instanceof EntityVillager) {
            fedUntil = worldObj.getTotalWorldTime() + 2400;
            worldObj.playSoundAtEntity(this, "random.burp", 0.8F, 1);
        }
    }

    private void mischief() {
        int bx = MathHelper.floor_double(posX), by = MathHelper.floor_double(posY), bz = MathHelper.floor_double(posZ);
        for (int attempt = 0; attempt < 12; attempt++) {
            int x = bx + rand.nextInt(7) - 3, y = by + rand.nextInt(3) - 1, z = bz + rand.nextInt(7) - 3;
            if (!worldObj.blockExists(x, y, z)) continue;
            Block block = worldObj.getBlock(x, y, z);
            if (block == Blocks.wooden_door) {
                if (!worldObj.blockExists(x, y - 1, z)) continue;
                ((BlockDoor) block).func_150014_a(worldObj, x, y, z, false);
                return;
            }
            if (block != Blocks.chest || getDistanceSq(x + 0.5, y, z + 0.5) > 10) continue;
            TileEntity raw = worldObj.getTileEntity(x, y, z);
            if (!(raw instanceof TileEntityChest)) continue;
            TileEntityChest chest = (TileEntityChest) raw;
            int slot = rand.nextInt(chest.getSizeInventory());
            ItemStack held = chest.getStackInSlot(slot);
            if (held == null) continue;
            ItemStack stolen = chest.decrStackSize(slot, 1);
            if (!worldObj.spawnEntityInWorld(new EntityItem(worldObj, posX, posY + 0.4, posZ, stolen))) {
                ItemStack remainder = chest.getStackInSlot(slot);
                if (remainder == null) chest.setInventorySlotContents(slot, stolen);
                else remainder.stackSize++;
            }
            chest.markDirty();
            return;
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound data) {
        super.readEntityFromNBT(data);
        fedUntil = data.getLong("FedUntil");
        nextMischief = data.getLong("NextMischief");
        expiresAt = data.getLong("ExpiresAt");
        shapeshifter = data.getBoolean("Shapeshifter");
        setHorse(shapeshifter && data.getBoolean("Horse"));
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound data) {
        super.writeEntityToNBT(data);
        data.setLong("FedUntil", fedUntil);
        data.setLong("NextMischief", nextMischief);
        data.setLong("ExpiresAt", expiresAt);
        data.setBoolean("Shapeshifter", shapeshifter);
        data.setBoolean("Horse", horse);
    }

    @Override public void writeSpawnData(ByteBuf data) { data.writeBoolean(horse); }
    @Override public void readSpawnData(ByteBuf data) { setHorse(data.readBoolean()); }
}
