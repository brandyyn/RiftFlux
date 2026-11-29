package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.monster.IMob;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldProviderHell;

public final class OccultImp extends OccultTameable implements IMob, IRangedAttackMob, IEntityAdditionalSpawnData {
    private static final int FREE = 0;
    private static final int HUNT = 1;
    private static final int BURN = 2;
    private static final int FIRST_SHAPE_STATUS = 60;
    private static final int CAST_STATUS = 64;
    private int command;
    private int variant;
    private boolean pickedVariant;
    private int form;
    private int targetX;
    private int targetY;
    private int targetZ;
    private UUID markedTarget;
    private int feeds;
    private long fedUntil;
    private long nextOrder;
    private long nextTaint;
    private long nextMischief;
    private long mischiefEndsAt;
    private long showCastUntil;

    public OccultImp(World world) {
        super(world);
        isImmuneToFire = true;
        setSize(0.6F, 0.8F);
        stepHeight = 1.5F;
        getNavigator().setBreakDoors(true);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, aiSit);
        tasks.addTask(2, new EntityAIAvoidEntity(this, EntityPlayer.class, 8.0F, 1.0, 1.3) {
            @Override
            public boolean shouldExecute() {
                return !isTamed() && super.shouldExecute();
            }
        });
        tasks.addTask(3, new EntityAIArrowAttack(this, 1.0, 20, 15.0F));
        tasks.addTask(4, new EntityAIFollowOwner(this, 1.0, 7.0F, 2.0F) {
            @Override
            public boolean shouldExecute() {
                return command == FREE && super.shouldExecute();
            }

            @Override
            public boolean continueExecuting() {
                return command == FREE && super.continueExecuting();
            }
        });
        tasks.addTask(6, new EntityAIWander(this, 1.0) {
            @Override
            public boolean shouldExecute() {
                return command == FREE && super.shouldExecute();
            }
        });
        tasks.addTask(7, new EntityAIWatchClosest(this, EntityLivingBase.class, 7.0F));
        tasks.addTask(8, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false) {
            @Override
            public boolean shouldExecute() {
                return command == FREE && !isSitting() && super.shouldExecute();
            }
        });
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, false) {
            @Override
            public boolean shouldExecute() {
                return !isTamed() && super.shouldExecute();
            }

            @Override
            public boolean continueExecuting() {
                return !isTamed() && super.continueExecuting();
            }
        });
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30.0);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40.0);
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    @Override
    public int getTotalArmorValue() {
        return 7;
    }

    @Override
    protected boolean canDespawn() {
        return !isTamed();
    }

    @Override
    public boolean getCanSpawnHere() {
        return worldObj.provider instanceof WorldProviderHell && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
                && worldObj.checkNoEntityCollision(boundingBox)
                && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox);
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        return type == EnumCreatureType.monster && (!forSpawnCount || !isTamed());
    }

    @Override
    public OccultImp createChild(EntityAgeable mate) {
        return new OccultImp(worldObj);
    }

    @Override
    public boolean interact(EntityPlayer player) {
        boolean owner = isTamed() && player.getUniqueID().toString().equals(func_152113_b());
        ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() == Items.milk_bucket && (owner || !isTamed())) {
            if (!worldObj.isRemote) {
                feed(player);
            }
            return true;
        }
        if (!owner) {
            return super.interact(player);
        }
        if (worldObj.isRemote) {
            return held == null || held.getItem() instanceof OccultTaglock || WaystoneParchment.isBound(held);
        }
        if (held == null) {
            boolean sit = player.isSneaking();
            recall();
            setSitting(sit);
            aiSit.setSitting(sit);
            CultStatue.tell(player, sit ? "imp.stay" : "imp.follow");
            return true;
        }
        if (!(held.getItem() instanceof OccultTaglock) && !WaystoneParchment.isBound(held)) {
            return super.interact(player);
        }
        if (worldObj.getTotalWorldTime() >= fedUntil) {
            CultStatue.tell(player, "imp.hungry");
            return true;
        }
        if (held.getItem() instanceof OccultTaglock) {
            UUID target = OccultTaglock.targetId(held);
            EntityLivingBase victim = OccultTaglock.resolve(worldObj, target);
            if (victim == null || victim == this || victim == player || !canHarm(victim, player)
                    || getDistanceSqToEntity(victim) > 1024.0) {
                CultStatue.tell(player, "imp.target_unavailable");
                return true;
            }
            recall();
            markedTarget = target;
            command = HUNT;
            nextOrder = 0;
        } else {
            NBTTagCompound tag = held.getTagCompound();
            int x = tag.getInteger("PosX");
            int y = tag.getInteger("PosY") + 1;
            int z = tag.getInteger("PosZ");
            if (tag.getInteger("PosD") != dimension || !worldObj.blockExists(x, y, z)
                    || !worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")
                    || getDistanceSq(x + 0.5, y, z + 0.5) > 1024.0) {
                CultStatue.tell(player, "imp.target_unavailable");
                return true;
            }
            recall();
            targetX = x;
            targetY = y;
            targetZ = z;
            command = BURN;
            nextOrder = 0;
        }
        CultStatue.consume(player, held, 1);
        CultStatue.tell(player, command == HUNT ? "imp.hunt" : "imp.burn");
        return true;
    }

    private void feed(EntityPlayer player) {
        long now = worldObj.getTotalWorldTime();
        if (!player.capabilities.isCreativeMode) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(Items.bucket));
        }
        heal(4.0F);
        playSound("random.burp", 1.0F, 1.0F);
        if (isTamed()) {
            fedUntil = Math.max(now, fedUntil) + 24000;
            return;
        }
        if (now >= fedUntil) {
            feeds = 0;
        }
        fedUntil = now + 400;
        if (++feeds < 3) {
            return;
        }
        func_152115_b(player.getUniqueID().toString());
        setTamed(true);
        fedUntil = now + 1200;
        nextTaint = now + 3600;
        nextMischief = now + 6000;
        setAttackTarget(null);
        setRevengeTarget(null);
        getNavigator().clearPathEntity();
        playSound("random.levelup", 1.0F, 1.0F);
    }

    void recall() {
        command = FREE;
        markedTarget = null;
        setAttackTarget(null);
        setRevengeTarget(null);
        getNavigator().clearPathEntity();
        aiSit.setSitting(false);
        setSitting(false);
    }

    @Override
    public void onLivingUpdate() {
        if (!worldObj.isRemote) {
            long now = worldObj.getTotalWorldTime();
            if (!pickedVariant) {
                pickedVariant = true;
                variant = 1 + rand.nextInt(3);
            }
            if (command != FREE && now >= nextOrder) {
                // Navigation and bounded target resolution are only needed during an active assignment.
                nextOrder = now + 20 + (getEntityId() & 3);
                updateOrder(now);
            }
            if (isTamed() && (now >= nextTaint || now >= nextMischief || mischiefEndsAt != 0 && now >= mischiefEndsAt)) {
                updateMischief(now);
            }
            int newForm = isSitting() || isTamed() && command == FREE && getAttackTarget() == null ? variant : 0;
            if (newForm != form) {
                form = newForm;
                worldObj.setEntityState(this, (byte) (FIRST_SHAPE_STATUS + form));
                playSound("random.pop", 1.0F, 0.8F);
            }
        }
        super.onLivingUpdate();
    }

    private void updateOrder(long now) {
        EntityPlayer owner = (EntityPlayer) getOwner();
        if (now >= fedUntil || owner == null || !owner.isEntityAlive()) {
            recall();
            return;
        }
        if (command == HUNT) {
            EntityLivingBase target = OccultTaglock.resolve(worldObj, markedTarget);
            if (target == null || !canHarm(target, owner)) {
                recall();
            } else if (getDistanceSqToEntity(target) <= 225) {
                if (getAttackTarget() != target) {
                    setAttackTarget(target);
                }
            } else {
                if (getAttackTarget() != null) {
                    setAttackTarget(null);
                }
                navigateToward(target.posX, target.posY, target.posZ);
            }
        } else if (!worldObj.blockExists(targetX, targetY, targetZ)) {
            recall();
        } else if (getDistanceSq(targetX + 0.5, targetY, targetZ + 0.5) > 100) {
            navigateToward(targetX + 0.5, targetY, targetZ + 0.5);
        } else {
            igniteNear(targetX, targetY, targetZ);
        }
    }

    private void navigateToward(double x, double y, double z) {
        if (getDistanceSq(x, y, z) > 1024) {
            return;
        }
        int bx = MathHelper.floor_double(posX);
        int bz = MathHelper.floor_double(posZ);
        // Vanilla's path finder reads a cube around the imp.
        if (worldObj.checkChunksExist(bx - 48, 0, bz - 48, bx + 48, 0, bz + 48)) {
            getNavigator().tryMoveToXYZ(x, y, z, 1.0);
        }
    }

    private void updateMischief(long now) {
        EntityPlayer owner = (EntityPlayer) getOwner();
        if (now >= nextTaint) {
            nextTaint = now + 3600;
            if (owner != null && getDistanceSqToEntity(owner) <= 25) {
                OccultWhispersPlayerData.get(owner).changeSoulTaint(owner, rand.nextInt(4));
            }
        }
        if (mischiefEndsAt != 0 && now >= mischiefEndsAt) {
            mischiefEndsAt = 0;
            if (getAttackTarget() == owner) {
                setAttackTarget(null);
            }
        }
        if (now >= nextMischief) {
            nextMischief = now + 6200;
            if (owner != null && command == FREE && !isSitting() && getDistanceSqToEntity(owner) <= 100) {
                setAttackTarget(owner);
                mischiefEndsAt = now + 200;
            }
        }
    }

    private static boolean canHarm(EntityLivingBase target, EntityPlayer owner) {
        return !(target instanceof EntityPlayer) || MinecraftServer.getServer().isPVPEnabled()
                && owner.canAttackPlayer((EntityPlayer) target);
    }

    @Override
    public void attackEntityWithRangedAttack(EntityLivingBase target, float strength) {
        if (worldObj.isRemote || isSitting()) {
            return;
        }
        EntityPlayer owner = (EntityPlayer) getOwner();
        if (owner != null && owner != target && !canHarm(target, owner)) {
            return;
        }
        igniteNear(MathHelper.floor_double(target.posX), MathHelper.floor_double(target.boundingBox.minY),
                MathHelper.floor_double(target.posZ));
    }

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        return entity.attackEntityFrom(DamageSource.causeMobDamage(this), 3.0F);
    }

    private void igniteNear(int x, int y, int z) {
        if (!worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
            return;
        }
        boolean lit = false;
        int top = worldObj.getActualHeight() - 2;
        for (int i = 0; i < 3; i++) {
            int bx = x + rand.nextInt(7) - 3;
            int by = MathHelper.clamp_int(y + rand.nextInt(5) - 2, 1, top);
            int bz = z + rand.nextInt(7) - 3;
            if (worldObj.checkChunksExist(bx - 1, by - 1, bz - 1, bx + 1, by + 1, bz + 1)
                    && worldObj.getBlock(bx, by, bz) == Blocks.air && Blocks.fire.canPlaceBlockAt(worldObj, bx, by, bz)
                    && worldObj.setBlock(bx, by, bz, Blocks.fire, 0, 3)) {
                lit = true;
            }
        }
        if (lit) {
            worldObj.setEntityState(this, (byte) CAST_STATUS);
            playSound("fire.ignite", 1.0F, 1.0F);
        }
    }

    public int form() {
        return form;
    }

    public boolean casting() {
        return worldObj.getTotalWorldTime() < showCastUntil;
    }

    @Override
    protected String getLivingSound() {
        switch (form) {
            case 1: return "riftflux:occultwhispers.frog.idle";
            case 2: return "mob.cat.meow";
            case 3: return null;
            default: return "riftflux:occultwhispers.imp.idle";
        }
    }

    @Override
    protected String getHurtSound() {
        switch (form) {
            case 1: return "riftflux:occultwhispers.frog.hurt";
            case 2: return "mob.cat.hitt";
            case 3: return "riftflux:occultwhispers.lizard.hurt";
            default: return "riftflux:occultwhispers.imp.hurt";
        }
    }

    @Override
    protected String getDeathSound() {
        return form == 0 ? "riftflux:occultwhispers.imp.death" : getHurtSound();
    }

    @Override
    public void handleHealthUpdate(byte status) {
        if (status >= FIRST_SHAPE_STATUS && status < CAST_STATUS) {
            form = status - FIRST_SHAPE_STATUS;
        } else if (status == CAST_STATUS) {
            showCastUntil = worldObj.getTotalWorldTime() + 30;
        } else {
            super.handleHealthUpdate(status);
        }
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeByte(form);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        form = MathHelper.clamp_int(buffer.readUnsignedByte(), 0, 3);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger("ImpVariant", variant);
        tag.setInteger("ImpCommand", command);
        tag.setInteger("ImpTargetX", targetX);
        tag.setInteger("ImpTargetY", targetY);
        tag.setInteger("ImpTargetZ", targetZ);
        tag.setInteger("ImpFeeds", feeds);
        tag.setLong("ImpFedUntil", fedUntil);
        tag.setLong("ImpNextTaint", nextTaint);
        tag.setLong("ImpNextMischief", nextMischief);
        if (markedTarget != null) {
            tag.setLong("ImpTargetMost", markedTarget.getMostSignificantBits());
            tag.setLong("ImpTargetLeast", markedTarget.getLeastSignificantBits());
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        variant = MathHelper.clamp_int(tag.getInteger("ImpVariant"), 0, 3);
        pickedVariant = variant != 0;
        command = MathHelper.clamp_int(tag.getInteger("ImpCommand"), FREE, BURN);
        targetX = tag.getInteger("ImpTargetX");
        targetY = tag.getInteger("ImpTargetY");
        targetZ = tag.getInteger("ImpTargetZ");
        feeds = MathHelper.clamp_int(tag.getInteger("ImpFeeds"), 0, 3);
        fedUntil = tag.getLong("ImpFedUntil");
        nextTaint = tag.getLong("ImpNextTaint");
        nextMischief = tag.getLong("ImpNextMischief");
        if (tag.hasKey("ImpTargetMost", 4) && tag.hasKey("ImpTargetLeast", 4)) {
            markedTarget = new UUID(tag.getLong("ImpTargetMost"), tag.getLong("ImpTargetLeast"));
        }
    }
}
