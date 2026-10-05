package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import com.voidsrift.riftflux.morecreeps.util.CreepsItemList;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * Bug that digs a small pit in grass, calls Bubble Scums into it, eats them, then fills the pit back in.
 *
 * <p>The dig state machine runs on the server; the stage is synced so the client can show the 1.2.5 dirt spray
 * while digging and the bubble column while calling. Hitting one angers every Dig Bug within 32 blocks. With
 * {@link HostilesConfig#digbugInsurance} a dying bug refills its hole.</p>
 */
public class EntityDigBug extends EntityCreepBase implements IEntityCanChangeSize {
    private static final Item[] dropItems = {
            Item.getItemFromBlock(Blocks.cobblestone),
            Item.getItemFromBlock(Blocks.gravel),
            Item.getItemFromBlock(Blocks.cobblestone),
            Item.getItemFromBlock(Blocks.gravel),
            Item.getItemFromBlock(Blocks.iron_ore),
            Item.getItemFromBlock(Blocks.mossy_cobblestone)
    };

    /** Walking animation frames, prebuilt so the per-tick frame change does not build strings. */
    private static final String[] SKIN_TEXTURES = {
            "textures/entity/digbug0.png",
            "textures/entity/digbug1.png",
            "textures/entity/digbug2.png",
            "textures/entity/digbug3.png"
    };

    private int lifespan = 5000;
    private int holeDepth;
    private int digTimer;
    private int digStage;
    private int digX;
    private int digY;
    private int digZ;
    private int holeX;
    private int holeY;
    private int holeZ;
    private int hunger;
    private int angerLevel;
    /** Server-only: given a DigBugStartItems item, so it may dig its next hole. */
    private boolean paid;

    /** 1.2.5 CREEPSFx sprite ids for {@link CreepsEffects} (1.2.5 partBubble; the dirt effect uses the terrain sprite). */
    private static final int PART_BUBBLE = 0;
    private static final int PART_DIRT = 16;

    /** Client-side walking animation frame. */
    private int skinFrame;

    public EntityDigBug(World world) {
        super(world);

        setSize(0.5F, 1.2F);

        baseHealth = 60.0F;
        baseSpeed = 0.3D;
        baseAttackDamage = 4.0D;

        digTimer = rand.nextInt(500) + 500;
        hunger = rand.nextInt(3) + 1;

        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        // 1.7.10 EntityAIBreakDoor requires the navigator to allow breaking doors (1.12.2 checked enterDoors).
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
    }

    /** Option DigBugStartItems: the listed item sends an idle Dig Bug digging (one is used). */
    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack stack = player.inventory.getCurrentItem();
        if (digStage == 0 && !paid && HostilesConfig.digBugStartItems.find(stack) != null) {
            if (!worldObj.isRemote) {
                paid = true;
                digTimer = rand.nextInt(20) + 10;
                playSound(CreepsSounds.digBugCallSound, 1.0F, getSoundPitch());
                if (!player.capabilities.isCreativeMode) {
                    stack.stackSize--;
                }
            }
            return true;
        }
        return super.interact(player);
    }

    @Override
    protected void updateTexture() {
        setTexture(SKIN_TEXTURES[skinFrame]);
    }

    @Override
    protected boolean canDespawn() {
        return lifespan < 0;
    }

    /**
     * Blocks the bug may remove: the soft ground the 1.2.5 original restricted it to. 1.12.2 dropped this check
     * and dug out anything, including stone, ores, chests and other tile-entity blocks.
     */
    private static boolean isSoftGround(Block block) {
        return block == Blocks.dirt || block == Blocks.grass || block == Blocks.sand || block == Blocks.gravel
                || block == Blocks.leaves || block == Blocks.leaves2;
    }

    /**
     * Soft ground only for 1.2.5-depth holes. A deeper hole (option DigBugDepth) must get through stone, so there any
     * breakable block without contents goes; liquids, tile entities and unbreakable blocks stay.
     */
    private boolean isDiggable(int x, int y, int z) {
        Block block = worldObj.getBlock(x, y, z);
        if (isSoftGround(block)) {
            return true;
        }
        return holeDepth > 3 && !block.getMaterial().isLiquid() && !block.hasTileEntity(worldObj.getBlockMetadata(x, y, z))
                && block.getBlockHardness(worldObj, x, y, z) >= 0.0F;
    }

    private void digBlock(int x, int y, int z) {
        if (isDiggable(x, y, z)) {
            worldObj.setBlockToAir(x, y, z);
        }
    }

    /**
     * Depth of the next hole: 1.2.5 dug 2 or 3 blocks; option DigBugDepth sets another depth, 0 meaning down to the
     * layer above the first unbreakable block (bedrock).
     */
    private int chooseHoleDepth(int x, int y, int z) {
        if (HostilesConfig.digBugDepth == 0 || HostilesConfig.digBugDepth > 3) {
            int limit = HostilesConfig.digBugDepth == 0 ? y : HostilesConfig.digBugDepth;
            int depth = 0;
            while (depth < limit && y - depth - 1 > 0
                    && worldObj.getBlock(x, y - depth - 1, z).getBlockHardness(worldObj, x, y - depth - 1, z) >= 0.0F) {
                depth++;
            }
            return Math.max(1, depth);
        }
        return HostilesConfig.digBugDepth > 0 ? HostilesConfig.digBugDepth : rand.nextInt(2) + 2;
    }

    private void moveToDigPosition(double yOffset) {
        setPosition(holeX + digX, holeY - digY + yOffset, holeZ + digZ);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        // Counts down only while calling and eating; a deep hole takes longer to dig than the whole lifespan.
        if (!worldObj.isRemote && lifespan >= 0 && holeDepth > 0 && (digStage == 2 || digStage == 3)) {
            lifespan--;

            if (lifespan < 1) {
                digTimer = rand.nextInt(20);
                digX = -1;
                digY = holeDepth;
                digZ = -1;
                setDigStage(4);
            }
        }
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (worldObj.isRemote) {
            if (prevPosX != posX || prevPosY != posY) {
                updateTexture();

                skinFrame++;
                if (skinFrame > 3) {
                    skinFrame = 0;
                }
            }
            spawnStageEffects();
            return;
        }

        updateAnger();

        // A bug that was given its start item digs wherever it stands on grass or dirt; an unpaid one keeps the 1.2.5 rule
        // (vanilla grass, below y 90).
        if (digStage == 0 && (paid || posY < 90.0D && HostilesConfig.digBugStartItems.isEmpty())
                && GriefingConfig.digBugDigs && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
            digTimer--;

            if (digTimer < 1) {
                int x = MathHelper.floor_double(posX);
                int y = MathHelper.floor_double(boundingBox.minY);
                int z = MathHelper.floor_double(posZ);

                holeDepth = chooseHoleDepth(x, y, z);

                Block ground = worldObj.getBlock(x, y - 1, z);
                if (ground == Blocks.grass || paid && (ground.getMaterial() == Material.grass || ground.getMaterial() == Material.ground)) {
                    // Deep holes may run into caves further down; only the top of the hole must be solid.
                    if (checkHole(x, y, z, Math.min(holeDepth, 3))) {
                        paid = false;
                        setDigStage(1);
                        digX = 0;
                        digY = 1;
                        digZ = 0;
                        holeX = x;
                        holeY = y;
                        holeZ = z;
                    } else {
                        digTimer = rand.nextInt(200);
                    }
                }
            }
        }

        if (digStage == 1) {
            updateDigging();
        }

        if (digStage == 2) {
            updateCalling();
        }

        if (digStage == 3) {
            updateEating();
        }

        if (digStage == 4) {
            updateFilling();
        }
    }

    private void steerTowardsDigPosition() {
        if (posX < holeX + digX) {
            motionX += 0.20000000298023224D;
        } else {
            motionX -= 0.20000000298023224D;
        }

        if (posZ < holeZ + digZ) {
            motionZ += 0.20000000298023224D;
        } else {
            motionZ -= 0.20000000298023224D;
        }
    }

    private void updateDigging() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);

        digBlock(x, y, z);
        digBlock(x, y + 1, z);

        steerTowardsDigPosition();

        digTimer--;

        if (digTimer >= 1) {
            return;
        }

        digTimer = rand.nextInt(20);

        moveToDigPosition(0.0D);

        int bx = holeX + digX;
        int by = holeY - digY;
        int bz = holeZ + digZ;
        Block block = worldObj.getBlock(bx, by, bz);
        // 1.2.5 turned up gravel and the gold, iron and coal ores it passed (block ids 13 to 16), plus coal now and then.
        Block drop = block == Blocks.gravel || block == Blocks.gold_ore || block == Blocks.iron_ore || block == Blocks.coal_ore
                ? block : null;

        if (rand.nextInt(50) == 0) {
            drop = Blocks.coal_ore;
        }

        if (drop != null) {
            int count = rand.nextInt(2) + 1;

            for (int i = 0; i < count; i++) {
                worldObj.spawnEntityInWorld(new EntityItem(worldObj, bx, by + 1.0D, bz, new ItemStack(drop, 1)));
            }
        }

        digBlock(bx, by, bz);

        digZ++;

        if (digZ > 1) {
            digZ = 0;

            moveToDigPosition(0.0D);

            digX++;

            if (digX > 1) {
                digX = 0;

                moveToDigPosition(0.0D);

                digY++;

                if (digY > holeDepth) {
                    callBubbleScums();

                    setDigStage(2);
                    lifespan = 5000;
                    motionY = 0.44999998807907104D;

                    setPosition(holeX + 1.0D, holeY - digY, holeZ + 1.0D);

                    digTimer = rand.nextInt(5) + 5;
                }
            }
        }
    }

    private void callBubbleScums() {
        int count = rand.nextInt(8) + 5;

        for (int i = 0; i < count; i++) {
            int offsetX = rand.nextInt(40) + 40;
            int offsetZ = rand.nextInt(40) + 40;

            // 1.12.2 (and 1.2.5) used nextInt(1), which is always 0, so every scum came from the same quadrant.
            if (rand.nextInt(2) == 0) {
                offsetX *= -1;
            }

            if (rand.nextInt(2) == 0) {
                offsetZ *= -1;
            }

            EntityBubbleScum bubbleScum = new EntityBubbleScum(worldObj);
            bubbleScum.setPositionAndRotation(posX + offsetX, posY + holeDepth + 2.0D, posZ + offsetZ, rotationYaw, 0.0F);
            bubbleScum.determineBaseTexture();
            bubbleScum.setInitialHealth();
            bubbleScum.motionX = rand.nextFloat() * 1.5F;
            bubbleScum.motionY = rand.nextFloat() * 2.0F;
            bubbleScum.motionZ = rand.nextFloat() * 1.5F;
            bubbleScum.fallDistance = -25.0F;
            worldObj.spawnEntityInWorld(bubbleScum);
        }
    }

    private void updateCalling() {
        digTimer--;

        if (digTimer >= 1) {
            return;
        }

        digTimer = 50;

        @SuppressWarnings("unchecked")
        List<EntityBubbleScum> scums = worldObj.getEntitiesWithinAABB(EntityBubbleScum.class, boundingBox.expand(5.0D, 1.0D, 5.0D));

        for (EntityBubbleScum scum : scums) {
            scum.setDead();

            motionY = 0.60000002384185791D;
            setDigStage(3);
        }
    }

    private void updateEating() {
        int min = HostilesConfig.digBugRewardMin;
        int reward = min + rand.nextInt(Math.max(0, HostilesConfig.digBugRewardMax - min) + 1);

        playSound(CreepsSounds.digBugEatSound, 1.0F, getSoundPitch());

        // 1.2.5 cookie fountain: a tall spray of dirt.
        for (int h = 0; h < 45; h += 5) {
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.DIRT, posX, posY + h + 2.5D, posZ, 0.0D, 0.0D, 0.0D,
                    PART_DIRT, 1.0F, 10, 2.5F, 0.1F);
        }

        for (int i = 0; i < reward; i++) {
            CreepsItemList.Entry entry = HostilesConfig.digBugRewards.pickWeighted(rand);
            if (entry == null) {
                break;
            }
            EntityItem item = entityDropItem(entry.createStack(1), 1.0F);

            if (item != null) {
                item.motionY += rand.nextFloat() * 2.0F + 3.0F;
                item.motionX += (rand.nextFloat() - rand.nextFloat()) * 0.33F;
                item.motionZ += (rand.nextFloat() - rand.nextFloat()) * 0.33F;
            }
        }

        hunger--;

        if (hunger < 1) {
            digTimer = rand.nextInt(20);
            digX = -1;
            digY = holeDepth;
            digZ = -1;
            setDigStage(4);

            playSound(CreepsSounds.digBugFullSound, 1.0F, getSoundPitch());
        } else {
            setDigStage(2);
            digTimer = 50;
        }
    }

    private void updateFilling() {
        steerTowardsDigPosition();

        digTimer--;

        if (digTimer >= 1) {
            return;
        }

        digTimer = rand.nextInt(10);

        int bx = holeX + digX;
        int by = holeY - digY;
        int bz = holeZ + digZ;

        if (worldObj.isAirBlock(bx, by, bz)) {
            worldObj.setBlock(bx, by, bz, Blocks.dirt);
        }

        digZ++;

        if (digZ > 2) {
            digZ = -1;

            moveToDigPosition(1.0D);

            digX++;

            if (digX > 2) {
                digX = -1;

                moveToDigPosition(1.0D);

                digY--;

                if (digY == 1) {
                    setDigStage(0);
                    digTimer = rand.nextInt(8000) + 1000;

                    setPosition(holeX + 1.0D, holeY + digY + 1.0D, holeZ + 1.0D);
                }
            }
        }
    }

    private void setDigStage(int stage) {
        if (digStage != stage) {
            digStage = stage;
            markSyncDirty();
        }
    }

    public int getDigStage() {
        return digStage;
    }

    @Override
    protected void writeCreepSyncData(NBTTagCompound tag) {
        super.writeCreepSyncData(tag);
        tag.setInteger("DigStage", digStage);
    }

    @Override
    protected void readCreepSyncData(NBTTagCompound tag) {
        super.readCreepSyncData(tag);
        digStage = tag.getInteger("DigStage");
    }

    /** Client side: the 1.2.5 dirt spray while digging or filling, and the bubble column while calling. */
    private void spawnStageEffects() {
        if (digStage == 1 || digStage == 4) {
            CreepsEffects.spawn(worldObj, CreepsEffects.Effect.DIRT, posX, posY + 1.0D, posZ, 0.0D, 0.0D, 0.0D, PART_DIRT, 1.0F);
        } else if (digStage == 2 && rand.nextInt(50) == 0) {
            int height = 20 + rand.nextInt(20);
            for (int i = 0; i < height; i++) {
                CreepsEffects.spawn(worldObj, CreepsEffects.Effect.BUBBLES, posX, posY + i, posZ, 0.0D, 0.0D, 0.0D, PART_BUBBLE, 0.7F);
            }
        }
    }

    /**
     * Hitting a Dig Bug as a player angers every Dig Bug within 32 blocks for 400 to 800 ticks (the 1.2.5 pack
     * anger, which 1.2.5 itself never wired up).
     */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);

        if (hurt && !worldObj.isRemote && source.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) source.getEntity();

            @SuppressWarnings("unchecked")
            List<EntityDigBug> pack = worldObj.getEntitiesWithinAABB(EntityDigBug.class, boundingBox.expand(32.0D, 32.0D, 32.0D));
            for (EntityDigBug bug : pack) {
                bug.becomeAngryAt(player);
            }
        }

        return hurt;
    }

    private void becomeAngryAt(Entity entity) {
        if (entity instanceof EntityPlayer && !((EntityPlayer) entity).capabilities.isCreativeMode) {
            setAttackTarget((EntityPlayer) entity);
            angerLevel = 400 + rand.nextInt(400);
        }
    }

    private void updateAnger() {
        if (angerLevel > 0 && --angerLevel == 0 && getAttackTarget() instanceof EntityPlayer) {
            setAttackTarget(null);
        }
    }

    @Override
    public void onDeath(DamageSource cause) {
        if (!worldObj.isRemote && !dead && HostilesConfig.digbugInsurance) {
            fillHole();
        }

        super.onDeath(cause);
    }

    /** 1.2.5 DigbugInsurance: fills every open block of the hole with dirt. */
    private void fillHole() {
        if (holeDepth <= 0 || (holeX == 0 && holeY == 0 && holeZ == 0)) {
            return;
        }

        for (int a = 1; a < holeDepth + 2; a++) {
            for (int b = -1; b < 3; b++) {
                for (int c = -1; c < 3; c++) {
                    if (worldObj.isAirBlock(holeX + b, holeY - a, holeZ + c)) {
                        worldObj.setBlock(holeX + b, holeY - a, holeZ + c, Blocks.dirt);
                    }
                }
            }
        }
    }

    /** 1.2.5 spawn rules: lit grass or dirt under the open sky, at most 10 Dig Bugs around. */
    @Override
    public boolean getCanSpawnHere() {
        Block ground = CreepsSpawnRules.groundBlock(this);
        return (ground == Blocks.grass || ground == Blocks.dirt)
                && CreepsSpawnRules.hasRoom(this)
                && CreepsSpawnRules.seesSky(this)
                && CreepsSpawnRules.fullLight(this) > 10
                && CreepsSpawnRules.belowCap(this, EntityDigBug.class, 10);
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        if (digStage == 1 || digStage == 4) {
            return false;
        }
        return super.isEntityInsideOpaqueBlock();
    }

    public boolean checkHole(int x, int y, int z, int depth) {
        for (int i = 0; i < depth; i++) {
            for (int j = 0; j < 3; j++) {
                for (int k = 0; k < 3; k++) {
                    if (worldObj.isAirBlock(x + j, y - i - 1, z + k)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    @Override
    protected String getLivingSound() {
        switch (digStage) {
            case 1:
            case 4:
                return CreepsSounds.digBugDigSound;
            case 2:
                return CreepsSounds.digBugCallSound;
            default:
                return null;
        }
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.digBugHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.digBugDeathSound;
    }

    @Override
    protected void dropItemsOnDeath() {
        dropItem(dropItems[rand.nextInt(dropItems.length)], 1);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsDigBug");
        props.setInteger("DigStage", digStage);
        props.setInteger("DigTimer", digTimer);
        props.setInteger("LifeSpan", lifespan);
        props.setInteger("HoleDepth", holeDepth);
        props.setInteger("Anger", angerLevel);
        props.setBoolean("Paid", paid);
        props.setDouble("DigPositionX", digX);
        props.setDouble("DigPositionY", digY);
        props.setDouble("DigPositionZ", digZ);
        props.setDouble("HolePosX", holeX);
        props.setDouble("HolePosY", holeY);
        props.setDouble("HolePosZ", holeZ);
        compound.setTag("MoreCreepsDigBug", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsDigBug");

        if (props.hasKey("DigStage")) {
            digStage = props.getInteger("DigStage");
        }
        if (props.hasKey("DigTimer")) {
            digTimer = props.getInteger("DigTimer");
        }
        if (props.hasKey("LifeSpan")) {
            lifespan = props.getInteger("LifeSpan");
        }
        angerLevel = props.getInteger("Anger");
        paid = props.getBoolean("Paid");
        if (props.hasKey("HoleDepth")) {
            holeDepth = props.getInteger("HoleDepth");
        }
        if (props.hasKey("DigPositionX") && props.hasKey("DigPositionY") && props.hasKey("DigPositionZ")) {
            digX = MathHelper.floor_double(props.getDouble("DigPositionX"));
            digY = MathHelper.floor_double(props.getDouble("DigPositionY"));
            digZ = MathHelper.floor_double(props.getDouble("DigPositionZ"));
        }
        if (props.hasKey("HolePosX") && props.hasKey("HolePosY") && props.hasKey("HolePosZ")) {
            holeX = MathHelper.floor_double(props.getDouble("HolePosX"));
            holeY = MathHelper.floor_double(props.getDouble("HolePosY"));
            holeZ = MathHelper.floor_double(props.getDouble("HolePosZ"));
        }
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
