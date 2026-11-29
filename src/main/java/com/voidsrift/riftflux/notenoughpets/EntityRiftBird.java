package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.pets.ISelfSteeringPet;
import com.voidsrift.riftflux.pets.PetBehaviorMode;
import com.voidsrift.riftflux.pets.PetKnockdown;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import com.voidsrift.riftflux.util.ConfigItemRules;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Parrot-shaped tameable bird (parrots and crows). Birds steer their own flight instead of using the ground navigator,
 * so they are roster {@link ISelfSteeringPet}s: follow and wander are applied here from the roster entry, sitting by
 * the vanilla sit task the roster drives. The texture variant never changes after spawning and is sent once in the
 * spawn data.
 */
public abstract class EntityRiftBird extends EntityTameable implements IEntityAdditionalSpawnData, ISelfSteeringPet {
    public static final String NBT_VARIANT = "Variant";
    /** Fixed follow distances used when the pet roster is disabled (the roster supplies its own otherwise). */
    private static final double NO_ROSTER_FOLLOW_DISTANCE = 6.0D;
    private static final double NO_ROSTER_TELEPORT_DISTANCE = 12.0D;
    private static final double WILD_WANDER_RADIUS = 10.0D;
    /** Ticks after hopping off a shoulder (or spawning) before a bird may perch again, as in 1.12. */
    private static final int PERCH_COOLDOWN = 100;

    private int variant;
    private boolean flying;
    private boolean hasFlightTarget;
    /** Walking around an obstacle with the ground pathfinder on the way to the flight target. */
    private boolean groundRoute;
    private double targetX;
    private double targetY;
    private double targetZ;
    private int perchCooldown = PERCH_COOLDOWN;
    private float flownSinceSound;

    // Client animation state (1.12 parrot flapping).
    public float flap;
    public float flapSpeed;
    public float oFlapSpeed;
    public float oFlap;
    private float flapping = 1.0F;
    /** Client only: dancing to a jukebox (set from RenderGlobal.playRecord). */
    private boolean partying;
    private int partyX;
    private int partyY;
    private int partyZ;

    protected EntityRiftBird(World world) {
        super(world);
        setSize(0.5F, 0.9F);
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, aiSit);
        tasks.addTask(2, new EntityAIMate(this, 0.8D));
        tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(4, new EntityAILookIdle(this));
    }

    /** Shoulder/sync kind: 1 parrot, 2 crow. */
    public abstract int birdKind();

    protected abstract ConfigItemRules tamingItems();

    protected abstract ConfigItemRules healingItems();

    protected abstract float defaultHealAmount();

    protected abstract int randomVariant();

    protected abstract String idleSound();

    protected abstract EntityRiftBird createBird(World world);

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(6.0D);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2D);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    public int getVariant() {
        return variant;
    }

    public void setVariant(int variant) {
        this.variant = variant;
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        variant = randomVariant();
        return super.onSpawnWithEgg(data);
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeByte(variant);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        variant = buffer.readUnsignedByte();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setInteger(NBT_VARIANT, variant);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        variant = tag.getInteger(NBT_VARIANT);
    }

    @Override
    public float getEyeHeight() {
        return height * 0.6F;
    }

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        Block below = worldObj.getBlock(x, y - 1, z);
        boolean perch = below instanceof BlockLeaves || below instanceof BlockLog || below == Blocks.grass
                || below == Blocks.snow || below == Blocks.dirt;
        return perch && worldObj.getFullBlockLightValue(x, y, z) > 8
                && worldObj.checkNoEntityCollision(boundingBox)
                && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty()
                && !worldObj.isAnyLiquid(boundingBox);
    }

    public boolean isFlying() {
        return !onGround;
    }

    // ------------------------------------------------------------------ movement

    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (perchCooldown > 0) perchCooldown--;
        if ((ticksExisted + getEntityId()) % 10 == 0) updateRoute();
        if (ridingEntity != null || PetKnockdown.isKnockedDown(this)) {
            stopFlying();
            return;
        }
        if (isSitting()) {
            stopFlying();
            return;
        }
        if (isTamed()) {
            if (steerTamed()) return;
        } else if (getAITarget() != null && hurtTime > 0) {
            // A wild bird that was hit flies away from its attacker.
            EntityLivingBase attacker = getAITarget();
            double dx = posX - attacker.posX;
            double dz = posZ - attacker.posZ;
            double len = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
            flyTo(posX + dx / len * 8.0D, posY + 3.0D, posZ + dz / len * 8.0D);
            return;
        }
        wander(null);
    }

    /** Follow or roam for a tamed bird; true when handled (the caller skips plain wandering). */
    private boolean steerTamed() {
        PetRosterEntry entry = ModConfig.enablePetRosterSystem ? PetRosterService.getOrLoadRuntimeEntry(this) : null;
        if (entry != null && entry.mode == PetBehaviorMode.WANDERING) {
            wander(entry);
            return true;
        }
        if (entry != null && entry.mode != PetBehaviorMode.FOLLOWING) {
            return false;
        }
        EntityPlayer owner = entry != null ? PetRosterService.getCachedOwner(this, entry)
                : getOwner() instanceof EntityPlayer ? (EntityPlayer) getOwner() : null;
        if (owner == null || owner.worldObj != worldObj) {
            return false;
        }
        double follow = entry != null ? PetRosterService.getFollowStartDistance(entry) : NO_ROSTER_FOLLOW_DISTANCE;
        double teleport = entry != null
                ? Math.max(follow + 4.0D, PetRosterService.getFollowingTeleportDistance(this, NO_ROSTER_TELEPORT_DISTANCE))
                : NO_ROSTER_TELEPORT_DISTANCE;
        double distanceSq = getDistanceSqToEntity(owner);
        if (distanceSq > teleport * teleport && !owner.capabilities.isFlying) {
            teleportTo(owner);
        } else if (distanceSq > follow * follow) {
            // Re-aim at the owner twice a second rather than every tick.
            if (!hasFlightTarget || (ticksExisted + getEntityId()) % 10 == 0) {
                flyTo(owner.posX, owner.posY + 1.2D, owner.posZ);
            }
        } else if (hasFlightTarget && distanceSq < 4.0D) {
            hasFlightTarget = false;
        }
        if (ModConfig.nepShoulderPerching && perchCooldown <= 0 && !owner.capabilities.isFlying
                && !owner.isInWater() && owner.ridingEntity == null && owner.onGround
                && getActivePotionEffects().isEmpty() && !getLeashed()
                && boundingBox.intersectsWith(owner.boundingBox)) {
            ShoulderBirds.perch(this, owner);
        }
        return true;
    }

    private void wander(PetRosterEntry entry) {
        if (hasFlightTarget) return;
        // Idle birds pick a new spot every few seconds; grounded birds rest longer than flying ones.
        if (rand.nextInt(flying ? 40 : 160) != 0) return;
        double centreX = posX;
        double centreZ = posZ;
        double radius = WILD_WANDER_RADIUS;
        if (entry != null && entry.roamDimension == dimension) {
            centreX = entry.roamX + 0.5D;
            centreZ = entry.roamZ + 0.5D;
            radius = Math.max(2.0D, entry.wanderRadius);
        }
        double angle = rand.nextDouble() * Math.PI * 2.0D;
        double distance = rand.nextDouble() * radius;
        int x = MathHelper.floor_double(centreX + Math.cos(angle) * distance);
        int z = MathHelper.floor_double(centreZ + Math.sin(angle) * distance);
        // Never touch unloaded chunks: wandering is not worth loading terrain.
        if (!worldObj.blockExists(x, 64, z)) return;
        int y = worldObj.getHeightValue(x, z);
        if (y <= 0 || Math.abs(y - posY) > 24.0D) return;
        flyTo(x + 0.5D, y + 0.1D, z + 0.5D);
    }

    private void flyTo(double x, double y, double z) {
        targetX = x;
        targetY = y;
        targetZ = z;
        hasFlightTarget = true;
        // Walking around an obstacle: keep walking; updateRoute takes off again once the way is open.
        if (groundRoute) return;
        if (!flying) {
            flying = true;
            motionY = Math.max(motionY, 0.3D);
            getNavigator().clearPathEntity();
        }
    }

    private void stopFlying() {
        hasFlightTarget = false;
        flying = false;
        groundRoute = false;
    }

    /**
     * Twice a second: when something solid blocks the straight line to the flight target (an overhang, a cave mouth,
     * a roof), walk there with the ground pathfinder instead, or climb when there is open air above; take off again
     * once the line is clear or the walk ends.
     */
    private void updateRoute() {
        if (groundRoute) {
            if (getNavigator().noPath() || clearLine(targetX, targetY, targetZ)) {
                groundRoute = false;
                getNavigator().clearPathEntity();
                if (hasFlightTarget) {
                    flying = true;
                    motionY = Math.max(motionY, 0.3D);
                }
            }
            return;
        }
        if (!flying || !hasFlightTarget || clearLine(targetX, targetY, targetZ)) return;
        if (getNavigator().tryMoveToXYZ(targetX, targetY, targetZ, 1.5D)) {
            groundRoute = true;
            flying = false;
        } else if (worldObj.isAirBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY) + 2,
                MathHelper.floor_double(posZ))) {
            motionY = Math.max(motionY, 0.35D);
        }
    }

    private boolean clearLine(double x, double y, double z) {
        Vec3 from = Vec3.createVectorHelper(posX, posY + getEyeHeight(), posZ);
        Vec3 to = Vec3.createVectorHelper(x, y + 0.5D, z);
        return worldObj.func_147447_a(from, to, false, true, false) == null;
    }

    private void teleportTo(EntityPlayer owner) {
        for (int attempt = 0; attempt < 8; attempt++) {
            double x = owner.posX + (rand.nextDouble() - 0.5D) * 3.0D;
            double y = owner.posY + 1.0D + rand.nextDouble();
            double z = owner.posZ + (rand.nextDouble() - 0.5D) * 3.0D;
            setLocationAndAngles(x, y, z, rotationYaw, rotationPitch);
            if (worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox)) {
                hasFlightTarget = false;
                flying = true;
                motionX = motionY = motionZ = 0.0D;
                return;
            }
        }
        setLocationAndAngles(owner.posX, owner.posY, owner.posZ, rotationYaw, rotationPitch);
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (worldObj.isRemote || !flying || isInWater() || handleLavaMovement()) {
            super.moveEntityWithHeading(strafe, forward);
            return;
        }
        if (hasFlightTarget) {
            double dx = targetX - posX;
            double dy = targetY - posY;
            double dz = targetZ - posZ;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (distance < 0.6D) {
                hasFlightTarget = false;
            } else {
                double speed = distance > 8.0D ? 0.45D : 0.28D;
                motionX += (dx / distance * speed - motionX) * 0.15D;
                motionY += (dy / distance * speed - motionY) * 0.15D;
                motionZ += (dz / distance * speed - motionZ) * 0.15D;
                if (isCollidedHorizontally) {
                    motionY = Math.max(motionY, 0.25D);
                }
                float yaw = (float) (Math.atan2(dz, dx) * 180.0D / Math.PI) - 90.0F;
                rotationYaw = updateYaw(rotationYaw, yaw, 20.0F);
                renderYawOffset = rotationYaw;
            }
        } else {
            // No target: glide down gently until landing.
            motionY = Math.max(motionY - 0.04D, -0.15D);
        }
        double startX = posX;
        double startY = posY;
        double startZ = posZ;
        moveEntity(motionX, motionY, motionZ);
        motionX *= 0.91D;
        motionY *= 0.91D;
        motionZ *= 0.91D;
        if (onGround && !hasFlightTarget) {
            flying = false;
        }
        double moved = Math.sqrt((posX - startX) * (posX - startX) + (posY - startY) * (posY - startY)
                + (posZ - startZ) * (posZ - startZ));
        flownSinceSound += (float) moved;
        if (flownSinceSound > 2.5F) {
            flownSinceSound = 0.0F;
            playSound("riftflux:pets.parrot.fly", 0.15F, 1.0F);
        }
        prevLimbSwingAmount = limbSwingAmount;
        float swing = Math.min(1.0F, (float) moved * 4.0F);
        limbSwingAmount += (swing - limbSwingAmount) * 0.4F;
        limbSwing += limbSwingAmount;
    }

    private static float updateYaw(float current, float target, float maxStep) {
        float delta = MathHelper.wrapAngleTo180_float(target - current);
        if (delta > maxStep) delta = maxStep;
        if (delta < -maxStep) delta = -maxStep;
        return current + delta;
    }

    @Override
    protected void fall(float distance) {
        // Birds flutter down and never take fall damage.
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        // Flapping birds fall slowly (1.12 parrot).
        if (!onGround && motionY < 0.0D && !(flying && !worldObj.isRemote)) {
            motionY *= 0.6D;
        }
        if (worldObj.isRemote) {
            updateFlapping();
            if (partying && (ticksExisted + getEntityId()) % 20 == 0) {
                // The jukebox only reports when a record starts or stops; also stop once the bird has left it.
                if (getDistanceSq(partyX + 0.5D, partyY + 0.5D, partyZ + 0.5D) > 12.25D
                        || worldObj.getBlock(partyX, partyY, partyZ) != Blocks.jukebox) {
                    partying = false;
                }
            }
        } else {
            onServerLivingUpdate();
        }
    }

    /** Server tick hook for subclasses (parrot mimicry). */
    protected void onServerLivingUpdate() {
    }

    private void updateFlapping() {
        oFlap = flap;
        oFlapSpeed = flapSpeed;
        flapSpeed = MathHelper.clamp_float(flapSpeed + (onGround ? -1.0F : 4.0F) * 0.3F, 0.0F, 1.0F);
        if (!onGround && flapping < 1.0F) {
            flapping = 1.0F;
        }
        flapping *= 0.9F;
        flap += flapping * 2.0F;
    }

    @SideOnly(Side.CLIENT)
    public boolean isPartying() {
        return partying;
    }

    /** Client: a jukebox started (record) or stopped playing at the given position. */
    @SideOnly(Side.CLIENT)
    public void setPartying(int x, int y, int z, boolean playing) {
        if (playing) {
            partying = true;
            partyX = x;
            partyY = y;
            partyZ = z;
        } else if (partying && partyX == x && partyY == y && partyZ == z) {
            partying = false;
        }
    }

    // ------------------------------------------------------------------ interaction

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack held = player.inventory.getCurrentItem();
        if (held != null && onSpecialItem(player, held)) {
            return true;
        }
        if (!isTamed() && held != null) {
            double chance = NepRules.tameChance(tamingItems(), held);
            if (chance >= 0.0D) {
                NepRules.consumeHeld(player, held);
                playEatSound();
                if (!worldObj.isRemote) {
                    if (rand.nextDouble() < chance) {
                        setTamed(true);
                        func_152115_b(player.getUniqueID().toString());
                        setHealth(getMaxHealth());
                        playTameEffect(true);
                        worldObj.setEntityState(this, (byte) 7);
                    } else {
                        playTameEffect(false);
                        worldObj.setEntityState(this, (byte) 6);
                    }
                }
                return true;
            }
        }
        if (isTamed() && held != null && getHealth() < getMaxHealth()) {
            float heal = NepRules.healAmount(healingItems(), held, defaultHealAmount());
            if (heal >= 0.0F) {
                NepRules.consumeHeld(player, held);
                playEatSound();
                if (!worldObj.isRemote) {
                    heal(heal);
                    playTameEffect(true);
                }
                return true;
            }
        }
        if (!ModConfig.enablePetRosterSystem && isTamed() && held == null && func_152114_e(player)
                && !worldObj.isRemote) {
            // Without the roster, a plain click toggles sitting like a vanilla tameable.
            aiSit.setSitting(!isSitting());
        }
        return super.interact(player);
    }

    /** Item interactions that come before taming (parrot cookies); true when consumed. */
    protected boolean onSpecialItem(EntityPlayer player, ItemStack held) {
        return false;
    }

    protected void playEatSound() {
        playSound("riftflux:pets.parrot.eat", 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null && NepRules.tameChance(tamingItems(), stack) >= 0.0D;
    }

    @Override
    public boolean canMateWith(EntityAnimal other) {
        if (other == this || !isTamed() || other == null || other.getClass() != getClass()) return false;
        EntityRiftBird bird = (EntityRiftBird) other;
        return bird.isTamed() && isInLove() && bird.isInLove();
    }

    @Override
    public EntityAgeable createChild(EntityAgeable other) {
        EntityRiftBird baby = createBird(worldObj);
        NepRules.applyNewbornOwner(this, other, baby, ModConfig.nepNewbornOwnerBird);
        int otherVariant = other instanceof EntityRiftBird ? ((EntityRiftBird) other).variant : variant;
        baby.variant = rand.nextBoolean() ? variant : otherVariant;
        return baby;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable()) return false;
        if (aiSit != null && !worldObj.isRemote) aiSit.setSitting(false);
        return super.attackEntityFrom(source, amount);
    }

    @Override
    protected void dropFewItems(boolean recentlyHit, int looting) {
        int count = rand.nextInt(2) + 1 + rand.nextInt(1 + looting);
        for (int i = 0; i < count; i++) {
            dropItem(Items.feather, 1);
        }
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean canBePushed() {
        return true;
    }

    @Override
    protected void collideWithEntity(net.minecraft.entity.Entity entity) {
        if (!(entity instanceof EntityPlayer)) {
            super.collideWithEntity(entity);
        }
    }

    // ------------------------------------------------------------------ sounds

    @Override
    protected String getLivingSound() {
        if (isTamed() && rand.nextInt(100) >= ModConfig.nepParrotAmbientPercent) return null;
        return idleSound();
    }

    @Override
    protected String getHurtSound() {
        return "riftflux:pets.parrot.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "riftflux:pets.parrot.death";
    }

    @Override
    protected void func_145780_a(int x, int y, int z, Block block) {
        playSound("riftflux:pets.parrot.step", 0.15F, 1.0F);
    }

    @Override
    protected float getSoundPitch() {
        return (rand.nextFloat() - rand.nextFloat()) * 0.2F + (isChild() ? 1.5F : 1.0F);
    }

    /** Applies the age scale of a bird's pitch to a mimicked sound. */
    protected float pitchScale() {
        return isChild() ? 1.5F : 1.0F;
    }

    // ------------------------------------------------------------------ shoulder

    /** Restores a bird taken off a shoulder; the perch cooldown keeps it from landing again at once. */
    void onLeftShoulder() {
        perchCooldown = PERCH_COOLDOWN;
        flying = true;
        hasFlightTarget = false;
    }

    /** Entities near this bird whose sounds it can imitate; only called on rare mimic rolls. */
    @SuppressWarnings("unchecked")
    protected final List<EntityLiving> nearbyLiving(double range) {
        return worldObj.getEntitiesWithinAABB(EntityLiving.class, boundingBox.expand(range, range, range));
    }
}
