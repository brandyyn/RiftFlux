package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.EffectHelper;
import net.minecraft.block.IGrowable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import java.util.List;

public class EntityHotdog extends EntityCreepBaseOwnable implements IEntityCanChangeSize {
    private static final String[] textures = {
            "textures/entity/hotdg1",
            "textures/entity/hotdg2",
            "textures/entity/hotdg3"
    };

    private static final int[] levelDamages = {
            0, 50, 100, 250, 500, 800, 1200, 1700, 2200, 2700,
            3300, 3900, 4700, 5400, 6200, 7000, 7900, 8800, 9750, 10750,
            12500, 17500, 22500, 30000, 40000, 50000, 60000
    };

    /** 1.2.5 fire attack by ATTACK skill level: chance per enemy (%), burn ticks, enemies per volley. */
    private static final int[] FIRE_CHANCE = {0, 20, 30, 40, 60, 90};
    private static final int[] FIRE_TICKS = {0, 15, 25, 50, 100, 200};
    private static final int[] FIRE_NUMBER = {0, 1, 1, 2, 3, 4};
    /** Redstone firepower spent per burn and gained per redstone dust. */
    private static final int FIRE_COST = 25;
    private static final int REDSTONE_FIREPOWER = 250;

    /** 1.2.5 {@code moveSpeed} of a level 1 Hotdog. */
    private static final double LEGACY_SPEED = 0.76D;

    private static final String REDSTONE_SOUND = "morecreeps:hotdogredstone";
    private static final String LEVEL_NEEDED_SOUND = "morecreeps:hotdoglevelneeded";

    /** 1.7.10 stair metadata: 2 ascends toward south, 3 toward north. */
    private static final int STAIRS_SOUTH = 2;
    private static final int STAIRS_NORTH = 3;
    /** 1.7.10 tall grass metadata. */
    private static final int TALLGRASS_GRASS = 1;
    private static final int TALLGRASS_FERN = 2;
    /** Sapling metadata with the growth-stage bit set, so the next growth step generates the tree. */
    private static final int SAPLING_STAGE_1 = 8;

    private boolean heavenBuilt;

    /** Redstone firepower; synced because the client draws the flames of a charged Hotdog. */
    private int firePower;

    /** Server only: a wild Hotdog a player has hit growls instead of barking (1.2.5 {@code angrydog}). */
    private boolean angry;

    public EntityHotdog(World world) {
        super(world);

        setSize(0.5F, 0.75F);

        setModelSize(0.6F);

        baseHealth = (float) rand.nextInt(15) + 5.0F;

        baseSpeed = CreepsPetHelper.legacyMoveSpeed(LEGACY_SPEED);

        // 1.2.5 wild Hotdogs roamed; the shared "stay" state 0 would keep them rooted until tamed.
        setWanderState(1);

        updateAttributes();
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
    }

    @Override
    protected String[] getTamedNames() {
        return MoreCreepsConfig.hotdogNames;
    }

    /** 1.2.5 riding offset on a player's head (the client player's posY is at eye level). */
    @Override
    public double getYOffset() {
        if (ridingEntity instanceof EntityPlayer) {
            return yOffset - 1.15F;
        }
        return yOffset;
    }

    @Override
    protected String getLivingSound() {
        if (!isRiding()) {
            if (angry) {
                return "mob.wolf.growl";
            }
            if (rand.nextInt(5) == 0) {
                return CreepsSounds.hotdogSound;
            }
        } else if (rand.nextInt(10) == 0) {
            return "mob.wolf.panting";
        }
        return null;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.hotdogHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.hotdogDeathSound;
    }

    @Override
    protected String getMountSound() {
        return CreepsSounds.hotdogPickupSound;
    }

    @Override
    protected String getUnmountSound() {
        return CreepsSounds.hotdogPutDownSound;
    }

    @Override
    protected String getEatSound() {
        return CreepsSounds.hotdogEatSound;
    }

    @Override
    protected String getKillSound() {
        return CreepsSounds.hotdogKillSound;
    }

    @Override
    protected String getAngrySound() {
        return CreepsSounds.hotdogAttackSound;
    }

    @Override
    protected String getLevelUpSound() {
        return CreepsSounds.guineaPigLevelUpSound;
    }

    @Override
    protected String getSpeedUpSound() {
        return CreepsSounds.guineaPigSpeedUpSound;
    }

    @Override
    protected String getSpeedDownSound() {
        return CreepsSounds.guineaPigSpeedDownSound;
    }

    @Override
    protected void dropItemsOnDeath() {
        dropItem(Items.porkchop, 1);
    }

    @Override
    protected String[] getAvailableTextures() {
        return textures;
    }

    @Override
    public boolean isTamable() {
        return true;
    }

    @Override
    public boolean isStackable() {
        return true;
    }

    @Override
    public boolean canRidePlayer() {
        return true;
    }

    @Override
    public String getLevelName() {
        return StatCollector.translateToLocal("other.morecreeps.hotdog.level." + getLevel());
    }

    @Override
    public int getLevelDamage() {
        return levelDamages[getLevel()];
    }

    @Override
    public int getMaxLevel() {
        return 25;
    }

    /**
     * 1.12.2 never saved the Heaven flag, so a Hotdog could build Hot Dog Heaven again after every reload.
     * Saved, revived and tombstoned under the same "MoreCreepsHotDog" / "HeavenBuilt" keys.
     */
    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsHotDog");
        props.setBoolean("HeavenBuilt", getHeavenBuilt());
        props.setInteger("FirePower", firePower);
        compound.setTag("MoreCreepsHotDog", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsHotDog");
        if (props.hasKey("HeavenBuilt")) {
            setHeavenBuilt(props.getBoolean("HeavenBuilt"));
        }
        setFirePower(props.getInteger("FirePower"));
    }

    @Override
    public void onRevive(NBTTagCompound compound) {
        super.onRevive(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsHotDog");
        setHeavenBuilt(props.getBoolean("HeavenBuilt"));
        setFirePower(props.getInteger("FirePower"));
    }

    @Override
    public void onTombstoneCreate(NBTTagCompound compound) {
        super.onTombstoneCreate(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsHotDog");
        props.setBoolean("HeavenBuilt", getHeavenBuilt());
        props.setInteger("FirePower", firePower);
        // 1.12.2 stored this under "MoreCreepsHeavenBuilt" but read "MoreCreepsHotDog", losing the flag on revival.
        compound.setTag("MoreCreepsHotDog", props);
    }

    /**
     * State changes run on the server (the client copy follows through entity sync); particle effects run
     * on the client, and the held stack is shrunk on both sides as vanilla 1.7.10 interactions do.
     */
    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack itemStack = player.inventory.getCurrentItem();

        if (itemStack != null) {
            Item item = itemStack.getItem();

            if (isTamed() && isPlayerOwner(player)) {
                if (item == Items.diamond) {
                    if (!worldObj.isRemote) {
                        if (isRiding()) {
                            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.hotdog.heaven.down"));
                        } else if (!getHeavenBuilt()) {
                            if (getLevel() >= 25) {
                                if (buildHeaven(player, MathHelper.floor_double(player.posX) + 1,
                                        MathHelper.floor_double(player.boundingBox.minY),
                                        MathHelper.floor_double(player.posZ) + 1)) {
                                    MoreCreepsAchievements.grant(player, MoreCreepsAchievements.hotdogHeaven);
                                    playSound("game.tnt.primed", 1.0F, 0.5F);
                                    itemStack.stackSize--;
                                }
                            } else {
                                playSound(LEVEL_NEEDED_SOUND, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
                                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.hotdog.heaven.level"));
                                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.hotdog.currentlevel", getCommandSenderName(), getLevel()));
                            }
                        } else {
                            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.hotdog.heaven.already", getCommandSenderName()));
                        }
                    }
                    return true;
                } else if (item == Item.getItemFromBlock(Blocks.red_flower) || item == Item.getItemFromBlock(Blocks.yellow_flower)) {
                    // 1.2.5 kept the flower.
                    EffectHelper.smoke(worldObj, this, rand, true);
                    if (!worldObj.isRemote) {
                        CreepsPetHelper.cycleWanderState(this, player);
                    }
                    return true;
                } else if (item == Items.redstone) {
                    if (!worldObj.isRemote) {
                        setFirePower(firePower + REDSTONE_FIREPOWER);
                        playSound(REDSTONE_SOUND, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
                    }
                    itemStack.stackSize--;
                    return true;
                } else if (item == Items.reeds) {
                    if (worldObj.isRemote) {
                        EffectHelper.smoke(worldObj, this, rand, true);
                    } else {
                        giveSpeedBoost(13000);
                    }
                    itemStack.stackSize--;
                    return true;
                } else {
                    int armorLevel = CreepsPetHelper.getArmorLevelForItem(item);
                    if (armorLevel > 0) {
                        // The same tier again takes the armor off and returns a helmet, as in 1.2.5.
                        boolean putOn = getArmor() != armorLevel;
                        if (!worldObj.isRemote) {
                            CreepsPetHelper.applyArmorItem(this, armorLevel);
                        }
                        EffectHelper.smoke(worldObj, this, rand, false);
                        if (putOn) {
                            itemStack.stackSize--;
                        }
                        return true;
                    }
                }
            }

            if (item == Items.egg) {
                CreepsPetHelper.launchAndExplode(this, player);
                itemStack.stackSize--;
                return true;
            } else if (item == Items.bone) {
                feedWith(player, itemStack, 10, 15);
                return true;
            } else if (item == Items.porkchop) {
                feedWith(player, itemStack, 15, 30);
                return true;
            } else if (item == Items.cooked_porkchop) {
                feedWith(player, itemStack, 25, 55);
                return true;
            }
        }

        return super.interact(player);
    }

    private void feedWith(EntityPlayer player, ItemStack itemStack, float health, int interest) {
        if (!worldObj.isRemote) {
            feed(player, health, interest);
        }
        EffectHelper.smoke(worldObj, this, rand, false);
        itemStack.stackSize--;
    }

    @Override
    protected void updateModelSize() {
        super.updateModelSize();

        float dogSize = 0.6F + ((getLevel() - 1) * 0.05F);
        if (dogSize > 1.5F) {
            dogSize = 1.5F;
        }
        setModelSize(dogSize);
    }

    public boolean getHeavenBuilt() {
        return heavenBuilt;
    }

    protected void setHeavenBuilt(boolean built) {
        heavenBuilt = built;
    }

    public int getFirePower() {
        return firePower;
    }

    protected void setFirePower(int value) {
        int clamped = Math.max(0, value);
        if (firePower != clamped) {
            firePower = clamped;
            markSyncDirty();
        }
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setInteger("FirePower", firePower);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        firePower = tag.getInteger("FirePower");
    }

    /** 1.2.5 speed: level, SPEED skill and sugar cane boost on top of the base speed (see {@link CreepsPetHelper}). */
    @Override
    protected void updateMoveSpeed() {
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(
                CreepsPetHelper.petMoveSpeed(LEGACY_SPEED, getLevel(), getSkillSpeed(), getSpeedBoost() > 0));
    }

    /** 1.2.5 ATTACK training raised the attack strength by 2 per level (4 for levels 4 and 5). */
    @Override
    protected double getAttackDamage() {
        return super.getAttackDamage() + CreepsPetHelper.attackSkillBonus(getSkillAttack());
    }

    /**
     * 1.2.5 level-ups add 1-4 max health on top of the earlier ones (the shared base replaces the bonus), and levels
     * 5, 10 and 25 earn the owner an achievement (1.2.5 granted the level 25 one at level 20 by mistake).
     */
    @Override
    public void addTotalDamage(int amount) {
        int previousLevel = getLevel();
        int previousBoost = getHealthBoost();
        super.addTotalDamage(amount);
        if (getLevel() > previousLevel) {
            setHealthBoost(previousBoost + getHealthBoost());
            updateHealth();
            switch (getLevel()) {
                case 5:
                    CreepsPetHelper.grantOwner(this, MoreCreepsAchievements.hotdogLevel5);
                    break;
                case 10:
                    CreepsPetHelper.grantOwner(this, MoreCreepsAchievements.hotdogLevel10);
                    break;
                case 25:
                    CreepsPetHelper.grantOwner(this, MoreCreepsAchievements.hotdogLevel25);
                    break;
                default:
                    break;
            }
        }
    }

    @Override
    public void tame(EntityPlayer player) {
        super.tame(player);
        angry = false;
        if (!worldObj.isRemote) {
            MoreCreepsAchievements.grant(player, MoreCreepsAchievements.hotdogTaming);
        }
    }

    /**
     * 1.2.5 damage rules: the DEFENSE skill can shrug off a point or two with a whoosh, damage from creatures is
     * halved, and a wild Hotdog that gets hurt calls every idle wild Hotdog within 16 blocks to attack too.
     */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable()) {
            return false;
        }

        Entity attacker = source.getEntity();
        if (isTamed()) {
            amount = CreepsPetHelper.applyDefenseSkill(this, amount);
        }
        if (attacker != null && !(attacker instanceof EntityPlayer)) {
            amount = (amount + 1.0F) / 2.0F;
        }

        boolean hit = super.attackEntityFrom(source, amount);
        if (hit && !worldObj.isRemote && !isTamed() && !angry && attacker instanceof EntityLivingBase) {
            callPack((EntityLivingBase) attacker);
        }
        return hit;
    }

    private void callPack(EntityLivingBase attacker) {
        boolean byPlayer = attacker instanceof EntityPlayer;
        setAttackTarget(attacker);
        if (byPlayer) {
            angry = true;
        }

        @SuppressWarnings("unchecked")
        List<EntityHotdog> pack = worldObj.getEntitiesWithinAABB(EntityHotdog.class, boundingBox.expand(16.0D, 4.0D, 16.0D));
        for (EntityHotdog hotdog : pack) {
            if (hotdog == this || hotdog.isTamed() || hotdog.getAttackTarget() != null) {
                continue;
            }
            hotdog.setAttackTarget(attacker);
            if (byPlayer) {
                hotdog.angry = true;
            }
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (handleWaterMovement()) {
            CreepsPetHelper.applySwimSpeedSkill(this);
        }

        if (worldObj.isRemote) {
            spawnFireParticles();
            return;
        }

        if (angry && getAttackTarget() == null) {
            angry = false;
        }
        if (!CreepsPetHelper.updateHealingRetreat(this)) {
            updateFireAttack();
        }
    }

    /**
     * 1.2.5 fire attack of a following Hotdog charged with redstone: creatures within ATTACK + 1 blocks that are
     * fighting the owner can be set on fire, costing 25 firepower each. Checked every 4 ticks (1.2.5 rolled twice
     * every tick, which this single roll approximates).
     */
    private void updateFireAttack() {
        int skill = Math.min(getSkillAttack(), FIRE_CHANCE.length - 1);
        if (!PetsConfig.HOTDOG_FIRE_ATTACK || !isTamed() || isRiding() || getWanderState() != 2 || skill <= 0
                || firePower < FIRE_COST || (ticksExisted + getEntityId()) % 4 != 0) {
            return;
        }
        EntityPlayer owner = getOwnerPlayer();
        if (owner == null) {
            return;
        }

        double range = skill + 1;
        @SuppressWarnings("unchecked")
        List<EntityLiving> nearby = worldObj.getEntitiesWithinAABB(EntityLiving.class, boundingBox.expand(range, range, range));
        int fired = 0;
        for (EntityLiving living : nearby) {
            if (fired >= FIRE_NUMBER[skill] || firePower < FIRE_COST) {
                break;
            }
            if (living == this || !living.isEntityAlive() || !isFightingPlayer(living, owner)
                    || getDistanceToEntity(living) >= range || rand.nextInt(100) >= FIRE_CHANCE[skill]) {
                continue;
            }
            setFirePower(firePower - FIRE_COST);
            living.setFire((FIRE_TICKS[skill] + 19) / 20);
            fired++;
            if (getAttackTarget() == null) {
                setAttackTarget(living);
            }
        }
    }

    /** A creature targeting {@code owner} that is not somebody's pet (1.2.5 skipped every tame creep). */
    private static boolean isFightingPlayer(EntityLiving living, EntityPlayer owner) {
        if (living instanceof IEntityOwnable && ((IEntityOwnable) living).getOwner() != null) {
            return false;
        }
        if (living instanceof EntityCreepBaseOwnable && ((EntityCreepBaseOwnable) living).isTamed()) {
            return false;
        }
        return living.getAttackTarget() == owner || living.getAITarget() == owner
                || (living instanceof EntityCreature && ((EntityCreature) living).getEntityToAttack() == owner);
    }

    /** Client: the flames of a charged Hotdog on the move (1.2.5). */
    private void spawnFireParticles() {
        if (firePower < FIRE_COST || !isTamed() || (posX == prevPosX && posZ == prevPosZ)) {
            return;
        }
        int side = rand.nextInt(4);
        double x = posX + 0.125D;
        double y = boundingBox.minY + 0.4D + 0.22D;
        double z = posZ + 0.5D;
        if (side == 1) {
            x -= 0.27D;
        } else if (side == 3) {
            z -= 0.27D;
        } else {
            return;
        }
        worldObj.spawnParticle("smoke", x, y, z, 0.0D, 0.0D, 0.0D);
        worldObj.spawnParticle("flame", x, y, z, 0.0D, 0.0D, 0.0D);
    }

    /** 1.2.5: open-sky natural spawns on non-player-made ground other than sand, with light above 8. */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        return worldObj.getBlock(x, y - 1, z) != Blocks.sand && CreepsPetHelper.canSpawnOnSurface(this, 8);
    }

    @Override
    protected boolean canUseTamableMenu() {
        return true;
    }

    @Override
    protected String getTamedSound() {
        return CreepsSounds.hotdogTamedSound;
    }

    /** Server side. Returns true once Hot Dog Heaven is built (1.12.2 always returned false, keeping the diamond). */
    private boolean buildHeaven(EntityPlayer player, int x, int y, int z) {
        if (y > 95) {
            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.hotdog.heaven.toofar"));
            return false;
        }

        int sizeX = 40;
        int sizeZ = 40;
        int l = (105 - y) / 2;
        int area = 0;

        for (int h = 0; h < l * 2; h++) {
            for (int i = -2; i < sizeX + 2; i++) {
                for (int j = -2; j < sizeZ + 2; j++) {
                    if (!worldObj.isAirBlock(x + i, y + h, z + j)) {
                        area++;
                    }
                }
            }
        }

        if (area >= 3000) {
            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.hotdog.heaven.obstructions"));
            return false;
        }

        setHeavenBuilt(true);

        playSound(CreepsSounds.hotdogHeavenSound, getSoundVolume(), getSoundPitch());
        playSound(CreepsSounds.guineaPigHotelSound, getSoundVolume(), getSoundPitch());


        player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.hotdog.heaven.built"));

        int top = y + l * 2;

        worldObj.setBlock(x, y, z, Blocks.planks);
        worldObj.setBlock(x, y + 1, z, Blocks.torch, 5, 3);
        worldObj.setBlock(x + 5, y, z, Blocks.planks);
        worldObj.setBlock(x + 5, y + 1, z, Blocks.planks);

        for (int i = 0; i < l; i++) {
            for (int q = 0; q < 4; q++) {
                worldObj.setBlock(x + q + 1, y + i, z + i, Blocks.oak_stairs, STAIRS_SOUTH, 3);
            }
        }

        for (int i = 0; i < (l - 1); i++) {
            for (int q = 0; q < 4; q++) {
                worldObj.setBlock(x - q, y + l + i, (z + l) - i, Blocks.oak_stairs, STAIRS_NORTH, 3);
            }
        }

        boolean flag = false;

        for (int i = 0; i < 10; i++) {
            worldObj.setBlock((x - i) + 5, y + l, z + l + 6, Blocks.fence);

            for (int q = 0; q < 7; q++) {
                worldObj.setBlock(x + 5, y + l, z + l + q, Blocks.fence);
                worldObj.setBlock(x - 4, y + l, z + l + q, Blocks.fence);

                flag = !flag;

                if (flag) {
                    worldObj.setBlock(x + 5, y + l + 1, z + l + q, Blocks.torch, 5, 3);
                    worldObj.setBlock(x - 4, y + l + 1, z + l + q, Blocks.torch, 5, 3);
                }

                worldObj.setBlock((x - i) + 5, (y + l) - 1, z + l + q, Blocks.planks);
            }
        }

        for (int i = 0; i < sizeX; i++) {
            for (int q = 0; q < sizeZ; q++) {
                for (int k = (-rand.nextInt(3) - 2); k < 1; k++) {
                    if (k < 0) {
                        worldObj.setBlock((x + i) - sizeX / 2, (top + k) - 2, (z + q) - sizeZ, Blocks.dirt);
                    } else {
                        worldObj.setBlock((x + i) - sizeX / 2, (top + k) - 2, ((z + q) - sizeZ) + 2, Blocks.grass);
                    }
                }
            }
        }

        int randInt = rand.nextInt(10) + 2;
        for (int i = 0; i < randInt; i++) {
            worldObj.setBlock((x + rand.nextInt(sizeX - 10)) - sizeX / 2, top - 1, z + rand.nextInt(sizeZ - 6) - sizeZ, Blocks.deadbush);
        }

        randInt = rand.nextInt(10) + 2;
        for (int i = 0; i < randInt; i++) {
            worldObj.setBlock((x + rand.nextInt(sizeX - 10)) - sizeX / 2, top - 1, z + rand.nextInt(sizeZ - 6) - sizeZ, Blocks.yellow_flower);
        }

        randInt = rand.nextInt(10) + 2;
        for (int i = 0; i < randInt; i++) {
            worldObj.setBlock((x + rand.nextInt(sizeX - 10)) - sizeX / 2, top - 1, (z + rand.nextInt(sizeZ - 6)) - sizeZ, Blocks.red_flower);
        }

        randInt = rand.nextInt(30) + 2;
        for (int i = 0; i < randInt; i++) {
            int bx = (x + rand.nextInt(sizeX - 12)) - sizeX / 2;
            int bz = (z + rand.nextInt(sizeZ - 8)) - sizeZ;
            if (worldObj.isAirBlock(bx, top - 1, bz)) {
                worldObj.setBlock(bx, top - 1, bz, Blocks.tallgrass, TALLGRASS_GRASS, 3);
            }
        }

        randInt = rand.nextInt(50) + 2;
        for (int i = 0; i < randInt; i++) {
            int bx = (x + rand.nextInt(sizeX - 12)) - sizeX / 2;
            int bz = (z + rand.nextInt(sizeZ - 8)) - sizeZ;
            if (worldObj.isAirBlock(bx, top - 1, bz)) {
                worldObj.setBlock(bx, top - 1, bz, Blocks.tallgrass, TALLGRASS_FERN, 3);
            }
        }

        for (int i = 1; i < (sizeX - 1); i++) {
            worldObj.setBlock((x + i) - sizeX / 2, top - 1, (z - sizeZ) + 3, Blocks.fence);
            worldObj.setBlock((x + i) - sizeX / 2, top - 1, z, Blocks.fence);

            flag = !flag;

            if (flag) {
                worldObj.setBlock((x + i) - sizeX / 2, top, (z - sizeZ) + 3, Blocks.torch, 5, 3);
                worldObj.setBlock((x + i) - sizeX / 2, top, z, Blocks.torch, 5, 3);
            }
        }

        for (int i = 4; i < sizeZ; i++) {
            worldObj.setBlock((x - sizeX / 2) + 1, top - 1, (z + i) - sizeZ, Blocks.fence);
            worldObj.setBlock((x + sizeX) - sizeX / 2 - 2, top - 1, (z + i) - sizeZ, Blocks.fence);

            flag = !flag;

            if (flag) {
                worldObj.setBlock((x - sizeX / 2) + 1, top, (z + i) - sizeZ, Blocks.torch, 5, 3);
                worldObj.setBlock((x + sizeX) - sizeX / 2 - 2, top, (z + i) - sizeZ, Blocks.torch, 5, 3);
            }
        }

        worldObj.setBlock(x - 1, top - 1, z, Blocks.fence_gate);
        worldObj.setBlock(x - 2, top - 1, z, Blocks.fence_gate);

        for (int i = 0; i < 6; i++) {
            EntityDogHouse dogHouse = new EntityDogHouse(worldObj);
            dogHouse.setLocationAndAngles(x + 15, top - 1, z - 7 - i * 5, 90.0F, 0.0F);
            dogHouse.setInitialHealth();
            dogHouse.determineBaseTexture();
            worldObj.spawnEntityInWorld(dogHouse);
        }

        randInt = rand.nextInt(15) + 5;
        for (int i = 0; i < randInt; i++) {
            int bx = (x + rand.nextInt(sizeX - 10) + 3) - sizeX / 2;
            int bz = (z + rand.nextInt(sizeZ - 6) + 3) - sizeZ;
            worldObj.setBlock(bx, top - 1, bz, Blocks.sapling, SAPLING_STAGE_1, 3);
            ((IGrowable) Blocks.sapling).func_149853_b(worldObj, rand, bx, top - 1, bz);
        }

        randInt = ((sizeX / 2 + rand.nextInt(10)) - 5) + 8;
        for (int i = ((sizeX / 2 + rand.nextInt(8)) - 8); i < randInt; i++) {
            int randInt2 = ((sizeZ / 2 + rand.nextInt(10)) - 5) + 8;

            for (int q = ((sizeZ / 2 + rand.nextInt(8)) - 8); q < randInt2; q++) {
                worldObj.setBlock((x + i) - sizeX / 2, top - 2, (z + q) - sizeZ, Blocks.water);
                worldObj.setBlock((x + i) - sizeX / 2, top - 3, (z + q) - sizeZ, Blocks.water);
            }
        }

        IInventory chest1 = CreepsPetHelper.placeChest(worldObj, x + 7, top - 1, z - 5);
        IInventory chest2 = CreepsPetHelper.placeChest(worldObj, x + 7, top - 1, z - 6);
        fillHeavenChests(chest1, chest2, Items.golden_helmet, Items.gold_ingot);

        IInventory chest3 = CreepsPetHelper.placeChest(worldObj, x - 7, top - 1, z - 5);
        IInventory chest4 = CreepsPetHelper.placeChest(worldObj, x - 7, top - 1, z - 6);
        fillHeavenChests(chest3, chest4, Items.diamond_helmet, Items.diamond);

        return true;
    }

    /** Bones and redstone, with the last row of each chest holding {@code firstExtra} / {@code secondExtra}. */
    private static void fillHeavenChests(IInventory first, IInventory second, Item firstExtra, Item secondExtra) {
        if (first == null || second == null) {
            return;
        }

        int size = first.getSizeInventory();
        for (int i = 0; i < size - 9; i++) {
            first.setInventorySlotContents(i, new ItemStack(Items.bone, 32));
            second.setInventorySlotContents(i, new ItemStack(Items.redstone, 32));
        }

        for (int i = size - 9; i < size; i++) {
            first.setInventorySlotContents(i, new ItemStack(firstExtra, 1));
            second.setInventorySlotContents(i, new ItemStack(secondExtra, 1));
        }
    }

    @Override
    public boolean canLevelUp() {
        return true;
    }

    @Override
    public boolean canBeRevived() {
        return true;
    }

    @Override
    public float maxShrink() {
        return 0.5F;
    }

    @Override
    public float getRayAmount() {
        return 0.15F;
    }

    @Override
    public float maxGrowth() {
        return 5.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
