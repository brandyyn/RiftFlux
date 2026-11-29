package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIFollowOwner;
import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIFollowOwnerTarget;
import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIOwnerHurtByTarget;
import com.voidsrift.riftflux.morecreeps.entity.ai.EntityCreepAIOwnerHurtTarget;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageOpenGuiTamableEntity;
import com.voidsrift.riftflux.morecreeps.util.EffectHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import java.util.UUID;

/** 1.7.10 port of the More Creeps revival tamable/levelling creature base. */
public class EntityCreepBaseOwnable extends EntityCreepBase implements IEntityOwnable {
    private int level = 1;
    private String owner = "";
    private int experience;
    private int totalDamage;
    private int speedBoost;
    private int healthBoost;
    private int skillHealing;
    private int skillAttack;
    private int skillDefend;
    private int skillSpeed;
    private int interest;
    private int armor;
    private int healTimer;

    private UUID ownerUuid;

    public EntityCreepBaseOwnable(World world) {
        super(world);
    }

    protected static float getArmorHealthBonus(int armorLevel) {
        return EntityCreepBase.getArmorHealthBonus(armorLevel);
    }

    // ------------------------------------------------------------------------------------------------
    // Sync and NBT
    // ------------------------------------------------------------------------------------------------

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setInteger("Level", level);
        tag.setString("Owner", owner);
        tag.setInteger("Experience", experience);
        tag.setInteger("TotalDamage", totalDamage);
        tag.setInteger("SpeedBoost", speedBoost);
        tag.setInteger("HealthBoost", healthBoost);
        tag.setInteger("SkillHealing", skillHealing);
        tag.setInteger("SkillAttack", skillAttack);
        tag.setInteger("SkillDefend", skillDefend);
        tag.setInteger("SkillSpeed", skillSpeed);
        tag.setInteger("Interest", interest);
        tag.setInteger("Armor", armor);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        level = tag.getInteger("Level");
        setOwnerString(tag.getString("Owner"));
        experience = tag.getInteger("Experience");
        totalDamage = tag.getInteger("TotalDamage");
        speedBoost = tag.getInteger("SpeedBoost");
        healthBoost = tag.getInteger("HealthBoost");
        skillHealing = tag.getInteger("SkillHealing");
        skillAttack = tag.getInteger("SkillAttack");
        skillDefend = tag.getInteger("SkillDefend");
        skillSpeed = tag.getInteger("SkillSpeed");
        interest = tag.getInteger("Interest");
        armor = tag.getInteger("Armor");
    }

    @Override
    protected void initEntityAI() {
        super.initEntityAI();

        switch (getWanderState()) {
            case 0:
            case 1:
                if (isTamed()) {
                    targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
                }
                break;
            case 2:
                tasks.addTask(3, new EntityCreepAIFollowOwner(this, 1.0D, 6.0F, 2.0F));
                if (isTamed()) {
                    targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
                    targetTasks.addTask(2, new EntityCreepAIOwnerHurtByTarget(this));
                    targetTasks.addTask(3, new EntityCreepAIOwnerHurtTarget(this));
                    targetTasks.addTask(4, new EntityCreepAIFollowOwnerTarget(this));
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsEntity");
        props.setInteger("Level", getLevel());
        props.setInteger("Interest", interest);
        props.setInteger("TotalDamage", getTotalDamage());
        props.setInteger("Experience", getExperience());
        props.setInteger("HealthBoost", healthBoost);
        props.setInteger("SpeedBoost", getSpeedBoost());
        props.setInteger("Armor", armor);
        props.setInteger("SkillHealing", getSkillHealing());
        props.setInteger("SkillAttack", getSkillAttack());
        props.setInteger("SkillDefend", getSkillDefend());
        props.setInteger("SkillSpeed", getSkillSpeed());

        UUID ownerId = getOwnerId();
        if (ownerId != null) {
            props.setString("Owner", ownerId.toString());
        }

        compound.setTag("MoreCreepsEntity", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        NBTTagCompound props = compound.getCompoundTag("MoreCreepsEntity");

        if (props.hasKey("ModelSize")) {
            setModelSize(props.getFloat("ModelSize"));
        }
        if (props.hasKey("HealthBoost")) {
            setHealthBoost(props.getInteger("HealthBoost"));
        }
        if (props.hasKey("Level")) {
            setLevel(props.getInteger("Level"));
        }
        if (props.hasKey("Interest")) {
            setInterest(props.getInteger("Interest"));
        }
        if (props.hasKey("TotalDamage")) {
            setTotalDamage(props.getInteger("TotalDamage"));
        }
        if (props.hasKey("Experience")) {
            setExperience(props.getInteger("Experience"));
        }
        if (props.hasKey("Armor")) {
            setArmor(props.getInteger("Armor"));
        }
        if (props.hasKey("SkillHealing")) {
            setSkillHealing(props.getInteger("SkillHealing"));
        }
        if (props.hasKey("SkillAttack")) {
            setSkillAttack(props.getInteger("SkillAttack"));
        }
        if (props.hasKey("SkillDefend")) {
            setSkillDefend(props.getInteger("SkillDefend"));
        }
        if (props.hasKey("SkillSpeed")) {
            setSkillSpeed(props.getInteger("SkillSpeed"));
        }
        if (props.hasKey("SpeedBoost")) {
            setSpeedBoost(props.getInteger("SpeedBoost"));
        }
        if (props.hasKey("Owner")) {
            setOwner(UUID.fromString(props.getString("Owner")));
        }

        updateAttributes();

        super.readEntityFromNBT(compound);
    }

    // ------------------------------------------------------------------------------------------------
    // Attributes
    // ------------------------------------------------------------------------------------------------

    @Override
    protected void updateAttackStrength() {
        double attackDamage = getAttackDamage() + (getLevelDamageMultiplier() * (getLevel() - 1));

        switch (getArmor()) {
            case 1:
                attackDamage++;
                break;
            case 2:
                attackDamage += 3;
                break;
            case 3:
                attackDamage += 2;
                break;
            case 4:
                attackDamage += 6;
                break;
            default:
                break;
        }

        getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(attackDamage);
    }

    @Override
    protected void updateMoveSpeed() {
        double speed = getMoveSpeed() + (getLevelSpeedMultiplier() * (getLevel() - 1));
        if (getSpeedBoost() > 0) {
            speed += 0.75D;
        }
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(speed);
    }

    @Override
    protected void updateHealth() {
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(
                getBaseHealth()
                        + (getLevelHealthMultiplier() * (getLevel() - 1))
                        + getHealthBoost()
                        + getArmorHealthBonus(getArmor()));
        syncUnspawnedHealth();
    }

    @Override
    protected void updateTexture() {
        if (baseTexture == null || baseTexture.isEmpty()) {
            return;
        }

        StringBuilder builder = new StringBuilder(baseTexture);
        switch (getArmor()) {
            case 1:
                builder.append('l');
                break;
            case 2:
                builder.append('g');
                break;
            case 3:
                builder.append('i');
                break;
            case 4:
                builder.append('d');
                break;
            default:
                break;
        }
        builder.append(".png");
        setTexture(builder.toString());
    }

    // ------------------------------------------------------------------------------------------------
    // Taming and feeding
    // ------------------------------------------------------------------------------------------------

    public int getInterest() {
        return interest;
    }

    protected void setInterest(int value) {
        int clamped = Math.max(0, Math.min(100, value));
        if (interest != clamped) {
            interest = clamped;
            markSyncDirty();
        }
    }

    protected void addInterest(int amount, EntityPlayer player) {
        if (!isTamable() || isTamed()) {
            return;
        }

        setInterest(getInterest() + amount);
        if (getInterest() >= 100) {
            tame(player);
        }
    }

    public void feed(EntityPlayer player, float healthToAdd, int interestToAdd) {
        addHealth(healthToAdd);
        addInterest(interestToAdd, player);

        String fullSound = getFullSound();
        String eatSound = (getHealth() >= getMaxHealth() && fullSound != null) ? fullSound : getEatSound();
        if (eatSound != null) {
            playSound(eatSound, getSoundVolume(), getSoundPitch());
        }
    }

    public int getArmor() {
        return armor;
    }

    protected void setArmor(int value) {
        if (armor != value) {
            armor = value;
            markSyncDirty();
        }
        updateHealth();
        updateAttackStrength();
        updateTexture();
    }

    public void tame(EntityPlayer player) {
        setInterest(0);
        setOwner(player);

        updateAttributes();
        setHealth(getMaxHealth());
        setWanderState(2);

        String[] names = getTamedNames();
        if (!hasCustomNameTag() && names.length > 0) {
            setCustomNameTag(names[rand.nextInt(names.length)]);
        }

        String tamedSound = getTamedSound();
        if (tamedSound != null) {
            playSound(tamedSound, getSoundVolume(), getSoundPitch());
        }

        if (!worldObj.isRemote) {
            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.tamed", getCommandSenderName()));
        }
    }

    public void untame() {
        clearOwner();
        setCustomNameTag("");
        setInterest(0);
    }

    public boolean isTamed() {
        return getOwnerId() != null;
    }

    @Override
    public boolean canRidePlayer(EntityPlayer player) {
        return !isTamable() || (isTamed() && isPlayerOwner(player));
    }

    @Override
    public boolean isRideable() {
        return false;
    }

    public boolean canPlayerRide(EntityPlayer player) {
        return !isTamable() || (isTamed() && isPlayerOwner(player));
    }

    protected boolean shouldOpenTamableMenu(Item item) {
        return false;
    }

    protected boolean canUseTamableMenu() {
        return false;
    }

    @Override
    protected boolean canDespawn() {
        return !isTamed() && super.canDespawn();
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack itemStack = player.inventory.getCurrentItem();

        if (isEntityAlive()) {
            if (itemStack == null) {
                if (player.isSneaking() && isTamed() && isPlayerOwner(player) && canUseTamableMenu()) {
                    openTamableMenu(player);
                    return true;
                } else if (isRideable() && getFirstPassenger() != player && riddenByEntity == null
                        && player.ridingEntity == null) {
                    // A refusal is explained to the player by canPlayerRide, so the click is handled either way;
                    // returning false would let Battlegear repeat the interaction with the offhand (second message).
                    if (canPlayerRide(player) && !worldObj.isRemote) {
                        player.mountEntity(this);
                    }
                    return true;
                }
            } else {
                Item item = itemStack.getItem();
                if (isTamed() && isPlayerOwner(player) && canUseTamableMenu()
                        && (item == Items.book || item == Items.paper || shouldOpenTamableMenu(item))) {
                    openTamableMenu(player);
                    return true;
                }
            }
        }

        return super.interact(player);
    }

    /** Taming feedback sent by CreepsPetHelper.showTamingResult: hearts (7) or smoke (6), as EntityTameable draws them. */
    @Override
    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public void handleHealthUpdate(byte id) {
        if (id == 6 || id == 7) {
            String particle = id == 7 ? "heart" : "smoke";
            for (int i = 0; i < 7; i++) {
                worldObj.spawnParticle(particle,
                        posX + (rand.nextFloat() * width * 2.0F) - width, posY + 0.5D + rand.nextFloat() * height,
                        posZ + (rand.nextFloat() * width * 2.0F) - width,
                        rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
            }
            return;
        }
        super.handleHealthUpdate(id);
    }

    protected void openTamableMenu(EntityPlayer player) {
        if (!worldObj.isRemote && player instanceof EntityPlayerMP) {
            CreepsNetwork.CHANNEL.sendTo(new MessageOpenGuiTamableEntity(getEntityId()), (EntityPlayerMP) player);
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Death and ticking
    // ------------------------------------------------------------------------------------------------

    @Override
    protected void handleDeathDrops(DamageSource cause) {
        if (isTamed() && canBeRevived()) {
            if (!(this instanceof EntityTombstone)) {
                EntityTombstone tombstone = new EntityTombstone(worldObj, this);
                tombstone.determineBaseTexture();
                tombstone.setInitialHealth();
                worldObj.spawnEntityInWorld(tombstone);
            }
        } else {
            dropDeathItems();
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        int healing = getSkillHealing();
        if (healTimer > 0) {
            healTimer--;
        }

        // Both sides run the timer (as 1.12.2 did) so the client can show the heal hearts; health itself is
        // authoritative on the server and reaches the client through the vanilla health watcher.
        if (healing > 0 && healTimer < 1 && getHealth() < getMaxHealth()) {
            healTimer = (6 - healing) * 200;
            if (worldObj.isRemote) {
                EffectHelper.spawnHeartParticles(this, healing);
            } else {
                addHealth(healing);
            }
        }

        if (speedBoost > 0) {
            speedBoost--;

            if (speedBoost < 1) {
                if (!worldObj.isRemote) {
                    EntityPlayer ownerPlayer = getOwnerPlayer();
                    if (ownerPlayer != null) {
                        ownerPlayer.addChatMessage(new ChatComponentTranslation("entity.morecreeps.speed_boost", getCommandSenderName()));
                    }
                }

                String speedDownSound = getSpeedDownSound();
                if (speedDownSound != null) {
                    playSound(speedDownSound, getSoundVolume(), getSoundPitch());
                }

                updateMoveSpeed();
            }
        }
    }

    protected void giveSpeedBoost(int boost) {
        EffectHelper.smoke(worldObj, this, rand, true);
        setSpeedBoost(Math.max(0, getSpeedBoost()) + boost);
        updateMoveSpeed();

        String speedUpSound = getSpeedUpSound();
        if (speedUpSound != null) {
            playSound(speedUpSound, getSoundVolume(), getSoundPitch());
        }

        int minutesLeft = Math.max((getSpeedBoost() / 21) / 60, 0);
        if (!worldObj.isRemote) {
            EntityPlayer ownerPlayer = getOwnerPlayer();
            if (ownerPlayer != null) {
                ownerPlayer.addChatMessage(new ChatComponentTranslation("entity.morecreeps.speed_boost.left", getCommandSenderName(), minutesLeft));
            }
        }
    }

    /**
     * A creep never targets its owner. Checked where a target is set rather than every tick; {@link #isOwnerEntity}
     * compares UUIDs, so no player lookup is needed.
     */
    @Override
    public void setAttackTarget(EntityLivingBase target) {
        super.setAttackTarget(isOwnerEntity(target) ? null : target);
    }

    private boolean isOwnerEntity(EntityLivingBase entity) {
        return entity instanceof EntityPlayer && ownerUuid != null && ownerUuid.equals(entity.getUniqueID());
    }

    // ------------------------------------------------------------------------------------------------
    // Owner
    // ------------------------------------------------------------------------------------------------

    /** Client render cache for {@link #getLevelLabel}: rebuilt only when the name or level changes. */
    private String levelLabelName;
    private int levelLabelLevel = -1;
    private String levelLabel;

    /** Nametag text with the pet level appended; cached so a shown nametag does not build a string every frame. */
    public String getLevelLabel(String name) {
        int level = getLevel();
        if (level != levelLabelLevel || !name.equals(levelLabelName)) {
            levelLabelName = name;
            levelLabelLevel = level;
            levelLabel = name + " \u00a77(" + level + ")";
        }
        return levelLabel;
    }

    protected void clearOwner() {
        setOwnerString("");
        markSyncDirty();
    }

    public UUID getOwnerId() {
        return ownerUuid;
    }

    /**
     * {@link IEntityOwnable} owner key: the owner's UUID string, or empty when untamed. Only pets report an owner here,
     * so placed or summoned creeps that merely remember a player (Schlump, Tombstone, Hunchback Skeleton, ...) are
     * not treated as pets by the RiftFlux pet roster or vanilla owner checks.
     */
    @Override
    public String func_152113_b() {
        return advertisesOwner() ? owner : "";
    }

    /** Whether this creature is a pet of its owner for other systems; defaults to {@link #isTamable()}. */
    public boolean advertisesOwner() {
        return isTamable();
    }

    public boolean isPlayerOwner(EntityPlayer player) {
        return player != null && ownerUuid != null && ownerUuid.equals(player.getUniqueID());
    }

    /** The remembered player, pet or not (Schlump rewards, Tombstone revival, summoned skeletons, ...). */
    public EntityPlayer getOwnerPlayer() {
        return ownerUuid == null ? null : worldObj.func_152378_a(ownerUuid);
    }

    /** {@link IEntityOwnable} owner: only pets report one (see {@link #advertisesOwner()}). */
    @Override
    public EntityPlayer getOwner() {
        return advertisesOwner() ? getOwnerPlayer() : null;
    }

    public void setOwner(UUID uuid) {
        setOwnerString(uuid.toString());
        markSyncDirty();
    }

    public void setOwner(EntityPlayer player) {
        setOwner(player.getUniqueID());
    }

    private void setOwnerString(String value) {
        owner = value == null ? "" : value;
        ownerUuid = owner.isEmpty() ? null : UUID.fromString(owner);
        // Tamed by the player it was fighting: drop that target (setAttackTarget rejects the owner from now on).
        if (isOwnerEntity(getAttackTarget())) {
            super.setAttackTarget(null);
        }
    }

    @Override
    public Team getTeam() {
        if (isTamed()) {
            EntityPlayer ownerPlayer = getOwnerPlayer();
            if (ownerPlayer != null) {
                return ownerPlayer.getTeam();
            }
        }
        return super.getTeam();
    }

    @Override
    public boolean isOnSameTeam(EntityLivingBase entity) {
        if (isTamed()) {
            EntityPlayer ownerPlayer = getOwnerPlayer();
            if (ownerPlayer != null) {
                return ownerPlayer == entity || ownerPlayer.isOnSameTeam(entity);
            }
        }
        return super.isOnSameTeam(entity);
    }

    public boolean shouldAttackEntity(EntityLivingBase target) {
        return !(isTamed()
                && target instanceof EntityCreepBaseOwnable
                && ((EntityCreepBaseOwnable) target).isPlayerOwner(getOwnerPlayer()));
    }

    // ------------------------------------------------------------------------------------------------
    // Levelling
    // ------------------------------------------------------------------------------------------------

    public String getLevelName() {
        return "";
    }

    public int getLevelDamage() {
        return 0;
    }

    public int getMaxLevel() {
        return 1;
    }

    public int getLevel() {
        return level;
    }

    protected void setLevel(int value) {
        if (level != value) {
            level = value;
            markSyncDirty();
        }
    }

    protected void addExperience(int amount) {
        setExperience(getExperience() + amount);
    }

    public int getExperience() {
        return experience;
    }

    protected void setExperience(int value) {
        if (experience != value) {
            experience = value;
            markSyncDirty();
        }
    }

    public void addTotalDamage(int amount) {
        addExperience(amount);

        int total = amount + getTotalDamage();
        if (total >= getLevelDamage() && getLevel() < getMaxLevel()) {
            int newLevel = getLevel() + 1;
            setLevel(newLevel);
            setTotalDamage(0);

            int healthBoostNew = rand.nextInt(4);
            setHealthBoost(healthBoostNew);
            updateAttributes();
            addHealth(healthBoostNew + getLevelHealthMultiplier());

            if (!worldObj.isRemote) {
                EntityPlayer ownerPlayer = getOwnerPlayer();
                if (ownerPlayer != null) {
                    ownerPlayer.addChatMessage(new ChatComponentTranslation("entity.morecreeps.level_increase", getCommandSenderName(), newLevel));
                }
            }

            String levelUpSound = getLevelUpSound();
            if (levelUpSound != null) {
                playSound(levelUpSound, getSoundVolume(), getSoundPitch());
            }
            return;
        }

        setTotalDamage(total);
    }

    public int getTotalDamage() {
        return totalDamage;
    }

    protected void setTotalDamage(int value) {
        if (totalDamage != value) {
            totalDamage = value;
            markSyncDirty();
        }
    }

    protected float getLevelHealthMultiplier() {
        return 1.0F;
    }

    protected double getLevelDamageMultiplier() {
        return 1.0D;
    }

    protected double getLevelSpeedMultiplier() {
        return 0.0D;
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

            if (isTamed() && canLevelUp() && entity instanceof EntityLivingBase) {
                EntityLivingBase living = (EntityLivingBase) entity;
                int attackSkill = getSkillAttack();

                addTotalDamage((int) (damage * (1.85D + attackSkill)));

                double hitChance = Math.max(5.0D, 1.0D + (getLevel() * 5) + (attackSkill * 4));
                if (rand.nextInt(100) > (100.0D - hitChance)) {
                    float damageDealt = Math.max(1.0F, damage * 0.75F);

                    if (criticalHitCooldown > 0) {
                        criticalHitCooldown--;
                    }

                    if (attackSkill > 1 && rand.nextInt(100) > (100 - (attackSkill * 2)) && criticalHitCooldown < 1) {
                        damageDealt = Math.max(damageDealt, living.getHealth());
                        criticalHitCooldown = 50 - (attackSkill * 8);

                        String criticalHitSound = getCriticalHitSound();
                        if (criticalHitSound != null) {
                            entity.playSound(criticalHitSound, 1.0F, 1.0F);
                        }

                        addTotalDamage(25);
                    }

                    if (living.getHealth() - damageDealt <= 0.0F) {
                        String killSound = getKillSound();
                        if (killSound != null) {
                            playSound(killSound, getSoundVolume(), getSoundPitch());
                        }
                    }

                    addTotalDamage((int) (damageDealt * (1.85D + attackSkill)));

                    return entity.attackEntityFrom(DamageSource.causeThrownDamage(this, entity), damageDealt);
                }
            }
        }

        return hit;
    }

    public int getSpeedBoost() {
        return speedBoost;
    }

    /** Sets the remaining speed-boost ticks; both sides then count down locally. */
    protected void setSpeedBoost(int value) {
        speedBoost = value;
        markSyncDirty();
    }

    public int getHealthBoost() {
        return healthBoost;
    }

    protected void setHealthBoost(int value) {
        if (healthBoost != value) {
            healthBoost = value;
            markSyncDirty();
        }
    }

    public int getSkillAttack() {
        return skillAttack;
    }

    protected void setSkillAttack(int value) {
        if (skillAttack != value) {
            skillAttack = value;
            markSyncDirty();
        }
    }

    public int getSkillHealing() {
        return skillHealing;
    }

    protected void setSkillHealing(int value) {
        if (skillHealing != value) {
            skillHealing = value;
            markSyncDirty();
        }
    }

    public int getSkillDefend() {
        return skillDefend;
    }

    protected void setSkillDefend(int value) {
        if (skillDefend != value) {
            skillDefend = value;
            markSyncDirty();
        }
    }

    public int getSkillSpeed() {
        return skillSpeed;
    }

    protected void setSkillSpeed(int value) {
        if (skillSpeed != value) {
            skillSpeed = value;
            markSyncDirty();
        }
    }

    public int getSkillLevel(String skill) {
        if ("attack".equals(skill)) {
            return getSkillAttack();
        }
        if ("defend".equals(skill)) {
            return getSkillDefend();
        }
        if ("healing".equals(skill)) {
            return getSkillHealing();
        }
        if ("speed".equals(skill)) {
            return getSkillSpeed();
        }
        return 0;
    }

    public int getRequiredLevelForSkill(String skill) {
        return getSkillLevel(skill) * 5;
    }

    public boolean canLevelSkill(String skill) {
        return getSkillLevel(skill) < 5 && getLevel() >= getRequiredLevelForSkill(skill);
    }

    public void levelUpSkill(String skill) {
        if (getSkillLevel(skill) >= 5) {
            return;
        }

        if ("attack".equals(skill)) {
            setSkillAttack(getSkillAttack() + 1);
            updateAttackStrength();
        } else if ("defend".equals(skill)) {
            setSkillDefend(getSkillDefend() + 1);
        } else if ("healing".equals(skill)) {
            setSkillHealing(getSkillHealing() + 1);
        } else if ("speed".equals(skill)) {
            setSkillSpeed(getSkillSpeed() + 1);
            updateMoveSpeed();
        }
    }

    public void onRevive(NBTTagCompound compound) {
    }

    public void onTombstoneCreate(NBTTagCompound compound) {
    }

    protected String getTamedSound() {
        return null;
    }

    public boolean canLevelUp() {
        return false;
    }

    public boolean canBeRevived() {
        return false;
    }
}
