package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.CreepsSide;
import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIFollowOwner;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageChangeTamedEntityName;
import com.voidsrift.riftflux.morecreeps.network.MessageOpenGuiPony;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * The 1.2.5 More Creeps Pony: bought as a baby from the Pony Girl, raised by feeding (wheat for hunger, water for
 * thirst, sweets for snacks), cured of sickness with Medicine, stacked on the owner's head while small, and ridden,
 * armoured, trained and levelled (to 50) once grown. Adults breed with a Love Potion.
 *
 * <p>State mapping: the shared wander state keeps its base meaning (0 stay, 1 wander, 2 fight and follow), which are
 * the 1.2.5 pony states 1, 2 and 0. The 1.2.5 love state 3 is the separate {@link #isInLove()} flag.</p>
 *
 * <p>Client-visible needs, growth and sickness ride the creep sync data. Growth, sickness and the icon timer advance
 * locally on both sides every tick; the server only marks the entity dirty when it changes them itself (feeding,
 * hunger, medicine) plus a periodic refresh while growing. One-shot visuals use entity status bytes.</p>
 */
public class EntityPony extends EntityCreepBaseOwnable {
    public static final String[] TEXTURES = {
            "textures/entity/pony01",
            "textures/entity/pony02",
            "textures/entity/pony03",
            "textures/entity/pony04",
            "textures/entity/pony05",
            "textures/entity/pony06",
            "textures/entity/pony07",
            "textures/entity/pony08",
            "textures/entity/pony09"
    };

    public static final int[] LEVEL_DAMAGE = {
            0, 50, 100, 250, 500, 800, 1200, 1700, 2200, 2700, 3300, 3900, 4700, 5400, 6200, 7000, 7900, 8800, 9750, 10750, 12500, 17500, 22500, 30000, 40000, 50000, 60000, 75000, 90000, 105000, 120000, 140000, 160000, 180000, 200000, 225000, 250000, 275000, 300000, 325000, 350000, 375000, 400000, 450000, 500000, 550000, 600000, 650000, 700000, 800000, 900000, 1000000
    };

    /** 1.2.5 per-breed multiplier for health, riding speed and jumps. */
    private static final float[] BREED_MULTIPLIER = {0.5F, 0.55F, 0.65F, 0.75F, 0.85F, 0.95F, 1.1F, 1.25F, 1.25F, 1.25F, 1.25F};

    public static final int MAX_LEVEL = 50;
    public static final int FLYING_BREED = 8;

    public static final int STATE_STAY = 0;
    public static final int STATE_WANDER = 1;
    public static final int STATE_FIGHT = 2;

    /** Commands of {@code MessagePonyCommand}: the four 1.2.5 command center buttons that change something. */
    public static final int COMMAND_SAVE = 0;
    public static final int COMMAND_FIGHT = 1;
    public static final int COMMAND_STAY = 2;
    public static final int COMMAND_WANDER = 3;

    /** Skills of {@code MessagePonyTrain}, in 1.2.5 button order. */
    public static final int SKILL_ATTACK = 0;
    public static final int SKILL_DEFEND = 1;
    public static final int SKILL_HEALING = 2;
    public static final int SKILL_SPEED = 3;

    /** Screens of {@code MessageOpenGuiPony}. */
    public static final int SCREEN_COMMAND = 0;
    public static final int SCREEN_TRAINING = 1;
    public static final int SCREEN_NAME = 2;

    /**
     * 1.2.5 particle sprites ({@code mod_MoreCreepsAndWeirdos.partBubble..partSkull}) as {@link CreepsEffects} part
     * indices, numbered in their 1.2.5 declaration order.
     */
    static final int PART_WHITE = 1;
    static final int PART_RED = 2;
    static final int PART_SKULL = 8;

    /** Converts 1.2.5 walking speed ({@code moveSpeed}, 0.7 for an ordinary mob) to the 1.7.10 movement attribute. */
    private static final double SPEED_SCALE = 0.25D / 0.7D;

    private static final byte STATUS_SMOKE = 40;
    private static final byte STATUS_SMOKE_PLAIN = 41;
    private static final byte STATUS_ATTACK_POSE = 42;

    private static final String SOUND_KISS = "morecreeps:ponykiss";
    private static final String SOUND_SICK = "morecreeps:ponysick";
    private static final String SOUND_GROWN_UP = "morecreeps:ponygrownup";
    private static final String SOUND_PRIVACY = "morecreeps:ponyprivacy";
    private static final String SOUND_ROMANCE_OVER = "morecreeps:ponyromanceover";
    private static final String SOUND_ATTACK = "morecreeps:ponyattack";
    private static final String SOUND_FULL = "morecreeps:ponyfull";
    private static final String SOUND_TRAIN = "morecreeps:ponytrain";
    private static final String SOUND_NO_EXPERIENCE = "morecreeps:ponynoexperience";
    private static final String[] SOUND_LEVEL_REQUIRED = {
            "morecreeps:pony5level", "morecreeps:pony10level", "morecreeps:pony15level", "morecreeps:pony20level"
    };
    private static final String SOUND_LOVE_POTION = "morecreeps:hotdogredstone";
    private static final String SOUND_WHOOSH = "morecreeps:hotdogwhoosh";

    // Client-visible state (sync data).
    private boolean adult;
    private int sicky;
    private int ponyBreed;
    private float ponySize = 0.25F;
    private float growth;
    private int hungry;
    private int thirsty;
    private int snacky;
    private boolean inLove;
    /** 1.2.5 {@code mod_MoreCreepsAndWeirdos.icontimer}, kept per pony: which need the baby icon shows. */
    private int iconTimer;

    // Server state.
    private int ponyBaseHealth;
    private float ponyBaseSpeed;
    private int hungryTimer;
    private int thirstyTimer;
    private int snackyTimer;
    private int loveCheck;
    private int loveTry;
    private EntityPony lovePartner;
    private boolean angry;
    private EntityLivingBase angryTarget;
    private int gallopTime;
    private boolean riderJumping;
    private boolean pendingReviveHealth;

    // Advanced locally on both sides.
    private double floatCycle;
    private int floatDir = 1;
    private int attackPoseTimer;

    public EntityPony(World world) {
        super(world);

        experienceValue = 2;
        ponyBreed = rand.nextInt(3);
        baseTexture = TEXTURES[ponyBreed];
        ponyBaseHealth = 6 + (int) (2.5F * BREED_MULTIPLIER[ponyBreed]);
        ponyBaseSpeed = 0.6F;
        ponySize = 0.25F;
        hungry = 50;
        thirsty = 35;
        snacky = 25;
        floatDir = 1;
        setWanderState(STATE_FIGHT);

        // 1.2.5 named every pony at birth.
        String[] names = getTamedNames();
        if (world != null && !world.isRemote && names.length > 0) {
            setCustomNameTag(names[rand.nextInt(names.length)]);
        }

        updateAttributes();
    }

    // ------------------------------------------------------------------------------------------------
    // Sync and NBT
    // ------------------------------------------------------------------------------------------------

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setBoolean("Adult", adult);
        tag.setInteger("Sicky", sicky);
        tag.setInteger("PonyBreed", ponyBreed);
        tag.setFloat("PonySize", ponySize);
        tag.setFloat("Growth", growth);
        tag.setInteger("Hungry", hungry);
        tag.setInteger("Thirsty", thirsty);
        tag.setInteger("Snacky", snacky);
        tag.setBoolean("InLove", inLove);
        tag.setInteger("IconTimer", iconTimer);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        adult = tag.getBoolean("Adult");
        sicky = tag.getInteger("Sicky");
        ponyBreed = clampBreed(tag.getInteger("PonyBreed"));
        ponySize = tag.getFloat("PonySize");
        growth = tag.getFloat("Growth");
        hungry = tag.getInteger("Hungry");
        thirsty = tag.getInteger("Thirsty");
        snacky = tag.getInteger("Snacky");
        inLove = tag.getBoolean("InLove");
        iconTimer = tag.getInteger("IconTimer");
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        NBTTagCompound props = new NBTTagCompound();
        writePonyData(props);
        compound.setTag("MoreCreepsPony", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        // Read first: the base classes recompute health from the pony base health while loading.
        readPonyData(compound.getCompoundTag("MoreCreepsPony"));
        super.readEntityFromNBT(compound);
        applyBreedTexture();
    }

    private void writePonyData(NBTTagCompound props) {
        props.setBoolean("Adult", adult);
        props.setInteger("Sicky", sicky);
        props.setInteger("PonyBreed", ponyBreed);
        props.setFloat("PonySize", ponySize);
        props.setFloat("Growth", growth);
        props.setInteger("Hungry", hungry);
        props.setInteger("Thirsty", thirsty);
        props.setInteger("Snacky", snacky);
        props.setInteger("HungryTimer", hungryTimer);
        props.setInteger("ThirstyTimer", thirstyTimer);
        props.setInteger("SnackyTimer", snackyTimer);
        props.setInteger("BaseHealth", ponyBaseHealth);
        props.setFloat("BaseSpeed", ponyBaseSpeed);
        props.setBoolean("InLove", inLove);
        props.setInteger("LoveTry", loveTry);
    }

    private void readPonyData(NBTTagCompound props) {
        if (props.hasKey("PonyBreed")) {
            ponyBreed = clampBreed(props.getInteger("PonyBreed"));
        }
        if (props.hasKey("Adult")) {
            adult = props.getBoolean("Adult");
        }
        if (props.hasKey("PonySize")) {
            ponySize = props.getFloat("PonySize");
        }
        if (props.hasKey("BaseHealth")) {
            ponyBaseHealth = props.getInteger("BaseHealth");
        }
        if (props.hasKey("BaseSpeed")) {
            ponyBaseSpeed = props.getFloat("BaseSpeed");
        }
        sicky = Math.max(0, props.getInteger("Sicky"));
        growth = props.getFloat("Growth");
        if (props.hasKey("Hungry")) {
            hungry = props.getInteger("Hungry");
            thirsty = props.getInteger("Thirsty");
            snacky = props.getInteger("Snacky");
        }
        hungryTimer = props.getInteger("HungryTimer");
        thirstyTimer = props.getInteger("ThirstyTimer");
        snackyTimer = props.getInteger("SnackyTimer");
        inLove = props.getBoolean("InLove");
        loveTry = props.getInteger("LoveTry");
        markSyncDirty();
    }

    private static int clampBreed(int breed) {
        return Math.max(0, Math.min(TEXTURES.length - 1, breed));
    }

    /** Tombstones keep the pony-only state (1.2.5 copied every field into the tombstone). */
    @Override
    public void onTombstoneCreate(NBTTagCompound compound) {
        writePonyData(compound);
    }

    @Override
    public void onRevive(NBTTagCompound compound) {
        readPonyData(compound);
        applyBreedTexture();
        updateAttributes();
        pendingReviveHealth = true;
    }

    /** A pony revived with a Life Gem comes back with 5 health, as in 1.2.5. */
    @Override
    public void setInitialHealth() {
        if (pendingReviveHealth) {
            pendingReviveHealth = false;
            setHealth(5.0F);
            return;
        }
        super.setInitialHealth();
    }

    @Override
    public boolean canBeRevived() {
        return adult;
    }

    // ------------------------------------------------------------------------------------------------
    // Getters used by the renderer, model and screens
    // ------------------------------------------------------------------------------------------------

    public boolean getAdult() {
        return adult;
    }

    public int getSicky() {
        return sicky;
    }

    public int getPonyBreed() {
        return ponyBreed;
    }

    public int getHungry() {
        return hungry;
    }

    public int getThirsty() {
        return thirsty;
    }

    public int getSnacky() {
        return snacky;
    }

    public int getIconTimer() {
        return iconTimer;
    }

    public boolean isInLove() {
        return inLove;
    }

    public boolean isAttackPose() {
        return attackPoseTimer > 0;
    }

    /** True for the winged ninth breed when {@link PonyConfig#FLYING_BREED} is on. */
    public boolean isFlyingBreed() {
        return ponyBreed == FLYING_BREED && PonyConfig.FLYING_BREED;
    }

    public float getBreedMultiplier() {
        return BREED_MULTIPLIER[ponyBreed];
    }

    /** 1.2.5 attack strength: 2, +1 per level, training (+2 for lessons 1-3, +4 for 4-5) and armor. */
    public int getAttackStrength() {
        int skill = getSkillAttack();
        int training = Math.min(skill, 3) * 2 + Math.max(0, skill - 3) * 4;
        int armorBonus;
        switch (getArmor()) {
            case 1:
                armorBonus = 1;
                break;
            case 2:
                armorBonus = 3;
                break;
            case 3:
                armorBonus = 2;
                break;
            case 4:
                armorBonus = 6;
                break;
            default:
                armorBonus = 0;
                break;
        }
        return 2 + (getLevel() - 1) + training + armorBonus;
    }

    @Override
    public float getModelSize() {
        return ponySize;
    }

    /** Grow and shrink rays change the pony size itself. */
    @Override
    protected void setModelSize(float value) {
        if (ponySize != value) {
            ponySize = value;
            markSyncDirty();
        }
    }

    @Override
    public int getLevelDamage() {
        return LEVEL_DAMAGE[Math.min(getLevel(), LEVEL_DAMAGE.length - 1)];
    }

    @Override
    public int getMaxLevel() {
        return MAX_LEVEL;
    }

    @Override
    public boolean canLevelUp() {
        return true;
    }

    @Override
    public boolean isTamable() {
        return true;
    }

    @Override
    protected String[] getTamedNames() {
        return MoreCreepsConfig.ponyNames;
    }

    // ------------------------------------------------------------------------------------------------
    // Attributes and texture
    // ------------------------------------------------------------------------------------------------

    private void applyBreedTexture() {
        baseTexture = TEXTURES[ponyBreed];
        updateTexture();
    }

    /** Sets the breed of a new pony (breeding), with the 1.2.5 starting health for that breed. */
    private void setInitialBreed(int breed) {
        ponyBreed = clampBreed(breed);
        ponyBaseHealth = 6 + (int) (2.5F * BREED_MULTIPLIER[ponyBreed]);
        applyBreedTexture();
        updateAttributes();
        setHealth(getMaxHealth());
        markSyncDirty();
    }

    /** Armor textures are the 1.2.5 upper-case suffixes: pony01L (leather), G (gold), I (iron), D (diamond). */
    @Override
    protected void updateTexture() {
        if (baseTexture == null || baseTexture.isEmpty()) {
            return;
        }
        switch (getArmor()) {
            case 1:
                setTexture(baseTexture + "L.png");
                break;
            case 2:
                setTexture(baseTexture + "G.png");
                break;
            case 3:
                setTexture(baseTexture + "I.png");
                break;
            case 4:
                setTexture(baseTexture + "D.png");
                break;
            default:
                setTexture(baseTexture + ".png");
                break;
        }
    }

    @Override
    protected void updateHealth() {
        // The base constructor runs this before the pony fields exist; the pony constructor repeats it.
        int base = Math.max(1, ponyBaseHealth);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(base + getArmorHealthBonus(getArmor()));
        syncUnspawnedHealth();
    }

    @Override
    protected void updateAttackStrength() {
        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(getAttackStrength());
    }

    @Override
    protected void updateMoveSpeed() {
        double speed = 0.0D;
        if (sicky <= 0) {
            speed = (ponyBaseSpeed + (getSpeedBoost() > 0 ? 0.5F : 0.0F)) * SPEED_SCALE;
        }
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(speed);
    }

    @Override
    public float getEyeHeight() {
        return height * 0.5F;
    }

    // ------------------------------------------------------------------------------------------------
    // AI
    // ------------------------------------------------------------------------------------------------

    @Override
    protected void initEntityAI() {
        clearAITasks();

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new AIPonyFight(this));
        tasks.addTask(3, new AIPonyChase(this));
        tasks.addTask(4, new AIPonyLove(this));
        tasks.addTask(5, new AIPonyFollowOwner(this));
        tasks.addTask(6, new AIPonyWander(this));
        tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(7, new EntityAILookIdle(this));

        targetTasks.addTask(1, new AIPonyDefendOwner(this));
    }

    /** Adults in FIGHT mode attack creatures that threaten their owner (1.2.5 wander state 0). */
    boolean canFight() {
        return adult && getWanderState() == STATE_FIGHT && !inLove && sicky <= 0
                && riddenByEntity == null && ridingEntity == null;
    }

    boolean canWander() {
        return riddenByEntity == null && ridingEntity == null && sicky <= 0 && (!adult || getWanderState() != STATE_STAY);
    }

    /** 1.2.5 sick ponies did not move at all. */
    @Override
    protected boolean isMovementBlocked() {
        return super.isMovementBlocked() || sicky > 0;
    }

    @Override
    public boolean canBeSteered() {
        return adult && riddenByEntity instanceof EntityPlayer;
    }

    @Override
    public boolean isRideable() {
        return adult;
    }

    // ------------------------------------------------------------------------------------------------
    // Spawning and despawning
    // ------------------------------------------------------------------------------------------------

    /** Ponies never spawn naturally; they come from the Pony Girl or from breeding. */
    @Override
    public boolean getCanSpawnHere() {
        return false;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
    }

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public int getTalkInterval() {
        return 80;
    }

    @Override
    protected void fall(float distance) {
        if (isFlyingBreed()) {
            return;
        }
        super.fall(distance);
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return riddenByEntity == null && super.isEntityInsideOpaqueBlock();
    }

    // ------------------------------------------------------------------------------------------------
    // Ticking
    // ------------------------------------------------------------------------------------------------

    @Override
    public void onUpdate() {
        // 1.2.5 paused needs, growth, sickness and romance while a pony was told to stay.
        if (getWanderState() != STATE_STAY) {
            if (isFlyingBreed() && motionY < -0.135D) {
                motionY = -0.135D;
            }
            tickSickness();
            if (!adult) {
                tickNeeds();
                tickGrowth();
            } else if (inLove) {
                tickLove();
            }
        }

        super.onUpdate();

        tickRiddenBob();

        if (worldObj.isRemote) {
            if (attackPoseTimer > 0) {
                attackPoseTimer--;
            }
        } else if (ridingEntity != null && !(ridingEntity instanceof EntityPlayer || ridingEntity instanceof EntityGuineaPig
                || ridingEntity instanceof EntityHotdog || ridingEntity instanceof EntityPony || ridingEntity instanceof EntityPonyCloud)) {
            // 1.2.5 only let ponies sit on players, other pets, ponies and the delivery cloud.
            dismountRidingEntity();
        }

        if (iconTimer++ >= 1000) {
            iconTimer = 0;
        }

        ignoreFrustumCheck = ponySize > 1.0F;
    }

    private void tickSickness() {
        if (sicky > 0) {
            sicky--;
            if (!adult) {
                if (sicky % 200 == 0 && sicky > 0) {
                    if (ponySize > 0.11F) {
                        ponySize -= 0.00162235F;
                    }
                    hurtTime = 45;
                    maxHurtTime = 45;
                }
                if (rand.nextInt(15) == 0) {
                    if (worldObj.isRemote) {
                        spawnSickParticles();
                    } else if (rand.nextInt(200) == 0) {
                        playSound(SOUND_KISS, 1.0F, getPonyPitch());
                    }
                }
            }
            if (sicky == 0 && !worldObj.isRemote) {
                updateMoveSpeed();
            }
        } else if (!worldObj.isRemote && !adult && riddenByEntity == null && ridingEntity == null
                && PonyConfig.SICKNESS_CHANCE > 0 && rand.nextInt(PonyConfig.SICKNESS_CHANCE) == 0) {
            sicky = rand.nextInt(2000) + 3000;
            growth = 0.0F;
            updateMoveSpeed();
            getNavigator().clearPathEntity();
            playSound(SOUND_SICK, 1.0F, getPonyPitch());
            markSyncDirty();
        }
    }

    private void spawnSickParticles() {
        int count = rand.nextInt(15) + 5;
        for (int i = 0; i < count; i++) {
            worldObj.spawnParticle("reddust",
                    posX + (rand.nextFloat() - rand.nextFloat()) * 0.412F,
                    posY + 0.35F,
                    posZ + (rand.nextFloat() - rand.nextFloat()) * 0.412F,
                    (rand.nextFloat() - rand.nextFloat()) * 0.112F, 2.455E-4D, (rand.nextFloat() - rand.nextFloat()) * 0.111F);
        }
        double xHeading = -MathHelper.sin(rotationYaw * (float) Math.PI / 180.0F);
        double zHeading = MathHelper.cos(rotationYaw * (float) Math.PI / 180.0F);
        CreepsEffects.spawn(worldObj, CreepsEffects.Effect.BUBBLES,
                posX + xHeading * 0.4D, posY + 0.75D, posZ + zHeading * 0.5D, 0.0D, 0.0D, 0.0D,
                PART_SKULL, 1.0F, rand.nextInt(5) + 1, 0.0F, 0.0F);
    }

    /** Baby hunger, thirst and snack needs (server). Unmet needs hurt and shrink the pony. */
    private void tickNeeds() {
        if (worldObj.isRemote) {
            return;
        }
        if (hungryTimer++ > 100) {
            if (hungry++ > 100) {
                hungry -= rand.nextInt(25) + 5;
                neglect();
            }
            hungryTimer = 0;
            markSyncDirty();
        }
        if (thirstyTimer++ > 200) {
            if (thirsty++ > 100) {
                thirsty -= rand.nextInt(25) + 5;
                neglect();
            }
            thirstyTimer = 0;
            markSyncDirty();
        }
        if (snackyTimer++ > 300) {
            if (snacky++ > 100) {
                snacky -= rand.nextInt(25) + 5;
                neglect();
            }
            snackyTimer = 0;
            markSyncDirty();
        }
    }

    private void neglect() {
        attackEntityFrom(DamageSource.starve, 1.0F);
        if (ponySize > 0.25F) {
            ponySize -= 0.0222F;
        }
    }

    /** Stored food turns into size on both sides; the server grows the pony up at full size. */
    private void tickGrowth() {
        if (growth > 0.0F) {
            ponySize += 1.885E-5F * PonyConfig.GROWTH_RATE;
            growth -= 4.5425E-5F * PonyConfig.GROWTH_RATE;
            if (!worldObj.isRemote) {
                if (ponySize > 1.05F && ridingEntity == null) {
                    growUp();
                } else if (ticksExisted % 100 == 0) {
                    markSyncDirty();
                }
            }
        }
        if (growth < 0.0F) {
            growth = 0.0F;
        }
    }

    private void growUp() {
        worldObj.setEntityState(this, STATUS_SMOKE);
        ponySize = 1.1F;
        growth = 0.0F;
        adult = true;
        ponyBaseHealth += ponyBaseHealth + (int) BREED_MULTIPLIER[ponyBreed];
        updateAttributes();
        playSound(SOUND_GROWN_UP, 1.0F, getPonyPitch());
        markSyncDirty();

        EntityPlayer owner = getOwnerPlayer();
        if (owner != null) {
            owner.addChatMessage(new ChatComponentTranslation("entity.morecreeps.pony.grownup", getCommandSenderName()));
            MoreCreepsAchievements.progress(owner, MoreCreepsAchievements.COUNT_PONIES_RAISED, new int[]{1, 5, 10},
                    MoreCreepsAchievements.horse1, MoreCreepsAchievements.horse5, MoreCreepsAchievements.horse10);
        }
    }

    private void tickLove() {
        if (rand.nextInt(15) == 0) {
            if (worldObj.isRemote) {
                worldObj.spawnParticle("heart",
                        posX + rand.nextFloat() * width * 2.0F - width,
                        posY + 0.5D + rand.nextFloat() * height,
                        posZ + rand.nextFloat() * width * 2.0F - width,
                        rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
            } else if (rand.nextInt(5) == 0) {
                playSound(SOUND_KISS, 1.0F, getPonyPitch());
            }
        }

        if (worldObj.isRemote || loveCheck-- >= 0) {
            return;
        }
        loveCheck = rand.nextInt(200) + 100;

        EntityPlayer watcher = worldObj.getClosestPlayerToEntity(this, 10.0D);
        if (watcher != null) {
            worldObj.playSoundAtEntity(watcher, SOUND_PRIVACY, 1.0F, getPonyPitch());
            watcher.addChatMessage(new ChatComponentTranslation("entity.morecreeps.pony.privacy"));
            return;
        }

        @SuppressWarnings("unchecked")
        List<EntityPony> nearby = worldObj.getEntitiesWithinAABB(EntityPony.class,
                AxisAlignedBB.getBoundingBox(posX, posY, posZ, posX + 1.0D, posY + 1.0D, posZ + 1.0D).expand(7.0D, 7.0D, 7.0D));
        if (nearby.size() > 2) {
            sendOwnerMessage("entity.morecreeps.pony.crowded");
            return;
        }

        for (EntityPony partner : nearby) {
            // 1.2.5 also paired a pony with itself, so a lone pony could breed.
            if (partner == this || !partner.inLove || !partner.adult || getDistanceToEntity(partner) >= 5.0F) {
                continue;
            }
            lovePartner = partner;
            partner.lovePartner = this;
            if (rand.nextInt(25) == 0) {
                breedWith(partner);
                return;
            }
            if (loveTry++ > 25) {
                playSound(SOUND_ROMANCE_OVER, 1.0F, getPonyPitch());
                sendOwnerMessage("entity.morecreeps.pony.breedcancel");
                partner.endLove();
                endLove();
                return;
            }
        }
    }

    /**
     * 1.2.5 foal rule: roll up to the sum of both parents' breeds plus one, cap at the ninth breed and step one breed
     * down. 1.2.5 left an empty "one in ten" branch for the top roll, so the winged breed could never be bred and a
     * zero roll crashed; here a top roll keeps the winged breed one time in ten and the result never drops below 0.
     */
    private void breedWith(EntityPony partner) {
        EntityPony foal = new EntityPony(worldObj);
        foal.setLocationAndAngles(posX + 1.0D, posY, posZ + 1.0D, rotationYaw, 0.0F);
        int roll = rand.nextInt(ponyBreed + partner.ponyBreed + 2);
        if (roll > FLYING_BREED) {
            roll = FLYING_BREED;
        }
        int breed = roll == FLYING_BREED && PonyConfig.FLYING_BREED && rand.nextInt(10) == 0 ? FLYING_BREED : Math.max(0, roll - 1);
        foal.setInitialBreed(breed);
        if (getOwnerId() != null) {
            foal.setOwner(getOwnerId());
        }
        foal.setWanderState(STATE_FIGHT);
        worldObj.spawnEntityInWorld(foal);

        worldObj.setEntityState(this, STATUS_SMOKE);
        partner.endLove();
        endLove();
    }

    private void endLove() {
        if (inLove) {
            inLove = false;
            markSyncDirty();
        }
        lovePartner = null;
        loveTry = 0;
        setWanderState(STATE_FIGHT);
    }

    private void startLove() {
        if (!inLove) {
            inLove = true;
            markSyncDirty();
        }
        loveTry = 0;
        loveCheck = 0;
        setAttackTarget(null);
    }

    private void sendOwnerMessage(String key) {
        EntityPlayer owner = getOwnerPlayer();
        if (owner != null) {
            owner.addChatMessage(new ChatComponentTranslation(key));
        }
    }

    /** 1.2.5 rider bob: while carrying a player and moving, the saddle rises and falls. */
    private void tickRiddenBob() {
        if (!(riddenByEntity instanceof EntityPlayer)) {
            return;
        }
        double dx = posX - prevPosX;
        double dz = posZ - prevPosZ;
        if (dx * dx + dz * dz < 1.0E-4D) {
            return;
        }
        if (floatDir > 0) {
            floatCycle += 0.036F;
            if (floatCycle > 0.105F) {
                floatDir = -1;
                fallDistance -= 1.5F;
            }
        } else {
            floatCycle -= 0.018F;
            if (floatCycle < -0.105F) {
                floatDir = 1;
                fallDistance -= 1.5F;
            }
        }
    }

    @Override
    public void onLivingUpdate() {
        if (sicky > 0) {
            motionX = 0.0D;
            motionZ = 0.0D;
        }

        super.onLivingUpdate();

        if (isInWater()) {
            motionY += 0.2288F;
            double boost = Math.max(1.0D, getSkillSpeed() / 2.5D);
            motionX *= boost;
            motionZ *= boost;
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        switch (id) {
            case STATUS_SMOKE:
                spawnSmoke(false);
                break;
            case STATUS_SMOKE_PLAIN:
                spawnSmoke(true);
                break;
            case STATUS_ATTACK_POSE:
                attackPoseTimer = 5;
                break;
            default:
                super.handleHealthUpdate(id);
                break;
        }
    }

    /** 1.2.5 {@code smoke()} (hearts and puffs) and {@code smokePlain()} (puffs only). Client world. */
    private void spawnSmoke(boolean plain) {
        if (!plain) {
            for (int i = 0; i < 7; i++) {
                worldObj.spawnParticle("heart",
                        posX + rand.nextFloat() * width * 2.0F - width,
                        posY + 0.5D + rand.nextFloat() * height,
                        posZ + rand.nextFloat() * width * 2.0F - width,
                        rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
            }
        }
        int layers = plain ? 4 : 2;
        int puffs = plain ? 10 : 5;
        for (int k = 0; k < layers; k++) {
            for (int j = 0; j < puffs; j++) {
                worldObj.spawnParticle("explode",
                        posX + rand.nextFloat() * width * 2.0F - width,
                        posY + rand.nextFloat() * height + k,
                        posZ + rand.nextFloat() * width * 2.0F - width,
                        rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
            }
        }
    }

    private float getPonyPitch() {
        return (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F;
    }

    // ------------------------------------------------------------------------------------------------
    // Riding
    // ------------------------------------------------------------------------------------------------

    /**
     * A baby carried by a player sits on top of the player's head. The player places its rider at
     * {@code posY + getMountedYOffset() + rider.getYOffset()}; working back from the head top (the hitbox top) keeps
     * this right on both sides, where a player's posY is at the feet on the server and at the eyes on the client. The
     * fixed 1.2.5 offset (1.05 below the eye-level seat) put the pony inside the player's head, out of reach.
     */
    @Override
    public double getYOffset() {
        if (ridingEntity instanceof EntityPlayer) {
            return ridingEntity.boundingBox.maxY - ridingEntity.posY - ridingEntity.getMountedYOffset();
        }
        return yOffset;
    }

    /** 1.2.5: a player rider's eyes 2.05 above the hooves minus the gallop bob; stacked babies sit on the back. */
    @Override
    public void updateRiderPosition() {
        if (riddenByEntity instanceof EntityPlayer) {
            riddenByEntity.setPosition(posX, posY + 2.05F - floatCycle, posZ);
        } else if (riddenByEntity instanceof EntityPony) {
            riddenByEntity.setPosition(posX, posY + ponySize, posZ);
        } else {
            super.updateRiderPosition();
        }
    }

    /**
     * 1.2.5 riding: the rider's keys drive the pony at its breed speed with gallop hops; the ninth breed rises while
     * jump is held. Like vanilla horses, the server moves the pony and the client follows its position.
     */
    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (adult && riddenByEntity instanceof EntityPlayer) {
            EntityPlayer rider = (EntityPlayer) riddenByEntity;

            prevRotationYaw = rotationYaw = rider.rotationYaw;
            rotationPitch = 0.0F;
            setRotation(rotationYaw, rotationPitch);
            rotationYawHead = renderYawOffset = rotationYaw;

            if (!worldObj.isRemote) {
                float mult = getBreedMultiplier();
                boolean flying = isFlyingBreed();
                float riderForward = rider.moveForward;
                float riderStrafe = rider.moveStrafing;
                boolean moving = riderForward != 0.0F || riderStrafe != 0.0F;
                boolean jumpKey = CreepsSide.isJumpKeyDown(rider);

                if (flying) {
                    if (jumpKey) {
                        motionY += 0.0987004F * mult;
                    }
                } else if (onGround && moving) {
                    motionY += 0.1710004F * mult;
                }

                if (!moving) {
                    riderJumping = false;
                    gallopTime = 0;
                }

                if (riderForward != 0.0F) {
                    double yaw = rotationYaw * Math.PI / 180.0D;
                    double direction = riderForward > 0.0F ? 1.0D : -1.0D;
                    // 1.2.5 capped the gallop at 0.13 and multiplied it by 1.95 times the breed multiplier.
                    double speed = 0.13D * 1.95D * mult * direction;
                    motionX = -Math.sin(yaw) * speed;
                    motionZ = Math.cos(yaw) * speed;

                    if (gallopTime++ > 10) {
                        gallopTime = 0;
                        playSound(isInWater() ? CreepsSounds.giraffeSplashSound : CreepsSounds.giraffeGallopSound, getSoundVolume(), 1.0F);
                    }
                }

                if (onGround && !riderJumping && jumpKey) {
                    riderJumping = true;
                    motionY += 0.39F * mult;
                }

                setAIMoveSpeed(0.1F);
                super.moveEntityWithHeading(riderStrafe, riderForward);
            }

            updateRiddenLimbSwing();
            return;
        }

        super.moveEntityWithHeading(strafe, forward);
    }

    /** Limb animation on the client, which does not run the movement of a ridden pony itself. */
    private void updateRiddenLimbSwing() {
        if (!worldObj.isRemote) {
            return;
        }
        prevLimbSwingAmount = limbSwingAmount;
        double dx = posX - prevPosX;
        double dz = posZ - prevPosZ;
        float movement = MathHelper.sqrt_double(dx * dx + dz * dz) * 4.0F;
        if (movement > 1.0F) {
            movement = 1.0F;
        }
        limbSwingAmount += (movement - limbSwingAmount) * 0.4F;
        limbSwing += limbSwingAmount;
    }

    // ------------------------------------------------------------------------------------------------
    // Combat
    // ------------------------------------------------------------------------------------------------

    /**
     * 1.2.5 {@code attackEntity}: on the ground the pony pounces at its target; in the air within 3.2 blocks it
     * strikes with the ordinary mob hit (every 20 ticks) plus a level-based bonus hit that earns experience.
     */
    void ponyAttack(EntityLivingBase target, float distance) {
        if (onGround) {
            double dx = target.posX - posX;
            double dz = target.posZ - posZ;
            float f = MathHelper.sqrt_double(dx * dx + dz * dz);
            if (f > 0.0F) {
                motionX = dx / f * 0.5D * 0.8800000119209289D + motionX * 0.2F;
                motionZ = dz / f * 0.5D * 0.8800000119209289D + motionZ * 0.2F;
            }
            motionY = 0.42D;
            return;
        }
        if (distance >= 3.2F) {
            return;
        }

        if (rand.nextInt(5) == 0) {
            playSound(SOUND_ATTACK, 1.0F, getPonyPitch());
        }
        worldObj.setEntityState(this, STATUS_ATTACK_POSE);

        int strength = getAttackStrength();
        if (attackTime <= 0 && distance < 2.0F && target.boundingBox.maxY > boundingBox.minY && target.boundingBox.minY < boundingBox.maxY) {
            attackTime = 20;
            target.attackEntityFrom(DamageSource.causeMobDamage(this), strength);
        }

        int hitChance = Math.max(5, 1 + getLevel() * 5 + getSkillAttack() * 4);
        if (rand.nextInt(100) < hitChance && target.isEntityAlive()) {
            if (MoreCreepsConfig.blood && !(target instanceof EntityCreepBase && !((EntityCreepBase) target).canBleed())) {
                CreepsEffects.spawn(worldObj, CreepsEffects.Effect.BLOOD, target.posX, target.boundingBox.minY + 1.0D, target.posZ,
                        0.0D, 0.0D, 0.0D, PART_RED, 0.255F, 10, 0.0F, 0.0F);
            }
            float damageDealt = Math.max(1.0F, strength * 0.25F);
            if (target.getHealth() - damageDealt <= 0.0F) {
                worldObj.playSoundAtEntity(target, CreepsSounds.hotdogKillSound, 1.0F, 1.0F);
            }
            target.attackEntityFrom(DamageSource.causeMobDamage(this), (int) damageDealt);
            addPonyExperience((int) (damageDealt * 1.5D + getSkillAttack()));
        }

        double xHeading = -MathHelper.sin(rotationYaw * (float) Math.PI / 180.0F);
        double zHeading = MathHelper.cos(rotationYaw * (float) Math.PI / 180.0F);
        target.motionX = xHeading * 0.15F;
        target.motionZ = zHeading * 0.15F;
    }

    private void addPonyExperience(int amount) {
        setTotalDamage(getTotalDamage() + amount);
        setExperience(getExperience() + amount);
        if (getTotalDamage() > getLevelDamage() && getLevel() < MAX_LEVEL) {
            levelUp();
        }
    }

    private void levelUp() {
        int newLevel = getLevel() + 1;
        setLevel(newLevel);
        setTotalDamage(0);
        ponyBaseSpeed += 0.025F;
        ponyBaseHealth += rand.nextInt(4) + 1;
        updateAttributes();

        EntityPlayer owner = getOwnerPlayer();
        if (owner != null) {
            if (newLevel == 5) {
                MoreCreepsAchievements.grant(owner, MoreCreepsAchievements.ponyLevel5);
            } else if (newLevel == 10) {
                MoreCreepsAchievements.grant(owner, MoreCreepsAchievements.ponyLevel10);
            } else if (newLevel == 25) {
                MoreCreepsAchievements.grant(owner, MoreCreepsAchievements.ponyLevel25);
            } else if (newLevel == 50) {
                MoreCreepsAchievements.grant(owner, MoreCreepsAchievements.ponyLevel50);
            }
            owner.addChatMessage(new ChatComponentTranslation("entity.morecreeps.level_increase", getCommandSenderName(), newLevel));
        }
        playSound(CreepsSounds.guineaPigLevelUpSound, 1.0F, getPonyPitch());
    }

    /** The AI only attacks through {@link #ponyAttack}; babies merely nuzzle whatever they chase. */
    @Override
    public boolean attackEntityAsMob(Entity entity) {
        return false;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (riddenByEntity != null && attacker instanceof EntityPlayer) {
            return false;
        }
        // 1.2.5 sick ponies cannot be hurt.
        if (sicky > 0 || isEntityInvulnerable()) {
            return false;
        }

        if (rand.nextInt(100) < getSkillDefend() * 10) {
            amount -= 1.0F;
            if (getSkillDefend() == 5) {
                amount -= 1.0F;
            }
            playSound(SOUND_WHOOSH, 1.0F, 1.0F);
        }
        if (amount < 1.0F) {
            amount = 1.0F;
        }
        Entity immediate = source.getSourceOfDamage();
        if (immediate != null && !(immediate instanceof EntityPlayer) && !(immediate instanceof EntityArrow)) {
            amount = (int) (amount + 1.0F) / 2;
        }

        if (!super.attackEntityFrom(source, amount)) {
            return false;
        }

        if (!adult) {
            // "Do not throw eggs at Ponies!": babies (and nearby babies) chase whoever hurt one.
            if (!angry && attacker instanceof EntityLivingBase && attacker != this) {
                EntityLivingBase living = (EntityLivingBase) attacker;
                if (attacker instanceof EntityPlayer) {
                    angry = true;
                }
                angryTarget = living;
                @SuppressWarnings("unchecked")
                List<EntityPony> babies = worldObj.getEntitiesWithinAABB(EntityPony.class,
                        AxisAlignedBB.getBoundingBox(posX, posY, posZ, posX + 1.0D, posY + 1.0D, posZ + 1.0D).expand(16.0D, 4.0D, 16.0D));
                for (EntityPony baby : babies) {
                    if (baby.adult || baby.angryTarget != null) {
                        continue;
                    }
                    baby.angryTarget = living;
                    if (attacker instanceof EntityPlayer) {
                        baby.angry = true;
                    }
                }
            }
        } else if (attacker instanceof EntityLivingBase && !(attacker instanceof EntityPlayer) && attacker != this
                && getWanderState() == STATE_FIGHT) {
            setAttackTarget((EntityLivingBase) attacker);
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------
    // Interaction
    // ------------------------------------------------------------------------------------------------

    @Override
    protected boolean interact(EntityPlayer player) {
        if (!isEntityAlive()) {
            return false;
        }

        boolean owner = !isTamed() || isPlayerOwner(player);
        ItemStack stack = player.inventory.getCurrentItem();

        if (player.isSneaking()) {
            if (!checkOwner(player, owner)) {
                return true;
            }
            adopt(player);
            // 1.2.5 only showed the command center for adults; the unused name screen serves babies.
            openScreen(player, adult ? SCREEN_COMMAND : SCREEN_NAME);
            return true;
        }

        if (stack == null) {
            if (!checkOwner(player, owner)) {
                return true;
            }
            adopt(player);
            return adult ? tryRide(player) : toggleOnHead(player);
        }

        Item item = stack.getItem();

        if (item == CreepsItems.medicine && sicky > 0) {
            if (!worldObj.isRemote) {
                adopt(player);
                worldObj.setEntityState(this, STATUS_SMOKE);
                sicky = Math.max(0, sicky - 1000);
                if (sicky == 0) {
                    updateMoveSpeed();
                }
                markSyncDirty();
                consumeHeldItem(player, stack);
            }
            return true;
        }

        if (sicky > 0) {
            return false;
        }

        if (item == Items.water_bucket) {
            if (!worldObj.isRemote) {
                adopt(player);
                feedWater(player);
            }
            return true;
        }
        if (isSnack(item)) {
            if (!worldObj.isRemote) {
                adopt(player);
                consumeHeldItem(player, stack);
                feedSnack();
            }
            player.swingItem();
            return true;
        }
        if (item == Items.wheat) {
            if (!worldObj.isRemote) {
                adopt(player);
                consumeHeldItem(player, stack);
                feedWheat();
            }
            player.swingItem();
            return true;
        }

        if (!isOwnerItem(item)) {
            return false;
        }
        if (!checkOwner(player, owner)) {
            return true;
        }
        if (!worldObj.isRemote) {
            adopt(player);
            useOwnerItem(player, stack, item);
        }
        return true;
    }

    private boolean checkOwner(EntityPlayer player, boolean owner) {
        if (!owner && !worldObj.isRemote) {
            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.pony.notowner"));
        }
        return owner;
    }

    /** Every 1.2.5 pony belonged to the (only) player; an ownerless pony belongs to whoever first tends it. */
    private void adopt(EntityPlayer player) {
        if (!worldObj.isRemote && !isTamed()) {
            setOwner(player);
        }
    }

    private void openScreen(EntityPlayer player, int screen) {
        if (!worldObj.isRemote && player instanceof EntityPlayerMP) {
            CreepsNetwork.CHANNEL.sendTo(new MessageOpenGuiPony(getEntityId(), screen), (EntityPlayerMP) player);
        }
    }

    private boolean tryRide(EntityPlayer player) {
        if (worldObj.isRemote) {
            return true;
        }
        if (ponySize < 1.0F) {
            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.pony.toosmall"));
        } else if (player.riddenByEntity != null) {
            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.pony.unmount"));
        } else if (riddenByEntity == null) {
            rotationYaw = player.rotationYaw;
            rotationPitch = player.rotationPitch;
            player.fallDistance = -5.0F;
            player.mountEntity(this);
        }
        return true;
    }

    /** 1.2.5 baby stacking: a click adds the pony on top of the player's stack, or takes the top one off. */
    private boolean toggleOnHead(EntityPlayer player) {
        if (player.ridingEntity != null) {
            if (!worldObj.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.pony.pickupriding"));
            }
            return true;
        }
        if (worldObj.isRemote) {
            return true;
        }

        Entity top = player;
        int depth = 0;
        while (top.riddenByEntity != null && top.riddenByEntity != top && depth < 20) {
            top = top.riddenByEntity;
            depth++;
        }
        if (depth >= 20) {
            return true;
        }

        if (isRidingStackOf(player)) {
            if (top != player) {
                top.fallDistance = -25.0F;
                if (top instanceof EntityCreepBase) {
                    ((EntityCreepBase) top).dismountRidingEntity();
                } else {
                    top.mountEntity(null);
                }
                playSound(CreepsSounds.ponySound, 1.0F, getPonyPitch());
            }
        } else if (top != this) {
            rotationYaw = top.rotationYaw;
            startRiding(top, true);
            playSound(CreepsSounds.ponySound, 1.0F, getPonyPitch());
        }
        return true;
    }

    private void consumeHeldItem(EntityPlayer player, ItemStack stack) {
        if (player.capabilities.isCreativeMode) {
            return;
        }
        stack.stackSize--;
        if (stack.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
        }
    }

    private void replaceHeldItem(EntityPlayer player, Item replacement) {
        if (!player.capabilities.isCreativeMode) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(replacement));
        }
    }

    private static boolean isSnack(Item item) {
        return item != null && (item == CreepsItems.hardCandy || item == Items.cookie || item == CreepsItems.cupcake
                || item == Items.cake || item == CreepsItems.donut || item == CreepsItems.lolly || item == CreepsItems.sundae
                || item == CreepsItems.popsicle || item == CreepsItems.gum);
    }

    private static boolean isOwnerItem(Item item) {
        return item == CreepsItems.lovePotion || item == Items.book || item == Items.paper || item == CreepsItems.guineaPigRadio
                || item == Item.getItemFromBlock(Blocks.yellow_flower) || item == Item.getItemFromBlock(Blocks.red_flower)
                || item == Items.reeds || item instanceof ItemArmor;
    }

    private void feedWater(EntityPlayer player) {
        worldObj.setEntityState(this, STATUS_SMOKE);
        replaceHeldItem(player, Items.bucket);
        if (!adult) {
            growth += Math.min(0.02185F, 0.02185F * (thirsty / 25.0F));
        }
        thirsty -= 25;
        if (thirsty < 0) {
            thirsty = 0;
            playFull(2.8F);
        }
        iconTimer = 50;
        playSound(CreepsSounds.ponyDrink, 1.0F, getPonyPitch());
        markSyncDirty();
    }

    private void feedSnack() {
        worldObj.setEntityState(this, STATUS_SMOKE);
        if (!adult) {
            growth += Math.min(0.0294F, 0.0294F * (snacky / 10.0F));
        }
        snacky -= 15;
        if (snacky < 0) {
            snacky = 0;
            playFull(2.0F);
        }
        iconTimer = 100;
        playSound(CreepsSounds.hotdogEatSound, 1.0F, getPonyPitch());
        markSyncDirty();
    }

    private void feedWheat() {
        worldObj.setEntityState(this, STATUS_SMOKE);
        if (adult) {
            addHealth(rand.nextInt(9) + 1);
        } else {
            growth += Math.min(0.02814F, 0.02814F * (hungry / 10.0F));
        }
        hungry -= 10;
        if (hungry < 0) {
            hungry = 0;
            playFull(2.0F);
        }
        iconTimer = 0;
        playSound(CreepsSounds.hotdogEatSound, 1.0F, getPonyPitch());
        markSyncDirty();
    }

    private void playFull(float popPitch) {
        playSound("random.pop", 1.0F, ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1.0F) * popPitch);
        playSound(SOUND_FULL, 1.0F, getPonyPitch());
    }

    /** Owner-only adult items: love potion, info items, flowers (stay/wander/fight), sugar cane and armor. */
    private void useOwnerItem(EntityPlayer player, ItemStack stack, Item item) {
        if (item == Items.book || item == Items.paper || item == CreepsItems.guineaPigRadio) {
            if (adult) {
                openScreen(player, SCREEN_COMMAND);
            } else {
                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.pony.onlyadults"));
            }
            return;
        }
        if (!adult) {
            return;
        }

        if (item == CreepsItems.lovePotion) {
            startLove();
            playSound(SOUND_LOVE_POTION, 1.0F, getPonyPitch());
            // 1.2.5 never used the potion up here; it is emptied like a potion drunk by the player.
            replaceHeldItem(player, Items.glass_bottle);
        } else if (item == Item.getItemFromBlock(Blocks.yellow_flower) || item == Item.getItemFromBlock(Blocks.red_flower)) {
            if (inLove) {
                return;
            }
            worldObj.setEntityState(this, STATUS_SMOKE_PLAIN);
            int next;
            switch (getWanderState()) {
                case STATE_FIGHT:
                    next = STATE_STAY;
                    break;
                case STATE_STAY:
                    next = STATE_WANDER;
                    break;
                default:
                    next = STATE_FIGHT;
                    break;
            }
            setPonyState(next);
            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.wanderstate." + next, getCommandSenderName()));
        } else if (item == Items.reeds) {
            worldObj.setEntityState(this, STATUS_SMOKE_PLAIN);
            consumeHeldItem(player, stack);
            setSpeedBoost(Math.max(0, getSpeedBoost()) + 13000);
            updateMoveSpeed();
            playSound(CreepsSounds.guineaPigSpeedUpSound, 1.0F, getPonyPitch());
            int minutes = Math.max(0, getSpeedBoost() / 21 / 60);
            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.speed_boost.left", getCommandSenderName(), minutes));
        } else if (item instanceof ItemArmor) {
            equipArmor(player, stack, (ItemArmor) item);
        }
    }

    /** 1.2.5 pony armor: any piece of a material equips that tier; the same tier again takes it off (drops a helmet). */
    private void equipArmor(EntityPlayer player, ItemStack stack, ItemArmor armorItem) {
        int tier;
        Item helmet;
        switch (armorItem.getArmorMaterial()) {
            case CLOTH:
                tier = 1;
                helmet = Items.leather_helmet;
                break;
            case GOLD:
                tier = 2;
                helmet = Items.golden_helmet;
                break;
            case IRON:
                tier = 3;
                helmet = Items.iron_helmet;
                break;
            case DIAMOND:
                tier = 4;
                helmet = Items.diamond_helmet;
                break;
            default:
                return;
        }

        if (getArmor() == tier) {
            setArmor(0);
            worldObj.setEntityState(this, STATUS_SMOKE);
            dropItem(helmet, 1);
            playSound("random.pop", 1.0F, ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
        } else {
            setArmor(tier);
            setHealth(getMaxHealth());
            worldObj.setEntityState(this, STATUS_SMOKE);
            playSound(CreepsSounds.guineaPigArmorSound, 1.0F, getPonyPitch());
            consumeHeldItem(player, stack);
        }
    }

    private void setPonyState(int state) {
        if (inLove) {
            inLove = false;
            lovePartner = null;
            markSyncDirty();
        }
        setWanderState(state);
        if (state != STATE_FIGHT) {
            setAttackTarget(null);
        }
        getNavigator().clearPathEntity();
    }

    // ------------------------------------------------------------------------------------------------
    // Server side of the pony screens
    // ------------------------------------------------------------------------------------------------

    /** Whether {@code player} may use this pony's screens (owner, alive, within 32 blocks). */
    public boolean canPlayerCommand(EntityPlayer player) {
        return isEntityAlive() && isPlayerOwner(player) && getDistanceSqToEntity(player) <= 32.0D * 32.0D;
    }

    /** Command center buttons: every button that closes the screen saves the typed name first. */
    public void applyCommand(EntityPlayer player, int command, String name) {
        if (name != null && !name.isEmpty() && name.length() <= MessageChangeTamedEntityName.MAX_NAME_LENGTH) {
            setCustomNameTag(name);
        }
        if (!adult) {
            return;
        }
        switch (command) {
            case COMMAND_FIGHT:
                setPonyState(STATE_FIGHT);
                break;
            case COMMAND_STAY:
                setPonyState(STATE_STAY);
                break;
            case COMMAND_WANDER:
                setPonyState(STATE_WANDER);
                break;
            default:
                break;
        }
    }

    /** One 1.2.5 pony lesson: needs pony level 5 per skill level already learned and costs two experience levels. */
    public void train(EntityPlayer player, int skill) {
        if (!adult) {
            return;
        }
        int current;
        switch (skill) {
            case SKILL_ATTACK:
                current = getSkillAttack();
                break;
            case SKILL_DEFEND:
                current = getSkillDefend();
                break;
            case SKILL_HEALING:
                current = getSkillHealing();
                break;
            case SKILL_SPEED:
                current = getSkillSpeed();
                break;
            default:
                return;
        }
        if (current >= 5) {
            return;
        }
        if (getLevel() < current * 5) {
            worldObj.playSoundAtEntity(player, SOUND_LEVEL_REQUIRED[current - 1], 1.0F, 1.0F);
            return;
        }
        if (player.experienceLevel < 2) {
            worldObj.playSoundAtEntity(player, SOUND_NO_EXPERIENCE, 1.0F, 1.0F);
            return;
        }
        player.addExperienceLevel(-2);

        switch (skill) {
            case SKILL_ATTACK:
                setSkillAttack(current + 1);
                updateAttackStrength();
                break;
            case SKILL_DEFEND:
                setSkillDefend(current + 1);
                break;
            case SKILL_HEALING:
                setSkillHealing(current + 1);
                break;
            default:
                setSkillSpeed(current + 1);
                ponyBaseSpeed += 0.05F;
                updateMoveSpeed();
                break;
        }
        worldObj.playSoundAtEntity(player, SOUND_TRAIN, 1.0F, 1.0F);
    }

    /** Delivered ponies belong to their buyer straight away, without the tamed chat line. */
    void deliverTo(EntityPlayer buyer) {
        setOwner(buyer);
        setWanderState(STATE_FIGHT);
    }

    // ------------------------------------------------------------------------------------------------
    // Sounds
    // ------------------------------------------------------------------------------------------------

    @Override
    protected String getLivingSound() {
        if (!isRiding() && rand.nextInt(5) == 0) {
            return CreepsSounds.ponySound;
        }
        return null;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.ponySound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.ponyDeathSound;
    }

    // ------------------------------------------------------------------------------------------------
    // AI tasks
    // ------------------------------------------------------------------------------------------------

    /** Adult FIGHT mode: chase the target and pounce (1.2.5 attacked only non-players). */
    private static class AIPonyFight extends EntityAIBase {
        private final EntityPony pony;
        private int repath;

        AIPonyFight(EntityPony pony) {
            this.pony = pony;
            setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            EntityLivingBase target = pony.getAttackTarget();
            return pony.canFight() && target != null && target.isEntityAlive() && !(target instanceof EntityPlayer);
        }

        @Override
        public void startExecuting() {
            repath = 0;
        }

        @Override
        public void resetTask() {
            pony.getNavigator().clearPathEntity();
        }

        @Override
        public void updateTask() {
            EntityLivingBase target = pony.getAttackTarget();
            if (target == null) {
                return;
            }
            pony.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
            if (--repath <= 0) {
                repath = 10;
                pony.getNavigator().tryMoveToEntityLiving(target, 1.0D);
            }
            if (pony.canEntityBeSeen(target)) {
                pony.ponyAttack(target, pony.getDistanceToEntity(target));
            }
        }
    }

    /** Babies run after whoever hurt one of them; players are only approached to within 9 blocks. */
    private static class AIPonyChase extends EntityAIBase {
        private final EntityPony pony;
        private int repath;

        AIPonyChase(EntityPony pony) {
            this.pony = pony;
            setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            EntityLivingBase target = pony.angryTarget;
            if (target != null && !target.isEntityAlive()) {
                pony.angryTarget = null;
                return false;
            }
            return target != null && !pony.adult && pony.canWander();
        }

        @Override
        public void startExecuting() {
            repath = 0;
        }

        @Override
        public void resetTask() {
            pony.getNavigator().clearPathEntity();
        }

        @Override
        public void updateTask() {
            EntityLivingBase target = pony.angryTarget;
            if (target == null) {
                return;
            }
            if (target instanceof EntityPlayer && pony.getDistanceToEntity(target) < 9.0F) {
                pony.angryTarget = null;
                return;
            }
            pony.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
            if (--repath <= 0) {
                repath = 10;
                pony.getNavigator().tryMoveToEntityLiving(target, 1.0D);
            }
        }
    }

    /** Ponies in love walk to their partner. */
    private static class AIPonyLove extends EntityAIBase {
        private final EntityPony pony;
        private int repath;

        AIPonyLove(EntityPony pony) {
            this.pony = pony;
            setMutexBits(3);
        }

        @Override
        public boolean shouldExecute() {
            EntityPony partner = pony.lovePartner;
            return pony.adult && pony.inLove && partner != null && partner.isEntityAlive() && partner.inLove
                    && pony.canWander() && pony.getDistanceSqToEntity(partner) > 2.25D;
        }

        @Override
        public void startExecuting() {
            repath = 0;
        }

        @Override
        public void resetTask() {
            pony.getNavigator().clearPathEntity();
        }

        @Override
        public void updateTask() {
            EntityPony partner = pony.lovePartner;
            if (partner == null) {
                return;
            }
            pony.getLookHelper().setLookPositionWithEntity(partner, 10.0F, 10.0F);
            if (--repath <= 0) {
                repath = 10;
                pony.getNavigator().tryMoveToEntityLiving(partner, 1.0D);
            }
        }
    }

    /** 1.2.5 FIGHT mode walked to the player once 8 blocks away and stopped within 9. */
    private static class AIPonyFollowOwner extends EntityCreepAIFollowOwner {
        private final EntityPony pony;

        AIPonyFollowOwner(EntityPony pony) {
            super(pony, 1.0D, 9.0F, 8.0F);
            this.pony = pony;
        }

        @Override
        public boolean shouldExecute() {
            return pony.canFight() && super.shouldExecute();
        }

        @Override
        public boolean continueExecuting() {
            return pony.canFight() && super.continueExecuting();
        }
    }

    private static class AIPonyWander extends EntityAIWander {
        private final EntityPony pony;

        AIPonyWander(EntityPony pony) {
            super(pony, 1.0D);
            this.pony = pony;
        }

        @Override
        public boolean shouldExecute() {
            return pony.canWander() && super.shouldExecute();
        }

        @Override
        public boolean continueExecuting() {
            return pony.canWander() && super.continueExecuting();
        }
    }

    /**
     * 1.2.5 FIGHT mode target search: creatures within 16 blocks that target or were hurt by the owner, except the
     * owner's other pets. Scans twice a second.
     */
    private static class AIPonyDefendOwner extends EntityAIBase {
        private final EntityPony pony;
        private EntityLivingBase found;

        AIPonyDefendOwner(EntityPony pony) {
            this.pony = pony;
            setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            if (pony.ticksExisted % 10 != 0 || !pony.canFight()) {
                return false;
            }
            EntityLivingBase current = pony.getAttackTarget();
            if (current != null && current.isEntityAlive()) {
                return false;
            }
            EntityPlayer owner = pony.getOwnerPlayer();
            if (owner == null) {
                return false;
            }

            @SuppressWarnings("unchecked")
            List<Entity> nearby = pony.worldObj.getEntitiesWithinAABBExcludingEntity(pony, pony.boundingBox.expand(16.0D, 16.0D, 16.0D));
            for (Entity entity : nearby) {
                if (!(entity instanceof EntityCreature) || !entity.isEntityAlive()) {
                    continue;
                }
                EntityCreature creature = (EntityCreature) entity;
                if (creature.getAttackTarget() != owner && creature.getAITarget() != owner) {
                    continue;
                }
                if (creature instanceof EntityPony || creature instanceof EntityHotdog || creature instanceof EntityHunchback
                        || creature instanceof EntityGuineaPig
                        || (creature instanceof IEntityOwnable && ((IEntityOwnable) creature).getOwner() == owner)) {
                    continue;
                }
                found = creature;
                return true;
            }
            return false;
        }

        @Override
        public void startExecuting() {
            pony.setAttackTarget(found);
            found = null;
        }

        @Override
        public boolean continueExecuting() {
            return false;
        }
    }
}
