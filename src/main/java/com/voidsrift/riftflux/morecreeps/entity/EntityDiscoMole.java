package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.util.InventoryHelper;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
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

/**
 * 1.2.5 Disco Mole: an underground thief that attacks players, sucking ore blocks out of their inventory, while the
 * ground under its feet flashes into coloured wool. Only one floor block is ever changed at a time and it is always
 * put back: on the next dance step, on death, and whenever the mole is removed (despawn, Peaceful, commands).
 */
public class EntityDiscoMole extends EntityCreepBase {
    private static final String MOLE_SOUND = "morecreeps:discomole";
    private static final String MOLE_HURT_SOUND = "morecreeps:discomolehurt";
    private static final String MOLE_DEATH_SOUND = "morecreeps:discomoledeath";
    private static final String SUCK_SOUND = "morecreeps:lawyersuck";

    /**
     * Server-only: the single floor block currently turned into wool (1.2.5 floorblockold/oldX/oldY/oldZ). A bounded
     * one-slot record is enough because 1.2.5 restores the old tile before it changes the next one.
     */
    private boolean floorChanged;
    private int floorX;
    private int floorY;
    private int floorZ;
    private Block floorBlock;
    private int floorMeta;
    private int floorColor;

    public EntityDiscoMole(World world) {
        super(world);
        baseTexture = "textures/entity/discomole";
        creatureType = EnumCreatureType.monster;
        baseHealth = 15.0F;
        baseSpeed = 0.23D;
        baseAttackDamage = 1.0D;
        setModelSize(0.6F);
        updateAttributes();
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();
        getNavigator().setBreakDoors(true);

        tasks.addTask(0, new EntityAISwimming(this));
        tasks.addTask(1, new EntityAILeapAtTarget(this, 0.4F));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0D, false));
        tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 1.0D));
        tasks.addTask(5, new EntityAIWander(this, 1.0D));
        tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(6, new EntityAILookIdle(this));
        targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
        targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
    }

    @Override
    public int getTotalArmorValue() {
        return 2;
    }

    @Override
    public int getTalkInterval() {
        return 180 + rand.nextInt(100);
    }

    // ------------------------------------------------------------------------------------------------
    // Dance floor
    // ------------------------------------------------------------------------------------------------

    @Override
    public void onLivingUpdate() {
        ignoreFrustumCheck = getModelSize() > 1.0F;

        if (!worldObj.isRemote && onGround && !isDead && getHealth() > 0.0F && rand.nextInt(3) == 0) {
            if (!floorChanged) {
                changeFloor();
            } else {
                restoreFloor();
            }
        }

        super.onLivingUpdate();
    }

    private static boolean isDanceFloorBlock(Block block) {
        return block == Blocks.stone || block == Blocks.dirt || block == Blocks.sand || block == Blocks.gravel
                || block == Blocks.grass || block == Blocks.cobblestone;
    }

    private void changeFloor() {
        if (!NewMobsConfig.DISCO_MOLE_DANCE_FLOOR || !worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
            return;
        }
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY) - 1;
        int z = MathHelper.floor_double(posZ);
        Block block = worldObj.getBlock(x, y, z);
        if (!isDanceFloorBlock(block)) {
            return;
        }

        floorColor = rand.nextInt(15);
        floorBlock = block;
        floorMeta = worldObj.getBlockMetadata(x, y, z);
        floorX = x;
        floorY = y;
        floorZ = z;
        floorChanged = true;
        worldObj.setBlock(x, y, z, Blocks.wool, floorColor, 3);
    }

    /**
     * Puts the remembered block back. Only wool of the colour the mole placed is replaced, so a tile the player has
     * mined or built over in the meantime is left alone (1.2.5 overwrote it, which could duplicate the wool).
     */
    private void restoreFloor() {
        if (!floorChanged) {
            return;
        }
        floorChanged = false;
        if (floorBlock != null && worldObj.blockExists(floorX, floorY, floorZ)
                && worldObj.getBlock(floorX, floorY, floorZ) == Blocks.wool
                && worldObj.getBlockMetadata(floorX, floorY, floorZ) == floorColor) {
            worldObj.setBlock(floorX, floorY, floorZ, floorBlock, floorMeta, 3);
        }
        floorBlock = null;
    }

    @Override
    public void setDead() {
        if (worldObj != null && !worldObj.isRemote) {
            restoreFloor();
        }
        super.setDead();
    }

    @Override
    public void onDeath(DamageSource cause) {
        if (!worldObj.isRemote) {
            restoreFloor();
        }
        super.onDeath(cause);
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        if (floorChanged && floorBlock != null) {
            NBTTagCompound floor = new NBTTagCompound();
            floor.setInteger("X", floorX);
            floor.setInteger("Y", floorY);
            floor.setInteger("Z", floorZ);
            floor.setString("Block", Block.blockRegistry.getNameForObject(floorBlock));
            floor.setInteger("Meta", floorMeta);
            floor.setInteger("Color", floorColor);
            compound.setTag("DiscoFloor", floor);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        floorChanged = false;
        if (compound.hasKey("DiscoFloor")) {
            NBTTagCompound floor = compound.getCompoundTag("DiscoFloor");
            Block block = Block.getBlockFromName(floor.getString("Block"));
            if (block != null && block != Blocks.air) {
                floorX = floor.getInteger("X");
                floorY = floor.getInteger("Y");
                floorZ = floor.getInteger("Z");
                floorBlock = block;
                floorMeta = floor.getInteger("Meta");
                floorColor = floor.getInteger("Color");
                floorChanged = true;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------
    // Combat
    // ------------------------------------------------------------------------------------------------

    @Override
    public boolean attackEntityAsMob(Entity entity) {
        if (entity instanceof EntityPlayer && getDistanceSqToEntity(entity) < 16.0D) {
            if (NewMobsConfig.DISCO_MOLE_STEALS_ORES) {
                suckOres((EntityPlayer) entity);
            }
            motionY = 0.4D;
        }

        if (onGround) {
            double dx = entity.posX - posX;
            double dz = entity.posZ - posZ;
            float distance = MathHelper.sqrt_double(dx * dx + dz * dz);
            if (distance > 1.0E-4F) {
                motionX = dx / distance * 0.5D * 0.40000001192092893D + motionX * 0.2D;
                motionZ = dz / distance * 0.5D * 0.3D + motionZ * 0.2D;
            }
        }

        boolean hit = entity.attackEntityFrom(DamageSource.causeMobDamage(this), (float) baseAttackDamage);
        if (hit) {
            applyMeleeHitEffects(entity);
        }
        return hit;
    }

    /**
     * Takes one or two of every kind of ore block from the attacked player (1.2.5 read the local single-player
     * inventory instead). Satchels, pouches and an equipped rucksack are searched too. The ores are gone for good.
     */
    private void suckOres(EntityPlayer player) {
        stealOre(player, Item.getItemFromBlock(Blocks.gold_ore));
        stealOre(player, Item.getItemFromBlock(Blocks.iron_ore));
        stealOre(player, Item.getItemFromBlock(Blocks.coal_ore));
        stealOre(player, Item.getItemFromBlock(Blocks.diamond_ore));
        stealOre(player, Item.getItemFromBlock(Blocks.redstone_ore));
    }

    private void stealOre(EntityPlayer player, Item ore) {
        if (ore == null) {
            return;
        }
        int count = InventoryHelper.getItemCount(player.inventory, ore);
        if (count <= 0) {
            return;
        }
        worldObj.playSoundAtEntity(this, SUCK_SOUND, 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
        InventoryHelper.takeItem(player.inventory, ore, Math.min(rand.nextInt(2) + 1, count));
    }

    // ------------------------------------------------------------------------------------------------
    // Sounds, spawning, drops
    // ------------------------------------------------------------------------------------------------

    @Override
    protected String getLivingSound() {
        return MOLE_SOUND;
    }

    @Override
    protected String getHurtSound() {
        return MOLE_HURT_SOUND;
    }

    @Override
    protected String getDeathSound() {
        return MOLE_DEATH_SOUND;
    }

    /** 1.2.5: underground only (below y 60, no sky, block light under 12), never on built floors. */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        Block below = worldObj.getBlock(x, y - 1, z);
        return y < 60 && below != Blocks.log && below != Blocks.double_stone_slab && below != Blocks.stone_slab
                && below != Blocks.planks && below != Blocks.wool
                && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty()
                && worldObj.checkNoEntityCollision(boundingBox)
                && !worldObj.canBlockSeeTheSky(x, y, z)
                && worldObj.getBlockLightValue(x, y, z) < 12;
    }

    @Override
    protected void dropItemsOnDeath() {
        dropLoose(new ItemStack(rand.nextInt(3) == 0 ? Blocks.stone : Blocks.gravel, 1));

        if (rand.nextInt(10) == 0) {
            switch (rand.nextInt(4)) {
                case 0:
                    dropLoose(new ItemStack(Blocks.gold_ore, 1));
                    break;
                case 1:
                    dropLoose(new ItemStack(Blocks.iron_ore, 1));
                    break;
                case 2:
                    dropLoose(new ItemStack(Blocks.diamond_ore, 1));
                    break;
                default:
                    dropItem(CreepsItems.boomBox, 1);
                    break;
            }
        }
    }

    private void dropLoose(ItemStack stack) {
        EntityItem item = new EntityItem(worldObj, posX, posY, posZ, stack);
        item.delayBeforeCanPickup = 10;
        worldObj.spawnEntityInWorld(item);
    }
}
