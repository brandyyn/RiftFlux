package com.voidsrift.riftflux.morecreeps.entity;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * 1.7.10 port of the 1.12.2 {@code EntityCreepItem}: a pickup-able item entity rendered as a sprite. The
 * 1.12.2 {@code DataParameter}s were never read on the client (the renderer draws a fixed item), so every
 * value is a plain server field saved to NBT with the original keys.
 */
public class EntityCreepItem extends Entity {
    private ItemStack item;
    private int pickupDelay;
    private int age;
    private String thrower = "";
    private UUID throwerId;
    private int lifespan = 6000;
    private String owner = "";

    public EntityCreepItem(World world) {
        super(world);
        setSize(0.25F, 0.25F);
    }

    public EntityCreepItem(World world, ItemStack itemStack) {
        this(world);
        setItem(new ItemStack(itemStack.getItem(), itemStack.stackSize));
    }

    public EntityCreepItem(World world, double x, double y, double z, ItemStack itemStack) {
        this(world, itemStack);
        setPosition(x, y, z);
    }

    public EntityCreepItem(World world, Entity entity, ItemStack itemStack) {
        this(world, entity.posX, entity.posY, entity.posZ, itemStack);
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("Age", getAge());
        compound.setInteger("PickupDelay", getPickupDelay());
        compound.setInteger("Lifespan", getLifespan());
        compound.setString("Thrower", getThrower());
        compound.setString("Owner", getOwnerPlayer());

        ItemStack itemStack = getItem();
        if (itemStack != null && itemStack.stackSize > 0) {
            compound.setTag("Item", itemStack.writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        if (compound.hasKey("Age")) {
            setAge(compound.getInteger("Age"));
        }
        if (compound.hasKey("PickupDelay")) {
            setPickupDelay(compound.getInteger("PickupDelay"));
        }
        if (compound.hasKey("Owner")) {
            setOwner(compound.getString("Owner"));
        }
        if (compound.hasKey("Thrower")) {
            setThrower(compound.getString("Thrower"));
        }

        setItem(ItemStack.loadItemStackFromNBT(compound.getCompoundTag("Item")));
        if (isItemEmpty()) {
            setDead();
        }

        if (compound.hasKey("Lifespan")) {
            setLifespan(compound.getInteger("Lifespan"));
        }
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    private boolean isItemEmpty() {
        return item == null || item.stackSize <= 0;
    }

    @Override
    public void onUpdate() {
        if (isItemEmpty()) {
            setDead();
            return;
        }

        super.onUpdate();

        if (pickupDelay > 0 && pickupDelay != 32767) {
            pickupDelay--;
        }

        prevPosX = posX;
        prevPosY = posY;
        prevPosZ = posZ;

        double oldMotionX = motionX;
        double oldMotionY = motionY;
        double oldMotionZ = motionZ;

        updateMotion();

        if (age != -32768) {
            age++;
        }

        handleWaterMovement();

        if (!worldObj.isRemote) {
            double dx = motionX - oldMotionX;
            double dy = motionY - oldMotionY;
            double dz = motionZ - oldMotionZ;
            if (dx * dx + dy * dy + dz * dz > 0.01D) {
                isAirBorne = true;
            }

            if (age >= lifespan) {
                setDead();
            }
        }

        if (isItemEmpty()) {
            setDead();
        }
    }

    /** One tick of item physics (vanilla dropped-item movement); subclasses with their own flight override it. */
    protected void updateMotion() {
        motionY -= 0.03999999910593033D;

        if (worldObj.isRemote) {
            noClip = false;
        } else {
            noClip = func_145771_j(posX, (boundingBox.minY + boundingBox.maxY) / 2.0D, posZ);
        }

        moveEntity(motionX, motionY, motionZ);

        boolean moved = (int) prevPosX != (int) posX || (int) prevPosY != (int) posY || (int) prevPosZ != (int) posZ;

        if (moved || (ticksExisted % 25) == 0) {
            if (worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ)).getMaterial() == Material.lava) {
                motionY = 0.20000000298023224D;
                motionX = (rand.nextFloat() - rand.nextFloat()) * 0.2F;
                // 1.12.2 assigned motionY twice here; vanilla item lava bounce randomizes Z.
                motionZ = (rand.nextFloat() - rand.nextFloat()) * 0.2F;
                playSound("random.fizz", 0.4F, 2.0F + rand.nextFloat() * 0.4F);
            }
        }

        float friction = 0.98F;
        if (onGround) {
            Block under = worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) - 1, MathHelper.floor_double(posZ));
            friction = under.slipperiness * 0.98F;
        }

        motionX *= friction;
        motionY *= 0.9800000190734863D;
        motionZ *= friction;

        if (onGround) {
            motionY *= -0.5D;
        }
    }

    @Override
    public String getCommandSenderName() {
        return isItemEmpty() ? super.getCommandSenderName() : item.getDisplayName();
    }

    public ItemStack getItem() {
        return item;
    }

    public void setItem(ItemStack itemStack) {
        item = itemStack;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int ageIn) {
        age = ageIn;
    }

    public int getPickupDelay() {
        return pickupDelay;
    }

    public void setPickupDelay(int delay) {
        pickupDelay = delay;
    }

    public int getLifespan() {
        return lifespan;
    }

    public void setLifespan(int lifespanIn) {
        lifespan = lifespanIn;
    }

    public String getThrower() {
        return thrower;
    }

    /** Stores the thrower's UUID string (1.12.2 format); an empty string clears it. */
    public void setThrower(String throwerIn) {
        thrower = throwerIn == null ? "" : throwerIn;
        throwerId = thrower.isEmpty() ? null : UUID.fromString(thrower);
    }

    public String getOwnerPlayer() {
        return owner;
    }

    public void setOwner(String ownerIn) {
        owner = ownerIn == null ? "" : ownerIn;
    }

    public EntityPlayer getThrowerEntity() {
        return throwerId == null ? null : worldObj.func_152378_a(throwerId);
    }

    public void setDefaultPickupDelay() {
        setPickupDelay(10);
    }

    public void setNoPickupDelay() {
        setPickupDelay(0);
    }

    public void setInfinitePickupDelay() {
        setPickupDelay(32767);
    }

    public boolean cannotPickup() {
        return getPickupDelay() > 0;
    }

    public void setNoDespawn() {
        setAge(-6000);
    }

    @Override
    public boolean canAttackWithItem() {
        return false;
    }

    public void makeFakeItem() {
        setInfinitePickupDelay();
        if (!isItemEmpty()) {
            setAge(item.getItem().getEntityLifespan(item, worldObj) - 1);
        }
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        if (worldObj.isRemote || getPickupDelay() > 0 || isItemEmpty()) {
            return;
        }

        ItemStack itemStack = item;
        int count = itemStack.stackSize;
        String ownerName = getOwnerPlayer();

        boolean mayPickUp = ownerName.isEmpty() || (getLifespan() - getAge()) <= 200
                || ownerName.equals(player.getCommandSenderName());
        if (mayPickUp) {
            player.inventory.addItemStackToInventory(itemStack);
            // The vanilla item pickup pop (EntityItem plays it whenever anything was taken).
            if (itemStack.stackSize < count) {
                playSound("random.pop", 0.2F, ((rand.nextFloat() - rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            }
            if (itemStack.stackSize <= 0) {
                player.onItemPickup(this, count);
                setDead();
            }
        }
    }
}
