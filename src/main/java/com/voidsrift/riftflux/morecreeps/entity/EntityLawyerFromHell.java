package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.CreepsPlayerData;
import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageSetLawyerFine;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.InventoryHelper;
import com.voidsrift.riftflux.morecreeps.world.JailManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * The Lawyer From Hell (1.2.5 {@code CREEPSEntityLawyerFromHell}). Fines live per player in {@link CreepsPlayerData};
 * every server-side change is mirrored to the fined player with {@link MessageSetLawyerFine}.
 *
 * <p>1.2.5 behaviour restored: lawyers chase any player with a fine and hop at them, suck money out of their
 * inventory (1 in 50 ticks when close), and above a $2500 fine arrest them ("BUSTED!", 1 in 10 ticks within 2.6
 * blocks, 1 in 25 within 5) into the built jail ({@link JailManager}). Hitting a lawyer adds $50 plus flying money and
 * paperwork; killing one may raise 3-6 undead lawyers around the killer, spawn a Bum or drop 10-49 money. Undead
 * lawyers (20 health, bone in hand) hunt every player.</p>
 */
public class EntityLawyerFromHell extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    /** 1.2.5 lawyerstate 5: the fine must exceed this before an arrest. */
    public static final int JAIL_FINE = 2500;

    private static final double CHASE_RANGE = 16.0D;

    private boolean undead;

    public EntityLawyerFromHell(World world) {
        super(world);

        creatureType = EnumCreatureType.monster;

        baseHealth = (float) rand.nextInt(40) + 40.0F;

        baseSpeed = 0.3D;

        baseAttackDamage = 1.0D;

        experienceValue = 6;

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setBoolean("Undead", undead);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        undead = tag.getBoolean("Undead");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));

        if (getUndead()) {
            targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        }
    }

    @Override
    protected void updateTexture() {
        if (getUndead()) {
            setTexture("textures/entity/lawyerfromhellundead.png");

            return;
        }

        setTexture("textures/entity/lawyerfromhell.png");
    }

    /** 1.2.5: living lawyers have 40-79 health, undead ones 20. */
    @Override
    protected float getBaseHealth() {
        return getUndead() ? 20.0F : super.getBaseHealth();
    }

    /** Adds to {@code player}'s fine on the server and mirrors the new total to that player's client. */
    private static void addFine(EntityPlayer player, int amount) {
        CreepsPlayerData data = CreepsPlayerData.get(player);

        data.addFine(amount);

        sendFine(player, data.getFine());
    }

    private static void sendFine(EntityPlayer player, int fine) {
        if (player instanceof EntityPlayerMP) {
            CreepsNetwork.CHANNEL.sendTo(new MessageSetLawyerFine(fine), (EntityPlayerMP) player);
        }
    }

    private static int getFine(EntityPlayer player) {
        return CreepsPlayerData.get(player).getFine();
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (worldObj.isRemote || isDead) {
            return;
        }

        EntityLivingBase target = getAttackTarget();

        if (!getUndead()) {
            // 1.2.5 targeted the (single) player while a fine was owed; here it is the closest visible player who owes one.
            if (target instanceof EntityPlayer && getFine((EntityPlayer) target) < 1) {
                setAttackTarget(null);
                setRevengeTarget(null);
                target = null;
            }
            if (target == null && ticksExisted % 10 == 0) {
                target = findFinedPlayer();
                if (target != null) {
                    setAttackTarget(target);
                }
            }
        }

        if (target != null && target.isEntityAlive() && canEntityBeSeen(target)) {
            chaseTick(target);
        }
    }

    private EntityPlayer findFinedPlayer() {
        EntityPlayer best = null;
        double bestDistance = CHASE_RANGE * CHASE_RANGE;
        @SuppressWarnings("unchecked")
        List<EntityPlayer> players = worldObj.playerEntities;
        for (EntityPlayer player : players) {
            if (player.capabilities.disableDamage || getFine(player) < 1) {
                continue;
            }
            double distance = getDistanceSqToEntity(player);
            if (distance < bestDistance && canEntityBeSeen(player)) {
                best = player;
                bestDistance = distance;
            }
        }
        return best;
    }

    /** 1.2.5 {@code attackEntity}: hop at the target, suck money when close and arrest heavily fined players. */
    private void chaseTick(EntityLivingBase target) {
        double dx = target.posX - posX;
        double dz = target.posZ - posZ;
        float horizontal = MathHelper.sqrt_double(dx * dx + dz * dz);

        if (onGround && horizontal > 0.0F) {
            double undeadMove = getUndead() ? 0.5D : 1.0D;
            motionX = (dx / horizontal * 0.5D * 0.4D + motionX * 0.2D) * undeadMove;
            motionZ = (dz / horizontal * 0.5D * 0.4D + motionZ * 0.2D) * undeadMove;
            motionY = 0.4D;
            return;
        }

        if (!(target instanceof EntityPlayer)) {
            return;
        }

        EntityPlayer player = (EntityPlayer) target;
        float distance = getDistanceToEntity(player);

        if (distance < 2.6F) {
            if (rand.nextInt(50) == 0) {
                suckMoney(player);
            }
            if (canArrest(player) && rand.nextInt(10) == 0) {
                arrest(player);
            }
        } else if (distance < 5.0F && canArrest(player) && rand.nextInt(25) == 0) {
            arrest(player);
        }
    }

    private boolean canArrest(EntityPlayer player) {
        return !getUndead() && MoreCreepsConfig.jailActive && getFine(player) > JAIL_FINE;
    }

    private void arrest(EntityPlayer player) {
        if (!JailManager.buildJail(player, worldObj, rand)) {
            return;
        }

        player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.lawyer.busted.line"));
        player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.lawyer.busted"));
        player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.lawyer.busted.line"));

        CreepsPlayerData.get(player).setFine(0);
        sendFine(player, 0);

        setAttackTarget(null);
        setRevengeTarget(null);
    }

    public boolean getUndead() {
        return undead;
    }

    public void setUndead(boolean b) {
        if (undead == b) {
            return;
        }

        undead = b;

        markSyncDirty();

        if (b) {
            setCurrentItemOrArmor(0, new ItemStack(Items.bone));
        } else {
            setCurrentItemOrArmor(0, null);
        }

        updateAttributes();

        if (!worldObj.isRemote) {
            initEntityAI();
        }
    }

    /** 1.2.5 let undead lawyers climb out of the ground they spawn in without suffocating. */
    @Override
    public boolean isEntityInsideOpaqueBlock() {
        if (getUndead() && !isNotColliding()) {
            return false;
        }

        return super.isEntityInsideOpaqueBlock();
    }

    /** 1.12.2 {@code EntityLiving.isNotColliding}. */
    private boolean isNotColliding() {
        return worldObj.checkNoEntityCollision(boundingBox)
                && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty()
                && !worldObj.isAnyLiquid(boundingBox);
    }

    @Override
    protected String getLivingSound() {
        if (getUndead()) {
            return CreepsSounds.undeadLawyerSound;
        }

        return CreepsSounds.lawyerSound;
    }

    @Override
    protected String getHurtSound() {
        if (getUndead()) {
            return CreepsSounds.undeadLawyerHurtSound;
        }

        return CreepsSounds.lawyerHurtSound;
    }

    @Override
    protected String getDeathSound() {
        if (getUndead()) {
            return CreepsSounds.undeadLawyerDeathSound;
        }

        return CreepsSounds.lawyerDeathSound;
    }

    /** 1.2.5: surface spawns in bright light (above 10) under open sky, never on player-made blocks. */
    @Override
    public boolean getCanSpawnHere() {
        return Hostiles2Util.canSpawnOnSurface(this, 10);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 8;
    }

    @Override
    protected double getMoveSpeed() {
        if (getUndead()) {
            return 0.24D;
        }

        return super.getMoveSpeed();
    }

    @Override
    protected double getAttackDamage() {
        if (getUndead()) {
            return 2.0D;
        }

        return super.getAttackDamage();
    }

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (entity instanceof EntityPlayer && !getUndead() && getFine((EntityPlayer) entity) < 1) {
            setAttackTarget(null);
            setRevengeTarget(null);
            return false;
        }

        return super.attackEntityAsMob(entity);
    }

    @Override
    public boolean attackEntityFrom(DamageSource damageSource, float amt) {
        if (worldObj.isRemote || getUndead()) {
            return super.attackEntityFrom(damageSource, amt);
        }

        if (!super.attackEntityFrom(damageSource, amt)) {
            return false;
        }

        Entity entity = damageSource.getEntity();
        EntityPlayer finedPlayer = null;
        int addedFine = 0;

        if (entity instanceof EntityPlayer) {
            finedPlayer = (EntityPlayer) entity;
            addedFine = 50;

            if (rand.nextInt(5) == 0) {
                for (int i = 0; i < rand.nextInt(20) + 5; i++) {
                    addedFine += 25;
                    playSound(CreepsSounds.lawyerMoneyHitSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
                    dropItem(CreepsItems.money, 1);
                }
            }

            if (rand.nextInt(5) == 0) {
                for (int i = 0; i < rand.nextInt(3) + 1; i++) {
                    addedFine += 10;
                    playSound(CreepsSounds.lawyerMoneyHitSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
                    dropItem(Items.paper, 1);
                }
            }
        } else if (entity instanceof EntityCreepBaseOwnable && ((EntityCreepBaseOwnable) entity).isTamed()) {
            // 1.2.5 fined the player when a tamed pet (Hotdog, Guinea Pig, Pony, loyal Army Guy) bit a lawyer.
            finedPlayer = ((EntityCreepBaseOwnable) entity).getOwnerPlayer();
            addedFine = 50;
        }

        if (finedPlayer != null) {
            addFine(finedPlayer, addedFine);
        }

        if (entity instanceof EntityLivingBase && entity != this) {
            setRevengeTarget((EntityLivingBase) entity);
            setAttackTarget((EntityLivingBase) entity);
        }

        return true;
    }

    /** 1.2.5 {@code suckMoney}: takes a random part of the player's cash (satchels and rucksack included). */
    private void suckMoney(EntityPlayer player) {
        int cash = InventoryHelper.getItemCount(player.inventory, CreepsItems.money);
        if (cash <= 0) {
            return;
        }

        boolean isUndead = getUndead();
        if (!isUndead) {
            playSound(CreepsSounds.lawyerSuckSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
        }

        InventoryHelper.takeItem(player.inventory, CreepsItems.money, rand.nextInt(cash) + 1);

        if (!isUndead) {
            playSound(CreepsSounds.lawyerTakeSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsLawyerFromHell");

        props.setBoolean("Undead", undead);

        compound.setTag("MoreCreepsLawyerFromHell", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        NBTTagCompound props = compound.getCompoundTag("MoreCreepsLawyerFromHell");

        // Set before the base read so its updateAttributes applies the undead stats and texture; going
        // through setUndead afterwards would reset the loaded health to max. The bone comes back with the
        // vanilla equipment NBT.
        if (props.hasKey("Undead")) {
            undead = props.getBoolean("Undead");
        }

        super.readEntityFromNBT(compound);

        if (!worldObj.isRemote) {
            initEntityAI();
        }
    }

    @Override
    public void onDeath(DamageSource cause) {
        if (!worldObj.isRemote && !dead && !getUndead()) {
            Entity entity = cause.getEntity();
            EntityPlayer player = resolvePlayer(entity);

            if (rand.nextInt(3) == 0 && player != null) {
                for (int i = 0; i < rand.nextInt(4) + 3; i++) {
                    EntityLawyerFromHell lawyer = new EntityLawyerFromHell(worldObj);

                    // 1.2.5 subtracted 1.5 from the eye-level client player Y (ending just above the feet).
                    lawyer.setLocationAndAngles(player.posX + (double) (rand.nextInt(4) - rand.nextInt(4)), player.boundingBox.minY, player.posZ + (double) (rand.nextInt(4) - rand.nextInt(4)), rotationYaw, 0.0F);
                    lawyer.setUndead(true);
                    lawyer.determineBaseTexture();
                    lawyer.setInitialHealth();
                    worldObj.spawnEntityInWorld(lawyer);
                    Hostiles2Util.smokeBurst(lawyer);
                }
            } else if (rand.nextInt(5) == 0 && entity != null) {
                playSound(CreepsSounds.lawyerBumSound, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);

                EntityBum bum = new EntityBum(worldObj);

                // 1.12.2 spawned the bum without a position, at the world origin.
                bum.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0.0F);
                bum.determineBaseTexture();
                bum.setInitialHealth();
                worldObj.spawnEntityInWorld(bum);
            } else if (rand.nextInt(10) == 0) {
                for (int i = 0; i < rand.nextInt(40) + 10; i++) {
                    dropItem(CreepsItems.money, 1);
                }
            }
        }

        if (!worldObj.isRemote && !dead) {
            Hostiles2Util.smokeBurst(this);
        }

        super.onDeath(cause);
    }

    /**
     * The player the undead lawyers rise around: the killer, or the owner of the killing pet when within 6 blocks of
     * it (1.2.5 required the killer to be within 6 blocks of the single player).
     */
    private EntityPlayer resolvePlayer(Entity killer) {
        if (killer instanceof EntityPlayer) {
            return (EntityPlayer) killer;
        }
        if (killer instanceof EntityCreepBaseOwnable && ((EntityCreepBaseOwnable) killer).isTamed()) {
            EntityPlayer owner = ((EntityCreepBaseOwnable) killer).getOwnerPlayer();
            if (owner != null && owner.worldObj == worldObj && killer.getDistanceToEntity(owner) < 6.0F) {
                return owner;
            }
        }
        return null;
    }

    @Override
    public float maxShrink() {
        return 0.5F;
    }

    @Override
    public float getRayAmount() {
        return 0.2F;
    }

    @Override
    public void onShrink(EntityShrink source) {
        EntityLivingBase raythrower = source.getThrower();

        if (!worldObj.isRemote && raythrower instanceof EntityPlayer) {
            addFine((EntityPlayer) raythrower, 50);
        }
    }

    @Override
    public float maxGrowth() {
        return 5.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
        EntityLivingBase raythrower = source.getThrower();

        if (!worldObj.isRemote && raythrower instanceof EntityPlayer) {
            addFine((EntityPlayer) raythrower, 50);
        }
    }
}
