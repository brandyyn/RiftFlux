package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.MoreCreepsAchievements;
import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.EffectHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class EntityGuineaPig extends EntityCreepBaseOwnable implements IEntityCanChangeSize {
    private static final String[] textures = {
            "textures/entity/ggpig1",
            "textures/entity/ggpig2",
            "textures/entity/ggpig3",
            "textures/entity/ggpig4",
            "textures/entity/ggpig5",
            "textures/entity/ggpig6",
            "textures/entity/ggpig7",
            "textures/entity/ggpig8",
            "textures/entity/ggpig9",
            "textures/entity/ggpiga"
    };

    /** 1.2.5 experience needed for each level. */
    private static final int[] levelDamages = {
            0, 50, 200, 500, 1000, 1500, 2000, 3000, 4000, 5000,
            6000, 7500, 9000, 10500, 12000, 13800, 15800, 17600, 19500, 21500,
            25000, 30000
    };

    /** The steeper 1.12.2 table, behind {@link PetsConfig#GUINEA_PIG_HARD_LEVEL_TABLE}. */
    private static final int[] hardLevelDamages = {
            0, 200, 600, 1000, 1500, 2000, 2700, 3500, 4400, 5400,
            6600, 7900, 9300, 10800, 12400, 14100, 15800, 17600, 19500, 21500,
            25000, 30000
    };

    /** 1.2.5 {@code moveSpeed} of a level 1 Guinea Pig. */
    private static final double LEGACY_SPEED = 0.6D;

    /** 1.7.10 wool metadata. */
    private static final int WOOL_ORANGE = 1;
    private static final int WOOL_PURPLE = 10;
    private static final int WOOL_BLUE = 11;

    /** 1.7.10 wall-torch metadata (attached side). */
    private static final int TORCH_EAST = 1;
    private static final int TORCH_WEST = 2;
    private static final int TORCH_NORTH = 4;

    private boolean hotelBuilt;

    public EntityGuineaPig(World world) {
        super(world);

        setSize(0.6F, 0.6F);

        baseSpeed = CreepsPetHelper.legacyMoveSpeed(LEGACY_SPEED);

        baseHealth = (float) rand.nextInt(5) + 5.0F;

        setWanderState(1);

        updateAttributes();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsGuineaPig");
        props.setBoolean("HotelBuilt", getHotelBuilt());
        compound.setTag("MoreCreepsGuineaPig", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsGuineaPig");
        if (props.hasKey("HotelBuilt")) {
            setHotelBuilt(props.getBoolean("HotelBuilt"));
        }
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
        if (!isRiding() && rand.nextInt(5) == 0) {
            return CreepsSounds.guineaPigSound;
        }
        return null;
    }

    @Override
    protected String[] getTamedNames() {
        return MoreCreepsConfig.guineaPigNames;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.guineaPigAngrySound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.guineaPigDeathSound;
    }

    @Override
    protected String getMountSound() {
        return CreepsSounds.guineaPigMountSound;
    }

    @Override
    protected String getUnmountSound() {
        return CreepsSounds.guineaPigUnmountSound;
    }

    @Override
    protected String getEatSound() {
        return CreepsSounds.guineaPigEatSound;
    }

    @Override
    protected String getFullSound() {
        return CreepsSounds.guineaPigFullSound;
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
    protected String getCriticalHitSound() {
        return CreepsSounds.guineaPigCriticalHitSound;
    }

    @Override
    protected String getAngrySound() {
        return CreepsSounds.guineaPigAngrySound;
    }

    @Override
    protected String getKillSound() {
        return CreepsSounds.guineaPigAngrySound;
    }

    @Override
    protected String getTamedSound() {
        return CreepsSounds.guineaPigFullSound;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 2;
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
                if (item == Items.diamond && PetsConfig.GUINEA_PIG_HOTEL) {
                    if (!worldObj.isRemote) {
                        if (isRiding()) {
                            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.guinea_pig.hotel.down"));
                        } else if (!getHotelBuilt()) {
                            if (getLevel() >= 20) {
                                if (createHotel(player, MathHelper.floor_double(player.posX) + 2,
                                        MathHelper.floor_double(player.boundingBox.minY),
                                        MathHelper.floor_double(player.posZ) + 2)) {
                                    MoreCreepsAchievements.grant(player, MoreCreepsAchievements.pigHotel);
                                    playSound("game.tnt.primed", 1.0F, 0.5F);
                                    itemStack.stackSize--;
                                }
                            } else {
                                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.guinea_pig.hotel.level"));
                                player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.guinea_pig.currentlevel", getCommandSenderName(), getLevel()));
                            }
                        } else {
                            // 1.12.2 sent this without the pet name its "%s" expects.
                            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.guinea_pig.hotel.already", getCommandSenderName()));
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
            } else if (item == Items.wheat || item == Items.melon) {
                feedWith(player, itemStack, 10, 15);
                return true;
            } else if (item == Items.cookie) {
                feedWith(player, itemStack, 15, 30);
                return true;
            } else if (item == Items.apple) {
                feedWith(player, itemStack, 25, 55);
                return true;
            } else if (item == Items.golden_apple) {
                feedWith(player, itemStack, 75, 111);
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

    private boolean createHotel(EntityPlayer player, int x, int y, int z) {
        int width = 16;
        int height = 6;
        int length = 16;
        int alt = 1;
        int area = 0;

        for (int h = 0; h < (height + 4); h++) {
            for (int i = -2; i < (width + 2); i++) {
                for (int j = -2; j < (length + 2); j++) {
                    if (!worldObj.isAirBlock(x + i, y + h, z + j)) {
                        area++;
                    }
                }
            }
        }

        if (area >= 900) {
            // 1.12.2 used the missing key "guinea_pig.heaven.obstructions".
            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.guinea_pig.hotel.obstructions"));
            return false;
        }

        setHotelBuilt(true);

        playSound(CreepsSounds.guineaPigHotelSound, getSoundVolume(), getSoundPitch());

        player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.guinea_pig.hotel.built"));

        for (int h = 0; h < (height + 4); h++) {
            for (int i = -2; i < (width + 2); i++) {
                for (int j = -2; j < (length + 2); j++) {
                    worldObj.setBlockToAir(x + i, y + h, z + j);
                }
            }
        }

        for (int h = 0; h < height; h++) {
            for (int i = 0; i < length; i++) {
                alt *= -1;

                for (int j = 0; j < width; j++) {
                    worldObj.setBlock(x + i, y + h, z, Blocks.wool);
                    worldObj.setBlock(x + i, y + h, z + width - 1, Blocks.wool);
                    worldObj.setBlock(x, y + h, z + j, Blocks.wool, WOOL_ORANGE, 3);
                    worldObj.setBlock(x + length, y + h, z + j, Blocks.wool, WOOL_ORANGE, 3);

                    alt *= -1;

                    worldObj.setBlock(x + i, y, z + j, Blocks.wool, alt > 0 ? WOOL_PURPLE : WOOL_BLUE, 3);

                    worldObj.setBlock(x + i, y + height, z + j, Blocks.glass);
                }
            }
        }

        worldObj.setBlock(x + 7, y, z - 1, Blocks.double_stone_slab);
        worldObj.setBlock(x + 10, y, z - 1, Blocks.double_stone_slab);

        worldObj.setBlock(x + 7, y + 1, z - 1, Blocks.torch, 5, 3);
        worldObj.setBlock(x + 10, y + 1, z - 1, Blocks.torch, 5, 3);

        worldObj.setBlock(x + 8, y, z - 1, Blocks.stone_slab);
        worldObj.setBlock(x + 9, y, z - 1, Blocks.stone_slab);

        // Oak double door facing south (1.7.10 door direction 1); placeDoorBlock mirrors the second leaf.
        ItemDoor.placeDoorBlock(worldObj, x + 8, y + 1, z, 1, Blocks.wooden_door);
        ItemDoor.placeDoorBlock(worldObj, x + 9, y + 1, z, 1, Blocks.wooden_door);

        worldObj.setBlock(x + 8, y + 1, z + 5, Blocks.sandstone);
        worldObj.setBlock(x + 9, y + 1, z + 5, Blocks.sandstone);

        worldObj.setBlock(x + 8, y + 2, z + 5, Blocks.torch, 5, 3);
        worldObj.setBlock(x + 9, y + 2, z + 5, Blocks.torch, 5, 3);

        for (int i = 4; i < (length - 4); i += 3) {
            worldObj.setBlock(x + 1, y + 4, z + i, Blocks.torch, TORCH_EAST, 3);
            worldObj.setBlock(x + length - 1, y + 4, z + i, Blocks.torch, TORCH_WEST, 3);
            worldObj.setBlock(x + i + 2, y + 4, z + width - 2, Blocks.torch, TORCH_NORTH, 3);
        }

        for (int i = 0; i < 9; i++) {
            for (int j = 1; j < length; j++) {
                worldObj.setBlock(x + j, y + 1, z + i + 6, Blocks.dirt);
            }
        }

        for (int i = 0; i < 5; i++) {
            for (int j = 1; j < length; j++) {
                worldObj.setBlock(x + j, y + 2, z + i + 10, Blocks.dirt);
            }
        }

        for (int j = 3; j < (length - 3); j++) {
            worldObj.setBlockToAir(x + j, y + 1, z + 6);
        }

        for (int j = 7; j < (length - 4); j++) {
            worldObj.setBlockToAir(x + j, y + 1, z + 7);
        }

        for (int j = 7; j < 12; j++) {
            worldObj.setBlock(x + 1, y + 2, z + j, Blocks.yellow_flower);
            worldObj.setBlock(x + 2, y + 2, z + j, Blocks.yellow_flower);
            worldObj.setBlock(x + 14, y + 2, z + j, Blocks.red_flower);
            worldObj.setBlock(x + 15, y + 2, z + j, Blocks.red_flower);
        }

        for (int i = 0; i < 3; i++) {
            for (int j = 6; j < (length - 3); j++) {
                worldObj.setBlock(x + j, y + 2, z + i + 11, Blocks.flowing_water);
                worldObj.setBlock(x + j, y + 1, z + i + 11, Blocks.flowing_water);
            }
        }

        worldObj.setBlock(x + 5, y + 2, z + 12, Blocks.flowing_water);
        worldObj.setBlock(x + 5, y + 2, z + 13, Blocks.flowing_water);

        worldObj.setBlock(x + 9, y + 1, z + 8, Blocks.grass);

        worldObj.setBlock(x + 5, y + 3, z, Blocks.glass);
        worldObj.setBlock(x + 5, y + 2, z, Blocks.glass);
        worldObj.setBlock(x + 4, y + 3, z, Blocks.glass);
        worldObj.setBlock(x + 4, y + 2, z, Blocks.glass);
        worldObj.setBlock(x + 13, y + 3, z, Blocks.glass);
        worldObj.setBlock(x + 13, y + 2, z, Blocks.glass);
        worldObj.setBlock(x + 12, y + 3, z, Blocks.glass);
        worldObj.setBlock(x + 12, y + 2, z, Blocks.glass);

        IInventory chest = CreepsPetHelper.placeChest(worldObj, x + 1, y + 1, z + 3);
        IInventory chest1 = CreepsPetHelper.placeChest(worldObj, x + 1, y + 1, z + 4);

        if (chest != null && chest1 != null) {
            for (int i = 0; i < chest.getSizeInventory(); i++) {
                if (rand.nextInt(10) == 0) {
                    chest.setInventorySlotContents(i, new ItemStack(Items.golden_apple, 1));
                    chest1.setInventorySlotContents(i, new ItemStack(Items.golden_apple, 1));
                } else {
                    chest.setInventorySlotContents(i, new ItemStack(Items.apple, 1));
                    setWheat(chest1, i);
                }
            }
        }

        IInventory chest2 = CreepsPetHelper.placeChest(worldObj, x + length - 1, y + 1, z + 3);
        IInventory chest3 = CreepsPetHelper.placeChest(worldObj, x + length - 1, y + 1, z + 4);

        if (chest2 != null && chest3 != null) {
            for (int i = 0; i < chest2.getSizeInventory(); i++) {
                if (rand.nextInt(15) == 0) {
                    chest2.setInventorySlotContents(i, new ItemStack(Items.golden_apple, 1));
                    chest3.setInventorySlotContents(i, new ItemStack(Items.apple, 1));
                } else {
                    chest2.setInventorySlotContents(i, new ItemStack(Items.apple, 1));
                    setWheat(chest3, i);
                }
            }
        }

        return true;
    }

    /** 1.12.2 filled slots with {@code rand.nextInt(16)} wheat, which is an empty stack when it rolls zero. */
    private void setWheat(IInventory inventory, int slot) {
        int count = rand.nextInt(16);
        inventory.setInventorySlotContents(slot, count > 0 ? new ItemStack(Items.wheat, count) : null);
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
    public boolean canRidePlayer() {
        return true;
    }

    @Override
    protected boolean shouldOpenTamableMenu(Item item) {
        if (item == CreepsItems.guineaPigRadio) {
            return true;
        }
        return super.shouldOpenTamableMenu(item);
    }

    @Override
    protected boolean canUseTamableMenu() {
        return true;
    }

    @Override
    public String getLevelName() {
        return StatCollector.translateToLocal("other.morecreeps.guineapig.level." + getLevel());
    }

    @Override
    public int getLevelDamage() {
        int[] table = PetsConfig.GUINEA_PIG_HARD_LEVEL_TABLE ? hardLevelDamages : levelDamages;
        return table[Math.min(getLevel(), table.length - 1)];
    }

    @Override
    public boolean isStackable() {
        return true;
    }

    public boolean getHotelBuilt() {
        return hotelBuilt;
    }

    protected void setHotelBuilt(boolean built) {
        hotelBuilt = built;
    }

    @Override
    protected boolean shouldJumpWhileAttacking(Entity entity) {
        return true;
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
     * 5, 10 and 20 earn the owner an achievement.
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
                    CreepsPetHelper.grantOwner(this, MoreCreepsAchievements.pigLevel5);
                    break;
                case 10:
                    CreepsPetHelper.grantOwner(this, MoreCreepsAchievements.pigLevel10);
                    break;
                case 20:
                    CreepsPetHelper.grantOwner(this, MoreCreepsAchievements.pigLevel20);
                    break;
                default:
                    break;
            }
        }
    }

    @Override
    public void tame(EntityPlayer player) {
        super.tame(player);
        if (!worldObj.isRemote) {
            MoreCreepsAchievements.grant(player, MoreCreepsAchievements.pigTaming);
        }
    }

    /** The DEFENSE skill shrugs off damage as it did for the 1.2.5 Hotdog and Pony. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isTamed() && !isEntityInvulnerable()) {
            amount = CreepsPetHelper.applyDefenseSkill(this, amount);
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();

        if (!worldObj.isRemote) {
            CreepsPetHelper.updateHealingRetreat(this);
        }
    }

    /** 1.2.5: open-sky natural spawns on non-player-made ground with light above 8. */
    @Override
    public boolean getCanSpawnHere() {
        return CreepsPetHelper.canSpawnOnSurface(this, 8);
    }

    @Override
    public void onRevive(NBTTagCompound compound) {
        super.onRevive(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsGuineaPig");
        setHotelBuilt(props.getBoolean("HotelBuilt"));
    }

    @Override
    public void onTombstoneCreate(NBTTagCompound compound) {
        super.onTombstoneCreate(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsGuineaPig");
        props.setBoolean("HotelBuilt", getHotelBuilt());
        compound.setTag("MoreCreepsGuineaPig", props);
    }

    @Override
    public int getMaxLevel() {
        return 20;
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
