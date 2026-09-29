package com.voidsrift.riftflux.aquaticabyss.entity;

import com.voidsrift.riftflux.aquaticabyss.AquaticAbyssConfig;
import com.voidsrift.riftflux.aquaticabyss.bone.Euler;
import com.voidsrift.riftflux.morecreeps.util.CreepsLootList;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.ItemStack;
import java.util.ArrayList;
import java.util.List;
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
public class EntitySerpent extends EntityComplexCreature implements IMob, IEntityOwnable {
    public static final int[] PART_HEIGHT = {8, 14, 12, 10, 8, 6, 5, 4};
    public static final int[] PART_LENGTH = {18, 24, 24, 20, 14, 16, 18, 22};

    /** Server only: 1 while lunging. */
    private int attack;
    /** Server only: prey the serpent still wants; it hunts while above 0. */
    private int hunger;
    private int lastStrikeTick;
    private boolean strikeStopped;
    private Vec3 oldVec;
    /** Owner's UUID once tamed; empty while wild. Server only. */
    private String ownerId = "";

    public EntitySerpent(World world) {
        super(world, toFloats(PART_LENGTH));
        float size = AquaticAbyssConfig.serpentSize;
        setSize(1.1F * size, 1.1F * size);
        scale = size;
        hunger = rand.nextInt(16);
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLivingBase.class, 0, true, false, new TargetSelector(this)));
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
    public String func_152113_b() {
        return ownerId;
    }

    @Override
    public Entity getOwner() {
        if (ownerId.isEmpty()) {
            return null;
        }
        try {
            return worldObj.func_152378_a(java.util.UUID.fromString(ownerId));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private boolean isOwner(Entity entity) {
        return entity instanceof EntityPlayer && ownerId.equals(entity.getUniqueID().toString());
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
            ownerId = player.getUniqueID().toString();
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
            if (hunger <= 0 && rand.nextInt(3600) == 0) {
                hunger = 14 + rand.nextInt(8);
            }
            lastStrikeTick = Math.max(0, lastStrikeTick - 1);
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
                lastStrikeTick = 60 + rand.nextInt(20);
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
            } else if (lastStrikeTick <= 0 && dSq > strikeRange * strikeRange && rand.nextInt(70) == 0) {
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

    @Override
    public boolean findNewPath() {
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
            --hunger;
        }
    }

    @Override
    public void knockBack(Entity entity, float strength, double x, double z) {
        if (!isInWater()) {
            super.knockBack(entity, strength, x, z);
        }
    }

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
                Vec3 vec = new Euler(currentPitch + 90.0F, rotationYaw, 0.0F).rotateVector(moveAnim * 0.03F);
                motionX += vec.xCoord;
                motionY += vec.yCoord;
                motionZ += vec.zCoord;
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
        tag.setString("Owner", ownerId);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        hunger = tag.getByte("hunger");
        ownerId = tag.getString("Owner");
    }

    @Override
    public boolean getCanSpawnHere() {
        return rand.nextInt(12) == 0 && posY < 48.0D && super.getCanSpawnHere();
    }

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    private static final class TargetSelector implements IEntitySelector {
        private final EntitySerpent serpent;

        TargetSelector(EntitySerpent serpent) {
            this.serpent = serpent;
        }

        @Override
        public boolean isEntityApplicable(Entity entity) {
            return !(entity instanceof EntitySerpent) && serpent.hunger > 0 && !serpent.isTamed();
        }
    }
}
