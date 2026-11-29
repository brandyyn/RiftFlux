package com.voidsrift.riftflux.drawncarts.entity;

import com.voidsrift.riftflux.drawncarts.DrawnCartsContent;
import com.voidsrift.riftflux.drawncarts.net.MsgUpdateDrawn;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * A cart pulled by a player, an animal or another cart. Port of AstikorCarts' {@code AbstractDrawnEntity}.
 *
 * <p>Differences forced by 1.7.10: one passenger per cart, no banners, and saved pullers are matched by UUID when
 * they join the world ({@link CartTracker#onEntityJoin}) instead of through a UUID entity lookup.</p>
 */
public abstract class EntityDrawn extends Entity implements IEntityAdditionalSpawnData {
    private static final int W_TIME_SINCE_HIT = 17;
    private static final int W_FORWARD_DIRECTION = 18;
    private static final int W_DAMAGE_TAKEN = 19;
    // 20-23 belong to the subclasses (cargo, plow tools).
    private static final int W_BANNER = 24;
    private static final UUID PULL_SLOWLY_MODIFIER_UUID = UUID.fromString("49B0E52E-48F2-4D89-BED7-4F5DF26F1263");
    private static final UUID PULL_MODIFIER_UUID = UUID.fromString("BA594616-5BE3-46C6-8B40-7D0230C64B77");

    private int lerpSteps;
    private double lerpX;
    private double lerpY;
    private double lerpZ;
    private double lerpYaw;
    private double lerpPitch;
    protected final CartWheel[] wheels;
    private int pullingId = -1;
    private UUID pullingUUID;
    /** Server: a saved puller that joined the world; attached on this cart's next tick. */
    private Entity offeredPuller;
    private boolean reattachSearched;
    protected double spacing = 1.7D;
    Entity pulling;
    EntityDrawn drawn;
    /** Server: the AI task that keeps a pulling mob from wandering off, removed again when it stops pulling. */
    private EntityAICartBound pullerTask;
    /** Server: the mobs riding this cart (seat 0, seat 1) and their AI tasks. */
    private final EntityLiving[] taskedRiders = new EntityLiving[2];
    private final EntityAICartBound[] riderTasks = new EntityAICartBound[2];

    protected EntityDrawn(World world) {
        super(world);
        this.stepHeight = 1.2F;
        this.preventEntitySpawning = true;
        this.wheels = new CartWheel[]{new CartWheel(this, 0.9F), new CartWheel(this, -0.9F)};
    }

    protected abstract PullRules getRules();

    public abstract Item getCartItem();

    @Override
    protected void entityInit() {
        this.dataWatcher.addObject(W_TIME_SINCE_HIT, 0);
        this.dataWatcher.addObject(W_FORWARD_DIRECTION, 1);
        this.dataWatcher.addObject(W_DAMAGE_TAKEN, 0.0F);
        this.dataWatcher.addObjectByDataType(W_BANNER, 5);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double distanceSq) {
        double size = this.boundingBox.getAverageEdgeLength() + 6.0D;
        size *= 64.0D * this.renderDistanceWeight;
        return distanceSq < size * size;
    }

    @Override
    public void onUpdate() {
        if (getTimeSinceHit() > 0) {
            setTimeSinceHit(getTimeSinceHit() - 1);
        }
        this.motionX = 0.0D;
        this.motionY -= 0.08D;
        this.motionZ = 0.0D;
        if (getDamageTaken() > 0.0F) {
            setDamageTaken(getDamageTaken() - 1.0F);
        }
        super.onUpdate();
        tickLerp();
        if (this.pulling == null) {
            this.rotationPitch = 25.0F;
            moveEntity(this.motionX, this.motionY, this.motionZ);
            attemptReattach();
        }
        if (!this.worldObj.isRemote) {
            updateRiderTask();
        }
        // Expanded like the 1.7.10 boat: this cart is solid, so neighbours stop at its edge instead of overlapping it.
        List<?> list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(0.2D, 0.0D, 0.2D));
        for (int i = 0; i < list.size(); i++) {
            Entity entity = (Entity) list.get(i);
            if (entity.canBePushed() && !isPassenger(entity)) {
                applyEntityCollision(entity);
            }
        }
    }

    /** Called by the tracker at the end of the world tick, after the puller moved. */
    public void pulledTick() {
        if (this.pulling == null) {
            return;
        }
        Vec3 target = getRelativeTargetVec(1.0F);
        handleRotation(target);
        while (this.rotationYaw - this.prevRotationYaw < -180.0F) {
            this.prevRotationYaw -= 360.0F;
        }
        while (this.rotationYaw - this.prevRotationYaw >= 180.0F) {
            this.prevRotationYaw += 360.0F;
        }
        if (this.pulling.onGround) {
            target.yCoord = 0.0D;
        }
        double targetLength = target.lengthVector();
        double relativeSpacing = Math.max(this.spacing + 0.5D * this.pulling.width, 1.0D);
        double diff = targetLength - relativeSpacing;
        double moveX = this.motionX;
        double moveY = this.motionY;
        double moveZ = this.motionZ;
        if (Math.abs(diff) >= 0.2D && targetLength > 1.0E-4D) {
            double scale = (relativeSpacing + 0.2D * Math.signum(diff)) / targetLength;
            moveX += target.xCoord - target.xCoord * scale;
            moveY += target.yCoord - target.yCoord * scale;
            moveZ += target.zCoord - target.zCoord * scale;
        }
        this.onGround = true;
        double startX = this.posX;
        double startY = this.posY;
        double startZ = this.posZ;
        moveEntity(moveX, moveY, moveZ);
        if (this.isDead) {
            return;
        }
        addStats(this.posX - startX, this.posY - startY, this.posZ - startZ);
        if (this.worldObj.isRemote) {
            for (CartWheel wheel : this.wheels) {
                wheel.tick();
            }
        } else {
            target = getRelativeTargetVec(1.0F);
            if (target.lengthVector() > relativeSpacing + 1.0D) {
                setPulling(null);
            }
        }
        updateRiderPosition();
        if (this.drawn != null) {
            this.drawn.pulledTick();
        }
    }

    private void addStats(double x, double y, double z) {
        if (this.worldObj.isRemote) {
            return;
        }
        Entity first = this.riddenByEntity;
        Entity second = getSecondPassenger();
        if (!(first instanceof EntityPlayer) && !(second instanceof EntityPlayer)) {
            return;
        }
        int cm = Math.round(MathHelper.sqrt_double(x * x + y * y + z * z) * 100.0F);
        if (cm > 0) {
            if (first instanceof EntityPlayer) {
                ((EntityPlayer) first).addStat(DrawnCartsContent.cartOneCm, cm);
            }
            if (second instanceof EntityPlayer) {
                ((EntityPlayer) second).addStat(DrawnCartsContent.cartOneCm, cm);
            }
        }
    }

    private boolean shouldRemovePulling() {
        if (!this.isCollidedHorizontally) {
            return false;
        }
        Vec3 start = Vec3.createVectorHelper(this.posX, this.posY + this.height, this.posZ);
        Vec3 end = Vec3.createVectorHelper(this.pulling.posX, this.pulling.boundingBox.minY + this.pulling.height / 2.0F,
                this.pulling.posZ);
        MovingObjectPosition result = this.worldObj.func_147447_a(start, end, false, true, false);
        return result != null && result.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
    }

    /** Nullable. */
    public Entity getPulling() {
        return this.pulling;
    }

    public void setPulling(Entity entity) {
        if (!this.worldObj.isRemote) {
            if (!canBePulledBy(entity)) {
                return;
            }
            Entity old = this.pulling;
            if (entity == null) {
                if (old instanceof EntityLivingBase) {
                    IAttributeInstance speed = ((EntityLivingBase) old).getEntityAttribute(SharedMonsterAttributes.movementSpeed);
                    if (speed != null) {
                        removeModifier(speed, PULL_SLOWLY_MODIFIER_UUID);
                        removeModifier(speed, PULL_MODIFIER_UUID);
                    }
                    removePullerTask();
                } else if (old instanceof EntityDrawn) {
                    ((EntityDrawn) old).drawn = null;
                }
                sendToTracking(new MsgUpdateDrawn(-1, getEntityId()));
                this.pullingUUID = null;
                if (this.ticksExisted > 20) {
                    playSound("riftflux:drawncarts.detach", 0.2F, 1.0F);
                }
            } else {
                double pullSpeed = getRules().settings.pullSpeed;
                if (entity instanceof EntityLivingBase && pullSpeed != 0.0D) {
                    IAttributeInstance speed = ((EntityLivingBase) entity).getEntityAttribute(SharedMonsterAttributes.movementSpeed);
                    if (speed != null && speed.getModifier(PULL_MODIFIER_UUID) == null) {
                        speed.applyModifier(new AttributeModifier(PULL_MODIFIER_UUID, "Pull modifier", pullSpeed, 2));
                    }
                }
                if (entity instanceof EntityLiving) {
                    EntityLiving living = (EntityLiving) entity;
                    living.getNavigator().clearPathEntity();
                    this.pullerTask = new EntityAICartBound(living, this, true);
                    living.tasks.addTask(0, this.pullerTask);
                }
                sendToTracking(new MsgUpdateDrawn(entity.getEntityId(), getEntityId()));
                this.pullingUUID = entity.getUniqueID();
                if (this.ticksExisted > 20) {
                    playSound("riftflux:drawncarts.attach", 0.2F, 1.0F);
                }
            }
            if (entity instanceof EntityDrawn) {
                ((EntityDrawn) entity).drawn = this;
            }
            this.pulling = entity;
            CartTracker.get(this.worldObj).addPulling(this);
        } else {
            if (entity == null) {
                this.pullingId = -1;
                for (CartWheel wheel : this.wheels) {
                    wheel.clearIncrement();
                }
                if (this.pulling instanceof EntityDrawn) {
                    ((EntityDrawn) this.pulling).drawn = null;
                }
            } else {
                this.pullingId = entity.getEntityId();
                if (entity instanceof EntityDrawn) {
                    ((EntityDrawn) entity).drawn = this;
                }
            }
            this.pulling = entity;
            CartTracker.get(this.worldObj).addPulling(this);
        }
    }

    /** Client: the server attached this cart to an entity the client may not have spawned yet. */
    @SideOnly(Side.CLIENT)
    public void setPullingIdClient(int id) {
        if (id < 0) {
            setPulling(null);
            return;
        }
        Entity entity = this.worldObj.getEntityByID(id);
        if (entity != null) {
            setPulling(entity);
        } else {
            if (this.pulling != null) {
                setPulling(null);
            }
            this.pullingId = id;
        }
    }

    private static void removeModifier(IAttributeInstance speed, UUID id) {
        AttributeModifier modifier = speed.getModifier(id);
        if (modifier != null) {
            speed.removeModifier(modifier);
        }
    }

    private void removePullerTask() {
        if (this.pullerTask != null) {
            this.pullerTask.owner.tasks.removeTask(this.pullerTask);
            this.pullerTask = null;
        }
    }

    /**
     * Server: gives a mob riding the cart an AI task that keeps it from walking or jumping off (the original added
     * these goals to every mob on join; here only riders and pullers carry one, and only while attached).
     */
    private void updateRiderTask() {
        updateRiderTask(0, this.riddenByEntity);
        updateRiderTask(1, getSecondPassenger());
    }

    private void updateRiderTask(int seat, Entity rider) {
        if (rider == this.taskedRiders[seat]) {
            return;
        }
        if (this.taskedRiders[seat] != null && this.riderTasks[seat] != null) {
            this.taskedRiders[seat].tasks.removeTask(this.riderTasks[seat]);
        }
        this.taskedRiders[seat] = null;
        this.riderTasks[seat] = null;
        if (rider instanceof EntityLiving) {
            this.taskedRiders[seat] = (EntityLiving) rider;
            this.riderTasks[seat] = new EntityAICartBound(this.taskedRiders[seat], this, false);
            this.taskedRiders[seat].tasks.addTask(0, this.riderTasks[seat]);
        }
    }

    /** Nullable: the passenger of a second seat (only the animal cart has one). */
    public Entity getSecondPassenger() {
        return null;
    }

    /** True for this cart's passengers and its seat entities. */
    public boolean isPassenger(Entity entity) {
        return entity == this.riddenByEntity;
    }

    private void sendToTracking(MsgUpdateDrawn message) {
        ((WorldServer) this.worldObj).getEntityTracker().func_151247_a(this, DrawnCartsContent.channel.getPacketFrom(message));
    }

    /** Server: the saved puller joined the world. */
    void offerPuller(Entity entity) {
        if (!this.isDead && this.pulling == null) {
            this.offeredPuller = entity;
        }
    }

    private void attemptReattach() {
        if (this.worldObj.isRemote) {
            if (this.pullingId != -1) {
                Entity entity = this.worldObj.getEntityByID(this.pullingId);
                if (entity != null && !entity.isDead) {
                    setPulling(entity);
                }
            }
            return;
        }
        if (this.pullingUUID == null) {
            return;
        }
        Entity offered = this.offeredPuller;
        if (offered != null) {
            this.offeredPuller = null;
            if (!offered.isDead && this.worldObj.getEntityByID(offered.getEntityId()) == offered) {
                setPulling(offered);
                return;
            }
        }
        if (!this.reattachSearched) {
            // Once per loaded cart: the puller may have loaded before it; otherwise wait for it to join.
            this.reattachSearched = true;
            List<?> nearby = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(4.0D, 4.0D, 4.0D));
            for (int i = 0; i < nearby.size(); i++) {
                Entity entity = (Entity) nearby.get(i);
                if (this.pullingUUID.equals(entity.getUniqueID()) && !entity.isDead) {
                    setPulling(entity);
                    return;
                }
            }
            CartTracker.get(this.worldObj).addPending(this.pullingUUID, this);
        }
    }

    public boolean shouldStopPulledTick() {
        Entity puller = this.pulling;
        if (this.isDead || puller == null || this.worldObj.getEntityByID(getEntityId()) != this) {
            // Detached, destroyed, or this cart unloaded with its chunk (1.7.10 does not mark unloaded entities dead).
            if (!this.worldObj.isRemote) {
                removePullerTask();
            }
            this.pulling = null;
            return true;
        }
        if (puller.isDead || puller.ridingEntity != null) {
            if (this.worldObj.isRemote) {
                this.pulling = null;
            } else {
                setPulling(null);
            }
            return true;
        }
        if (this.worldObj.getEntityByID(puller.getEntityId()) != puller) {
            // The puller unloaded with its chunk: keep its UUID so it is reattached when it loads again.
            if (!this.worldObj.isRemote) {
                removePullerTask();
                this.reattachSearched = false;
            }
            this.pulling = null;
            return true;
        }
        if (!this.worldObj.isRemote && shouldRemovePulling()) {
            setPulling(null);
            return true;
        }
        return false;
    }

    public Vec3 getRelativeTargetVec(float delta) {
        double x;
        double y;
        double z;
        if (delta == 1.0F) {
            x = this.pulling.posX - this.posX;
            y = feetY(this.pulling) - this.posY;
            z = this.pulling.posZ - this.posZ;
        } else {
            x = lerp(delta, this.pulling.lastTickPosX, this.pulling.posX) - lerp(delta, this.lastTickPosX, this.posX);
            y = lerp(delta, feetYLast(this.pulling), feetY(this.pulling)) - lerp(delta, this.lastTickPosY, this.posY);
            z = lerp(delta, this.pulling.lastTickPosZ, this.pulling.posZ) - lerp(delta, this.lastTickPosZ, this.posZ);
        }
        float yaw = (float) Math.toRadians(this.pulling.rotationYaw);
        float nx = -MathHelper.sin(yaw);
        float nz = MathHelper.cos(yaw);
        return Vec3.createVectorHelper(x + nx * 0.2D, y, z + nz * 0.2D);
    }

    /** The puller's feet height: the client player's posY is at eye level in 1.7.10. */
    private static double feetY(Entity entity) {
        return entity.boundingBox.minY;
    }

    private static double feetYLast(Entity entity) {
        return entity.lastTickPosY - (entity.posY - entity.boundingBox.minY);
    }

    private static double lerp(float delta, double from, double to) {
        return from + (to - from) * delta;
    }

    public void handleRotation(Vec3 target) {
        this.rotationYaw = getYaw(target);
        this.rotationPitch = getPitch(target);
    }

    public static float getYaw(Vec3 vec) {
        return MathHelper.wrapAngleTo180_float((float) Math.toDegrees(-Math.atan2(vec.xCoord, vec.zCoord)));
    }

    public static float getPitch(Vec3 vec) {
        return MathHelper.wrapAngleTo180_float((float) Math.toDegrees(-Math.atan2(vec.yCoord,
                MathHelper.sqrt_double(vec.xCoord * vec.xCoord + vec.zCoord * vec.zCoord))));
    }

    public double getWheelRotation(int wheel) {
        return this.wheels[wheel].getRotation();
    }

    public double getWheelRotationIncrement(int wheel) {
        return this.wheels[wheel].getRotationIncrement();
    }

    protected boolean canBePulledBy(Entity entity) {
        if (this.worldObj.isRemote || entity == null) {
            return true;
        }
        return (this.pulling == null || this.pulling.isDead) && !isPassenger(entity) && getRules().canPull(entity);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable()) {
            return false;
        }
        if (this.worldObj.isRemote || this.isDead) {
            return false;
        }
        if (source == DamageSource.inWall) {
            return false;
        }
        if (source instanceof EntityDamageSourceIndirect && source.getEntity() != null
                && isPassenger(source.getEntity())) {
            return false;
        }
        setForwardDirection(-getForwardDirection());
        setTimeSinceHit(10);
        setDamageTaken(getDamageTaken() + amount * 10.0F);
        setBeenAttacked();
        boolean creative = source.getEntity() instanceof EntityPlayer
                && ((EntityPlayer) source.getEntity()).capabilities.isCreativeMode;
        if (creative || getDamageTaken() > 40.0F) {
            onDestroyed(creative);
            setPulling(null);
            setDead();
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void performHurtAnimation() {
        setForwardDirection(-getForwardDirection());
        setTimeSinceHit(10);
        setDamageTaken(getDamageTaken() * 11.0F);
    }

    protected void onDestroyed(boolean byCreativePlayer) {
        if (!byCreativePlayer) {
            entityDropItem(new ItemStack(getCartItem()), 0.0F);
            ItemStack banner = getBanner();
            if (banner != null) {
                entityDropItem(banner.copy(), 0.0F);
            }
        }
        dropContents();
    }

    protected void dropContents() {
    }

    private void tickLerp() {
        if (this.lerpSteps > 0) {
            double dx = (this.lerpX - this.posX) / this.lerpSteps;
            double dy = (this.lerpY - this.posY) / this.lerpSteps;
            double dz = (this.lerpZ - this.posZ) / this.lerpSteps;
            this.rotationYaw = (float) (this.rotationYaw + MathHelper.wrapAngleTo180_double(this.lerpYaw - this.rotationYaw) / this.lerpSteps);
            this.rotationPitch = (float) (this.rotationPitch + (this.lerpPitch - this.rotationPitch) / this.lerpSteps);
            --this.lerpSteps;
            this.onGround = true;
            moveEntity(dx, dy, dz);
            setRotation(this.rotationYaw, this.rotationPitch);
        }
    }

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    public AxisAlignedBB getBoundingBox() {
        return this.isDead ? null : this.boundingBox;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isDead;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;
        this.lerpYaw = yaw;
        this.lerpPitch = pitch;
        this.lerpSteps = increments;
    }

    /** Nullable: the passenger that steers, as in the original (players and other non-animal living riders). */
    public EntityLivingBase getControllingPassenger() {
        Entity rider = this.riddenByEntity != null ? this.riddenByEntity : getSecondPassenger();
        if (rider instanceof EntityAnimal || !(rider instanceof EntityLivingBase)) {
            return null;
        }
        return (EntityLivingBase) rider;
    }

    /**
     * Places the rider like the original: {@code f} blocks along the cart's facing (pitch included) from a seat
     * {@link #getMountedYOffset()} + {@code extraY} above the cart. Players sit 0.15 higher because their 1.7.10 riding
     * offset is -0.5 instead of 1.18's -0.35.
     */
    protected void positionRider(Entity rider, double f, double extraY, float yawOffset) {
        float yaw = this.rotationYaw * (float) Math.PI / 180.0F;
        float pitch = this.rotationPitch * (float) Math.PI / 180.0F;
        double fx = -MathHelper.sin(yaw) * MathHelper.cos(pitch);
        double fy = -MathHelper.sin(pitch);
        double fz = MathHelper.cos(yaw) * MathHelper.cos(pitch);
        double y = getMountedYOffset() + extraY + fy * f + (rider instanceof EntityPlayer ? 0.15D : 0.0D);
        rider.setPosition(this.posX + fx * f, this.posY + y + rider.getYOffset(), this.posZ + 0.0625D + fz * f);
        if (rider instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) rider;
            float facing = this.rotationYaw + yawOffset;
            living.renderYawOffset = facing;
            if (rider instanceof EntityPlayer) {
                // Players look around freely; the original's +-105 degree clamp locked the camera.
                return;
            }
            float f2 = MathHelper.wrapAngleTo180_float(living.rotationYaw - facing);
            float f1 = MathHelper.clamp_float(f2, -105.0F, 105.0F);
            living.prevRotationYaw += f1 - f2;
            living.rotationYaw += f1 - f2;
            living.setRotationYawHead(living.rotationYaw);
        }
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return new ItemStack(getCartItem());
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeInt(this.pulling != null ? this.pulling.getEntityId() : -1);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.pullingId = buffer.readInt();
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        if (compound.hasKey("PullingUUIDMost", 4) && compound.hasKey("PullingUUIDLeast", 4)) {
            this.pullingUUID = new UUID(compound.getLong("PullingUUIDMost"), compound.getLong("PullingUUIDLeast"));
        }
        if (compound.hasKey("BannerItem", 10)) {
            setBanner(ItemStack.loadItemStackFromNBT(compound.getCompoundTag("BannerItem")));
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        if (this.pullingUUID != null) {
            compound.setLong("PullingUUIDMost", this.pullingUUID.getMostSignificantBits());
            compound.setLong("PullingUUIDLeast", this.pullingUUID.getLeastSignificantBits());
        }
        ItemStack banner = getBanner();
        if (banner != null) {
            compound.setTag("BannerItem", banner.writeToNBT(new NBTTagCompound()));
        }
    }

    /** Server: the sprint key while riding toggles a slow pace for whatever pulls the cart. */
    public void toggleSlow() {
        if (!(this.pulling instanceof EntityLivingBase)) {
            return;
        }
        IAttributeInstance speed = ((EntityLivingBase) this.pulling).getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (speed == null) {
            return;
        }
        AttributeModifier modifier = speed.getModifier(PULL_SLOWLY_MODIFIER_UUID);
        if (modifier == null) {
            speed.applyModifier(new AttributeModifier(PULL_SLOWLY_MODIFIER_UUID, "Pull slowly modifier",
                    getRules().settings.slowSpeed, 2));
        } else {
            speed.removeModifier(modifier);
        }
    }

    /** Nullable: the cart {@code player} controls by riding it or the animal pulling it. */
    public static EntityDrawn getControlledCart(EntityPlayer player) {
        Entity ridden = player.ridingEntity;
        if (ridden == null) {
            return null;
        }
        if (ridden instanceof EntityDrawn) {
            return (EntityDrawn) ridden;
        }
        CartTracker tracker = CartTracker.peek(ridden.worldObj);
        return tracker == null ? null : tracker.getDrawn(ridden);
    }

    /**
     * Right-clicking the front half of the cart (the shafts' side) hitches it to the player, or to the animal they
     * ride, and right-clicking it again unhitches it. The back half uses the cart ({@link #interactBody}). Replaces
     * the original's action key.
     */
    @Override
    public final boolean interactFirst(EntityPlayer player) {
        if (isLookingAtHitch(player)) {
            if (!this.worldObj.isRemote) {
                toggleHitch(player);
            }
            return true;
        }
        return interactBody(player);
    }

    /** Right-click on the back half of the cart. */
    protected abstract boolean interactBody(EntityPlayer player);

    /**
     * Where the player's line of sight enters the cart's hit box decides the part: ahead of the centre along the cart's
     * facing (toward the shafts) is the hitch. Computed the same way on both sides; the eye is placed from the bounding
     * box because the client player's posY is already at eye level.
     */
    public boolean isLookingAtHitch(EntityPlayer player) {
        Vec3 eye = Vec3.createVectorHelper(player.posX, player.boundingBox.minY + 1.62D, player.posZ);
        Vec3 look = player.getLook(1.0F);
        Vec3 end = eye.addVector(look.xCoord * 6.0D, look.yCoord * 6.0D, look.zCoord * 6.0D);
        float border = getCollisionBorderSize();
        MovingObjectPosition hit = this.boundingBox.expand(border, border, border).calculateIntercept(eye, end);
        Vec3 point = hit != null ? hit.hitVec : eye;
        float yaw = this.rotationYaw * (float) Math.PI / 180.0F;
        double forward = (point.xCoord - this.posX) * -MathHelper.sin(yaw) + (point.zCoord - this.posZ) * MathHelper.cos(yaw);
        return forward > 0.0D;
    }

    /** True while this cart follows the player or the animal the player rides. */
    public boolean isFollowing(EntityPlayer player) {
        return this.pulling != null && (this.pulling == player || this.pulling == player.ridingEntity);
    }

    /**
     * Nullable: the cart that follows {@code player} on foot, for handing it to a mob. Uses the tracker of the player's
     * world side, so it also works on the client to cancel the mob's own interaction there.
     */
    public static EntityDrawn getCartFollowing(EntityPlayer player) {
        CartTracker tracker = CartTracker.peek(player.worldObj);
        EntityDrawn cart = tracker == null ? null : tracker.getDrawn(player);
        return cart != null && cart.pulling == player ? cart : null;
    }

    /**
     * Server: moves the hitch from the player to {@code mob} (sneak-right-click on the mob while this cart follows the
     * player). If the mob may not pull this cart, the cart stays with the player. Returns whether it moved.
     */
    public boolean handTo(EntityPlayer player, EntityLiving mob) {
        if (this.pulling != player || mob.ridingEntity != null || isPassenger(mob) || !getRules().canPull(mob)) {
            return false;
        }
        CartTracker tracker = CartTracker.get(this.worldObj);
        EntityDrawn other = tracker.getDrawn(mob);
        if (other != null && other.pulling == mob) {
            return false;
        }
        setPulling(null);
        setPulling(mob);
        return this.pulling == mob;
    }

    private void toggleHitch(EntityPlayer player) {
        if (this.pulling != null) {
            setPulling(null);
            return;
        }
        Entity puller = player.ridingEntity != null ? player.ridingEntity : player;
        CartTracker tracker = CartTracker.peek(this.worldObj);
        EntityDrawn other = tracker == null ? null : tracker.getDrawn(puller);
        if (other != null && other != this && other.pulling == puller) {
            // One cart per puller: unhitch the other one first.
            return;
        }
        setPulling(puller);
    }

    public int getTimeSinceHit() {
        return this.dataWatcher.getWatchableObjectInt(W_TIME_SINCE_HIT);
    }

    public void setTimeSinceHit(int value) {
        this.dataWatcher.updateObject(W_TIME_SINCE_HIT, value);
    }

    public int getForwardDirection() {
        return this.dataWatcher.getWatchableObjectInt(W_FORWARD_DIRECTION);
    }

    public void setForwardDirection(int value) {
        this.dataWatcher.updateObject(W_FORWARD_DIRECTION, value);
    }

    public float getDamageTaken() {
        return this.dataWatcher.getWatchableObjectFloat(W_DAMAGE_TAKEN);
    }

    /** Nullable: the Et Futurum banner flown from this cart. */
    public ItemStack getBanner() {
        return this.dataWatcher.getWatchableObjectItemStack(W_BANNER);
    }

    public void setBanner(ItemStack banner) {
        this.dataWatcher.updateObject(W_BANNER, banner);
        this.dataWatcher.setObjectWatched(W_BANNER);
    }

    /**
     * Using the cart with an Et Futurum Requiem banner mounts it (swapping out the old one). Port of the original's
     * {@code useBanner}; does nothing without Et Futurum's banners.
     */
    protected boolean useBanner(EntityPlayer player) {
        ItemStack held = player.getCurrentEquippedItem();
        Item bannerItem = DrawnCartsContent.bannerItem;
        if (bannerItem == null || held == null || held.getItem() != bannerItem) {
            return false;
        }
        if (!this.worldObj.isRemote) {
            ItemStack old = getBanner();
            ItemStack banner = held.splitStack(1);
            if (held.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, old);
            } else if (old != null && !player.inventory.addItemStackToInventory(old)) {
                player.dropPlayerItemWithRandomChoice(old, false);
            }
            playSound("step.cloth", 1.0F, 0.8F);
            setBanner(banner);
        }
        return true;
    }

    public void setDamageTaken(float value) {
        this.dataWatcher.updateObject(W_DAMAGE_TAKEN, value);
    }

    /** Render yaw: the cart faces its puller between ticks, otherwise interpolates its own yaw. */
    public float getRenderYaw(float delta) {
        if (this.pulling == null) {
            return this.prevRotationYaw + MathHelper.wrapAngleTo180_float(this.rotationYaw - this.prevRotationYaw) * delta;
        }
        return getYaw(getRelativeTargetVec(delta));
    }

    public float getRenderPitch(float delta) {
        if (this.pulling == null) {
            return this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * delta;
        }
        return getPitch(getRelativeTargetVec(delta));
    }
}
