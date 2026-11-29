package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageDismountEntity;
import com.voidsrift.riftflux.net.sync.EntitySyncHelper;
import com.voidsrift.riftflux.net.sync.IEntitySyncData;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

/**
 * 1.7.10 port of the More Creeps revival base creature.
 *
 * <p>The 1.12.2 original kept its shared state in {@code DataParameter}s. RiftFlux does not add custom
 * DataWatcher entries, so client-visible state lives in plain fields that are sent with the spawn packet
 * ({@link IEntityAdditionalSpawnData}) and re-sent through {@link EntitySyncHelper} whenever a setter marks
 * the entity dirty. Subclasses add their own client-visible fields by overriding
 * {@link #writeCreepSyncData(NBTTagCompound)} / {@link #readCreepSyncData(NBTTagCompound)} and calling
 * {@link #markSyncDirty()} from the setter. Values that both sides advance every tick (swing and unmount
 * timers) are only synced when a setter restarts them.</p>
 *
 * <p>1.7.10 entities carry a single rider, so the 1.12.2 passenger list maps to {@link #riddenByEntity} and
 * stacking on a player means riding the topmost entity of the player's rider chain
 * ({@link #getTopRider(Entity)}).</p>
 */
public class EntityCreepBase extends EntityCreature implements IEntitySyncData, IEntityAdditionalSpawnData {
    private String texture = "";
    private int wanderState;
    private float modelSize = 1.0F;
    protected int criticalHitCooldown = 5;
    private int unmountTimer;
    private float hammerSwing;
    private float size = 1.0F;

    private String textureLocationKey;
    private ResourceLocation textureLocation;
    private boolean syncDirty;
    private boolean aiInitialized;

    protected String baseTexture = "";
    protected float baseHealth = 100.0F;
    protected double baseSpeed = 1.0D;
    protected double baseAttackDamage = 1.0D;
    protected float currentSize = 1.0F;
    protected float widthActual;
    protected float heightActual;
    protected EnumCreatureType creatureType = EnumCreatureType.creature;
    protected boolean spawnOnlyAtNight;

    private int internalWanderState;

    public EntityCreepBase(World world) {
        super(world);
        fallDistance = -25.0F;
        experienceValue = 5;
        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);
        updateAttributes();
        if (world != null && !world.isRemote) {
            initEntityAI();
            aiInitialized = true;
        }
    }

    protected static float getArmorHealthBonus(int armorLevel) {
        switch (armorLevel) {
            case 1:
                return 5.0F;
            case 2:
                return 15.0F;
            case 3:
                return 9.0F;
            case 4:
                return 22.0F;
            default:
                return 0.0F;
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Sync
    // ------------------------------------------------------------------------------------------------

    /** Queues a full sync packet at the end of this server tick. No-op on the client. */
    protected final void markSyncDirty() {
        if (worldObj != null && !worldObj.isRemote) {
            syncDirty = true;
        }
    }

    /** Writes client-visible state. Subclasses must call super. */
    protected void writeCreepSyncData(NBTTagCompound tag) {
        tag.setString("Texture", texture);
        tag.setInteger("WanderState", wanderState);
        tag.setFloat("ModelSize", modelSize);
        tag.setInteger("UnmountTimer", unmountTimer);
        tag.setFloat("HammerSwing", hammerSwing);
        tag.setFloat("Size", size);
    }

    /** Reads client-visible state written by {@link #writeCreepSyncData(NBTTagCompound)}. Subclasses must call super. */
    protected void readCreepSyncData(NBTTagCompound tag) {
        texture = tag.getString("Texture");
        wanderState = tag.getInteger("WanderState");
        modelSize = tag.getFloat("ModelSize");
        unmountTimer = tag.getInteger("UnmountTimer");
        hammerSwing = tag.getFloat("HammerSwing");
        applySize(tag.getFloat("Size"));
    }

    @Override
    public final void rf$writeSyncData(NBTTagCompound tag) {
        writeCreepSyncData(tag);
    }

    @Override
    public final void rf$readSyncData(NBTTagCompound tag) {
        readCreepSyncData(tag);
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        NBTTagCompound tag = new NBTTagCompound();
        writeCreepSyncData(tag);
        ByteBufUtils.writeTag(buffer, tag);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        NBTTagCompound tag = ByteBufUtils.readTag(buffer);
        if (tag != null) {
            readCreepSyncData(tag);
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Attributes and AI
    // ------------------------------------------------------------------------------------------------

    /**
     * Records the unscaled size in {@link #widthActual}/{@link #heightActual} and applies the hitbox scale. The scale
     * reads 0 only while {@code Entity}'s constructor runs, before this class's field initialisers, and means 1 there.
     */
    @Override
    protected void setSize(float width, float height) {
        widthActual = width;
        heightActual = height;
        float scale = currentSize == 0.0F ? 1.0F : currentSize;
        super.setSize(width * scale, height * scale);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
    }

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    protected void updateAttributes() {
        updateHealth();
        updateMoveSpeed();
        updateTexture();
        updateAttackStrength();
        updateModelSize();
    }

    /**
     * Hook for creatures whose unscaled hitbox is not the last {@link #setSize} call. The base class keeps the size
     * {@code setSize} recorded; copying the current (already scaled) width/height here made every later grow or
     * shrink compound.
     */
    protected void updateModelSize() {
    }

    /**
     * Rebuilds the AI task lists for the current wander state. Server-side only, mirroring 1.12.2 where
     * {@code initEntityAI} ran from the {@code EntityLiving} constructor on the logical server.
     */
    protected void initEntityAI() {
        clearAITasks();

        switch (getWanderState()) {
            case 0:
                tasks.addTask(1, new EntityAISwimming(this));
                tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.0D, true));
                tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
                tasks.addTask(3, new EntityAILookIdle(this));
                break;
            case 1:
                tasks.addTask(1, new EntityAISwimming(this));
                tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.0D, true));
                tasks.addTask(3, new EntityAIWander(this, 1.0D));
                tasks.addTask(4, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
                tasks.addTask(4, new EntityAILookIdle(this));
                break;
            case 2:
                tasks.addTask(1, new EntityAISwimming(this));
                tasks.addTask(2, new EntityAIAttackOnCollide(this, 1.0D, true));
                tasks.addTask(4, new EntityAIWander(this, 1.0D));
                tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
                tasks.addTask(5, new EntityAILookIdle(this));
                break;
            default:
                break;
        }
    }

    protected void clearAITasks() {
        tasks.taskEntries.clear();
        targetTasks.taskEntries.clear();
    }

    protected double getMoveSpeed() {
        return baseSpeed;
    }

    protected double getAttackDamage() {
        return baseAttackDamage;
    }

    protected void updateMoveSpeed() {
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(getMoveSpeed());
    }

    protected float getBaseHealth() {
        return baseHealth;
    }

    protected void updateHealth() {
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(getBaseHealth());
        syncUnspawnedHealth();
    }

    /**
     * {@code EntityLivingBase}'s constructor fixes health to the max health available before this class's
     * fields are initialised, which would leave creeps built directly by code at zero health. Until the
     * creature has ticked, keep its health equal to the configured max; NBT loading restores the saved value
     * afterwards because {@code super.readEntityFromNBT} runs last.
     */
    protected final void syncUnspawnedHealth() {
        if (ticksExisted == 0) {
            setHealth(getMaxHealth());
        }
    }

    protected void updateAttackStrength() {
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(getAttackDamage());
    }

    public void addHealth(float amount) {
        setHealth(Math.max(0.0F, Math.min(getMaxHealth(), getHealth() + amount)));
    }

    protected void updateTexture() {
        if (baseTexture == null || baseTexture.isEmpty()) {
            return;
        }
        setTexture(baseTexture + ".png");
    }

    // ------------------------------------------------------------------------------------------------
    // NBT and spawning
    // ------------------------------------------------------------------------------------------------

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsEntity");
        props.setFloat("ModelSize", getModelSize());
        props.setString("BaseTexture", baseTexture);
        props.setFloat("SizeCreep", size);
        props.setInteger("WanderState", getWanderState());
        compound.setTag("MoreCreepsEntity", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        NBTTagCompound props = compound.getCompoundTag("MoreCreepsEntity");

        if (props.hasKey("ModelSize")) {
            setModelSize(props.getFloat("ModelSize"));
        }

        if (props.hasKey("BaseTexture")) {
            baseTexture = props.getString("BaseTexture");
        } else {
            String[] availableTextures = getAvailableTextures();
            if (availableTextures.length > 0) {
                baseTexture = availableTextures[rand.nextInt(availableTextures.length)];
            }
        }

        if (props.hasKey("SizeCreep")) {
            putSizeNBT(props.getFloat("SizeCreep"));
        }

        if (props.hasKey("WanderState")) {
            setWanderState(props.getInteger("WanderState"));
        }

        updateAttributes();

        super.readEntityFromNBT(compound);
    }

    public void determineBaseTexture() {
        if (!baseTexture.isEmpty()) {
            return;
        }

        String[] availableTextures = getAvailableTextures();
        if (availableTextures.length > 0) {
            baseTexture = availableTextures[rand.nextInt(availableTextures.length)];
        }

        updateTexture();
    }

    public void setInitialHealth() {
        setHealth(getMaxHealth());
    }

    /** 1.7.10 equivalent of 1.12.2 {@code onInitialSpawn}; called for natural, chunk-generation and egg spawns. */
    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData livingData) {
        super.onSpawnWithEgg(livingData);
        determineBaseTexture();
        setInitialHealth();
        return livingData;
    }

    @Override
    public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
        if (forSpawnCount && isNoDespawnRequired()) {
            return false;
        }
        return getCreatureType() == type;
    }

    public EnumCreatureType getCreatureType() {
        return creatureType;
    }

    @Override
    protected boolean canDespawn() {
        return !isNoDespawnRequired() && super.canDespawn();
    }

    @Override
    public boolean getCanSpawnHere() {
        return isValidLightLevel() && super.getCanSpawnHere();
    }

    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        if (getCreatureType() == EnumCreatureType.monster && spawnOnlyAtNight) {
            return 0.5F - worldObj.getLightBrightness(x, y, z);
        }
        return worldObj.getLightBrightness(x, y, z) - 0.5F;
    }

    protected boolean isValidLightLevel() {
        if (!spawnOnlyAtNight) {
            return true;
        }

        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);

        if (worldObj.getSavedLightValue(EnumSkyBlock.Sky, x, y, z) > rand.nextInt(32)) {
            return false;
        }

        int light = worldObj.getBlockLightValue(x, y, z);
        if (worldObj.isThundering()) {
            int previous = worldObj.skylightSubtracted;
            worldObj.skylightSubtracted = 10;
            light = worldObj.getBlockLightValue(x, y, z);
            worldObj.skylightSubtracted = previous;
        }

        return light <= rand.nextInt(8);
    }

    // ------------------------------------------------------------------------------------------------
    // Wander state, texture, size
    // ------------------------------------------------------------------------------------------------

    public int getWanderState() {
        return wanderState;
    }

    public void setWanderState(int state) {
        if (wanderState != state) {
            wanderState = state;
            markSyncDirty();
        }
    }

    public String getTexture() {
        return texture;
    }

    protected void setTexture(String textureIn) {
        String value = textureIn == null ? "" : textureIn;
        if (!texture.equals(value)) {
            texture = value;
            markSyncDirty();
        }
    }

    /**
     * Cached resource location for {@link #getTexture()}; rebuilt only when the texture string changes so
     * renderers do not allocate every frame.
     */
    public ResourceLocation getTextureLocation() {
        if (textureLocation == null || texture != textureLocationKey) {
            textureLocationKey = texture;
            textureLocation = new ResourceLocation(MoreCreeps.MODID, texture.isEmpty() ? previewTexture() : texture);
        }
        return textureLocation;
    }

    /**
     * Texture of a creep that was built but never spawned. Creeps with several skins pick theirs on spawn
     * ({@link #determineBaseTexture()}); the mob spawner's spinning preview creates the creep without spawning it, so
     * it had no texture and loading the empty path crashed the renderer. The preview shows the first skin.
     */
    private String previewTexture() {
        String[] textures = getAvailableTextures();
        if (textures.length > 0) {
            return textures[0] + ".png";
        }
        return baseTexture.isEmpty() ? "" : baseTexture + ".png";
    }

    public String getBaseTexture() {
        return baseTexture;
    }

    protected void setBaseTexture(String baseTextureIn) {
        baseTexture = baseTextureIn;
    }

    protected String[] getAvailableTextures() {
        return new String[0];
    }

    public void resetModelSize() {
        setModelSize(1.0F);
    }

    public float getModelSize() {
        return modelSize;
    }

    protected void setModelSize(float value) {
        if (modelSize != value) {
            modelSize = value;
            markSyncDirty();
        }
    }

    public void shrinkModelSize(float amount, float maxShrink) {
        setModelSize(Math.max(maxShrink, getModelSize() - amount));
    }

    public void growModelSize(float amount, float maxGrowth) {
        setModelSize(Math.max(0.0F, Math.min(maxGrowth, getModelSize() + amount)));
    }

    public void growHitboxSize(float amount) {
        putSizeNBT(size + amount);
    }

    public void shrinkHitboxSize(float amount) {
        putSizeNBT(size - amount);
    }

    protected void putSizeNBT(float value) {
        if (size != value) {
            applySize(value);
            markSyncDirty();
        }
    }

    public float getHitboxScale() {
        return size;
    }

    private void applySize(float value) {
        size = value;
        if (currentSize != value) {
            currentSize = value;
            setSize(widthActual, heightActual);
        }
    }

    public void decreaseMoveSpeed(float amount) {
        baseSpeed -= amount;
        updateMoveSpeed();
    }

    public void increaseMoveSpeed(float amount) {
        baseSpeed += amount;
        updateMoveSpeed();
    }

    // ------------------------------------------------------------------------------------------------
    // Riding
    // ------------------------------------------------------------------------------------------------

    public boolean canRidePlayer() {
        return false;
    }

    public boolean canRidePlayer(EntityPlayer player) {
        return !isTamable();
    }

    public boolean isTamable() {
        return false;
    }

    public boolean isRideable() {
        return false;
    }

    public boolean isStackable() {
        return false;
    }

    public boolean canMount(Entity entity) {
        return true;
    }

    public boolean isRiding() {
        return ridingEntity != null;
    }

    public boolean isBeingRidden() {
        return riddenByEntity != null;
    }

    /** The single rider; the 1.12.2 first passenger. */
    protected Entity getFirstPassenger() {
        return riddenByEntity;
    }

    /** Returns the topmost entity of {@code base}'s rider chain, or {@code base} when nothing rides it. */
    public static Entity getTopRider(Entity base) {
        Entity top = base;
        while (top.riddenByEntity != null && top.riddenByEntity != top) {
            top = top.riddenByEntity;
        }
        return top;
    }

    /** Returns true when this creep rides {@code entity} directly or further up its rider chain. */
    public boolean isRidingStackOf(Entity entity) {
        for (Entity mount = ridingEntity; mount != null; mount = mount.ridingEntity) {
            if (mount == entity) {
                return true;
            }
        }
        return false;
    }

    /**
     * Mounts {@code entity}. With {@code force} the {@link #canMount(Entity)} check is skipped, matching the
     * 1.12.2 {@code startRiding(entity, force)} contract.
     */
    public boolean startRiding(Entity entity, boolean force) {
        if (entity == null || entity == ridingEntity || (!force && !canMount(entity))) {
            return false;
        }
        mountEntity(entity);
        return ridingEntity == entity;
    }

    public boolean startRiding(Entity entity) {
        return startRiding(entity, false);
    }

    /** Stops riding with the 1.12.2 dismount side effects (sound, unmount grace period, client notice). */
    public void dismountRidingEntity() {
        if (ridingEntity != null) {
            mountEntity(null);
        }
    }

    @Override
    public void mountEntity(Entity entity) {
        Entity previous = ridingEntity;
        boolean dismounting = previous != null && (entity == null || entity == previous);

        if (dismounting) {
            if (!worldObj.isRemote) {
                CreepsNetwork.CHANNEL.sendToAll(new MessageDismountEntity(getEntityId()));
            }
            fallDistance = -25.0F;
            setUnmountTimer(20);
            String unmountSound = getUnmountSound();
            if (unmountSound != null) {
                playSound(unmountSound, getSoundVolume(), getSoundPitch());
            }
        }

        super.mountEntity(entity);

        if (dismounting) {
            onDismount(previous);
        } else if (entity != null && ridingEntity == entity) {
            rotationYaw = entity.rotationYaw;
            String mountSound = getMountSound();
            if (mountSound != null) {
                playSound(mountSound, getSoundVolume(), getSoundPitch());
            }
            setUnmountTimer(20);
        }
    }

    protected void onDismount(Entity entity) {
    }

    public int getUnmountTimer() {
        return unmountTimer;
    }

    protected void setUnmountTimer(int ticks) {
        unmountTimer = ticks;
        markSyncDirty();
    }

    /** Vertical offset applied while riding; 1.12.2 multiplied this by the passenger index. */
    protected double getRidingYOffset() {
        return 0.5D;
    }

    @Override
    public boolean canBeSteered() {
        return isRideable() && riddenByEntity instanceof EntityLivingBase;
    }

    @Override
    public boolean canRiderInteract() {
        return true;
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        if (isRiding() || unmountTimer > 0) {
            return false;
        }
        return super.isEntityInsideOpaqueBlock();
    }

    @Override
    public boolean canBreatheUnderwater() {
        return isRiding() || unmountTimer > 0;
    }

    @Override
    public boolean isInsideOfMaterial(Material material) {
        if (material == Material.water && isRiding() && unmountTimer > 0) {
            return false;
        }
        return super.isInsideOfMaterial(material);
    }

    // ------------------------------------------------------------------------------------------------
    // Combat and interaction
    // ------------------------------------------------------------------------------------------------

    protected boolean shouldJumpWhileAttacking(Entity entity) {
        return false;
    }

    protected void doAttackJump(Entity entity) {
        rotationYaw = ((float) Math.toDegrees(Math.atan2(entity.posZ - posZ, entity.posX - posX))) - 90.0F;

        double dx = entity.posX - posX;
        double dz = entity.posZ - posZ;
        double distance = MathHelper.sqrt_double(dx * dx + dz * dz);

        motionX = (dx / distance) * 0.5D * 0.800000011920929D + motionX * 0.20000000298023224D;
        motionZ = (dz / distance) * 0.5D * 0.800000011920929D + motionZ * 0.20000000298023224D;
        motionY = 0.40000000596046448D;
        fallDistance = -25.0F;
    }

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (onGround && shouldJumpWhileAttacking(entity)) {
            doAttackJump(entity);
        }

        if (rand.nextInt(5) == 0) {
            String angrySound = getAngrySound();
            if (angrySound != null) {
                playSound(angrySound, getSoundVolume(), getSoundPitch());
            }
        }

        float damage = (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
        boolean hit = entity.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
        if (hit) {
            applyMeleeHitEffects(entity);
        }
        return hit;
    }

    /** Fire aspect plus thorns/arthropods hooks, as vanilla 1.7.10 {@code EntityMob.attackEntityAsMob} applies them. */
    protected void applyMeleeHitEffects(Entity entity) {
        int fireAspect = EnchantmentHelper.getFireAspectModifier(this);
        if (fireAspect > 0) {
            entity.setFire(fireAspect * 4);
        }
        if (entity instanceof EntityLivingBase) {
            EnchantmentHelper.func_151384_a((EntityLivingBase) entity, this);
        }
        EnchantmentHelper.func_151385_b(this, entity);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isRiding() || isEntityInvulnerable()) {
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    /**
     * 1.7.10 interaction hook (1.12.2 {@code processInteract}). Offhand is not a concept here, so every
     * 1.12.2 {@code EnumHand.OFF_HAND} early return is dropped.
     */
    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack itemStack = player.inventory.getCurrentItem();

        if (isEntityAlive() && itemStack == null && canRidePlayer() && canRidePlayer(player)) {
            if (!isRidingStackOf(player)) {
                Entity top = getTopRider(player);
                if (isStackable() || top == player) {
                    if (isStackable()) {
                        copyLocationAndAnglesFrom(top);
                    }
                    startRiding(top, isStackable());
                }
            } else {
                dismountRidingEntity();
            }
            return true;
        }

        return super.interact(player);
    }

    @Override
    public void onDeath(DamageSource cause) {
        if (!dead && !worldObj.isRemote) {
            handleDeathDrops(cause);
        }
        super.onDeath(cause);
    }

    /**
     * Server-side death outcome, run once before vanilla death handling. 1.12.2 called
     * {@link #dropItemsOnDeath()} from both this class and the ownable subclass, dropping loot twice.
     */
    protected void handleDeathDrops(DamageSource cause) {
        dropDeathItems();
    }

    /**
     * The creature's own death drops, unless option category mocreeps.drops replaces them (the configured list is
     * dropped instead by {@code MoreCreepsEvents.onLivingDrops}).
     */
    protected final void dropDeathItems() {
        if (com.voidsrift.riftflux.morecreeps.MoreCreepsContent.getConfiguredDrops(getClass()) == null) {
            dropItemsOnDeath();
        }
    }

    protected void dropItemsOnDeath() {
    }

    public void resetTarget() {
        setAttackTarget(null);
        setRevengeTarget(null);
    }

    public boolean canBleed() {
        return true;
    }

    // ------------------------------------------------------------------------------------------------
    // Ticking
    // ------------------------------------------------------------------------------------------------

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        updateArmSwingProgress();

        if (unmountTimer > 0) {
            unmountTimer--;
        }

        // Light ageing only feeds the server's despawn timer, and the daylight burn reuses the same reading.
        if (worldObj.isRemote) {
            return;
        }
        float brightness = getBrightness(1.0F);
        if (brightness > 0.5F) {
            entityAge += 2;
        }

        if (shouldBurnInDay() && !isChild() && worldObj.isDaytime()) {
            if (brightness > 0.5F
                    && rand.nextFloat() * 30.0F < (brightness - 0.4F) * 2.0F
                    && worldObj.canBlockSeeTheSky(
                    MathHelper.floor_double(posX),
                    MathHelper.floor_double(posY + getEyeHeight()),
                    MathHelper.floor_double(posZ))) {
                setFire(getBurnInDayTime());
            }
        }
    }

    @Override
    public void onUpdate() {
        if (!worldObj.isRemote && (!aiInitialized || internalWanderState != getWanderState())) {
            initEntityAI();
            aiInitialized = true;
            internalWanderState = getWanderState();
        }

        super.onUpdate();

        if (hammerSwing < 0.0F) {
            hammerSwing += 0.45F;
        } else {
            hammerSwing = 0.0F;
        }

        if (!worldObj.isRemote) {
            if (worldObj.difficultySetting == EnumDifficulty.PEACEFUL && getCreatureType() == EnumCreatureType.monster) {
                setDead();
            }
            if (syncDirty) {
                syncDirty = false;
                EntitySyncHelper.sync(this);
            }
        }
    }

    protected int getBurnInDayTime() {
        return 20;
    }

    protected boolean shouldBurnInDay() {
        return false;
    }

    public float getHammerSwing() {
        return hammerSwing;
    }

    /** Starts or overrides the hammer swing; both sides then advance it locally each tick. */
    public void setHammerSwing(float value) {
        hammerSwing = value;
        markSyncDirty();
    }

    public void addHammerSwing(float amount) {
        setHammerSwing(hammerSwing + amount);
    }

    public void takeHammerSwing(float amount) {
        setHammerSwing(hammerSwing - amount);
    }

    @Override
    public int getTalkInterval() {
        return 120;
    }

    // ------------------------------------------------------------------------------------------------
    // Sound hooks (1.12.2 SoundEvent getters; values are "morecreeps:<event>" names from CreepsSounds)
    // ------------------------------------------------------------------------------------------------

    protected String getMountSound() {
        return null;
    }

    protected String getUnmountSound() {
        return null;
    }

    protected String getEatSound() {
        return null;
    }

    protected String getFullSound() {
        return null;
    }

    protected String getSpeedUpSound() {
        return null;
    }

    protected String getSpeedDownSound() {
        return null;
    }

    protected String getLevelUpSound() {
        return null;
    }

    protected String getCriticalHitSound() {
        return null;
    }

    protected String getAngrySound() {
        return null;
    }

    protected String getKillSound() {
        return null;
    }

    protected String getMissSound() {
        return null;
    }

    protected String[] getTamedNames() {
        return new String[0];
    }

    // ------------------------------------------------------------------------------------------------
    // Cloning (used when a server stops while creeps ride players)
    // ------------------------------------------------------------------------------------------------

    public void cloneEntity() {
        if (worldObj.isRemote) {
            return;
        }

        NBTTagCompound compound = new NBTTagCompound();
        writeToNBTOptional(compound);
        Entity copy = net.minecraft.entity.EntityList.createEntityFromNBT(compound, worldObj);
        if (copy == null) {
            return;
        }

        copy.copyLocationAndAnglesFrom(this);
        if (copy instanceof EntityLivingBase) {
            ((EntityLivingBase) copy).setHealth(getHealth());
        }
        mountEntity(null);
        worldObj.spawnEntityInWorld(copy);
        setDead();
    }
}
