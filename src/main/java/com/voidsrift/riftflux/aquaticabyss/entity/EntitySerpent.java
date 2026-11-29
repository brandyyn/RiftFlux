package com.voidsrift.riftflux.aquaticabyss.entity;

import com.voidsrift.riftflux.aquaticabyss.AquaticAbyssConfig;
import com.voidsrift.riftflux.aquaticabyss.bone.Euler;
import com.voidsrift.riftflux.morecreeps.util.CreepsLootList;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.INpc;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * The sea serpent (1.1.1 {@code SerpentBase} + {@code SerpentA}). Circles its prey, then lunges; a lunge that
 * connects bites (and swallows mobs it would kill), and the tail slaps whatever it sweeps through. It only hunts
 * while hungry; every kill of a player, animal or villager takes one hunger point.
 *
 * <p>RiftFlux additions: feeding it the configured items can tame it. A tamed serpent never hunts or despawns, leaves
 * anything, and its owner can ride it (look to steer, jump to rise, sprint to dive). Tamed serpents are pets: they report
 * their owner through {@link IEntityOwnable}, so they join the RiftFlux pet roster. Size, health and drops are
 * configurable.</p>
 */
public class EntitySerpent extends EntityComplexCreature implements IMob, IEntityOwnable,
        com.voidsrift.riftflux.pets.ITamablePet, com.voidsrift.riftflux.pets.ISelfSteeringPet {
    public static final int[] PART_HEIGHT = {8, 14, 12, 10, 8, 6, 5, 4};
    public static final int[] PART_LENGTH = {18, 24, 24, 20, 14, 16, 18, 22};

    /** Server only: 1 while lunging. */
    private int attack;
    /** Server only: prey the serpent still wants; it hunts while above 0. */
    private int hunger;
    /** Server only: ticksExisted from which the serpent may lunge again (a deadline, not a per-tick countdown). */
    private int strikeReadyTick;
    /**
     * World tick at which a full serpent gets hungry again; 0 while it is hungry. A deadline drawn from the same
     * distribution as the original 1-in-3600 roll every tick, checked only when hunger is read.
     */
    private long hungryAgainTick;
    /** Average ticks before a full serpent gets hungry again (the original per-tick chance was 1 in 3600). */
    private static final double HUNGER_RETURN_MEAN_TICKS = 3600.0D;
    private boolean strikeStopped;
    private Vec3 oldVec;
    /** Owner's UUID once tamed; empty while wild. Synced to the client (pet knockdown reads it there too). */
    private String ownerId = "";
    private UUID ownerUuid;
    private boolean canonicalOwnerId;
    /** Ghost serpent: translucent, tinted {@link #ghostColor}. Rolled for natural spawns; synced. */
    private boolean ghost;
    private int ghostColor;

    public EntitySerpent(World world) {
        super(world, toFloats(PART_LENGTH));
        float size = AquaticAbyssConfig.serpentSize;
        setSize(1.1F * size, 1.1F * size);
        scale = size;
        hunger = rand.nextInt(16);
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new HuntTarget(this));
    }

    private static float[] toFloats(int[] values) {
        float[] out = new float[values.length];
        for (int i = 0; i < values.length; i++) {
            out[i] = values[i];
        }
        return out;
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(48.0D);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(AquaticAbyssConfig.serpentHealth);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3D);
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(12.0D);
    }

    /** Head reaches 18 px forward; the body chain 132 px back; fins make it about 30 px tall. */
    private static final float[] MODEL_EXTENT = {18.0F, 132.0F, 30.0F};

    @Override
    protected float[] getModelExtentPixels() {
        return MODEL_EXTENT;
    }

    @Override
    protected float getSizeScale() {
        return AquaticAbyssConfig.serpentSize;
    }

    public boolean isTamed() {
        return !ownerId.isEmpty();
    }

    @Override
    public boolean riftflux$isPetTamed() {
        return isTamed();
    }

    public boolean isGhost() {
        return ghost;
    }

    /** Ghost tint as RGB. */
    public int getGhostColor() {
        return ghostColor;
    }

    /** Out of water: tamed serpents follow TamedCanSuffocate, ghosts (tamed or wild) GhostCanSuffocate. */
    @Override
    protected boolean canDrownOnLand() {
        if (ghost) {
            return AquaticAbyssConfig.serpentGhostCanSuffocate;
        }
        return !isTamed() || AquaticAbyssConfig.serpentTamedCanSuffocate;
    }

    @Override
    public String func_152113_b() {
        return ownerId;
    }

    @Override
    public Entity getOwner() {
        return ownerUuid == null ? null : worldObj.func_152378_a(ownerUuid);
    }

    private boolean isOwner(Entity entity) {
        return entity instanceof EntityPlayer && canonicalOwnerId && ownerUuid.equals(entity.getUniqueID());
    }

    private void setOwnerId(String value) {
        if (ownerId.equals(value)) {
            return;
        }
        ownerId = value;
        ownerUuid = null;
        canonicalOwnerId = false;
        if (!value.isEmpty()) {
            try {
                ownerUuid = UUID.fromString(value);
                // Lookup accepted noncanonical UUIDs before, but riding required the exact UUID string.
                canonicalOwnerId = value.equals(ownerUuid.toString());
            } catch (IllegalArgumentException invalidOwner) {
                // Saved and synchronized owner IDs are external input; invalid IDs still resolve to no player.
            }
        }
    }

    @Override
    protected boolean canDespawn() {
        return !isTamed();
    }

    @Override
    public boolean isCreatureType(net.minecraft.entity.EnumCreatureType type, boolean forSpawnCount) {
        return super.isCreatureType(type, forSpawnCount) && !(forSpawnCount && isTamed());
    }

    @Override
    public boolean shouldDismountInWater(Entity rider) {
        return false;
    }

    @Override
    public boolean interactFromPart(EntityPlayer player) {
        if (worldObj.isRemote) {
            return true;
        }
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null) {
            if (isTamed() && isOwner(player) && riddenByEntity == null) {
                player.mountEntity(this);
                return true;
            }
            return false;
        }
        if (isTamed()) {
            return false;
        }
        CreepsLootList.Entry food = findTameFood(held);
        if (food == null) {
            return false;
        }
        if (!player.capabilities.isCreativeMode) {
            --held.stackSize;
            if (held.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
        }
        playSound("random.burp", 1.0F, 0.7F);
        if (rand.nextDouble() < AquaticAbyssConfig.chance(food)) {
            setOwnerId(player.getUniqueID().toString());
            markSyncDirty();
            hunger = 0;
            attack = 0;
            setAttackTarget(null);
            setRevengeTarget(null);
            worldObj.setEntityState(this, (byte)7);
        } else {
            worldObj.setEntityState(this, (byte)6);
        }
        return true;
    }

    private static CreepsLootList.Entry findTameFood(ItemStack stack) {
        List<CreepsLootList.Entry> entries = AquaticAbyssConfig.serpentTameItems.entries();
        for (int i = 0; i < entries.size(); i++) {
            CreepsLootList.Entry entry = entries.get(i);
            if (entry.item == stack.getItem() && entry.meta == stack.getItemDamage()) {
                return entry;
            }
        }
        return null;
    }

    /** 7: tamed (hearts), 6: fed but not tamed (smoke), like vanilla tameable mobs. */
    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        if (id != 6 && id != 7) {
            super.handleHealthUpdate(id);
            return;
        }
        EntityBodyPart head = partList[0];
        String particle = id == 7 ? "heart" : "smoke";
        for (int i = 0; i < 7; ++i) {
            worldObj.spawnParticle(particle,
                    head.posX + (rand.nextFloat() - 0.5D) * 2.0D * getBodyScale(),
                    head.posY + 0.5D + rand.nextFloat() * getBodyScale(),
                    head.posZ + (rand.nextFloat() - 0.5D) * 2.0D * getBodyScale(),
                    rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
        }
    }

    @Override
    protected boolean canBeSteeredBy(EntityPlayer rider) {
        return isOwner(rider);
    }

    @Override
    public double moveByRider(EntityPlayer rider) {
        // Look steers on the level; jump rises and sprint dives, also while not swimming forward.
        Vec3 look = rider.getLookVec();
        double horizontal = Math.sqrt(look.xCoord * look.xCoord + look.zCoord * look.zCoord);
        double speed = getMovementSpeed() * AquaticAbyssConfig.serpentRideSpeed;
        if (horizontal > 1.0E-4D) {
            getLookHelper().setLookPosition(posX + look.xCoord / horizontal * 8.0D, posY + riderVertical * 3.0D,
                    posZ + look.zCoord / horizontal * 8.0D, 10.0F, 85.0F);
        }
        if (riderVertical != 0 && isInWater()) {
            moveEntity(0.0D, riderVertical * speed * 0.5D, 0.0D);
        }
        return speed * Math.max(0.0F, rider.moveForward);
    }

    /**
     * Height of the model's back above the body chain: the first body segment is drawn 7 px above the chain line and
     * is 14 px tall, so its top is 14 px (0.875 block) up, before the serpent's size scale.
     */
    private static final double BACK_HEIGHT = 14.0D / 16.0D;

    /** The rider sits on the back of the first body segment behind the head. */
    @Override
    public void updateRiderPosition() {
        if (riddenByEntity != null) {
            EntityBodyPart seat = partList[1];
            riddenByEntity.setPosition(seat.posX, seat.posY + BACK_HEIGHT * getBodyScale() + riddenByEntity.getYOffset(), seat.posZ);
        }
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int lootingLevel) {
        List<CreepsLootList.Entry> entries = AquaticAbyssConfig.serpentDrops.entries();
        List<CreepsLootList.Entry> won = new ArrayList<CreepsLootList.Entry>();
        for (int i = 0; i < entries.size(); i++) {
            if (rand.nextDouble() < AquaticAbyssConfig.chance(entries.get(i))) {
                won.add(entries.get(i));
            }
        }
        if (!won.isEmpty()) {
            entityDropItem(won.get(rand.nextInt(won.size())).roll(rand), 0.0F);
        }
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
    }

    public double shouldStrikeRange() {
        return 32.0D;
    }

    @Override
    public double getStrikeRange() {
        return 6.0D;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!worldObj.isRemote) {
            EntityLivingBase target = getAttackTarget();
            if (isTamed() && target != null) {
                setAttackTarget(null);
                setRevengeTarget(null);
            }
        }
    }

    @Override
    public double moveByTarget(EntityLivingBase target) {
        double targetSpeed = getMovementSpeed() * 1.06D;
        double dSq = getDistanceSqToEntity(target);
        double range = shouldStrikeRange();
        double strikeRange = getStrikeRange();
        if (attack == 1) {
            if (dSq < strikeRange * strikeRange) {
                if (targetVec == null) {
                    targetVec = Vec3.createVectorHelper(target.posX - posX, target.posY - posY, target.posZ - posZ).normalize();
                }
                if (oldVec == null) {
                    oldVec = Vec3.createVectorHelper(posX, posY, posZ);
                }
                if (isInWater()) {
                    getLookHelper().setLookPositionWithEntity(target, 15.0F, 85.0F);
                    float scale = 9.0F;
                    targetSpeed *= 0.3F;
                    motionX += (targetVec.xCoord * targetSpeed * scale - motionX) * 0.6D;
                    motionY += (targetVec.yCoord * targetSpeed * scale - motionY) * 0.6D;
                    motionZ += (targetVec.zCoord * targetSpeed * scale - motionZ) * 0.6D;
                }
            } else if (!strikeStopped) {
                getLookHelper().setLookPositionWithEntity(target, 8.0F, 85.0F);
                targetVec = Vec3.createVectorHelper(target.posX - posX, target.posY - posY, target.posZ - posZ).normalize();
                oldVec = Vec3.createVectorHelper(posX, posY, posZ);
            }

            double dSq1 = getDistanceSq(oldVec.xCoord, oldVec.yCoord, oldVec.zCoord);
            if (dSq1 > strikeRange * strikeRange || !isInWater() && !onGround || strikeStopped) {
                attack = 0;
                strikeStopped = false;
                strikeReadyTick = ticksExisted + 60 + rand.nextInt(20);
                targetVec = null;
                oldVec = null;
            }
        } else if (targetVec != null) {
            getLookHelper().setLookPosition(targetVec.xCoord, targetVec.yCoord, targetVec.zCoord, 3.0F, 85.0F);
            if (isCollidedHorizontally && motionY < 0.2F) {
                motionY = 0.2F;
            }
            if (dSq > range * range) {
                moveTick = 0;
                targetVec = null;
            } else if (ticksExisted >= strikeReadyTick && dSq > strikeRange * strikeRange && rand.nextInt(70) == 0) {
                attack = 1;
                moveTick = 0;
                targetVec = null;
            }
        } else if (dSq > range * range) {
            getLookHelper().setLookPositionWithEntity(target, 10.0F, 85.0F);
        } else {
            targetSpeed = 0.0D;
            setRandomPathAround(target);
        }

        if (targetVec != null && targetVec.squareDistanceTo(posX, posY, posZ) < 9.0D || moveTick > 120) {
            moveTick = 0;
            setRandomPathAround(target);
        }
        return targetSpeed;
    }

    /**
     * A tamed serpent nobody rides follows its pet roster mode itself: it steers by target points, not the vanilla
     * navigator the roster uses for other pets, and has no AI task for the roster's sit task to block.
     */
    @Override
    protected void moveCreature() {
        if (isTamed() && riddenByEntity == null) {
            applyPetMode();
        }
        super.moveCreature();
    }

    private void applyPetMode() {
        com.voidsrift.riftflux.pets.PetRosterEntry entry = com.voidsrift.riftflux.pets.PetRosterService.getRuntimeEntry(this);
        com.voidsrift.riftflux.pets.PetBehaviorMode mode = petMode(entry);
        if (mode == com.voidsrift.riftflux.pets.PetBehaviorMode.SITTING) {
            targetVec = null;
            return;
        }
        // Path changes every half second at most, staggered across serpents.
        if ((ticksExisted + getEntityId()) % 10 != 0) {
            return;
        }
        if (mode == com.voidsrift.riftflux.pets.PetBehaviorMode.FOLLOWING) {
            Entity owner = followOwner(entry);
            // Heads back once the owner is beyond its roam radius, like every following pet.
            double followDistance = entry == null ? com.voidsrift.riftflux.ModConfig.petDefaultWanderRadius
                    : com.voidsrift.riftflux.pets.PetRosterService.getFollowStartDistance(entry);
            if (owner != null && getDistanceSqToEntity(owner) > followDistance * followDistance) {
                targetVec = Vec3.createVectorHelper(owner.posX, owner.posY, owner.posZ);
                moveTick = 0;
            }
        } else if (entry != null && !com.voidsrift.riftflux.pets.PetRosterService.isInsideWanderRadius(this, posX, posZ)) {
            targetVec = Vec3.createVectorHelper(entry.roamX + 0.5D, entry.roamY, entry.roamZ + 0.5D);
            moveTick = 0;
        }
    }

    /** Roster mode of a tamed serpent; Following before the roster has picked it up. */
    private static com.voidsrift.riftflux.pets.PetBehaviorMode petMode(com.voidsrift.riftflux.pets.PetRosterEntry entry) {
        return entry == null ? com.voidsrift.riftflux.pets.PetBehaviorMode.FOLLOWING : entry.mode;
    }

    /** The owner to follow, if in this dimension. Uses the roster's cached owner lookup when tracked. */
    private Entity followOwner(com.voidsrift.riftflux.pets.PetRosterEntry entry) {
        Entity owner = entry != null ? com.voidsrift.riftflux.pets.PetRosterService.getCachedOwner(this, entry) : getOwner();
        return owner != null && owner.dimension == dimension && !owner.isDead ? owner : null;
    }

    /**
     * On land: its target, or (tamed and following) its owner. Swimming paths need water, so a stranded serpent used to
     * stay put; it now crawls slowly toward them.
     */
    @Override
    protected Entity getLandGoal() {
        EntityLivingBase target = getAttackTarget();
        if (target != null) {
            return target;
        }
        if (isTamed() && riddenByEntity == null) {
            com.voidsrift.riftflux.pets.PetRosterEntry entry = com.voidsrift.riftflux.pets.PetRosterService.getRuntimeEntry(this);
            if (petMode(entry) == com.voidsrift.riftflux.pets.PetBehaviorMode.FOLLOWING) {
                return followOwner(entry);
            }
        }
        return null;
    }

    @Override
    public boolean findNewPath() {
        if (isTamed() && riddenByEntity == null && petMode(com.voidsrift.riftflux.pets.PetRosterService.getRuntimeEntry(this))
                == com.voidsrift.riftflux.pets.PetBehaviorMode.SITTING) {
            return false;
        }
        return rand.nextInt(40) == 0 || onLand() && rand.nextInt(4) == 0;
    }

    @Override
    public boolean setRandomPath() {
        double x = posX + (10.0D + rand.nextFloat() * 12.0D) * (rand.nextBoolean() ? 1 : -1);
        double y = posY + (rand.nextFloat() - 0.5D) * 12.0D;
        double z = posZ + (10.0D + rand.nextFloat() * 12.0D) * (rand.nextBoolean() ? 1 : -1);
        if (onLand()) {
            x = posX + (4.0D + rand.nextFloat() * 16.0D) * (rand.nextBoolean() ? 1 : -1);
            z = posZ + (4.0D + rand.nextFloat() * 16.0D) * (rand.nextBoolean() ? 1 : -1);
        }
        return trySetPath(x, y, z);
    }

    public boolean setRandomPathAround(EntityLivingBase living) {
        double x = living.posX + (4.0D + rand.nextFloat() * 5.0D) * (rand.nextBoolean() ? 1 : -1);
        double y = living.boundingBox.minY - 5.0D + (rand.nextFloat() - 0.5D) * 20.0D;
        double z = living.posZ + (4.0D + rand.nextFloat() * 5.0D) * (rand.nextBoolean() ? 1 : -1);
        if (onLand()) {
            x = posX + (4.0D + rand.nextFloat() * 16.0D) * (rand.nextBoolean() ? 1 : -1);
            z = posZ + (4.0D + rand.nextFloat() * 16.0D) * (rand.nextBoolean() ? 1 : -1);
        }
        if (isClearPathOrAbove(x, y, z)) {
            targetVec = Vec3.createVectorHelper(x, y, z);
            return true;
        }
        return false;
    }

    @Override
    public void collideWithEntity(EntityBodyPart part, Entity entity, boolean pushed) {
        if (isTamed()) {
            return;
        }
        EntityLivingBase target = getAttackTarget();
        float damage = (float)getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();

        // Tail slap: the last segment hits whatever it sweeps through while the serpent moves fast.
        if (part == partList[partList.length - 1] && dPosX * dPosX + dPosY * dPosY + dPosZ * dPosZ > 0.04000000000000001D) {
            entity.attackEntityFrom(DamageSource.causeMobDamage(this), damage * 0.6F);
            double x = entity.posX - posX;
            double y = entity.posY - posY;
            double z = entity.posZ - posZ;
            double d = MathHelper.sqrt_double(x * x + y * y + z * z);
            float scale = 0.12F * damage;
            entity.motionX = x / d * scale;
            entity.motionY = y / d * scale;
            entity.motionZ = z / d * scale;
            sendVelocity(entity);
        }

        double strikeRange = getStrikeRange();
        if (attack == 1 && target != null && getDistanceSqToEntity(target) < strikeRange * strikeRange) {
            if (!worldObj.isRemote && entity == target) {
                strikeStopped = true;
            }

            eatOrDamageEntity(part, entity, damage);
            double x = entity.posX - posX;
            double y = entity.posY - posY;
            double z = entity.posZ - posZ;
            double d = MathHelper.sqrt_double(x * x + y * y + z * z);
            Vec3 vec = Vec3.createVectorHelper(motionX, motionY, motionZ).normalize();
            float scale = 0.8F;
            entity.motionX = (x / d + vec.xCoord) * scale;
            entity.motionY = (y / d + vec.yCoord) * scale;
            entity.motionZ = (z / d + vec.zCoord) * scale;
            sendVelocity(entity);
        }
    }

    /** Players move themselves, so a knock-back on a player must be sent to that player's client. */
    private static void sendVelocity(Entity entity) {
        if (entity instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP)entity;
            player.playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(player));
        }
    }

    @Override
    public void onKillEntity(EntityLivingBase living) {
        boolean edible = living instanceof EntityPlayer || living instanceof IAnimals || living instanceof INpc;
        if (!worldObj.isRemote && hunger > 0 && edible) {
            if (--hunger <= 0) {
                scheduleHungerReturn();
            }
        }
    }

    @Override
    public void knockBack(Entity entity, float strength, double x, double z) {
        if (!isInWater()) {
            super.knockBack(entity, strength, x, z);
        }
    }

    private final Euler waveAngle = new Euler();
    private final double[] waveDirection = new double[3];

    @Override
    public void updatePitchRotations(float partialTick) {
        propagateTargetAngles(partialTick, true);
        Euler[] targetAngles = getTargetAngles();
        targetAngles[1].x = -(currentPitch - prevCurrentPitch) * 2.4F;
        float moveScale = Math.min(1.0F, prevLimbSwingAmount + (limbSwingAmount - prevLimbSwingAmount) * partialTick);
        float moveTick = limbSwing - limbSwingAmount * (1.0F - partialTick);

        for (int i = 0; i < boneList.length; ++i) {
            float breatheAnim = MathHelper.sin(0.1F * (ticksExisted + partialTick - i * 6.0F));
            float moveAnim = MathHelper.sin(0.2F * (moveTick - i * 2.0F)) * moveScale;
            Euler rotation = boneList[i].getRotation();
            rotation.x += breatheAnim * 1.1F;
            rotation.x += moveAnim * 6.0F;
            if (i == 0 && partialTick == 1.0F) {
                // The body wave also drives the serpent forward.
                // Reused angle and direction: this runs every tick.
                waveAngle.setAngles(currentPitch + 90.0F, rotationYaw, 0.0F);
                waveAngle.direction(waveDirection);
                double push = moveAnim * 0.03F;
                motionX += waveDirection[0] * push;
                motionY += waveDirection[1] * push;
                motionZ += waveDirection[2] * push;
            }
        }
    }

    @Override
    public void updateYawRotations(float partialTick) {
        propagateTargetAngles(partialTick, false);
        Euler[] targetAngles = getTargetAngles();
        targetAngles[1].y = -(currentYaw - prevCurrentYaw) * 2.5F;
        targetAngles[0].y = (currentYaw - prevCurrentYaw) * 1.5F;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setByte("hunger", (byte)hunger);
        tag.setLong("HungryAgainTick", hungryAgainTick);
        tag.setString("Owner", ownerId);
        tag.setBoolean("Ghost", ghost);
        tag.setInteger("GhostColor", ghostColor);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        hunger = tag.getByte("hunger");
        hungryAgainTick = tag.getLong("HungryAgainTick");
        setOwnerId(tag.getString("Owner"));
        ghost = tag.getBoolean("Ghost");
        ghostColor = tag.getInteger("GhostColor");
    }

    @Override
    protected void writeClientData(NBTTagCompound tag) {
        super.writeClientData(tag);
        tag.setString("Owner", ownerId);
        tag.setBoolean("Ghost", ghost);
        tag.setInteger("GhostColor", ghostColor);
    }

    @Override
    protected void readClientData(NBTTagCompound tag) {
        super.readClientData(tag);
        setOwnerId(tag.getString("Owner"));
        ghost = tag.getBoolean("Ghost");
        ghostColor = tag.getInteger("GhostColor");
    }

    @Override
    public boolean getCanSpawnHere() {
        if (!(rand.nextInt(12) == 0 && posY < 48.0D && super.getCanSpawnHere())) {
            return false;
        }
        // Only natural (and spawner) spawns ask this, so spawn eggs never make ghosts.
        if (rand.nextDouble() < AquaticAbyssConfig.serpentGhostChance) {
            ghost = true;
            ghostColor = AquaticAbyssConfig.pickGhostColor(rand);
        }
        return true;
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    /**
     * Whether this serpent hunts now: wild and hungry. A full serpent turns hungry again (14 to 21 prey) once its
     * scheduled tick has passed; evaluated here, when hunting is considered, instead of rolling every tick.
     */
    boolean wantsToHunt() {
        if (isTamed()) {
            return false;
        }
        if (hunger <= 0) {
            if (hungryAgainTick == 0L) {
                scheduleHungerReturn();
                return false;
            }
            if (worldObj.getTotalWorldTime() < hungryAgainTick) {
                return false;
            }
            hunger = 14 + rand.nextInt(8);
            hungryAgainTick = 0L;
        }
        return true;
    }

    /** Picks when a full serpent gets hungry again: geometric, like a 1-in-3600 chance each tick. */
    private void scheduleHungerReturn() {
        double ticks = Math.log(1.0D - rand.nextDouble()) / Math.log(1.0D - 1.0D / HUNGER_RETURN_MEAN_TICKS);
        hungryAgainTick = worldObj.getTotalWorldTime() + 1L + (long) ticks;
    }

    /**
     * Nearest-target search that only runs while the serpent wants to hunt. The plain task searched a 48-block area
     * every few ticks for every serpent, tamed or full ones included, and only then filtered by hunger.
     */
    private static final class HuntTarget extends EntityAINearestAttackableTarget {
        private final EntitySerpent serpent;

        HuntTarget(EntitySerpent serpent) {
            super(serpent, EntityLivingBase.class, 0, true, false, new TargetSelector(serpent));
            this.serpent = serpent;
        }

        @Override
        public boolean shouldExecute() {
            return serpent.wantsToHunt() && super.shouldExecute();
        }
    }

    private static final class TargetSelector implements IEntitySelector {
        private final EntitySerpent serpent;

        TargetSelector(EntitySerpent serpent) {
            this.serpent = serpent;
        }

        @Override
        public boolean isEntityApplicable(Entity entity) {
            return !(entity instanceof EntitySerpent) && serpent.wantsToHunt();
        }
    }
}
