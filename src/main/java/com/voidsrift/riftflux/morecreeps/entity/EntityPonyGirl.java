package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.InventoryHelper;
import net.minecraft.block.Block;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * 1.2.5 Pony Girl: give her a Mobile Phone and she sells baby ponies (PonyGirlPrice, $50) delivered by a Pony Cloud,
 * as long as she has reception (open sky). The delivered pony belongs to the buyer (1.12.2 multiplayer fix).
 */
public class EntityPonyGirl extends EntityCreepBase {
    private boolean cellPhone;

    public EntityPonyGirl(World world) {
        super(world);

        // 1.2.5 used a 0.6 x 0.6 box; the model (27 px tall, drawn at 0.75 x 0.8) stands 1.35 blocks high.
        setSize(0.6F, 1.35F);

        setModelSize(0.75F);

        experienceValue = 1;

        baseSpeed = 0.25D;

        baseHealth = 25.0F;

        updateAttributes();
    }

    @Override
    protected void updateTexture() {
        setTexture("textures/entity/ponygirl.png");
    }

    @Override
    protected void initEntityAI() {
        clearAITasks();

        getNavigator().setBreakDoors(true);

        tasks.addTask(1, new EntityAISwimming(this));
        tasks.addTask(2, new EntityAIBreakDoor(this));
        tasks.addTask(3, new EntityAIMoveTowardsRestriction(this, 0.5D));
        tasks.addTask(4, new EntityAIWander(this, 1.0D));
        tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
        tasks.addTask(5, new EntityAILookIdle(this));
    }

    @Override
    protected String getLivingSound() {
        if (getCellPhone()) {
            return CreepsSounds.ponyGirlBuySound;
        }

        return CreepsSounds.ponyGirlCellSound;
    }

    @Override
    protected String getHurtSound() {
        return CreepsSounds.ponyGirlHurtSound;
    }

    @Override
    protected String getDeathSound() {
        return CreepsSounds.ponyGirlDeathSound;
    }

    /** 1.2.5 raised her voice as she shrank: pitch + (0.75 - size) * 2. */
    @Override
    protected float getSoundPitch() {
        return super.getSoundPitch() + (0.75F - getModelSize()) * 2.0F;
    }

    /** 1.2.5: she chats twice as often once she has her phone. */
    @Override
    public int getTalkInterval() {
        return getCellPhone() ? 120 : 240;
    }

    @Override
    public int getMaxSpawnedInChunk() {
        return 1;
    }

    /** 1.2.5: a Pony Girl with a phone stays around. */
    @Override
    protected boolean canDespawn() {
        return !getCellPhone() && super.canDespawn();
    }

    /**
     * 1.2.5 spawn rule: not on cobblestone, logs, slabs, planks or wool, no liquid or collisions, open sky and a light
     * level above 6.
     */
    @Override
    public boolean getCanSpawnHere() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(boundingBox.minY);
        int z = MathHelper.floor_double(posZ);
        Block below = worldObj.getBlock(x, y - 1, z);
        return below != Blocks.cobblestone && below != Blocks.log && below != Blocks.log2
                && below != Blocks.double_stone_slab && below != Blocks.stone_slab
                && below != Blocks.planks && below != Blocks.wool
                && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty()
                && worldObj.checkNoEntityCollision(boundingBox)
                && !worldObj.isAnyLiquid(boundingBox)
                && worldObj.canBlockSeeTheSky(x, y, z)
                && worldObj.getFullBlockLightValue(x, y, z) > 6
                && super.getCanSpawnHere();
    }

    public boolean getCellPhone() {
        return cellPhone;
    }

    private void setCellPhone(boolean value) {
        cellPhone = value;
        setCurrentItemOrArmor(0, value ? new ItemStack(CreepsItems.mobilePhone, 1) : null);
    }

    @Override
    protected boolean interact(EntityPlayer player) {
        ItemStack itemStack = player.inventory.getCurrentItem();

        if (itemStack == null) {
            return super.interact(player);
        }

        Item item = itemStack.getItem();

        if (item == CreepsItems.mobilePhone) {
            if (!getCellPhone() && !worldObj.isRemote) {
                // 1.2.5 took the whole stack; one phone is enough.
                InventoryHelper.takeItem(player.inventory, CreepsItems.mobilePhone, 1);
                setCellPhone(true);
            }
            return true;
        }

        if (item == CreepsItems.money && getCellPhone()) {
            if (!worldObj.isRemote) {
                sellPony(player);
            }
            return true;
        }

        if (item != CreepsItems.money) {
            playSound(CreepsSounds.ponyGirlMoneySound, getSoundVolume(), getSoundPitch());
        }
        return true;
    }

    private void sellPony(EntityPlayer player) {
        if (!worldObj.canBlockSeeTheSky(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))) {
            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.ponygirl.reception"));
            return;
        }

        int price = PonyConfig.PONY_GIRL_PRICE;
        if (InventoryHelper.getItemCount(player.inventory, CreepsItems.money) < price) {
            player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.ponygirl.money", price));
            return;
        }

        InventoryHelper.takeItem(player.inventory, CreepsItems.money, price);
        playSound(CreepsSounds.ponyGirlWaitHereSound, getSoundVolume(), getSoundPitch());
        player.addChatMessage(new ChatComponentTranslation("entity.morecreeps.ponygirl.deliver"));

        double xHeading = -MathHelper.sin(player.rotationYaw * (float) Math.PI / 180.0F);
        double zHeading = MathHelper.cos(player.rotationYaw * (float) Math.PI / 180.0F);
        double x = player.posX + xHeading * 2.0D;
        double z = player.posZ + zHeading * 2.0D;
        // 1.2.5 started the cloud at y = 100; start higher over terrain that reaches above that.
        int ground = worldObj.getHeightValue(MathHelper.floor_double(x), MathHelper.floor_double(z));
        double y = Math.min(Math.max(100.0D, ground + 20.0D), worldObj.getHeight() - 8.0D);

        EntityPonyCloud cloud = new EntityPonyCloud(worldObj);
        cloud.setLocationAndAngles(x, y, z, player.rotationYaw, 0.0F);
        cloud.setInitialHealth();
        worldObj.spawnEntityInWorld(cloud);

        EntityPony pony = new EntityPony(worldObj);
        pony.setLocationAndAngles(x, y + cloud.getMountedYOffset(), z, player.rotationYaw, 0.0F);
        pony.deliverTo(player);
        worldObj.spawnEntityInWorld(pony);
        cloud.carry(pony);

        playSound(CreepsSounds.ponyCloudSound, getSoundVolume(), getSoundPitch());
    }

    /** 1.2.5 drops: one in ten for 1-3 raw porkchops and one in ten for 1-3 sugar cane. */
    @Override
    protected void dropItemsOnDeath() {
        if (rand.nextInt(10) == 0) {
            dropItem(Items.porkchop, rand.nextInt(3) + 1);
        }
        if (rand.nextInt(10) == 0) {
            dropItem(Items.reeds, rand.nextInt(3) + 1);
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsPonyGirl");

        props.setBoolean("CellPhone", getCellPhone());

        compound.setTag("MoreCreepsPonyGirl", props);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);

        NBTTagCompound props = compound.getCompoundTag("MoreCreepsPonyGirl");

        if (props.hasKey("CellPhone")) {
            setCellPhone(props.getBoolean("CellPhone"));
        }
    }
}
