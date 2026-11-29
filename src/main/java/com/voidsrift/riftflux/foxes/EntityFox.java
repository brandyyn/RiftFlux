package com.voidsrift.riftflux.foxes;

import com.voidsrift.riftflux.foxes.ai.EntityAIFleeSunModern;
import com.voidsrift.riftflux.foxes.ai.EntityAIModernAvoidEntity;
import com.voidsrift.riftflux.foxes.ai.EntityAIMoveToTargetPos;
import com.voidsrift.riftflux.foxes.ai.EntityAIPanicWithTimeout;
import com.voidsrift.riftflux.foxes.ai.ModernEntityLookHelper;
import com.voidsrift.riftflux.foxes.ai.TargetPredicate;
import com.voidsrift.riftflux.mixin.accessor.foxes.EntityAIAttackOnCollideAccessor;
import com.voidsrift.riftflux.mixin.accessor.foxes.EntityLivingFoxAccessor;
import com.voidsrift.riftflux.mixin.accessor.foxes.ItemFoodAccessor;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.command.IEntitySelector;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

/**
 * The 1.16 fox, ported from D-Mod. It is an {@link EntityTameable} so it joins the pet roster (owner, sit, follow,
 * wander, ghosts) through the vanilla tameable state: the first player it trusts (the player who bred it) is its owner.
 * <p>
 * Fox-specific state (type, pose flags, experience) is not kept in the DataWatcher. It lives in plain fields, reaches a
 * client in the spawn data and afterwards in {@link MsgFoxState}, sent through the entity tracker only when it
 * changed during a tick.
 */
public class EntityFox extends EntityTameable implements IEntityAdditionalSpawnData {
    public static final int TYPE_RED = 0;
    public static final int TYPE_SNOW = 1;

    /** Idle "sit down and look around"; the roster's sit command is the separate vanilla tameable sit. */
    static final int FLAG_SITTING = 1;
    static final int FLAG_CROUCHING = 4;
    static final int FLAG_ROLLING_HEAD = 8;
    static final int FLAG_CHASING = 16;
    static final int FLAG_SLEEPING = 32;
    static final int FLAG_WALKING = 64;
    static final int FLAG_AGGRESSIVE = 128;

    private static final String SOUND_PREFIX = "riftflux:fox.";

    // Use explicit overrides so ForgeGradle remaps the selector method in the release JAR.
    private static final IEntitySelector PICKABLE_DROP_FILTER = new IEntitySelector() {
        @Override
        public boolean isEntityApplicable(Entity entity) {
            return ((EntityItem) entity).delayBeforeCanPickup <= 0 && entity.isEntityAlive();
        }
    };
    private static final IEntitySelector FOOD_DROP_FILTER = new IEntitySelector() {
        @Override
        public boolean isEntityApplicable(Entity entity) {
            return ((EntityItem) entity).getEntityItem().getItem() instanceof ItemFood && entity.isEntityAlive();
        }
    };
    private static final IEntitySelector TOOL_DROP_FILTER = new IEntitySelector() {
        @Override
        public boolean isEntityApplicable(Entity entity) {
            return ((EntityItem) entity).getEntityItem().getItem() instanceof ItemTool && entity.isEntityAlive();
        }
    };
    private static final IEntitySelector SWORD_DROP_FILTER = new IEntitySelector() {
        @Override
        public boolean isEntityApplicable(Entity entity) {
            return ((EntityItem) entity).getEntityItem().getItem() instanceof ItemSword && entity.isEntityAlive();
        }
    };
    private static final IEntitySelector CHICKEN_AND_RABBIT_SELECTOR = new IEntitySelector() {
        @Override
        public boolean isEntityApplicable(Entity entity) {
            return isChickenOrRabbit(entity);
        }
    };
    private static final Predicate<EntityLivingBase> NOTICEABLE_PLAYER_FILTER = entity -> !entity.isSneaking()
            && EntityAIModernAvoidEntity.EXCEPT_CREATIVE.test(entity);

    private int foxType;
    private int foxFlags;
    private float experience;
    private boolean stateDirty;

    /** Second trusted player (the other breeder); the first is the tameable owner. */
    private UUID otherTrusted;
    private String parsedOwnerString;
    private UUID parsedOwner;

    /** Item pickup interval in ticks (a power of two, for the stagger mask). */
    private static final int PICKUP_INTERVAL = 4;
    private boolean pickupSweepValid;
    private double lastPickupMinX;
    private double lastPickupMinY;
    private double lastPickupMinZ;
    private double lastPickupMaxX;
    private double lastPickupMaxY;
    private double lastPickupMaxZ;

    /** Living entities near the fox, fetched at most once per tick and shared by its avoid and calm-down checks. */
    private final List<EntityLivingBase> nearbyLiving = new ArrayList<EntityLivingBase>();
    private int nearbyLivingTick = -1;

    private boolean typeTasksAdded;
    private EntityAIBase followChickenAndRabbitTask;
    private float headRollProgress;
    private float lastHeadRollProgress;
    private float extraRollingHeight;
    private float lastExtraRollingHeight;
    private int eatingTime;
    private boolean isFleeingNearDeath;
    private EntityLivingBase friend;
    public int finishedSwings;
    private float lastActualSwingProgress;

    public EntityFox(World world) {
        super(world);
        EntityLivingFoxAccessor accessor = (EntityLivingFoxAccessor) this;
        accessor.riftflux$setLookHelper(new FoxLookHelper());
        accessor.riftflux$setMoveHelper(new FoxMoveHelper());
        this.setSize(0.6F, 0.7F);
        // The fox picks up items itself (see onLivingUpdate); vanilla looting would equip armour instead.
        this.setCanPickUpLoot(false);
        this.initTasks();
    }

    private void initTasks() {
        this.followChickenAndRabbitTask = new EntityAINearestAttackableTarget(this, EntityLiving.class, 10, true, false, CHICKEN_AND_RABBIT_SELECTOR);
        this.tasks.addTask(0, new AISwim());
        this.tasks.addTask(1, this.aiSit);
        this.tasks.addTask(1, new AIStopWandering());
        this.tasks.addTask(1, new AIPickupItemWhenWounded());
        this.tasks.addTask(2, new AIEscapeWhenNotAggressive(2.2D));
        this.tasks.addTask(2, new AIEscapeWhenAggressiveAndWounded(2.2D));
        this.tasks.addTask(3, new AIMate(1.0D));
        this.tasks.addTask(4, new EntityAIModernAvoidEntity(this, EntityPlayer.class, 16.0F, 1.6D, 1.4D,
                entity -> NOTICEABLE_PLAYER_FILTER.test(entity) && !this.isAggressive() && !this.canTrust(entity.getUniqueID())));
        this.tasks.addTask(4, new EntityAIModernAvoidEntity(this, EntityWolf.class, 8.0F, 1.6D, 1.4D,
                entity -> !((EntityWolf) entity).isTamed() && !this.isAggressive()));
        this.tasks.addTask(4, new EntityAIModernAvoidEntity(this, EntityCreeper.class, 4.0F, 1.0D, 1.6D,
                entity -> ((EntityCreeper) entity).getCreeperState() == 1, true) {
            @Override
            public boolean shouldExecute() {
                return EntityFox.this.hasAbility(Ability.AVOID_PRIMED_CREEPERS) && super.shouldExecute();
            }
        });
        this.tasks.addTask(5, new AIMoveToHunt());
        this.tasks.addTask(5, new AIPickupWeapon());
        this.tasks.addTask(6, new AIJumpChase());
        this.tasks.addTask(6, new AIAvoidDaylight(1.25D));
        this.tasks.addTask(7, new AIAttack(1.2000000476837158D, true));
        this.tasks.addTask(7, new AIDelayedCalmDown());
        this.tasks.addTask(8, new AIFollowParent(1.25D));
        this.tasks.addTask(8, new EntityAIFollowOwner(this, 1.3D, 10.0F, 2.0F));
        this.tasks.addTask(10, new AIEatSweetBerries(1.2000000476837158D, 12, 2));
        this.tasks.addTask(10, new EntityAILeapAtTarget(this, 0.4F));
        this.tasks.addTask(11, new EntityAIWander(this, 1.0D));
        this.tasks.addTask(11, new AIPickupItem());
        this.tasks.addTask(12, new AILookAtEntity(EntityPlayer.class, 24.0F));
        this.tasks.addTask(13, new AISitDownAndLookAround());
        // Like the other tameable pets: attack what the owner attacks. Defending the owner is AIDefendFriend.
        this.targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
        this.targetTasks.addTask(3, new AIDefendFriend());
    }

    static boolean isChickenOrRabbit(Entity entity) {
        return entity instanceof EntityChicken || FoxConfig.isRabbit(entity);
    }

    // ---------------------------------------------------------------- state and sync

    public int getFoxType() {
        return this.foxType;
    }

    void setFoxType(int type) {
        int clamped = type == TYPE_SNOW ? TYPE_SNOW : TYPE_RED;
        if (this.foxType != clamped) {
            this.foxType = clamped;
            this.markStateDirty();
        }
        if (!this.typeTasksAdded && this.worldObj != null && !this.worldObj.isRemote) {
            this.typeTasksAdded = true;
            this.targetTasks.addTask(this.foxType == TYPE_RED ? 4 : 6, this.followChickenAndRabbitTask);
        }
    }

    public float getExperience() {
        return this.experience;
    }

    void setExperience(float experience) {
        if (this.experience != experience) {
            this.experience = experience;
            this.markStateDirty();
        }
    }

    int getFoxFlags() {
        return this.foxFlags;
    }

    private boolean getFoxFlag(int mask) {
        return (this.foxFlags & mask) != 0;
    }

    private void setFoxFlag(int mask, boolean value) {
        int flags = value ? this.foxFlags | mask : this.foxFlags & ~mask;
        if (flags != this.foxFlags) {
            this.foxFlags = flags;
            this.markStateDirty();
        }
    }

    private void markStateDirty() {
        if (this.worldObj != null && !this.worldObj.isRemote) {
            this.stateDirty = true;
        }
    }

    /** Client: state from {@link MsgFoxState}. */
    void applyState(int type, int flags, float experience) {
        this.foxType = type;
        this.foxFlags = flags;
        this.experience = experience;
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        buffer.writeByte(this.foxType);
        buffer.writeByte(this.foxFlags);
        buffer.writeFloat(this.experience);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        this.applyState(buffer.readUnsignedByte(), buffer.readUnsignedByte(), buffer.readFloat());
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.isRemote) {
            boolean inWater = this.inWater;
            if (inWater || this.getAttackTarget() != null || this.worldObj.isThundering()) {
                this.setSleeping(false);
            }
            if (inWater || this.isPlayerSleeping()) {
                this.setFoxSitting(false);
            }
            if (this.isWalking() && this.worldObj.rand.nextFloat() < 0.2F) {
                int x = MathHelper.floor_double(this.posX);
                int y = MathHelper.floor_double(this.posY);
                int z = MathHelper.floor_double(this.posZ);
                this.worldObj.playAuxSFX(2001, x, y, z, this.worldObj.getBlockMetadata(x, y, z));
            }
        } else if (this.stateDirty) {
            this.stateDirty = false;
            FoxesContent.sendState(this);
        }

        this.lastHeadRollProgress = this.headRollProgress;
        this.headRollProgress += ((this.isRollingHead() ? 1.0F : 0.0F) - this.headRollProgress) * 0.4F;
        this.lastExtraRollingHeight = this.extraRollingHeight;
        if (this.isInSneakingPose()) {
            this.extraRollingHeight = Math.min(this.extraRollingHeight + 0.2F, 3.0F);
        } else {
            this.extraRollingHeight = 0.0F;
        }
    }

    // ---------------------------------------------------------------- trust (owner = first trusted player)

    private UUID ownerUuid() {
        String owner = this.func_152113_b();
        if (owner != this.parsedOwnerString) {
            this.parsedOwnerString = owner;
            UUID parsed = null;
            if (owner != null && !owner.isEmpty()) {
                try {
                    parsed = UUID.fromString(owner);
                } catch (IllegalArgumentException notUuid) {
                    // A legacy name-based owner: vanilla tameables keep those as names until the owner logs in.
                    parsed = null;
                }
            }
            this.parsedOwner = parsed;
        }
        return this.parsedOwner;
    }

    boolean canTrust(UUID uuid) {
        return uuid != null && (uuid.equals(this.ownerUuid()) || uuid.equals(this.otherTrusted));
    }

    void addTrustedUuid(UUID uuid) {
        if (uuid == null) {
            return;
        }
        if (this.ownerUuid() == null) {
            this.setTamed(true);
            this.func_152115_b(uuid.toString());
        } else {
            this.otherTrusted = uuid;
        }
    }

    private EntityPlayer trustedPlayer(UUID uuid) {
        return uuid == null || !(this.worldObj instanceof WorldServer) ? null : this.worldObj.func_152378_a(uuid);
    }

    // ---------------------------------------------------------------- poses

    public boolean isFoxSitting() {
        return this.getFoxFlag(FLAG_SITTING);
    }

    void setFoxSitting(boolean sitting) {
        this.setFoxFlag(FLAG_SITTING, sitting);
    }

    /** Renders seated for the idle sit and for the roster's sit command. */
    public boolean isSittingPose() {
        return this.isFoxSitting() || this.isSitting();
    }

    public boolean isWalking() {
        return this.getFoxFlag(FLAG_WALKING);
    }

    private void setWalking(boolean walking) {
        this.setFoxFlag(FLAG_WALKING, walking);
    }

    private boolean isAggressive() {
        return this.getFoxFlag(FLAG_AGGRESSIVE);
    }

    private void setAggressive(boolean aggressive) {
        this.setFoxFlag(FLAG_AGGRESSIVE, aggressive);
    }

    @Override
    public boolean isPlayerSleeping() {
        return this.getFoxFlag(FLAG_SLEEPING);
    }

    private void setSleeping(boolean sleeping) {
        this.setFoxFlag(FLAG_SLEEPING, sleeping);
    }

    public boolean isChasing() {
        return this.getFoxFlag(FLAG_CHASING);
    }

    private void setChasing(boolean chasing) {
        this.setFoxFlag(FLAG_CHASING, chasing);
    }

    public boolean isInSneakingPose() {
        return this.getFoxFlag(FLAG_CROUCHING);
    }

    private void setCrouching(boolean crouching) {
        this.setFoxFlag(FLAG_CROUCHING, crouching);
    }

    public boolean isRollingHead() {
        return this.getFoxFlag(FLAG_ROLLING_HEAD);
    }

    private void setRollingHead(boolean rollingHead) {
        this.setFoxFlag(FLAG_ROLLING_HEAD, rollingHead);
    }

    private boolean isFullyCrouched() {
        return this.extraRollingHeight == 3.0F;
    }

    @SideOnly(Side.CLIENT)
    public float getHeadRoll(float partialTicks) {
        return FoxMath.lerp(partialTicks, this.lastHeadRollProgress, this.headRollProgress) * 0.11F * 3.1415927F;
    }

    @SideOnly(Side.CLIENT)
    public float getBodyRotationHeightOffset(float partialTicks) {
        return FoxMath.lerp(partialTicks, this.lastExtraRollingHeight, this.extraRollingHeight);
    }

    private void stopActions() {
        this.setRollingHead(false);
        this.setCrouching(false);
        this.setFoxSitting(false);
        this.setSleeping(false);
        this.setAggressive(false);
        this.setWalking(false);
    }

    private boolean wantsToPickupItem() {
        return !this.isPlayerSleeping() && !this.isSittingPose() && !this.isWalking();
    }

    // ---------------------------------------------------------------- living update, eating and looting

    @Override
    public boolean isAIEnabled() {
        return true;
    }

    @Override
    public void onLivingUpdate() {
        if (this.worldObj.isRemote) {
            this.updateArmSwingProgress();
            float swing = this.getSwingProgress(1.0F);
            if (swing < this.lastActualSwingProgress) {
                this.finishedSwings++;
            }
            this.lastActualSwingProgress = swing;
        } else if (this.isEntityAlive()) {
            this.updateEating();
            EntityLivingBase target = this.getAttackTarget();
            if (target == null || !target.isEntityAlive()) {
                this.setCrouching(false);
                this.setRollingHead(false);
            }
        }

        if (this.isPlayerSleeping()) {
            this.isJumping = false;
            this.moveStrafing = 0.0F;
            this.moveForward = 0.0F;
        }

        super.onLivingUpdate();

        if (!this.worldObj.isRemote && this.isEntityAlive() && !this.dead
                && ((this.ticksExisted + this.getEntityId()) & (PICKUP_INTERVAL - 1)) == 0) {
            this.pickUpNearbyItems();
        }
        if (this.isAggressive() && this.rand.nextFloat() < 0.05F) {
            this.playSound(SOUND_PREFIX + "aggro", 1.0F, 1.0F);
        }
    }

    private void updateEating() {
        ++this.eatingTime;
        ItemStack held = this.getHeldItem();
        if (!this.canEat(held)) {
            return;
        }
        int eatDelay = this.hasAbility(Ability.FASTER_EATING)
                ? (int) (MathHelper.clamp_float(this.getHealth() < this.getMaxHealth()
                        ? (this.getHealth() - 2.0F) / this.getMaxHealth() / 4.0F : 1.0F, 0.0F, 1.0F) * 560.0F)
                : 560;
        if (this.eatingTime > eatDelay + 40) {
            ItemStack rest = this.eatFood(held);
            this.setCurrentItemOrArmor(0, rest != null && rest.stackSize > 0 ? rest : null);
            this.eatingTime = 0;
        } else if (this.eatingTime > eatDelay && this.rand.nextFloat() < 0.1F) {
            this.playSound(SOUND_PREFIX + "eat", 1.0F, 1.0F);
            this.worldObj.setEntityState(this, (byte) 45);
        }
    }

    private boolean canEat(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemFood
                && (this.getAttackTarget() == null || (this.hasAbility(Ability.WOUNDED_AI) && this.getHealth() < this.getMaxHealth() / 2.0F))
                && this.onGround && !this.isPlayerSleeping();
    }

    /** Eats one of the held food: heals (once the ability is learned), applies the food's potion and plays the sound. */
    private ItemStack eatFood(ItemStack stack) {
        ItemFood food = (ItemFood) stack.getItem();
        if (this.hasAbility(Ability.EAT_TO_HEAL)) {
            this.heal(food.func_150905_g(stack));
        }
        this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, SOUND_PREFIX + "eat", 1.0F,
                1.0F + (this.worldObj.rand.nextFloat() - this.worldObj.rand.nextFloat()) * 0.4F);
        ItemFoodAccessor potion = (ItemFoodAccessor) food;
        if (potion.riftflux$getPotionId() > 0 && this.worldObj.rand.nextFloat() < potion.riftflux$getPotionEffectProbability()) {
            this.addPotionEffect(new PotionEffect(potion.riftflux$getPotionId(), potion.riftflux$getPotionDuration() * 20,
                    potion.riftflux$getPotionAmplifier()));
        }
        --stack.stackSize;
        return stack;
    }

    /**
     * The fox's own item pickup (in place of vanilla looting). Vanilla looting checks every tick; this checks every
     * {@link #PICKUP_INTERVAL} ticks, staggered per fox, over the area swept since the previous check (the union of
     * both pickup boxes), so an item the fox passed within reach of in between is still found. Items only become
     * reachable when they land or the fox moves, and the sweep covers the movement.
     */
    private void pickUpNearbyItems() {
        AxisAlignedBB box = this.boundingBox;
        double minX = box.minX;
        double minY = box.minY;
        double minZ = box.minZ;
        double maxX = box.maxX;
        double maxY = box.maxY;
        double maxZ = box.maxZ;
        boolean swept = this.pickupSweepValid;
        double sweepMinX = swept ? Math.min(minX, this.lastPickupMinX) : minX;
        double sweepMinY = swept ? Math.min(minY, this.lastPickupMinY) : minY;
        double sweepMinZ = swept ? Math.min(minZ, this.lastPickupMinZ) : minZ;
        double sweepMaxX = swept ? Math.max(maxX, this.lastPickupMaxX) : maxX;
        double sweepMaxY = swept ? Math.max(maxY, this.lastPickupMaxY) : maxY;
        double sweepMaxZ = swept ? Math.max(maxZ, this.lastPickupMaxZ) : maxZ;
        this.lastPickupMinX = minX;
        this.lastPickupMinY = minY;
        this.lastPickupMinZ = minZ;
        this.lastPickupMaxX = maxX;
        this.lastPickupMaxY = maxY;
        this.lastPickupMaxZ = maxZ;
        this.pickupSweepValid = true;
        if (!this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
            return;
        }
        List<?> items = this.worldObj.getEntitiesWithinAABB(EntityItem.class, AxisAlignedBB.getBoundingBox(
                sweepMinX - 1.0D, sweepMinY, sweepMinZ - 1.0D, sweepMaxX + 1.0D, sweepMaxY, sweepMaxZ + 1.0D));
        for (int i = 0; i < items.size(); i++) {
            EntityItem item = (EntityItem) items.get(i);
            if (!item.isDead && item.getEntityItem() != null && item.delayBeforeCanPickup <= 0) {
                this.loot(item);
            }
        }
    }

    /** Horizontal and vertical reach of {@link #nearbyLiving()}: the largest of the avoid (16 x 3) and calm-down (12 x 6) boxes. */
    private static final double NEARBY_HORIZONTAL = 16.0D;
    private static final double NEARBY_VERTICAL = 6.0D;

    /**
     * Living entities whose boxes intersect this fox's box grown by 16 blocks horizontally and 6 vertically, queried at
     * most once per tick. The three avoid tasks and the calm-down check filter this one list by class and by their
     * own, smaller boxes ({@link #isWithin}), instead of each scanning the surrounding chunks. Server side; read-only.
     */
    public List<EntityLivingBase> nearbyLiving() {
        if (this.nearbyLivingTick != this.ticksExisted) {
            this.nearbyLivingTick = this.ticksExisted;
            this.nearbyLiving.clear();
            List<?> entities = this.worldObj.getEntitiesWithinAABBExcludingEntity(this,
                    this.boundingBox.expand(NEARBY_HORIZONTAL, NEARBY_VERTICAL, NEARBY_HORIZONTAL));
            for (int i = 0; i < entities.size(); i++) {
                Object entity = entities.get(i);
                if (entity instanceof EntityLivingBase) {
                    this.nearbyLiving.add((EntityLivingBase) entity);
                }
            }
        }
        return this.nearbyLiving;
    }

    /** Whether {@code entity}'s box intersects this fox's box grown by the given amounts (the vanilla AABB query test). */
    public boolean isWithin(Entity entity, double horizontal, double vertical) {
        AxisAlignedBB own = this.boundingBox;
        AxisAlignedBB other = entity.boundingBox;
        return other.maxX > own.minX - horizontal && other.minX < own.maxX + horizontal
                && other.maxY > own.minY - vertical && other.minY < own.maxY + vertical
                && other.maxZ > own.minZ - horizontal && other.minZ < own.maxZ + horizontal;
    }

    private void loot(EntityItem item) {
        ItemStack stack = item.getEntityItem();
        if (!this.canPickupItem(stack)) {
            return;
        }
        if (stack.stackSize > 1) {
            this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, this.posX, this.posY, this.posZ, stack.splitStack(stack.stackSize - 1)));
        }
        this.spit(this.getEquipmentInSlot(0));
        this.setCurrentItemOrArmor(0, stack.splitStack(1));
        this.equipmentDropChances[0] = 2.0F;
        this.onItemPickup(item, stack.stackSize);
        item.setDead();
        this.eatingTime = 0;
    }

    private boolean canPickupItem(ItemStack stack) {
        Item item = stack.getItem();
        ItemStack held = this.getEquipmentInSlot(0);
        if (!this.hasAbility(Ability.BETTER_PICKUP)) {
            return held == null || this.eatingTime > 0 && item instanceof ItemFood && !(held.getItem() instanceof ItemFood);
        }
        if (held == null) {
            return true;
        }
        if (this.eatingTime <= 0) {
            return false;
        }
        Item current = held.getItem();
        boolean holdingWeapon = current instanceof ItemSword;
        boolean calmAndHurt = this.getHealth() != this.getMaxHealth() && this.getAITarget() == null && this.getAttackTarget() == null;
        if (item instanceof ItemFood) {
            return !(current instanceof ItemFood) && (!holdingWeapon || calmAndHurt);
        }
        if (item instanceof ItemSword) {
            return !(current instanceof ItemFood) || !calmAndHurt;
        }
        return false;
    }

    private void spit(ItemStack stack) {
        if (stack == null || this.worldObj.isRemote) {
            return;
        }
        Vec3 look = rotationVector(this.rotationPitch, this.rotationYaw);
        EntityItem item = new EntityItem(this.worldObj, this.posX + look.xCoord, this.posY + 1.0D, this.posZ + look.zCoord, stack);
        item.delayBeforeCanPickup = 40;
        item.func_145799_b(this.getUniqueID().toString());
        this.playSound(SOUND_PREFIX + "spit", 1.0F, 1.0F);
        this.worldObj.spawnEntityInWorld(item);
    }

    static Vec3 rotationVector(float pitch, float yaw) {
        float f = pitch * 0.017453292F;
        float g = -yaw * 0.017453292F;
        float h = MathHelper.cos(g);
        float i = MathHelper.sin(g);
        float j = MathHelper.cos(f);
        float k = MathHelper.sin(f);
        return Vec3.createVectorHelper(i * j, -k, h * j);
    }

    @Override
    public void setCurrentItemOrArmor(int slot, ItemStack stack) {
        if (slot == 0) {
            this.finishedSwings = 0;
        }
        super.setCurrentItemOrArmor(slot, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte status) {
        if (status != 45) {
            super.handleHealthUpdate(status);
            return;
        }
        ItemStack held = this.getHeldItem();
        if (held == null || held.stackSize <= 0) {
            return;
        }
        String particle = "iconcrack_" + Item.getIdFromItem(held.getItem()) + (held.getHasSubtypes() ? "_" + held.getItemDamage() : "");
        Vec3 look = rotationVector(this.rotationPitch, this.rotationYaw);
        for (int i = 0; i < 8; ++i) {
            Vec3 velocity = Vec3.createVectorHelper((this.rand.nextFloat() - 0.5D) * 0.1D, Math.random() * 0.1D + 0.1D, 0.0D);
            velocity.rotateAroundX(-this.rotationPitch * 0.017453292F);
            velocity.rotateAroundY(-this.rotationYaw * 0.017453292F);
            this.worldObj.spawnParticle(particle, this.posX + look.xCoord / 2.0D, this.posY, this.posZ + look.zCoord / 2.0D,
                    velocity.xCoord, velocity.yCoord + 0.05D, velocity.zCoord);
        }
    }

    // ---------------------------------------------------------------- attributes, breeding, spawning

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
        this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10.0D);
        this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.30000001192092896D);
        this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(32.0D);
        this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(2.0D);
    }

    @Override
    public EntityAgeable createChild(EntityAgeable other) {
        EntityFox child = new EntityFox(this.worldObj);
        child.setFoxType(this.rand.nextBoolean() ? this.getFoxType() : ((EntityFox) other).getFoxType());
        return child;
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack != null && FoxConfig.isBreedingItem(stack);
    }

    @Override
    public boolean interact(EntityPlayer player) {
        ItemStack stack = player.inventory.getCurrentItem();
        if (stack != null && !this.isTamed() && !this.isChild()) {
            double tameChance = FoxConfig.tameChance(stack);
            if (tameChance >= 0.0D) {
                if (!this.worldObj.isRemote) {
                    this.tryTame(player, stack, tameChance);
                }
                return true;
            }
        }
        if (this.isBreedingItem(stack) && !this.worldObj.isRemote && this.getGrowingAge() == 0 && !this.isInLove()) {
            this.playSound(SOUND_PREFIX + "eat", 1.0F, 1.0F);
            if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
            this.func_146082_f(player);
            return true;
        }
        return super.interact(player);
    }

    /**
     * Feeding a taming item to a wild adult fox rolls its chance; success makes the feeder the fox's first trusted
     * player, which is its owner. Wild foxes flee unless the player sneaks up on them.
     */
    private void tryTame(EntityPlayer player, ItemStack stack, double chance) {
        if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
        this.playSound(SOUND_PREFIX + "eat", 1.0F, 1.0F);
        if (this.rand.nextDouble() < chance) {
            this.addTrustedUuid(player.getUniqueID());
            this.stopActions();
            this.setAttackTarget(null);
            this.getNavigator().clearPathEntity();
            this.playTameEffect(true);
            this.worldObj.setEntityState(this, (byte) 7);
        } else {
            this.playTameEffect(false);
            this.worldObj.setEntityState(this, (byte) 6);
        }
    }

    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        int type = typeFromBiome(this.worldObj.getBiomeGenForCoords((int) this.posX, (int) this.posZ));
        FoxData foxData;
        if (data instanceof FoxData) {
            foxData = (FoxData) data;
            type = foxData.type;
            if (foxData.spawned >= 2) {
                this.setGrowingAge(-24000);
            }
        } else {
            foxData = new FoxData(type);
            data = foxData;
        }
        this.setFoxType(type);
        if (this.rand.nextFloat() < 0.2F) {
            ItemStack mouthItem = FoxConfig.randomMouthItem(this.rand);
            if (mouthItem != null) {
                this.setCurrentItemOrArmor(0, mouthItem);
            }
        }
        foxData.spawned++;
        return data;
    }

    static int typeFromBiome(BiomeGenBase biome) {
        return biome != null && BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SNOWY) ? TYPE_SNOW : TYPE_RED;
    }

    /** Group data: every fox of a spawn group shares a type, and a group's third fox onwards is a cub. */
    static final class FoxData implements IEntityLivingData {
        final int type;
        int spawned;

        FoxData(int type) {
            this.type = type;
        }
    }

    @Override
    public float getEyeHeight() {
        return this.isChild() ? this.height * 0.85F : 0.4F;
    }

    @Override
    protected void fall(float distance) {
        super.fall(distance - 2.0F);
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return FoxesContent.foxSpawnEgg == null ? null : new ItemStack(FoxesContent.foxSpawnEgg);
    }

    // ---------------------------------------------------------------- NBT

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (this.otherTrusted != null) {
            NBTTagList trusted = new NBTTagList();
            trusted.appendTag(new NBTTagString(this.otherTrusted.toString()));
            tag.setTag("Trusted", trusted);
        }
        tag.setBoolean("Sleeping", this.isPlayerSleeping());
        tag.setString("Type", this.foxType == TYPE_SNOW ? "snow" : "red");
        tag.setBoolean("Crouching", this.isInSneakingPose());
        if (this.experience != 0.0F) {
            tag.setFloat("Experience", this.experience);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        NBTTagList trusted = tag.getTagList("Trusted", 8);
        if (trusted.tagCount() > 0) {
            try {
                this.otherTrusted = UUID.fromString(trusted.getStringTagAt(0));
            } catch (IllegalArgumentException invalid) {
                this.otherTrusted = null;
            }
        }
        this.setSleeping(tag.getBoolean("Sleeping"));
        this.setFoxType("snow".equals(tag.getString("Type")) ? TYPE_SNOW : TYPE_RED);
        this.setFoxSitting(false);
        this.setCrouching(tag.getBoolean("Crouching"));
        if (tag.hasKey("Experience")) {
            this.setExperience(tag.getFloat("Experience"));
        }
    }

    // ---------------------------------------------------------------- sounds

    @Override
    public void playLivingSound() {
        String sound = this.getLivingSound();
        if (sound == SOUND_SCREECH) {
            this.playSound(sound, 2.0F, this.getSoundPitch());
        } else {
            super.playLivingSound();
        }
    }

    private static final String SOUND_SCREECH = SOUND_PREFIX + "screech";

    @Override
    protected String getLivingSound() {
        if (this.isPlayerSleeping()) {
            return SOUND_PREFIX + "sleep";
        }
        if (!this.worldObj.isDaytime() && this.rand.nextFloat() < 0.1F
                && this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(16.0D, 16.0D, 16.0D)).isEmpty()) {
            return SOUND_SCREECH;
        }
        return SOUND_PREFIX + "ambient";
    }

    @Override
    protected String getHurtSound() {
        return SOUND_PREFIX + "hurt";
    }

    @Override
    protected String getDeathSound() {
        return SOUND_PREFIX + "death";
    }

    // ---------------------------------------------------------------- combat

    @Override
    public void setAttackTarget(EntityLivingBase target) {
        if (target == null && this.isAggressive()) {
            this.setAggressive(false);
        }
        super.setAttackTarget(target);
    }

    @Override
    public boolean attackEntityAsMob(Entity target) {
        float damage = (float) this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
        int knockback = 0;
        if (target instanceof EntityLivingBase) {
            damage += EnchantmentHelper.getEnchantmentModifierLiving(this, (EntityLivingBase) target);
            knockback += EnchantmentHelper.getKnockbackModifier(this, (EntityLivingBase) target);
        }
        int fireAspect = EnchantmentHelper.getFireAspectModifier(this);
        if (fireAspect > 0) {
            target.setFire(fireAspect * 4);
        }
        boolean hit = target.attackEntityFrom(DamageSource.causeMobDamage(this), damage);
        if (hit) {
            if (knockback > 0) {
                target.addVelocity(-MathHelper.sin(this.rotationYaw * (float) Math.PI / 180.0F) * knockback * 0.5F, 0.1D,
                        MathHelper.cos(this.rotationYaw * (float) Math.PI / 180.0F) * knockback * 0.5F);
                this.motionX *= 0.6D;
                this.motionZ *= 0.6D;
            }
            if (target instanceof EntityLivingBase) {
                EnchantmentHelper.func_151384_a((EntityLivingBase) target, this);
            }
            EnchantmentHelper.func_151385_b(this, target);
            this.setLastAttacker(target instanceof EntityLivingBase ? (EntityLivingBase) target : null);
        }
        if (!target.isEntityAlive() && target instanceof EntityMob) {
            int exp = ((EntityLivingFoxAccessor) target).riftflux$getExperienceValue();
            float modifier = (this.worldObj.isDaytime() ? 0.5F : 1.0F) * (1.0F + this.rand.nextFloat() * 0.2F) * FoxConfig.expModifier();
            this.setExperience(this.experience + exp * modifier);
        }
        if (hit) {
            this.playSound(SOUND_PREFIX + "bite", 1.0F, 1.0F);
        }
        return hit;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float damage) {
        if (FoxBerryBushes.isBerryBushDamage(source)) {
            return false;
        }
        if (source.getEntity() instanceof EntityMob) {
            int swordBlock = this.getTieredAbilityLevel(Ability.SWORD_BLOCK, Ability.SWORD_BLOCK_II);
            ItemStack held = this.getHeldItem();
            if (this.hasAbility(Ability.FLEE_DODGE) && this.isFleeingNearDeath && this.rand.nextBoolean()) {
                return false;
            } else if (swordBlock > 0 && held != null && held.getItem() instanceof ItemSword && this.rand.nextInt(4 - swordBlock) == 0) {
                this.playSound("random.anvil_land", 0.5F, 1.3F);
                damage /= 2.0F;
            } else if (this.hasAbility(Ability.WOUNDED_SCREECH) && this.getHealth() - damage <= this.getMaxHealth() / 4.0F
                    && this.getHealth() > this.getMaxHealth() / 4.0F) {
                this.playSound(SOUND_SCREECH, 2.0F, this.getSoundPitch() * 1.4F);
            }
        }
        return super.attackEntityFrom(source, damage);
    }

    @Override
    public void onDeath(DamageSource source) {
        if (!this.worldObj.isRemote) {
            ItemStack held = this.getEquipmentInSlot(0);
            if (held != null) {
                this.entityDropItem(held, 0.0F);
                this.setCurrentItemOrArmor(0, null);
            }
        }
        super.onDeath(source);
    }

    public int getLootingLevel() {
        int looting = EnchantmentHelper.getEnchantmentLevel(Enchantment.looting.effectId, this.getHeldItem());
        return Math.max(this.hasAbility(Ability.INTRINSIC_LOOTING) ? 1 : 0, looting);
    }

    static boolean canJumpChase(EntityFox fox, EntityLivingBase chased) {
        double d = chased.posZ - fox.posZ;
        double e = chased.posX - fox.posX;
        double f = d / e;
        for (int j = 0; j < 6; ++j) {
            double g = f == 0.0D ? 0.0D : d * (j / 6.0F);
            double h = f == 0.0D ? e * (j / 6.0F) : g / f;
            for (int k = 1; k < 4; ++k) {
                if (!fox.worldObj.getBlock(MathHelper.floor_double(fox.posX + h), MathHelper.floor_double(fox.posY + k),
                        MathHelper.floor_double(fox.posZ + g)).getMaterial().isReplaceable()) {
                    return false;
                }
            }
        }
        return true;
    }

    private static int horizontalFacing(Entity entity) {
        return (MathHelper.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5D) & 3) % 4;
    }

    // ---------------------------------------------------------------- abilities

    public boolean hasAbility(Ability ability) {
        switch (FoxConfig.abilityMode()) {
            case UNLOCK_ALL:
                return true;
            case UNLOCK_NONE:
                return false;
            case NORMAL:
            default:
                return this.experience >= ability.minExp;
        }
    }

    int getTieredAbilityLevel(Ability first, Ability second) {
        if (this.experience >= first.minExp) {
            return 1;
        }
        return this.experience >= second.minExp ? 2 : 0;
    }

    public enum AbilityMode {
        NORMAL,
        UNLOCK_ALL,
        UNLOCK_NONE
    }

    public enum Ability {
        WOUNDED_SCREECH(5),
        EAT_TO_HEAL(25),
        BETTER_PICKUP(25),
        FASTER_EATING(25),
        WOUNDED_AI(25),
        AVOID_PRIMED_CREEPERS(25),
        IMPROVED_HELD_ITEM_RENDERING(50),
        FLEE_DODGE(50),
        SEARCH_WEAPON_WHEN_AGGRESSIVE(50),
        ESCALATE_AGRESSION(50),
        INTRINSIC_LOOTING(50),
        SWORD_BLOCK(70),
        ESCALATE_AGRESSION_II(100),
        SWORD_BLOCK_II(150),
        SWORD_SWING_ANIMATION(150);

        final int minExp;

        Ability(int minExp) {
            this.minExp = minExp;
        }
    }

    // ---------------------------------------------------------------- AI

    private final class FoxLookHelper extends ModernEntityLookHelper {
        FoxLookHelper() {
            super(EntityFox.this);
        }

        @Override
        public void onUpdateLook() {
            if (!EntityFox.this.isPlayerSleeping()) {
                super.onUpdateLook();
            }
        }

        @Override
        protected boolean shouldStayHorizontal() {
            return !EntityFox.this.isChasing() && !EntityFox.this.isInSneakingPose() && !EntityFox.this.isRollingHead() && !EntityFox.this.isWalking();
        }
    }

    private final class FoxMoveHelper extends EntityMoveHelper {
        FoxMoveHelper() {
            super(EntityFox.this);
        }

        @Override
        public void onUpdateMoveHelper() {
            if (EntityFox.this.wantsToPickupItem()) {
                super.onUpdateMoveHelper();
            }
        }
    }

    private final class AILookAtEntity extends EntityAIWatchClosest {
        AILookAtEntity(Class<?> type, float range) {
            super(EntityFox.this, type, range);
        }

        @Override
        public boolean shouldExecute() {
            return !EntityFox.this.isWalking() && !EntityFox.this.isRollingHead() && super.shouldExecute();
        }

        @Override
        public boolean continueExecuting() {
            return !EntityFox.this.isWalking() && !EntityFox.this.isRollingHead() && super.continueExecuting();
        }
    }

    private final class AIFollowParent extends EntityAIFollowParent {
        AIFollowParent(double speed) {
            super(EntityFox.this, speed);
        }

        @Override
        public boolean shouldExecute() {
            return !EntityFox.this.isAggressive() && super.shouldExecute();
        }

        @Override
        public boolean continueExecuting() {
            return !EntityFox.this.isAggressive() && super.continueExecuting();
        }

        @Override
        public void startExecuting() {
            EntityFox.this.stopActions();
            super.startExecuting();
        }
    }

    private final class AIJumpChase extends EntityAIBase {
        AIJumpChase() {
            this.setMutexBits(FoxMath.MUTEX_MOVE | FoxMath.MUTEX_JUMP);
        }

        @Override
        public boolean shouldExecute() {
            if (!EntityFox.this.isFullyCrouched()) {
                return false;
            }
            EntityLivingBase target = EntityFox.this.getAttackTarget();
            if (target == null || !target.isEntityAlive()) {
                return false;
            }
            boolean canJump = EntityFox.canJumpChase(EntityFox.this, target);
            if (!canJump) {
                EntityFox.this.getNavigator().tryMoveToEntityLiving(target, 0.0D);
                EntityFox.this.setCrouching(false);
                EntityFox.this.setRollingHead(false);
            }
            return canJump;
        }

        @Override
        public boolean continueExecuting() {
            EntityLivingBase target = EntityFox.this.getAttackTarget();
            if (target == null || !target.isEntityAlive()) {
                return false;
            }
            double d = EntityFox.this.motionY;
            return (d * d >= 0.05000000074505806D || Math.abs(EntityFox.this.rotationPitch) >= 15.0F || !EntityFox.this.onGround)
                    && !EntityFox.this.isWalking();
        }

        @Override
        public boolean isInterruptible() {
            return false;
        }

        @Override
        public void startExecuting() {
            EntityFox fox = EntityFox.this;
            fox.setJumping(true);
            fox.setChasing(true);
            fox.setRollingHead(false);
            EntityLivingBase target = fox.getAttackTarget();
            fox.getLookHelper().setLookPositionWithEntity(target, 60.0F, 30.0F);
            Vec3 direction = Vec3.createVectorHelper(target.posX - fox.posX, target.posY - fox.posY, target.posZ - fox.posZ).normalize();
            fox.motionX += direction.xCoord * 0.8D;
            fox.motionY += 0.9D;
            fox.motionZ += direction.zCoord * 0.8D;
            fox.getNavigator().clearPathEntity();
        }

        @Override
        public void resetTask() {
            EntityFox.this.setCrouching(false);
            EntityFox.this.extraRollingHeight = 0.0F;
            EntityFox.this.lastExtraRollingHeight = 0.0F;
            EntityFox.this.setRollingHead(false);
            EntityFox.this.setChasing(false);
        }

        @Override
        public void updateTask() {
            EntityFox fox = EntityFox.this;
            EntityLivingBase target = fox.getAttackTarget();
            if (target != null) {
                fox.getLookHelper().setLookPositionWithEntity(target, 60.0F, 30.0F);
            }
            if (!fox.isWalking()) {
                double horizontalSq = fox.motionX * fox.motionX + fox.motionZ * fox.motionZ;
                if (fox.motionY * fox.motionY < 0.029999999329447746D && fox.rotationPitch != 0.0F) {
                    fox.rotationPitch = FoxMath.lerpAngle(fox.rotationPitch, 0.0F, 0.2F);
                } else {
                    double length = Math.sqrt(horizontalSq + fox.motionY * fox.motionY);
                    fox.rotationPitch = (float) (Math.signum(-fox.motionY) * Math.acos(Math.sqrt(horizontalSq) / length) * 57.2957763671875D);
                }
            }
            if (target != null && fox.getDistanceToEntity(target) <= 2.0F) {
                fox.attackEntityAsMob(target);
            } else if (fox.rotationPitch > 0.0F && fox.onGround && (float) fox.motionY != 0.0F
                    && fox.worldObj.getBlock(MathHelper.floor_double(fox.posX), MathHelper.floor_double(fox.posY),
                            MathHelper.floor_double(fox.posZ)) == Blocks.snow_layer) {
                fox.rotationPitch = 60.0F;
                fox.setAttackTarget(null);
                fox.setWalking(true);
            }
        }
    }

    private final class AISwim extends EntityAISwimming {
        AISwim() {
            super(EntityFox.this);
        }

        @Override
        public void startExecuting() {
            super.startExecuting();
            EntityFox.this.stopActions();
        }
    }

    private final class AIEscapeWhenNotAggressive extends EntityAIPanicWithTimeout {
        AIEscapeWhenNotAggressive(double speed) {
            super(EntityFox.this, speed);
        }

        @Override
        public boolean shouldExecute() {
            return !EntityFox.this.isAggressive() && super.shouldExecute();
        }
    }

    private final class AIEscapeWhenAggressiveAndWounded extends EntityAIPanicWithTimeout {
        AIEscapeWhenAggressiveAndWounded(double speed) {
            super(EntityFox.this, speed);
        }

        @Override
        public void startExecuting() {
            EntityFox.this.isFleeingNearDeath = true;
            super.startExecuting();
        }

        @Override
        public boolean shouldExecute() {
            return EntityFox.this.hasAbility(Ability.WOUNDED_AI) && EntityFox.this.isAggressive()
                    && EntityFox.this.getHealth() <= EntityFox.this.getMaxHealth() / 4.0F && super.shouldExecute();
        }

        @Override
        public void resetTask() {
            EntityFox.this.isFleeingNearDeath = false;
            super.resetTask();
        }
    }

    private final class AIStopWandering extends EntityAIBase {
        private int timer;

        AIStopWandering() {
            this.setMutexBits(FoxMath.MUTEX_LOOK | FoxMath.MUTEX_JUMP | FoxMath.MUTEX_MOVE);
        }

        @Override
        public boolean shouldExecute() {
            return EntityFox.this.isWalking();
        }

        @Override
        public boolean continueExecuting() {
            return this.shouldExecute() && this.timer > 0;
        }

        @Override
        public void startExecuting() {
            this.timer = 40;
        }

        @Override
        public void resetTask() {
            EntityFox.this.setWalking(false);
        }

        @Override
        public void updateTask() {
            --this.timer;
        }
    }

    private final class AIEatSweetBerries extends EntityAIMoveToTargetPos {
        private int timer;

        AIEatSweetBerries(double speed, int range, int maxYDifference) {
            super(EntityFox.this, speed, range, maxYDifference);
        }

        @Override
        public double getDesiredSquaredDistanceToTarget() {
            return 2.0D;
        }

        @Override
        public boolean shouldResetPath() {
            return this.tryingTime % 100 == 0;
        }

        @Override
        protected boolean isTargetPos(World world, int x, int y, int z) {
            return FoxBerryBushes.isRipeBush(world, x, y, z);
        }

        @Override
        public void updateTask() {
            if (this.hasReached()) {
                if (this.timer >= 40) {
                    this.eatSweetBerry();
                } else {
                    ++this.timer;
                }
            } else if (EntityFox.this.rand.nextFloat() < 0.05F) {
                EntityFox.this.playSound(SOUND_PREFIX + "sniff", 1.0F, 1.0F);
            }
            super.updateTask();
        }

        private void eatSweetBerry() {
            World world = EntityFox.this.worldObj;
            if (!world.getGameRules().getGameRuleBooleanValue("mobGriefing")
                    || !FoxBerryBushes.isBush(world, this.targetX, this.targetY, this.targetZ)) {
                return;
            }
            int age = world.getBlockMetadata(this.targetX, this.targetY, this.targetZ);
            int count = 1 + world.rand.nextInt(2) + (age == 3 ? 1 : 0);
            Item berries = FoxBerryBushes.berries();
            if (EntityFox.this.getHeldItem() == null) {
                EntityFox.this.setCurrentItemOrArmor(0, new ItemStack(berries));
                --count;
            }
            if (count > 0) {
                FoxBerryBushes.dropBerries(world, this.targetX, this.targetY, this.targetZ, new ItemStack(berries, count));
            }
            EntityFox.this.playSound("item.sweet_berries.pick_from_bush", 1.0F, 1.0F);
            world.setBlockMetadataWithNotify(this.targetX, this.targetY, this.targetZ, 1, 2);
        }

        @Override
        public boolean shouldExecute() {
            return !EntityFox.this.isPlayerSleeping() && super.shouldExecute();
        }

        @Override
        public void startExecuting() {
            this.timer = 0;
            EntityFox.this.setFoxSitting(false);
            super.startExecuting();
        }
    }

    /** Shared "is something worrying nearby" check of the sit-down and sleep tasks. */
    private abstract class AICalmDown extends EntityAIBase {
        private final TargetPredicate worriable = new TargetPredicate().setBaseMaxDistance(12.0D).includeHidden()
                .setPredicate((Predicate<EntityLivingBase>) EntityFox.this::isWorriable);

        protected boolean isAtFavoredLocation() {
            int x = MathHelper.floor_double(EntityFox.this.posX);
            int y = MathHelper.floor_double(EntityFox.this.boundingBox.maxY);
            int z = MathHelper.floor_double(EntityFox.this.posZ);
            return !EntityFox.this.worldObj.canBlockSeeTheSky(x, y, z) && EntityFox.this.getBlockPathWeight(x, y, z) >= 0.0F;
        }

        protected boolean canNotCalmDown() {
            List<EntityLivingBase> nearby = EntityFox.this.nearbyLiving();
            for (int i = 0; i < nearby.size(); i++) {
                EntityLivingBase entity = nearby.get(i);
                if (entity instanceof EntityLiving && EntityFox.this.isWithin(entity, 12.0D, 6.0D)
                        && this.worriable.test(EntityFox.this, entity)) {
                    return true;
                }
            }
            return false;
        }
    }

    private boolean isWorriable(EntityLivingBase entity) {
        if (entity instanceof EntityFox) {
            return false;
        }
        if (isChickenOrRabbit(entity) || entity instanceof EntityMob) {
            return true;
        }
        if (entity instanceof EntityTameable) {
            return !((EntityTameable) entity).isTamed();
        }
        if (entity instanceof EntityPlayer && ((EntityPlayer) entity).capabilities.isCreativeMode) {
            return false;
        }
        return !this.canTrust(entity.getUniqueID()) && !entity.isPlayerSleeping() && !entity.isSneaking();
    }

    private final class AISitDownAndLookAround extends AICalmDown {
        private double lookX;
        private double lookZ;
        private int timer;
        private int counter;

        AISitDownAndLookAround() {
            this.setMutexBits(FoxMath.MUTEX_MOVE | FoxMath.MUTEX_LOOK);
        }

        @Override
        public boolean shouldExecute() {
            // The 2% roll comes first: the idle check includes an entity scan.
            return EntityFox.this.rand.nextFloat() < 0.02F && this.isIdle();
        }

        private boolean isIdle() {
            EntityFox fox = EntityFox.this;
            return fox.getEntityToAttack() == null && !fox.isPlayerSleeping() && fox.getAttackTarget() == null
                    && fox.getNavigator().noPath() && !fox.isChasing() && !fox.isInSneakingPose()
                    && fox.getHealth() > fox.getMaxHealth() / 4.0F && !this.canNotCalmDown();
        }

        @Override
        public boolean continueExecuting() {
            return this.counter > 0 && this.isIdle();
        }

        @Override
        public void startExecuting() {
            this.chooseNewAngle();
            this.counter = 2 + EntityFox.this.rand.nextInt(3);
            EntityFox.this.setFoxSitting(true);
            EntityFox.this.getNavigator().clearPathEntity();
        }

        @Override
        public void resetTask() {
            EntityFox.this.setFoxSitting(false);
        }

        @Override
        public void updateTask() {
            if (--this.timer <= 0) {
                --this.counter;
                this.chooseNewAngle();
            }
            EntityFox fox = EntityFox.this;
            fox.getLookHelper().setLookPosition(fox.posX + this.lookX, fox.posY + fox.getEyeHeight(), fox.posZ + this.lookZ, 75.0F, 40.0F);
        }

        private void chooseNewAngle() {
            double angle = 6.283185307179586D * EntityFox.this.rand.nextDouble();
            this.lookX = Math.cos(angle);
            this.lookZ = Math.sin(angle);
            this.timer = 80 + EntityFox.this.rand.nextInt(20);
        }
    }

    private final class AIDelayedCalmDown extends AICalmDown {
        private int timer;

        AIDelayedCalmDown() {
            this.timer = EntityFox.this.rand.nextInt(140);
            this.setMutexBits(FoxMath.MUTEX_MOVE | FoxMath.MUTEX_LOOK | FoxMath.MUTEX_JUMP);
        }

        @Override
        public boolean shouldExecute() {
            EntityFox fox = EntityFox.this;
            return fox.moveStrafing == 0.0F && fox.onGround && fox.moveForward == 0.0F && (this.canCalmDown() || fox.isPlayerSleeping());
        }

        @Override
        public boolean continueExecuting() {
            return this.canCalmDown();
        }

        private boolean canCalmDown() {
            if (this.timer > 0) {
                --this.timer;
                return false;
            }
            return EntityFox.this.worldObj.isDaytime() && this.isAtFavoredLocation() && !this.canNotCalmDown();
        }

        @Override
        public void resetTask() {
            this.timer = EntityFox.this.rand.nextInt(140);
            EntityFox.this.stopActions();
        }

        @Override
        public void startExecuting() {
            EntityFox fox = EntityFox.this;
            fox.setFoxSitting(false);
            fox.setCrouching(false);
            fox.setRollingHead(false);
            fox.setJumping(false);
            fox.setSleeping(true);
            fox.getNavigator().clearPathEntity();
            fox.getMoveHelper().setMoveTo(fox.posX, fox.posY, fox.posZ, 0.0D);
        }
    }

    private final class AIAvoidDaylight extends EntityAIFleeSunModern {
        private int timer = 100;

        AIAvoidDaylight(double speed) {
            super(EntityFox.this, speed);
        }

        @Override
        public boolean shouldExecute() {
            EntityFox fox = EntityFox.this;
            if (fox.isPlayerSleeping() || fox.getAttackTarget() != null) {
                return false;
            }
            if (!fox.worldObj.isThundering()) {
                if (this.timer > 0) {
                    --this.timer;
                    return false;
                }
                this.timer = 100;
                if (!fox.worldObj.isDaytime()) {
                    return false;
                }
            }
            return fox.worldObj.canBlockSeeTheSky(MathHelper.floor_double(fox.posX), MathHelper.floor_double(fox.posY), MathHelper.floor_double(fox.posZ))
                    && this.targetShadedPos();
        }

        @Override
        public void startExecuting() {
            EntityFox.this.stopActions();
            super.startExecuting();
        }
    }

    /** Targets whoever just attacked a trusted player. */
    private final class AIDefendFriend extends EntityAITarget {
        private static final int TARGET_CHANCE = 10;
        private final TargetPredicate predicate;
        private EntityLivingBase offender;
        private int lastAttackedTime;

        AIDefendFriend() {
            super(EntityFox.this, false, false);
            // Tall grass blocks the view of such a short mob, so the offender need not be visible.
            this.predicate = new TargetPredicate().setBaseMaxDistance(this.getTargetDistance()).includeHidden()
                    .setPredicate((Predicate<EntityLivingBase>) entity -> entity instanceof EntityLiving && !EntityFox.this.canTrust(entity.getUniqueID()));
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            if (EntityFox.this.rand.nextInt(TARGET_CHANCE) != 0) {
                return false;
            }
            EntityPlayer friend = EntityFox.this.trustedPlayer(EntityFox.this.ownerUuid());
            if (friend == null) {
                friend = EntityFox.this.trustedPlayer(EntityFox.this.otherTrusted);
            }
            if (friend == null) {
                return false;
            }
            EntityFox.this.friend = friend;
            this.offender = friend.getAITarget();
            return friend.func_142015_aE() != this.lastAttackedTime && this.offender != null
                    && this.predicate.test(EntityFox.this, this.offender)
                    && EntityFox.this.isWithinHomeDistance(MathHelper.floor_double(this.offender.posX),
                            MathHelper.floor_double(this.offender.posY), MathHelper.floor_double(this.offender.posZ));
        }

        @Override
        public void startExecuting() {
            EntityFox.this.setAttackTarget(this.offender);
            if (EntityFox.this.friend != null) {
                this.lastAttackedTime = EntityFox.this.friend.func_142015_aE();
            }
            EntityFox.this.playSound(SOUND_PREFIX + "aggro", 1.0F, 1.0F);
            EntityFox.this.setAggressive(true);
            EntityFox.this.setSleeping(false);
            super.startExecuting();
        }

        @Override
        public void resetTask() {
            EntityFox.this.friend = null;
            super.resetTask();
        }
    }

    /** Vanilla EntityAIMate with the fox's offspring rules: the cub trusts the breeders and inherits experience. */
    private final class AIMate extends EntityAIBase {
        private final double speed;
        private EntityFox mate;
        private int spawnBabyDelay;

        AIMate(double speed) {
            this.speed = speed;
            this.setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            if (!EntityFox.this.isInLove()) {
                return false;
            }
            this.mate = this.findMate();
            return this.mate != null;
        }

        @Override
        public boolean continueExecuting() {
            return this.mate.isEntityAlive() && this.mate.isInLove() && this.spawnBabyDelay < 60;
        }

        @Override
        public void startExecuting() {
            EntityFox.this.stopActions();
            this.mate.stopActions();
        }

        @Override
        public void resetTask() {
            this.mate = null;
            this.spawnBabyDelay = 0;
        }

        @Override
        public void updateTask() {
            EntityFox.this.getLookHelper().setLookPositionWithEntity(this.mate, 10.0F, EntityFox.this.getVerticalFaceSpeed());
            EntityFox.this.getNavigator().tryMoveToEntityLiving(this.mate, this.speed);
            ++this.spawnBabyDelay;
            if (this.spawnBabyDelay >= 60 && EntityFox.this.getDistanceSqToEntity(this.mate) < 9.0D) {
                this.spawnBaby();
            }
        }

        private EntityFox findMate() {
            List<?> nearby = EntityFox.this.worldObj.getEntitiesWithinAABB(EntityFox.class, EntityFox.this.boundingBox.expand(8.0D, 8.0D, 8.0D));
            double closest = Double.MAX_VALUE;
            EntityFox found = null;
            for (int i = 0; i < nearby.size(); i++) {
                EntityFox candidate = (EntityFox) nearby.get(i);
                if (EntityFox.this.canMateWith(candidate) && EntityFox.this.getDistanceSqToEntity(candidate) < closest) {
                    found = candidate;
                    closest = EntityFox.this.getDistanceSqToEntity(candidate);
                }
            }
            return found;
        }

        private void spawnBaby() {
            EntityFox parent = EntityFox.this;
            EntityFox child = (EntityFox) parent.createChild(this.mate);
            if (child == null) {
                return;
            }
            EntityPlayer breeder = parent.func_146083_cb();
            EntityPlayer otherBreeder = this.mate.func_146083_cb();
            EntityPlayer credited = breeder;
            if (breeder != null) {
                child.addTrustedUuid(breeder.getUniqueID());
            } else {
                credited = otherBreeder;
            }
            if (otherBreeder != null && breeder != otherBreeder) {
                child.addTrustedUuid(otherBreeder.getUniqueID());
            }
            child.setExperience(Math.max(0.0F, (parent.getExperience() + this.mate.getExperience()) / 2.0F - parent.rand.nextFloat() * 10.0F));
            if (credited != null) {
                credited.triggerAchievement(StatList.field_151186_x);
            }
            parent.setGrowingAge(6000);
            this.mate.setGrowingAge(6000);
            parent.resetInLove();
            this.mate.resetInLove();
            child.setGrowingAge(-24000);
            child.setLocationAndAngles(parent.posX, parent.posY, parent.posZ, 0.0F, 0.0F);
            parent.worldObj.spawnEntityInWorld(child);
            parent.worldObj.setEntityState(parent, (byte) 18);
            if (parent.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
                parent.worldObj.spawnEntityInWorld(new EntityXPOrb(parent.worldObj, parent.posX, parent.posY, parent.posZ, parent.rand.nextInt(7) + 1));
            }
        }
    }

    private final class AIAttack extends EntityAIAttackOnCollide {
        private final double baseSpeed;

        AIAttack(double speed, boolean longMemory) {
            super(EntityFox.this, speed, longMemory);
            this.baseSpeed = speed;
        }

        @Override
        public void startExecuting() {
            EntityFox.this.setRollingHead(false);
            super.startExecuting();
        }

        @Override
        public void updateTask() {
            EntityFox fox = EntityFox.this;
            boolean strong = false;
            int aggression = fox.getTieredAbilityLevel(Ability.ESCALATE_AGRESSION, Ability.ESCALATE_AGRESSION_II);
            if (aggression > 0) {
                float deadness = MathHelper.clamp_float(1.0F - fox.getHealth() / (fox.getMaxHealth() / 2.0F), 0.0F, 1.0F);
                int baseChance = 12 - (aggression - 1) * 4;
                strong = fox.rand.nextInt(baseChance - (int) ((baseChance - 2) * deadness)) == 0;
                if (fox.friend != null && fox.friend.getHealth() < fox.friend.getMaxHealth() / 4.0F) {
                    strong = true;
                    fox.getNavigator().setSpeed(this.baseSpeed * 1.5D);
                }
            }
            ((EntityAIAttackOnCollideAccessor) (Object) this).riftflux$setLongMemory(!strong);
            super.updateTask();
        }

        @Override
        public boolean shouldExecute() {
            EntityFox fox = EntityFox.this;
            return !fox.isSittingPose() && !fox.isPlayerSleeping() && !fox.isInSneakingPose() && !fox.isWalking() && super.shouldExecute();
        }
    }

    private final class AIMoveToHunt extends EntityAIBase {
        AIMoveToHunt() {
            this.setMutexBits(FoxMath.MUTEX_MOVE | FoxMath.MUTEX_LOOK);
        }

        @Override
        public boolean shouldExecute() {
            EntityFox fox = EntityFox.this;
            if (fox.isPlayerSleeping() || fox.isInSneakingPose() || fox.isRollingHead() || fox.isJumping) {
                return false;
            }
            EntityLivingBase target = fox.getAttackTarget();
            return target != null && target.isEntityAlive() && isChickenOrRabbit(target) && fox.getDistanceSqToEntity(target) > 36.0D;
        }

        @Override
        public void startExecuting() {
            EntityFox.this.setFoxSitting(false);
            EntityFox.this.setWalking(false);
        }

        @Override
        public void resetTask() {
            EntityFox fox = EntityFox.this;
            EntityLivingBase target = fox.getAttackTarget();
            if (target != null && EntityFox.canJumpChase(fox, target)) {
                fox.setRollingHead(true);
                fox.setCrouching(true);
                fox.getNavigator().clearPathEntity();
                fox.getLookHelper().setLookPositionWithEntity(target, 75.0F, 40.0F);
            } else {
                fox.setRollingHead(false);
                fox.setCrouching(false);
            }
        }

        @Override
        public void updateTask() {
            EntityFox fox = EntityFox.this;
            EntityLivingBase target = fox.getAttackTarget();
            fox.getLookHelper().setLookPositionWithEntity(target, 75.0F, 40.0F);
            if (fox.getDistanceSqToEntity(target) <= 36.0D) {
                fox.setRollingHead(true);
                fox.setCrouching(true);
                fox.getNavigator().clearPathEntity();
            } else {
                fox.getNavigator().tryMoveToEntityLiving(target, 1.5D);
            }
        }
    }

    private class AIPickupItem extends EntityAIBase {
        AIPickupItem() {
            this.setMutexBits(FoxMath.MUTEX_MOVE);
        }

        @Override
        public boolean shouldExecute() {
            EntityFox fox = EntityFox.this;
            return fox.getHeldItem() == null && fox.getAttackTarget() == null && fox.getAITarget() == null
                    && fox.wantsToPickupItem() && fox.rand.nextInt(10) == 0 && this.canPickUpNearbyItemStack();
        }

        @Override
        public void updateTask() {
            this.moveToNearbyItemStack(true);
        }

        @Override
        public void startExecuting() {
            this.moveToNearbyItemStack(false);
        }

        protected double getFetchSpeed() {
            return 1.2000000476837158D;
        }

        protected final List<?> nearbyItems(IEntitySelector selector) {
            return EntityFox.this.worldObj.selectEntitiesWithinAABB(EntityItem.class, EntityFox.this.boundingBox.expand(8.0D, 8.0D, 8.0D), selector);
        }

        protected List<?> getNearbyItemStacks() {
            return this.nearbyItems(PICKABLE_DROP_FILTER);
        }

        protected void moveToNearbyItemStack(boolean onlyIfPreferred) {
            List<?> items = this.getNearbyItemStacks();
            if (!items.isEmpty()) {
                EntityItem item = (EntityItem) items.get(0);
                if (!onlyIfPreferred || EntityFox.this.getHeldItem() == null) {
                    EntityFox.this.getNavigator().tryMoveToEntityLiving(item, this.getFetchSpeed());
                }
            }
        }

        protected boolean canPickUpNearbyItemStack() {
            List<?> items = this.getNearbyItemStacks();
            return !items.isEmpty() && EntityFox.this.canPickupItem(((EntityItem) items.get(0)).getEntityItem());
        }
    }

    private final class AIPickupWeapon extends AIPickupItem {
        @Override
        public boolean shouldExecute() {
            EntityFox fox = EntityFox.this;
            if (!fox.hasAbility(Ability.SEARCH_WEAPON_WHEN_AGGRESSIVE)) {
                return false;
            }
            ItemStack held = fox.getHeldItem();
            if (fox.getHealth() < fox.getMaxHealth() / 2.0F && held != null && held.getItem() instanceof ItemFood) {
                return false;
            }
            if (fox.getAttackTarget() == null && fox.getAITarget() == null) {
                return false;
            }
            if (!fox.wantsToPickupItem()) {
                return false;
            }
            return (held == null || !(held.getItem() instanceof ItemSword || held.getItem() instanceof ItemTool)) && this.canPickUpNearbyItemStack();
        }

        @Override
        public void updateTask() {
            this.moveToNearbyItemStack(false);
        }

        @Override
        protected double getFetchSpeed() {
            return 1.6D;
        }

        @Override
        protected List<?> getNearbyItemStacks() {
            List<?> swords = this.nearbyItems(SWORD_DROP_FILTER);
            return !swords.isEmpty() ? swords : this.nearbyItems(TOOL_DROP_FILTER);
        }
    }

    private final class AIPickupItemWhenWounded extends AIPickupItem {
        @Override
        public boolean shouldExecute() {
            EntityFox fox = EntityFox.this;
            if (!fox.hasAbility(Ability.WOUNDED_AI)) {
                return false;
            }
            ItemStack held = fox.getHeldItem();
            boolean hungry = fox.getHealth() < fox.getMaxHealth() / 2.0F && (held == null || !(held.getItem() instanceof ItemFood));
            return hungry && fox.wantsToPickupItem() && this.canPickUpNearbyItemStack();
        }

        @Override
        public void updateTask() {
            this.moveToNearbyItemStack(false);
        }

        @Override
        protected double getFetchSpeed() {
            return FoxMath.lerp(1.0F - EntityFox.this.getHealth() / (EntityFox.this.getMaxHealth() / 2.0F), 1.2000000476837158D, 2.2D);
        }

        @Override
        protected List<?> getNearbyItemStacks() {
            return this.nearbyItems(FOOD_DROP_FILTER);
        }
    }
}
