package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * 1.2.5 Non-Swimmer: loves the water but cannot swim. He wanders towards water and flails there, barely moving.
 * Punches do not hurt him but shove him the way the player faces, so he can be herded ashore; once he has been wet
 * and spends a while on land next to a player he thanks them with a reward (or an apology), then lays out a towel
 * and sits on it. The first rescue grants the "Life Guard on Duty" achievement.
 */
public class EntityNonSwimmer extends EntityCreepBase {
    private static final String SWIM_SOUND = "morecreeps:nonswimmer";
    private static final String HURT_SOUND = "morecreeps:nonswimmerhurt";
    private static final String DEATH_SOUND = "morecreeps:nonswimmerdeath";
    private static final String REWARD_SOUND = "morecreeps:nonswimmerreward";
    private static final String SORRY_SOUND = "morecreeps:nonswimmersorry";
    private static final double LAND_SPEED = 0.23D;
    private static final double WATER_SPEED = LAND_SPEED * 0.1D;

    /** Both sides work this out from the world each tick; it drives the flailing arms and the sunk render. */
    private boolean swimming;
    private boolean saved;
    private boolean towel;
    private boolean wet;
    private int timeOnLand;
    private boolean slowed;

    public EntityNonSwimmer(World world) {
        super(world);
        baseTexture = "textures/entity/nonswimmer";
        baseHealth = rand.nextInt(15) + 15;
        baseSpeed = LAND_SPEED;
        baseAttackDamage = 0.0D;
        updateAttributes();
    }

    public boolean isSwimming() {
        return swimming;
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAIWander(this, 1.0D));
        tasks.addTask(2, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(3, new EntityAILookIdle(this));
    }

    /** 1.2.5: any spot above water is irresistible; otherwise lower ground is preferred. */
    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        Block below = worldObj.getBlock(x, y - 1, z);
        if (below.getMaterial() == Material.water) {
            return 10.0F;
        }
        return -y;
    }

    // ------------------------------------------------------------------------------------------------
    // NBT
    // ------------------------------------------------------------------------------------------------

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setBoolean("saved", saved);
        compound.setBoolean("towel", towel);
        compound.setBoolean("wet", wet);
        compound.setInteger("TimeOnLand", timeOnLand);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        saved = compound.getBoolean("saved");
        towel = compound.getBoolean("towel");
        wet = compound.getBoolean("wet");
        timeOnLand = compound.getInteger("TimeOnLand");
    }

    // ------------------------------------------------------------------------------------------------
    // Ticking
    // ------------------------------------------------------------------------------------------------

    @Override
    public void onLivingUpdate() {
        ignoreFrustumCheck = getModelSize() > 1.0F;
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);

        if (isInWater()) {
            swimming = true;
            wet = true;
            setSlowed(true);
        } else {
            setSlowed(false);
            if (worldObj.getBlock(x, y, z).getMaterial() != Material.water) {
                swimming = false;
                if (!worldObj.isRemote && !saved && wet) {
                    EntityPlayer player = worldObj.getClosestPlayerToEntity(this, 4.0D);
                    if (player != null && timeOnLand++ > 155) {
                        giveReward(player);
                    }
                }
            }
        }

        if (!worldObj.isRemote && saved && !towel && onGround && rand.nextInt(100) == 0
                && worldObj.getBlock(x, y, z).getMaterial() != Material.water) {
            layOutTowel();
        }

        super.onLivingUpdate();
    }

    /** 1.2.5 cut the move speed to a tenth while in water. */
    private void setSlowed(boolean value) {
        if (slowed != value && !worldObj.isRemote) {
            slowed = value;
            getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(value ? WATER_SPEED : LAND_SPEED);
        }
    }

    private void layOutTowel() {
        towel = true;
        EntityTowel entityTowel = new EntityTowel(worldObj);
        entityTowel.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0.0F);
        entityTowel.setTowelTexture(rand.nextInt(6));
        entityTowel.setInitialHealth();
        worldObj.spawnEntityInWorld(entityTowel);
        startRiding(entityTowel, true);
    }

    /**
     * Thanks the rescuer. 1.2.5 kept retrying every tick after an apology, so the sorry sound repeated until a reward
     * came out; an apology is now final, as the "you may earn a reward" readme intended.
     */
    private void giveReward(EntityPlayer player) {
        MoreCreepsAchievements.grant(player, MoreCreepsAchievements.nonSwimmer);
        saved = true;

        if (rand.nextInt(5) == 0) {
            worldObj.playSoundAtEntity(this, SORRY_SOUND, 1.0F, 1.0F);
            return;
        }

        worldObj.playSoundAtEntity(this, REWARD_SOUND, 1.0F, 1.0F);
        faceEntity(player, 0.0F, 0.0F);

        ItemStack reward;
        switch (rand.nextInt(5) + 1) {
            case 1:
                reward = new ItemStack(CreepsItems.lolly, rand.nextInt(2) + 1, 0);
                break;
            case 2:
                reward = new ItemStack(CreepsItems.lolly, 1, 0);
                break;
            case 3:
                reward = new ItemStack(CreepsItems.money, rand.nextInt(10) + 1, 0);
                break;
            case 4:
                reward = new ItemStack(CreepsItems.money, rand.nextInt(30) + 1, 0);
                break;
            default:
                reward = new ItemStack(Items.gold_ingot, 1, 0);
                break;
        }

        EntityItem item = entityDropItem(reward, 1.0F);
        if (item != null) {
            double xHeading = -MathHelper.sin(player.rotationYaw * (float) Math.PI / 180.0F);
            double zHeading = MathHelper.cos(player.rotationYaw * (float) Math.PI / 180.0F);
            item.setPosition(player.posX + xHeading * 0.5D, player.posY + 0.5D, player.posZ + zHeading * 0.5D);
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Riding and combat
    // ------------------------------------------------------------------------------------------------

    /** Sitting on a towel (1.2.5 yOffset - 1.85 on top of the towel's mounted offset). */
    @Override
    public double getYOffset() {
        if (ridingEntity instanceof EntityTowel) {
            return yOffset - 1.85D;
        }
        return super.getYOffset();
    }

    /** Punches from players do no damage (1.2.5 turned 1 damage into 0) but pop him up and off his towel. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (worldObj.isRemote || isEntityInvulnerable()) {
            return false;
        }
        Entity attacker = source.getEntity();
        if (attacker instanceof EntityPlayer) {
            motionY = 0.25D;
            // 1.2.5 zeroed a 1-damage hit, i.e. a punch with anything that is not a weapon, so players can knock him to
            // shore. In 1.7.10 a punch can deal more than 1 (critical hits, stat or attribute bonuses), so the held item
            // decides: no item, or one without an attack damage modifier, is a punch.
            ItemStack held = ((EntityPlayer) attacker).getHeldItem();
            if (held == null || held.getAttributeModifiers()
                    .get(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName()).isEmpty()) {
                amount = 0.0F;
            }
        }
        dismountRidingEntity();
        super.attackEntityFrom(source, amount);
        return true;
    }

    /** Knocked the way the attacker faces rather than away from it, so players can steer him to shore. */
    @Override
    public void knockBack(Entity attacker, float damage, double dx, double dz) {
        if (attacker == null) {
            super.knockBack(attacker, damage, dx, dz);
            return;
        }
        isAirBorne = true;
        motionX = -MathHelper.sin(attacker.rotationYaw * (float) Math.PI / 180.0F) * 0.5D;
        motionZ = MathHelper.cos(attacker.rotationYaw * (float) Math.PI / 180.0F) * 0.5D;
    }

    // ------------------------------------------------------------------------------------------------
    // Sounds and spawning
    // ------------------------------------------------------------------------------------------------

    @Override
    public void playLivingSound() {
        String sound = getLivingSound();
        if (sound != null) {
            playSound(sound, getSoundVolume(), (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F + (1.0F - getModelSize()) * 2.0F);
        }
    }

    @Override
    protected String getLivingSound() {
        return swimming ? SWIM_SOUND : null;
    }

    @Override
    protected String getHurtSound() {
        return HURT_SOUND;
    }

    @Override
    protected String getDeathSound() {
        return DEATH_SOUND;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        Block below = worldObj.getBlock(x, y - 1, z);
        return below != Blocks.cobblestone && below != Blocks.log && below != Blocks.double_stone_slab
                && below != Blocks.stone_slab && below != Blocks.planks && below != Blocks.wool
                && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty()
                && worldObj.canBlockSeeTheSky(x, y, z)
                && worldObj.getBlockLightValue(x, y, z) > 6;
    }
}
