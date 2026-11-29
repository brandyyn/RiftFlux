package com.voidsrift.riftflux.deepresonance.tile;

import com.voidsrift.riftflux.deepresonance.LiquidCrystal;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

/**
 * 16 bucket tank; connected tanks holding the same fluid (or empty) form a {@link TankGroup} that shares and mixes its
 * contents. The fill level of the tank's layer is mirrored into the block metadata (0..15), so the chunk mesh draws
 * the fluid without a TESR; the client only receives the fluid type and side modes, and only when they change.
 */
public class TileTank extends TileDR implements IFluidHandler {
    public static final int CAPACITY = 16000;
    public static final byte NONE = 0;
    public static final byte ACCEPT = 1;
    public static final byte PROVIDE = 2;

    TankGroup group;
    /** This tank's share while it is not in a group (loading, broken, unloaded). */
    FluidStack saved;
    private final byte[] sides = new byte[6];
    private Fluid clientFluid;

    @Override
    public boolean canUpdate() {
        return false;
    }

    public static TileTank at(World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        return te instanceof TileTank ? (TileTank) te : null;
    }

    @Override
    public void validate() {
        super.validate();
        if (worldObj != null && !worldObj.isRemote) {
            TankGroups.queue(this);
        }
    }

    @Override
    public void invalidate() {
        if (worldObj != null && !worldObj.isRemote) {
            TankGroups.leave(this);
        }
        super.invalidate();
    }

    @Override
    public void onChunkUnload() {
        if (!worldObj.isRemote) {
            TankGroups.leave(this);
        }
    }

    /** A neighbouring tank may have appeared or vanished: re-form with the neighbours. */
    @Override
    public void onNeighborChanged() {
        if (!worldObj.isRemote && group != null && group.tanks.size() == 1) {
            TankGroups.leave(this);
            TankGroups.queue(this);
        }
    }

    Fluid savedType() {
        return saved == null ? null : saved.getFluid();
    }

    FluidStack takeSaved() {
        FluidStack s = saved;
        saved = null;
        return s;
    }

    public FluidStack getFluid() {
        return group != null ? group.fluid() : saved;
    }

    public int getAmount() {
        FluidStack f = getFluid();
        return f == null ? 0 : f.amount;
    }

    public int getCapacity() {
        return group != null ? group.capacity() : CAPACITY;
    }

    public int getFreeSpace() {
        return getCapacity() - getAmount();
    }

    /** True when the tank is empty or holds liquid crystal. */
    public boolean acceptsLiquidCrystal() {
        FluidStack f = getFluid();
        return f == null || LiquidCrystal.is(f);
    }

    public Fluid getRenderFluid() {
        if (worldObj != null && worldObj.isRemote) {
            return clientFluid;
        }
        FluidStack f = getFluid();
        return f == null ? null : f.getFluid();
    }

    public byte getSideMode(int side) {
        return side >= 0 && side < 6 ? sides[side] : NONE;
    }

    public void cycleSide(int side) {
        sides[side] = (byte) ((sides[side] + 1) % 3);
        markDirty();
        sync();
    }

    private boolean canInput(ForgeDirection from) {
        return from == ForgeDirection.UNKNOWN || sides[from.ordinal()] == ACCEPT;
    }

    private boolean canOutput(ForgeDirection from) {
        return from == ForgeDirection.UNKNOWN || sides[from.ordinal()] == PROVIDE;
    }

    /** Internal fill ignoring side modes (machines and buckets). */
    public int fillInternal(FluidStack resource, boolean doFill) {
        if (group == null) {
            // Not formed yet (first tick after load or placement): nothing can be stored safely.
            return 0;
        }
        int filled = group.fill(resource, doFill);
        if (doFill && filled > 0) {
            markChunkDirty();
        }
        return filled;
    }

    /** Internal drain ignoring side modes. The returned stack carries a copy of the tag. */
    public FluidStack drainInternal(int maxDrain, boolean doDrain) {
        if (group == null) {
            return null;
        }
        FluidStack drained = group.drain(maxDrain, doDrain);
        if (doDrain && drained != null) {
            markChunkDirty();
        }
        return drained;
    }

    void setLevel(int level) {
        if (worldObj.getBlockMetadata(xCoord, yCoord, zCoord) != level) {
            // Re-meshes the chunk and updates comparators only when the visible level changes.
            worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, level, 3);
        }
    }

    void syncFluid() {
        markDirty();
        sync();
    }

    /** Comparator output: fill of the whole group. */
    public int comparatorLevel() {
        int capacity = getCapacity();
        return capacity <= 0 ? 0 : getAmount() * 15 / capacity;
    }

    @Override
    protected void writeState(NBTTagCompound tag) {
        FluidStack share = group != null ? group.shareFor(this) : saved;
        if (share != null) {
            tag.setTag("Fluid", share.writeToNBT(new NBTTagCompound()));
        }
    }

    @Override
    protected void readState(NBTTagCompound tag) {
        saved = tag.hasKey("Fluid") ? FluidStack.loadFluidStackFromNBT(tag.getCompoundTag("Fluid")) : null;
    }

    @Override
    protected void writeSync(NBTTagCompound tag) {
        tag.setByteArray("Sides", sides);
        Fluid f = getRenderFluid();
        if (f != null) {
            tag.setInteger("FluidId", f.getID());
        }
    }

    @Override
    protected void readSync(NBTTagCompound tag) {
        byte[] read = tag.getByteArray("Sides");
        System.arraycopy(read, 0, sides, 0, Math.min(read.length, 6));
        if (worldObj == null || worldObj.isRemote) {
            clientFluid = tag.hasKey("FluidId") ? FluidRegistry.getFluid(tag.getInteger("FluidId")) : null;
        }
    }

    @Override
    protected void onClientSync() {
        worldObj.markBlockRangeForRenderUpdate(xCoord, yCoord, zCoord, xCoord, yCoord, zCoord);
        worldObj.func_147451_t(xCoord, yCoord, zCoord);
    }

    /** Item NBT for a broken tank: its share of the group. */
    public void writeContents(NBTTagCompound tag) {
        writeState(tag);
    }

    /** Restores a placed tank's contents; it joins its neighbours on the next tick. */
    public void readContents(NBTTagCompound tag) {
        if (group == null) {
            readState(tag);
        } else {
            FluidStack stack = tag.hasKey("Fluid") ? FluidStack.loadFluidStackFromNBT(tag.getCompoundTag("Fluid")) : null;
            if (stack != null) {
                group.fill(stack, true);
            }
        }
    }

    // IFluidHandler

    @Override
    public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
        return canInput(from) ? fillInternal(resource, doFill) : 0;
    }

    @Override
    public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
        FluidStack f = getFluid();
        if (!canOutput(from) || resource == null || f == null || !resource.isFluidEqual(f)) {
            return null;
        }
        return drainInternal(resource.amount, doDrain);
    }

    @Override
    public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
        return canOutput(from) ? drainInternal(maxDrain, doDrain) : null;
    }

    @Override
    public boolean canFill(ForgeDirection from, Fluid type) {
        FluidStack f = getFluid();
        return canInput(from) && (f == null || f.getFluid() == type);
    }

    @Override
    public boolean canDrain(ForgeDirection from, Fluid type) {
        FluidStack f = getFluid();
        return canOutput(from) && f != null && f.getFluid() == type;
    }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection from) {
        FluidStack f = getFluid();
        return new FluidTankInfo[] {new FluidTankInfo(f == null ? null : f.copy(), getCapacity())};
    }
}
