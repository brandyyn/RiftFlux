package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/**
 * Caveman / cavewoman: found frozen in ice, thaws when players hit it (freeing one counts toward the caveman rescue
 * achievements), turns evil when attacked while thawed and, when left alone, clears a spot and builds a hut from the
 * surrounding ground material. As in 1.2.5 only one caveman per world builds at a time. Frozen level and gender are
 * synced for the model; wandering and building run on the server.
 */
public class EntityCaveman extends EntityCreepBase implements IEntityCanChangeSize {
    private boolean caveGirl;
    private boolean evil;
    private int frozenLevel = 5;
    private int houseChunk;
    private int houseX;
    private int houseY;
    private int houseZ;

    private int talkDelay = 0;
    private Block buildingMaterial = Blocks.snow;

    private static final String ICE_FINISHED_SOUND = "morecreeps:cavemanicefinished";
    private static final int[] FREED_TIERS = {1, 5, 10};

    /**
     * 1.2.5 kept one global "a caveman is building" flag. Here each world remembers its builder; the lock lapses when
     * that caveman stops building, dies, or has not ticked for {@link #BUILD_LOCK_TIMEOUT} ticks (unloaded chunk).
     */
    private static final WeakHashMap<World, BuildLock> BUILD_LOCKS = new WeakHashMap<World, BuildLock>();
    private static final long BUILD_LOCK_TIMEOUT = 40L;

    /** 1.2.5 body width bonus; widens the hitbox and the rendered model. Synced so every client draws the same caveman. */
    private float fat;

    public EntityCaveman(World worldIn) {
        super(worldIn);

        caveGirl = rand.nextInt(100) > 50;

        fat = rand.nextFloat() * 1.0F - rand.nextFloat() * 0.55F;

        setSize(width * 0.8F + fat, height * 1.3F + fat);

        setModelSize(1.25F + (rand.nextFloat() * 1.0F) - (rand.nextFloat() * 0.75F));

        // 1.2.5 health.
        baseHealth = (float) rand.nextInt(15) + 10.0F;

        baseSpeed = 0.3D;

        updateAttributes();
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setBoolean("CaveGirl", caveGirl);
        tag.setInteger("FrozenLevel", frozenLevel);
        tag.setFloat("Fat", fat);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        caveGirl = tag.getBoolean("CaveGirl");
        frozenLevel = tag.getInteger("FrozenLevel");
        fat = tag.getFloat("Fat");
    }

    public float getFat() {
        return fat;
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(true);
        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0D, true));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));

        if (getEvil()) {
            targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
        }
    }

    public boolean getCaveGirl() {
        return caveGirl;
    }

    protected void setCaveGirl(boolean b) {
        if (caveGirl != b) {
            caveGirl = b;
            markSyncDirty();
        }
    }

    public boolean getEvil() {
        return evil;
    }

    protected void setEvil(boolean b) {
        evil = b;
    }

    public int getFrozenLevel() {
        return frozenLevel;
    }

    protected void setFrozenLevel(int i) {
        if (frozenLevel != i) {
            frozenLevel = i;
            markSyncDirty();
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (getFrozenLevel() > 0 && worldObj.isAirBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))) {
            posY--;
        }

        if (handleWaterMovement() || isWet()) {
            setFrozenLevel(0);
        }

        updateMoveSpeed();

        if (worldObj.isRemote) {
            return;
        }

        if (getWanderState() == 0 && getFrozenLevel() < 1 && !getEvil() && !isBuildLockTaken() && rand.nextInt(100) == 0
                && GriefingConfig.cavemanBuildsHuts && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
            setWanderState(1);
        }

        if (getWanderState() == 1 && rand.nextInt(201) == 200 && !getEvil() && !isBuildLockTaken() && checkArea()) {
            setWanderState(2);

            setHouseChunk(0);

            if (worldObj.isAirBlock(houseX, houseY - 1, houseZ) || worldObj.isAirBlock(houseX + 3, houseY - 1, houseZ)) {
                setHousePos(houseX, houseY - 1, houseZ);
            }

            // 1.2.5 cleared the whole site (7 x 7, three blocks high) before building.
            for (int c = -1; c < 6; c++) {
                for (int d = -1; d < 6; d++) {
                    for (int e = 0; e < 3; e++) {
                        worldObj.setBlockToAir(houseX + c, houseY + e, houseZ + d);
                    }
                }
            }
        }

        if (getWanderState() == 2) {
            claimBuildLock();
            buildHouse();
        }
    }

    private void buildHouse() {
        posX = houseX - 1;

        setRotation(45.0F, rotationPitch);

        if (rand.nextInt(50) == 0) {
            switch (getHouseChunk()) {
                case 0:
                    placeHutBlock(houseX + 1, houseY, houseZ);

                    moveNextStage();

                    break;
                case 1:
                    placeHutBlock(houseX + 1, houseY + 1, houseZ);

                    moveNextStage();

                    break;
                case 2:
                    placeHutBlock(houseX + 3, houseY, houseZ);

                    moveNextStage();

                    break;
                case 3:
                    placeHutBlock(houseX + 3, houseY + 1, houseZ);

                    moveNextStage();

                    break;
                case 4:
                    for (int i = 1; i < 4; i++) {
                        placeHutBlock(houseX, houseY, houseZ + i);
                    }

                    moveNextStage();

                    break;
                case 5:
                    for (int i = 1; i < 4; i++) {
                        placeHutBlock(houseX, houseY + 1, houseZ + i);
                    }

                    moveNextStage();

                    break;
                case 6:
                    for (int i = 1; i < 4; i++) {
                        placeHutBlock(houseX + 4, houseY, houseZ + i);
                    }

                    moveNextStage();

                    break;
                case 7:
                    for (int i = 1; i < 4; i++) {
                        placeHutBlock(houseX + 4, houseY + 1, houseZ + i);
                    }

                    moveNextStage();

                    break;
                case 8:
                    for (int i = 1; i < 4; i++) {
                        placeHutBlock(houseX + i, houseY, houseZ + 4);
                    }

                    moveNextStage();

                    break;
                case 9:
                    for (int i = 1; i < 4; i++) {
                        placeHutBlock(houseX + i, houseY + 1, houseZ + 4);
                    }

                    moveNextStage();

                    break;
                case 10:
                    for (int i = 1; i < 4; i++) {
                        for (int k = 1; k < 4; k++) {
                            placeHutBlock(houseX + k, houseY + 2, houseZ + i);
                        }
                    }

                    moveNextStage();

                    break;
                case 11:
                    placeHutBlock(houseX + 2, houseY + 3, houseZ + 2);

                    moveNextStage();

                    break;
                case 12:
                    Item itemToGive = CreepsItems.popsicle;

                    if (rand.nextInt(5) == 0) {
                        itemToGive = Items.fish;
                    }

                    EntityItem entityItem = new EntityItem(worldObj, houseX + 3, houseY, houseZ + 3, new ItemStack(itemToGive, rand.nextInt(4) + 1));
                    entityItem.delayBeforeCanPickup = 10;

                    worldObj.spawnEntityInWorld(entityItem);

                    playSound("random.pop", 0.2F, ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);

                    setWanderState(3);

                    releaseBuildLock();

                    break;
                default:
                    break;
            }
        }

        if (rand.nextInt(10) == 0) {
            setHammerSwing(-2.8F);

            playSound(CreepsSounds.cavemanBuildSound, 1.0F, getSoundPitch());
        }
    }

    private void placeHutBlock(int x, int y, int z) {
        worldObj.setBlock(x, y, z, HostilesConfig.cavemanHutGroundMaterial ? buildingMaterial : Blocks.snow);

        snowFX(x, y, z);
    }

    @Override
    protected boolean isMovementBlocked() {
        if (getFrozenLevel() >= 1 || getWanderState() == 2) {
            return true;
        }

        return super.isMovementBlocked();
    }

    @Override
    protected double getMoveSpeed() {
        if (getFrozenLevel() >= 1) {
            return 0.0D;
        }

        return super.getMoveSpeed();
    }

    /**
     * 1.2.5 site check: a 12 x 12 area three blocks high that is mostly open and free of water, solid corners, and a
     * building material taken from the most common ground: dirt or stone for earthy ground, sandstone for sand or
     * gravel, snow or ice for snowy ground.
     */
    private boolean checkArea() {
        int hX = MathHelper.floor_double(posX);

        int hY = MathHelper.floor_double(posY);

        int hZ = MathHelper.floor_double(posZ);

        int area = 0;

        for (int c = -4; c < 8; c++) {
            for (int d = -4; d < 8; d++) {
                for (int e = 1; e < 4; e++) {
                    if (worldObj.isAirBlock(hX + c, hY + e, hZ + d)) {
                        area++;
                    }

                    Block below = worldObj.getBlock(hX + c, hY + e - 1, hZ + d);
                    if (below == Blocks.water || below == Blocks.flowing_water) {
                        return false;
                    }
                }
            }
        }

        if (area < 350) {
            return false;
        }

        int snow = 0;
        int sand = 0;
        int dirt = 0;

        for (int c = -2; c < 7; c++) {
            for (int d = -2; d < 7; d++) {
                Block ground = worldObj.getBlock(hX + d, hY - 1, hZ + c);

                if (ground == Blocks.stone || ground == Blocks.grass || ground == Blocks.dirt || ground == Blocks.cobblestone) {
                    dirt++;
                } else if (ground == Blocks.sand || ground == Blocks.gravel) {
                    sand++;
                } else if (ground == Blocks.snow_layer || ground == Blocks.ice || ground == Blocks.snow) {
                    snow++;
                }
            }
        }

        if (dirt > sand && dirt > snow) {
            buildingMaterial = rand.nextInt(5) == 0 ? Blocks.stone : Blocks.dirt;
        } else if (sand > dirt && sand > snow) {
            buildingMaterial = Blocks.sandstone;
        } else if (snow > sand && snow > dirt) {
            buildingMaterial = rand.nextInt(5) == 0 ? Blocks.ice : Blocks.snow;
        }

        if (worldObj.isAirBlock(hX, hY - 1, hZ) || worldObj.isAirBlock(hX + 4, hY - 1, hZ + 4)
                || worldObj.isAirBlock(hX, hY - 1, hZ + 4) || worldObj.isAirBlock(hX + 4, hY - 1, hZ)) {
            return false;
        }

        setHousePos(hX, hY, hZ);

        return true;
    }

    private boolean isBuildLockTaken() {
        BuildLock lock = BUILD_LOCKS.get(worldObj);
        if (lock == null) {
            return false;
        }

        EntityCaveman holder = lock.holder.get();
        return holder != null && holder != this && !holder.isDead && holder.getWanderState() == 2
                && worldObj.getTotalWorldTime() - lock.lastTick <= BUILD_LOCK_TIMEOUT;
    }

    private void claimBuildLock() {
        BuildLock lock = BUILD_LOCKS.get(worldObj);
        if (lock == null || lock.holder.get() != this) {
            if (isBuildLockTaken()) {
                // Two builders can coexist after a reload (as in 1.2.5); only the lock holder refreshes it.
                return;
            }
            lock = new BuildLock(this);
            BUILD_LOCKS.put(worldObj, lock);
        }
        lock.lastTick = worldObj.getTotalWorldTime();
    }

    private void releaseBuildLock() {
        BuildLock lock = BUILD_LOCKS.get(worldObj);
        if (lock != null && lock.holder.get() == this) {
            BUILD_LOCKS.remove(worldObj);
        }
    }

    @Override
    public void setDead() {
        if (worldObj != null && !worldObj.isRemote) {
            releaseBuildLock();
        }

        super.setDead();
    }

    /** 1.2.5 spawn rules: open ground under the sky that is not a built floor. */
    @Override
    public boolean getCanSpawnHere() {
        return !CreepsSpawnRules.isBuiltGround(CreepsSpawnRules.groundBlock(this))
                && CreepsSpawnRules.hasRoom(this)
                && CreepsSpawnRules.seesSky(this);
    }

    private static final class BuildLock {
        final WeakReference<EntityCaveman> holder;
        long lastTick;

        BuildLock(EntityCaveman holder) {
            this.holder = new WeakReference<EntityCaveman>(holder);
        }
    }

    @Override
    public void knockBack(Entity entity, float strength, double xRatio, double zRatio) {
        if (getFrozenLevel() >= 1) {
            return;
        }

        super.knockBack(entity, strength, xRatio, zRatio);
    }

    @Override
    public float getBlockPathWeight(int x, int y, int z) {
        Block block = worldObj.getBlock(x, y, z);

        if (block == Blocks.gravel || block == Blocks.stone) {
            return 10.0F;
        }

        return super.getBlockPathWeight(x, y, z);
    }

    @Override
    protected void updateTexture() {
        if (getEvil()) {
            if (getCaveGirl()) {
                setTexture("textures/entity/cavemanladyevil.png");
            } else {
                setTexture("textures/entity/cavemanevil.png");
            }
        } else if (getCaveGirl()) {
            setTexture("textures/entity/cavemanlady.png");
        } else {
            setTexture("textures/entity/caveman.png");
        }
    }

    @Override
    public int getTalkInterval() {
        if (getEvil()) {
            return 120;
        }

        return 180;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
    }

    @Override
    protected String getLivingSound() {
        if (getEvil()) {
            return CreepsSounds.cavemanEvilSound;
        } else if (getAttackTarget() != null) {
            if (getCaveGirl()) {
                return CreepsSounds.cavewomanFreeSound;
            } else {
                return CreepsSounds.cavemanFreeSound;
            }
        } else if (getCaveGirl()) {
            if (getFrozenLevel() < 1) {
                return CreepsSounds.cavewomanFreeSound;
            } else {
                return CreepsSounds.cavewomanFrozenSound;
            }
        } else if (getFrozenLevel() < 1) {
            return CreepsSounds.cavemanFreeSound;
        }

        return CreepsSounds.cavemanFrozenSound;
    }

    @Override
    protected String getHurtSound() {
        if (getFrozenLevel() > 0) {
            return null;
        } else if (getCaveGirl()) {
            return CreepsSounds.cavewomanHurtSound;
        }

        return CreepsSounds.cavemanHurtSound;
    }

    @Override
    protected String getDeathSound() {
        if (getCaveGirl()) {
            return CreepsSounds.cavewomanDeadSound;
        }

        return CreepsSounds.cavemanDeadSound;
    }

    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            dropItem(Items.porkchop, rand.nextInt(3) + 1);
        }

        if (rand.nextInt(10) == 0) {
            dropItem(CreepsItems.popsicle, rand.nextInt(3) + 1);
        }

        if (rand.nextInt(8) == 0) {
            dropItem(CreepsItems.cavemanClub, 1);
        }
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        // 1.7.10 also calls this on the client when the local player attacks; the evil/thaw state and the AI
        // rebuild are server-side, exactly like vanilla EntityLivingBase refusing client-side damage.
        if (worldObj.isRemote) {
            return false;
        }

        if (getFrozenLevel() < 1) {
            setEvil(true);

            updateTexture();

            initEntityAI();

            return super.attackEntityFrom(source, amount);
        } else {
            if (source.getEntity() instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) source.getEntity();

                playSound(CreepsSounds.cavemanNiceSound, 0.5F, getSoundPitch());

                if (rand.nextInt(100) > 65) {
                    setFrozenLevel(getFrozenLevel() - 1);

                    if (getFrozenLevel() == 0) {
                        // Freed from the ice: 1.2.5 "ice finished" sound and the rescue achievements.
                        playSound(ICE_FINISHED_SOUND, 0.75F, getSoundPitch());
                        MoreCreepsAchievements.progress(player, MoreCreepsAchievements.COUNT_CAVEMAN_ICE, FREED_TIERS,
                                MoreCreepsAchievements.cavemanIce1, MoreCreepsAchievements.cavemanIce5,
                                MoreCreepsAchievements.cavemanIce10);
                        updateMoveSpeed();
                    }
                }

                // 1.2.5 burst ice chips on every hit.
                spawnServerParticles("snowballpoof", posX, posY + 1.0D, posZ, 35, 0.0D, 0.0D);
            }

            hurtTime = 0;
        }

        return false;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsCaveman");

        props.setInteger("FrozenLevel", getFrozenLevel());
        props.setBoolean("CaveGirl", getCaveGirl());
        props.setBoolean("Evil", getEvil());
        props.setInteger("HouseChunk", getHouseChunk());
        props.setInteger("HouseX", houseX);
        props.setInteger("HouseY", houseY);
        props.setInteger("HouseZ", houseZ);
        props.setFloat("MaxHealth", baseHealth);
        props.setString("BuildingMaterial", Block.blockRegistry.getNameForObject(buildingMaterial));

        compound.setTag("MoreCreepsCaveman", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        NBTTagCompound props = compound.getCompoundTag("MoreCreepsCaveman");

        if (props.hasKey("FrozenLevel")) {
            setFrozenLevel(props.getInteger("FrozenLevel"));
        }

        if (props.hasKey("CaveGirl")) {
            setCaveGirl(props.getBoolean("CaveGirl"));
        }

        if (props.hasKey("Evil")) {
            setEvil(props.getBoolean("Evil"));
        }

        if (props.hasKey("HouseChunk")) {
            setHouseChunk(props.getInteger("HouseChunk"));
        }

        if (props.hasKey("HouseX") && props.hasKey("HouseY") && props.hasKey("HouseZ")) {
            setHousePos(props.getInteger("HouseX"), props.getInteger("HouseY"), props.getInteger("HouseZ"));
        }

        if (props.hasKey("MaxHealth")) {
            baseHealth = props.getFloat("MaxHealth");
        }

        if (props.hasKey("BuildingMaterial")) {
            Block material = Block.getBlockFromName(props.getString("BuildingMaterial"));
            buildingMaterial = material == null || material == Blocks.air ? Blocks.snow : material;
        }

        // The base class re-applies texture and attributes from the state read above.
        super.readEntityFromNBT(compound);

        if (!worldObj.isRemote) {
            initEntityAI();
        }
    }

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        // 1.12.2 compared the attack damage attribute to 2.9 here; the intended check is the distance.
        if (getDistanceToEntity(entity) < 2.9F && entity.boundingBox.maxY > boundingBox.minY && entity.boundingBox.minY < boundingBox.maxY) {
            if (getHammerSwing() == 0.0F) {
                setHammerSwing(-2.8F);
            }

            if (talkDelay-- < 0) {
                playSound(CreepsSounds.cavemanEvilSound, 0.5F, getSoundPitch());

                talkDelay = 2;
            }
        }

        return super.attackEntityAsMob(entity);
    }

    private void snowFX(int x, int y, int z) {
        spawnServerParticles("snowshovel", x, y + 0.5D, z, 40, 0.5D, 0.1D);
    }

    /** Sends a particle burst to nearby clients; the caller runs on the server. */
    private void spawnServerParticles(String name, double x, double y, double z, int count, double spread, double speed) {
        if (worldObj instanceof WorldServer) {
            ((WorldServer) worldObj).func_147487_a(name, x, y, z, count, spread, spread, spread, speed);
        }
    }

    private void moveNextStage() {
        setHammerSwing(-2.8F);

        playSound(CreepsSounds.cavemanBuildSound, 1.0F, getSoundPitch());

        setHouseChunk(getHouseChunk() + 1);
    }

    public int getHouseChunk() {
        return houseChunk;
    }

    protected void setHouseChunk(int i) {
        houseChunk = i;
    }

    public int getHouseX() {
        return houseX;
    }

    public int getHouseY() {
        return houseY;
    }

    public int getHouseZ() {
        return houseZ;
    }

    protected void setHousePos(int x, int y, int z) {
        houseX = x;
        houseY = y;
        houseZ = z;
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
