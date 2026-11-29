package com.voidsrift.riftflux.drawncarts.entity;

import com.voidsrift.riftflux.drawncarts.DrawnCartsContent;
import com.voidsrift.riftflux.drawncarts.EtFuturumPlowTools;
import com.voidsrift.riftflux.riftflux;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * A plow with three tool slots. With the blades lowered, each tool is used on the block under its blade while a
 * player pulls the plow or rides the animal pulling it (a hoe tills it). Port of AstikorCarts' {@code PlowEntity}.
 */
public final class EntityPlow extends EntityDrawnInventory {
    public static final int TOOL_SLOTS = 3;
    private static final double BLADE_OFFSET = 1.7D;
    private static final int W_PLOWING = 20;
    private static final int W_TOOLS = 21;

    public EntityPlow(World world) {
        super(world, TOOL_SLOTS);
        setSize(1.3F, 1.4F);
        this.spacing = 1.3D;
    }

    @Override
    protected PullRules getRules() {
        return PullRules.PLOW;
    }

    @Override
    public Item getCartItem() {
        return DrawnCartsContent.plow;
    }

    @Override
    protected String getContainerName() {
        return "container.riftflux.drawncarts.plow";
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataWatcher.addObject(W_PLOWING, (byte) 0);
        for (int i = 0; i < TOOL_SLOTS; i++) {
            this.dataWatcher.addObjectByDataType(W_TOOLS + i, 5);
        }
    }

    public boolean isPlowing() {
        return this.dataWatcher.getWatchableObjectByte(W_PLOWING) != 0;
    }

    private void setPlowing(boolean plowing) {
        this.dataWatcher.updateObject(W_PLOWING, (byte) (plowing ? 1 : 0));
    }

    /** Nullable: the tool shown in slot {@code i} (watched copy, valid on both sides). */
    public ItemStack getToolStack(int i) {
        return this.dataWatcher.getWatchableObjectItemStack(W_TOOLS + i);
    }

    @Override
    protected void onContentsChanged() {
        for (int i = 0; i < TOOL_SLOTS; i++) {
            updateSlot(i);
        }
    }

    private void updateSlot(int slot) {
        ItemStack stack = this.slots[slot];
        ItemStack shown = getToolStack(slot);
        if (stack == null ? shown == null : shown != null && ItemStack.areItemStacksEqual(stack, shown)) {
            return;
        }
        this.dataWatcher.updateObject(W_TOOLS + slot, stack == null ? null : stack.copy());
    }

    @Override
    public void pulledTick() {
        super.pulledTick();
        if (this.pulling == null || this.worldObj.isRemote || !isPlowing()) {
            return;
        }
        EntityPlayer player = null;
        if (this.pulling instanceof EntityPlayer) {
            player = (EntityPlayer) this.pulling;
        } else if (this.pulling.riddenByEntity instanceof EntityPlayer) {
            player = (EntityPlayer) this.pulling.riddenByEntity;
        }
        if (player != null && (this.prevPosX != this.posX || this.prevPosZ != this.posZ)) {
            plow(player);
        }
    }

    private void plow(EntityPlayer player) {
        for (int i = 0; i < TOOL_SLOTS; i++) {
            ItemStack stack = this.slots[i];
            if (stack == null || !(stack.getItem() instanceof ItemHoe || stack.getItem() instanceof ItemTool)) {
                continue;
            }
            float offset = 38.0F - i * 38.0F;
            float angle = (float) Math.toRadians(this.rotationYaw - offset);
            int x = MathHelper.floor_double(this.posX + MathHelper.sin(angle) * BLADE_OFFSET);
            int y = MathHelper.floor_double(this.posY - 0.5D);
            int z = MathHelper.floor_double(this.posZ - MathHelper.cos(angle) * BLADE_OFFSET);
            boolean damageable = stack.isItemStackDamageable();
            int count = stack.stackSize;
            // Shovels and axes make Et Futurum paths and stripped logs; hoes and other tools use their own item code.
            boolean shovelOrAxe = !(stack.getItem() instanceof ItemHoe)
                    && EtFuturumPlowTools.apply(stack, player, this.worldObj, x, y, z);
            if (!shovelOrAxe) {
                stack.getItem().onItemUse(stack, player, this.worldObj, x, y, z, 1, 0.5F, 1.0F, 0.5F);
            }
            if (stack.stackSize <= 0) {
                this.slots[i] = null;
            }
            if (damageable && stack.stackSize < count) {
                playSound("random.break", 0.8F, 0.8F + this.worldObj.rand.nextFloat() * 0.4F);
                updateSlot(i);
            }
        }
    }

    @Override
    protected boolean interactBody(EntityPlayer player) {
        if (player.isSneaking()) {
            if (!this.worldObj.isRemote) {
                player.openGui(riftflux.instance, DrawnCartsContent.GUI_ID, this.worldObj, getEntityId(), 0, 0);
            }
            return true;
        }
        if (!this.worldObj.isRemote) {
            setPlowing(!isPlowing());
        }
        return true;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        setPlowing(compound.getBoolean("Plowing"));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setBoolean("Plowing", isPlowing());
    }

    @Override
    public void updateRiderPosition() {
        Entity rider = this.riddenByEntity;
        if (rider != null) {
            positionRider(rider, 0.0D, 0.0D, 0.0F);
        }
    }
}
