package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

/**
 * Evil Scientist: builds a cobblestone tower, runs lightning experiments on top of it and releases evil
 * creatures.
 *
 * <p>The tower state machine only runs on the server; the client only needs the texture, which the base class
 * syncs. Effects the 1.12.2 client spawned locally are sent from the server as particle packets.</p>
 *
 * <p>Lightning: 1.2.5 struck real lightning during the experiments; 1.12.2 made the bolts effect-only. The 1.2.5
 * bolts are the default, and {@link HostilesConfig#evilScientistRealLightning} switches to a visual-only flash
 * (1.7.10 has no effect-only bolt).</p>
 *
 * <p>As in 1.2.5 the scientist only fights once it is truly evil: after an experiment or after a player hits it.
 * Every hit by an entity flings it in the attacker's facing direction.</p>
 */
public class EntityEvilScientist extends EntityCreepBase implements IMob, IEntityCanChangeSize {
    /** 1.7.10 ladder metadata for a ladder attached to the block on its +Z side (facing north). */
    private static final int LADDER_META_NORTH = 2;

    private int stage;
    private boolean trulyEvil;
    private boolean towerBuilt;
    private int experimentTimer;
    private boolean experimentStart;
    private int numExperiments;
    private int towerHeight;
    private int towerX;
    private int towerY;
    private int towerZ;
    private boolean water;

    public EntityEvilScientist(World worldIn) {
        super(worldIn);

        creatureType = EnumCreatureType.monster;

        isImmuneToFire = true;

        baseHealth = (float) rand.nextInt(30) + 10.0F;

        baseSpeed = 0.3D;

        // 1.2.5 used the EntityMob default attack strength.
        baseAttackDamage = 2.0D;

        experimentTimer = rand.nextInt(100) + 100;

        numExperiments = HostilesConfig.evilScientistWaves > 0 ? HostilesConfig.evilScientistWaves : rand.nextInt(3) + 1;

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);
        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        // 1.2.5 attackEntity did nothing until the scientist was truly evil.
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true) {
            @Override
            public boolean shouldExecute() {
                return trulyEvil && super.shouldExecute();
            }

            @Override
            public boolean continueExecuting() {
                return trulyEvil && super.continueExecuting();
            }
        });
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        // 1.2.5 findPlayerToAttack: the nearest visible player within 16 blocks, only while truly evil.
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true, false, new IEntitySelector() {
            @Override
            public boolean isEntityApplicable(Entity entity) {
                return trulyEvil;
            }
        }));
    }

    @Override
    protected void updateTexture() {
        if (getTrulyEvil()) {
            setTexture("textures/entity/evilscientistblown.png");
        } else {
            setTexture("textures/entity/evilscientist.png");
        }
    }

    public int getStage() {
        return stage;
    }

    protected void setStage(int i) {
        if (stage != i) {
            stage = i;
            // Stage 3 pins the scientist on top of the tower. 1.12.2 zeroed baseSpeed there and never restored
            // it, leaving the scientist frozen after the experiments; the speed now follows the stage.
            updateMoveSpeed();
        }
    }

    @Override
    protected double getMoveSpeed() {
        if (stage == 3) {
            return 0.0D;
        }

        if (getTrulyEvil()) {
            return 0.5D;
        }

        return super.getMoveSpeed();
    }

    public boolean getTrulyEvil() {
        return trulyEvil;
    }

    protected void setTrulyEvil(boolean b) {
        if (trulyEvil != b) {
            trulyEvil = b;
            updateTexture();
            updateMoveSpeed();
        }
    }

    @Override
    protected String getLivingSound() {
        // 1.2.5: laughs until it is on its tower, then the experiment explosions.
        return stage < 3 ? CreepsSounds.evilLaughSound : CreepsSounds.evilExplosionSound;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        Entity attacker = source.getEntity();

        if (!worldObj.isRemote && attacker != null && !isEntityInvulnerable() && !isRiding()) {
            if (attacker instanceof EntityPlayer) {
                setTrulyEvil(true);
            }

            // 1.2.5 flung the scientist along the attacker's facing before the normal knockback halves it.
            CreepsSpawnRules.fling(this, attacker, 4.0D, false);
        }

        return super.attackEntityFrom(source, amount);
    }

    /** 1.2.5 spawn rules: bright open ground that is not a built floor, at most 4 scientists around. */
    @Override
    public boolean getCanSpawnHere() {
        return !CreepsSpawnRules.isBuiltGround(CreepsSpawnRules.groundBlock(this))
                && CreepsSpawnRules.hasRoom(this)
                && CreepsSpawnRules.seesSky(this)
                && CreepsSpawnRules.fullLight(this) > 10
                && CreepsSpawnRules.belowCap(this, EntityEvilScientist.class, 4);
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.evilHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.evilExplosionSound;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(5) == 0) {
            dropItem(Items.cooked_porkchop, rand.nextInt(3) + 1);
        } else {
            dropItem(Item.getItemFromBlock(Blocks.sand), rand.nextInt(3) + 1);
        }
    }

    @Override
    public void onDeath(DamageSource damageSource) {
        tearDownTower();

        super.onDeath(damageSource);
    }

    @Override
    public void setDead() {
        tearDownTower();

        super.setDead();
    }

    /** Removes the tower. {@code towerBuilt} is server-only state, so this never touches client worlds. */
    private void tearDownTower() {
        if (!getTowerBuilt()) {
            return;
        }

        int iTowerHeight = getTowerHeight();

        for (int b = 0; b < iTowerHeight + 1; b++) {
            worldObj.setBlockToAir(towerX, towerY + b, towerZ);

            // 1.12.2 spawned 40 large-smoke particles for each of the 9 inner positions of every level, all in
            // the same area; one 40-particle burst per level gives the same look.
            spawnServerParticles("largesmoke",
                    2.0D + towerX, 1.0D + towerY + b + height * 0.5D + 2.0D, 2.0D + towerZ,
                    40, width, height * 0.5D, width, 0.02D);

            for (int c = 0; c < 3; c++) {
                for (int d = 0; d < 3; d++) {
                    worldObj.setBlockToAir(towerX + d, towerY + b, towerZ + c + 1);

                    worldObj.setBlockToAir(towerX + c + 1, towerY + b, towerZ + d);
                }
            }
        }

        setTowerBuilt(false);
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    public boolean getTowerBuilt() {
        return towerBuilt;
    }

    protected void setTowerBuilt(boolean b) {
        towerBuilt = b;
    }

    public boolean getExperimentStart() {
        return experimentStart;
    }

    protected void setExperimentStart(boolean b) {
        experimentStart = b;
    }

    public int getExperimentTimer() {
        return experimentTimer;
    }

    protected void setExperimentTimer(int i) {
        experimentTimer = i;
    }

    public int getNumExperiments() {
        return numExperiments;
    }

    protected void setNumExperiments(int i) {
        numExperiments = i;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsEvilScientist");

        props.setInteger("ExperimentTimer", getExperimentTimer());
        props.setBoolean("ExperimentStart", getExperimentStart());
        props.setInteger("Stage", getStage());
        props.setInteger("NumExperiments", getNumExperiments());
        props.setBoolean("TrulyEvil", getTrulyEvil());
        props.setBoolean("TowerBuilt", getTowerBuilt());
        props.setInteger("TowerHeight", getTowerHeight());
        props.setInteger("TowerPosX", towerX);
        props.setInteger("TowerPosY", towerY);
        props.setInteger("TowerPosZ", towerZ);
        props.setFloat("BaseHealth", baseHealth);

        compound.setTag("MoreCreepsEvilScientist", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        NBTTagCompound props = compound.getCompoundTag("MoreCreepsEvilScientist");

        if (props.hasKey("ExperimentTimer")) {
            setExperimentTimer(props.getInteger("ExperimentTimer"));
        }

        if (props.hasKey("ExperimentStart")) {
            setExperimentStart(props.getBoolean("ExperimentStart"));
        }

        if (props.hasKey("Stage")) {
            setStage(props.getInteger("Stage"));
        }

        if (props.hasKey("NumExperiments")) {
            setNumExperiments(props.getInteger("NumExperiments"));
        }

        if (props.hasKey("TrulyEvil")) {
            setTrulyEvil(props.getBoolean("TrulyEvil"));
        }

        // Each experiment raised the maximum health by 50 in 1.2.5; keep it across reloads.
        if (props.hasKey("BaseHealth")) {
            baseHealth = props.getFloat("BaseHealth");
        }

        if (props.hasKey("TowerBuilt")) {
            setTowerBuilt(props.getBoolean("TowerBuilt"));
        }

        if (props.hasKey("TowerHeight")) {
            setTowerHeight(props.getInteger("TowerHeight"));
        }

        if (props.hasKey("TowerPosX") && props.hasKey("TowerPosY") && props.hasKey("TowerPosZ")) {
            setTowerPos(props.getInteger("TowerPosX"), props.getInteger("TowerPosY"), props.getInteger("TowerPosZ"));
        }

        // The base class re-applies texture, speed and health from the state read above.
        super.readEntityFromNBT(compound);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        fallDistance = 0.0F;

        if (worldObj.isRemote) {
            return;
        }

        // The tower comes down once every player has left its range, like it does when he dies, despawns or ends his
        // waves; he starts over later.
        if (getTowerBuilt() && GriefingConfig.evilScientistTowerRange > 0
                && worldObj.getClosestPlayer(towerX, towerY, towerZ, GriefingConfig.evilScientistTowerRange) == null) {
            tearDownTower();
            setStage(6);
        }

        if (getStage() == 3 && (posY + 3.0D) < (double) (towerY + getTowerHeight())) {
            setStage(2);
        }

        if (getStage() == 0) {
            if (getExperimentTimer() > 0 && !getExperimentStart()) {
                setExperimentTimer(getExperimentTimer() - 1);
            }

            if (getExperimentTimer() < 1) {
                setExperimentStart(true);

                setStage(1);

                setExperimentTimer(rand.nextInt(5000) + 100);
            }
        }

        if (getStage() == 1 && onGround && getExperimentStart() && posY > 63.0D) {
            tryBuildTower();
        }

        if (getStage() == 2) {
            if (posX < (double) towerX) {
                motionX = 0.20000000298023224D;
            }

            if (posZ < (double) towerZ) {
                motionZ = 0.20000000298023224D;
            }

            if (Math.abs(posX - (double) towerX) < 0.40000000596046448D && Math.abs(posZ - (double) towerZ) < 0.40000000596046448D) {
                motionX = 0.0D;

                motionZ = 0.0D;

                motionY = 0.30000001192092896D;

                worldObj.setBlockToAir(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) + 2, MathHelper.floor_double(posZ));

                if (posY > (double) (towerY + getTowerHeight())) {
                    motionY = 0.0D;

                    posZ++;

                    posX++;

                    setStage(3);

                    setExperimentTimer(rand.nextInt(1000) + 500);

                    setExperimentStart(false);
                }
            }
        }

        if (getStage() == 3) {
            runExperiment();
        }

        if (getStage() == 4) {
            finishExperiment();
        }

        if (getStage() == 5) {
            tearDownTower();

            setStage(6);
        }

        if (getStage() == 6) {
            setExperimentTimer(rand.nextInt(5000) + 100);

            setStage(0);
        }
    }

    private void tryBuildTower() {
        int tX = MathHelper.floor_double(posX) + 2;
        int tY = MathHelper.floor_double(posY);
        int tZ = MathHelper.floor_double(posZ) + 2;

        setTowerPos(tX, tY, tZ);

        setTowerHeight(rand.nextInt(20) + 10);

        int iTowerHeight = getTowerHeight();

        // 1.12.2 summed the block ids of the footprint and required 0, i.e. every block had to be air.
        boolean clear = true;

        for (int i = 0; i < iTowerHeight && clear; i++) {
            for (int q = 0; q < 3 && clear; q++) {
                for (int k = 0; k < 3; k++) {
                    if (Block.getIdFromBlock(worldObj.getBlock(tX + k, tY + i, tZ + q + 1)) != 0
                            || Block.getIdFromBlock(worldObj.getBlock(tX + q + 1, tY + i, tZ + k)) != 0) {
                        clear = false;
                        break;
                    }
                }
            }
        }

        boolean housesNear = !worldObj.getEntitiesWithinAABB(EntityDogHouse.class, boundingBox.expand(30.0D, 30.0D, 30.0D)).isEmpty();

        Block checkBlock = worldObj.getBlock(tX + 2, tY - 1, tZ + 2);

        if (GriefingConfig.evilScientistBuildsTower && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing") && !housesNear && clear && checkBlock != Blocks.air && checkBlock != Blocks.water && checkBlock != Blocks.flowing_water
                && (!HostilesConfig.evilScientistNeedsNearbyPlayer || worldObj.getClosestPlayerToEntity(this, 20.0D) != null)) {
            setTowerBuilt(true);

            for (int a = 0; a < iTowerHeight; a++) {
                for (int b = 0; b < 3; b++) {
                    for (int c = 0; c < 3; c++) {
                        Block block = rand.nextInt(5) == 0 ? Blocks.mossy_cobblestone : Blocks.cobblestone;

                        worldObj.setBlock(tX + c, tY + a, tZ + b + 1, block);

                        block = rand.nextInt(5) == 0 ? Blocks.mossy_cobblestone : Blocks.cobblestone;

                        worldObj.setBlock(tX + b + 1, tY + a, tZ + c, block);
                    }
                }
            }

            worldObj.setBlock(tX + 2, tY + iTowerHeight, tZ + 2, Blocks.crafting_table);

            // The ladder column sits in the tower's notch at (tX, tZ) with tower blocks at +X and +Z. 1.12.2 used
            // the default (north-facing) ladder, which leans on the +Z block; 1.7.10 metadata 0 is not a valid
            // ladder and would pop off, so the facing is set explicitly.
            for (int i = 0; i < iTowerHeight; i++) {
                worldObj.setBlock(tX, tY + i, tZ, Blocks.ladder, LADDER_META_NORTH, 3);
            }

            setStage(2);
        } else {
            setStage(0);

            setExperimentTimer(rand.nextInt(100) + 50);

            setExperimentStart(false);
        }
    }

    private void runExperiment() {
        int iTowerHeight = getTowerHeight();

        setPosition(towerX + 2, towerY + iTowerHeight + 1, towerZ + 2);

        motionX = 0.0D;

        motionY = 0.0D;

        motionZ = 0.0D;

        if (getExperimentTimer() > 0) {
            setExperimentTimer(getExperimentTimer() - 1);
        }

        if (rand.nextInt(200) == 0) {
            strikeLightning(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) + 3, MathHelper.floor_double(posZ));
        }

        if (rand.nextInt(150) == 0 && !getWater()) {
            worldObj.setBlock(towerX + 2, towerY + iTowerHeight, towerZ + 1, Blocks.flowing_water);

            worldObj.setBlock(towerX + 3, towerY + iTowerHeight, towerZ + 2, Blocks.flowing_water);

            worldObj.setBlock(towerX + 1, towerY + iTowerHeight, towerZ + 2, Blocks.flowing_water);

            worldObj.setBlock(towerX + 2, towerY + iTowerHeight, towerZ + 3, Blocks.flowing_water);

            setWater(true);
        }

        if (rand.nextInt(8) == 0) {
            spawnEvilLight(towerX, towerY + iTowerHeight, towerZ);
        }

        if (rand.nextInt(10) == 0) {
            towerTopSmoke(iTowerHeight);
        }

        if (!getExperimentStart()) {
            towerTopSmoke(iTowerHeight);

            spawnEvilLight(towerX, towerY + iTowerHeight + 10, towerZ);

            setExperimentStart(true);
        }

        if (getExperimentTimer() < 1) {
            worldObj.createExplosion(null, towerX + 2, towerY + iTowerHeight + 4, towerZ + 2, 2.0F, true);

            setExperimentStart(true);

            setStage(4);
        }
    }

    private void finishExperiment() {
        int x = MathHelper.floor_double(posX);

        int y = MathHelper.floor_double(boundingBox.minY);

        int z = MathHelper.floor_double(posZ);

        int randInt = rand.nextInt(5) + 1;

        for (int i = 0; i < randInt; i++) {
            strikeLightning(x + rand.nextInt(4) - 2, y + 6, z + rand.nextInt(4) - 2);
        }

        // 1.2.5 played "evilexperiment", a sound that never shipped; the explosion laugh stands in for it.
        playSound(CreepsSounds.evilExplosionSound, getSoundVolume(), getSoundPitch());

        setTrulyEvil(true);

        // 1.2.5: every experiment adds 50 to the base health and restores it fully.
        baseHealth += 50.0F;

        updateHealth();

        setHealth(getMaxHealth());

        randInt = rand.nextInt(4) + 1;

        int iTowerHeight = getTowerHeight();

        for (int i = 0; i < randInt; i++) {
            switch (rand.nextInt(4)) {
                case 0:
                    int randInt2 = rand.nextInt(8) + 2;

                    for (int j = 0; j < randInt2; j++) {
                        EntityEvilSnowman evilSnowman = new EntityEvilSnowman(worldObj);

                        evilSnowman.setLocationAndAngles(towerX + rand.nextInt(3), towerY + iTowerHeight + 1, towerZ + rand.nextInt(3), rotationYaw, 0.0F);

                        evilSnowman.determineBaseTexture();

                        evilSnowman.setInitialHealth();

                        evilSnowman.motionX = rand.nextFloat() * 0.3F;

                        evilSnowman.motionY = rand.nextFloat() * 0.4F;

                        evilSnowman.motionZ = rand.nextFloat() * 0.4F;

                        evilSnowman.fallDistance = -35.0F;

                        worldObj.spawnEntityInWorld(evilSnowman);
                    }

                    break;
                case 1:
                    EntityEvilCreature evilCreature = new EntityEvilCreature(worldObj);

                    evilCreature.setLocationAndAngles(towerX, towerY + iTowerHeight + 1, towerZ, rotationYaw, 0.0F);

                    evilCreature.determineBaseTexture();

                    evilCreature.setInitialHealth();

                    worldObj.spawnEntityInWorld(evilCreature);

                    break;
                case 2:
                    EntityEvilPig evilPig = new EntityEvilPig(worldObj);

                    evilPig.setLocationAndAngles(towerX, towerY + iTowerHeight + 1, towerZ, rotationYaw, 0.0F);

                    evilPig.determineBaseTexture();

                    evilPig.setInitialHealth();

                    worldObj.spawnEntityInWorld(evilPig);

                    break;
                case 3:
                    EntityEvilChicken evilChicken = new EntityEvilChicken(worldObj);

                    evilChicken.setLocationAndAngles(towerX + rand.nextInt(3), towerY + iTowerHeight + 1, towerZ + rand.nextInt(3), rotationYaw, 0.0F);

                    evilChicken.determineBaseTexture();

                    evilChicken.setInitialHealth();

                    evilChicken.motionX = rand.nextFloat() * 0.3F;

                    evilChicken.motionY = rand.nextFloat() * 0.4F;

                    evilChicken.motionZ = rand.nextFloat() * 0.4F;

                    evilChicken.fallDistance = -35.0F;

                    worldObj.spawnEntityInWorld(evilChicken);

                    break;
                default:
                    break;
            }
        }

        setNumExperiments(getNumExperiments() - 1);

        if (getNumExperiments() < 1) {
            setNumExperiments(HostilesConfig.evilScientistWaves > 0 ? HostilesConfig.evilScientistWaves : rand.nextInt(4) + 1);

            setStage(5);
        } else {
            setStage(3);

            setExperimentTimer(rand.nextInt(500) + 500);

            setExperimentStart(false);
        }
    }

    private void spawnEvilLight(double x, double y, double z) {
        EntityEvilLight evilLight = new EntityEvilLight(worldObj);

        evilLight.setLocationAndAngles(x, y, z, rotationYaw, 0.0F);

        evilLight.determineBaseTexture();

        evilLight.setInitialHealth();

        worldObj.spawnEntityInWorld(evilLight);
    }

    private void towerTopSmoke(int iTowerHeight) {
        spawnServerParticles("largesmoke",
                2.0D + towerX, 1.0D + towerY + iTowerHeight + height * 0.5D + 2.0D, 2.0D + towerZ,
                40, width, height * 0.5D, width, 0.02D);
    }

    /** A real bolt as in 1.2.5, or the visual-only flash when {@link HostilesConfig#evilScientistRealLightning} is off. */
    private void strikeLightning(int x, int y, int z) {
        if (HostilesConfig.evilScientistRealLightning) {
            worldObj.addWeatherEffect(new EntityLightningBolt(worldObj, x, y, z));
            return;
        }

        spawnServerParticles("hugeexplosion", x + 0.5D, y, z + 0.5D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        spawnServerParticles("explode", x + 0.5D, y, z + 0.5D, 20, 0.5D, 2.0D, 0.5D, 0.05D);
        worldObj.playSoundEffect(x + 0.5D, y, z + 0.5D, "ambient.weather.thunder", 10000.0F, 0.8F + rand.nextFloat() * 0.2F);
    }

    /** Sends a particle burst to nearby clients (the state machine that triggers these runs server-side only). */
    private void spawnServerParticles(String name, double x, double y, double z, int count,
                                      double spreadX, double spreadY, double spreadZ, double speed) {
        if (worldObj instanceof WorldServer) {
            ((WorldServer) worldObj).func_147487_a(name, x, y, z, count, spreadX, spreadY, spreadZ, speed);
        }
    }

    public int getTowerHeight() {
        return towerHeight;
    }

    protected void setTowerHeight(int i) {
        towerHeight = i;
    }

    public int getTowerX() {
        return towerX;
    }

    public int getTowerY() {
        return towerY;
    }

    public int getTowerZ() {
        return towerZ;
    }

    protected void setTowerPos(int x, int y, int z) {
        towerX = x;
        towerY = y;
        towerZ = z;
    }

    public boolean getWater() {
        return water;
    }

    protected void setWater(boolean b) {
        water = b;
    }

    @Override
    protected boolean canDespawn() {
        if (getStage() != 0) {
            return false;
        }

        return super.canDespawn();
    }

    @Override
    public float maxShrink() {
        return 0.4F;
    }

    @Override
    public float getRayAmount() {
        return 0.2F;
    }

    @Override
    public float maxGrowth() {
        return 4.0F;
    }

    @Override
    public void onGrow(EntityGrow source) {
    }

    @Override
    public void onShrink(EntityShrink source) {
    }
}
