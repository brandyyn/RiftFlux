package com.voidsrift.riftflux.deepresonance.tile;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.LaserCatalysts;
import com.voidsrift.riftflux.deepresonance.LiquidCrystal;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

/**
 * Infusing laser: liquefies spent crystals and, while powered by redstone, fires through an air gap into a lens on a
 * tank, infusing its liquid crystal with the catalyst's bonuses. Runs every 10 ticks as in the original.
 */
public class TileLaser extends TileDRInventory {
    public static final int SLOT_CRYSTAL = 0;
    public static final int SLOT_CATALYST = 1;

    private int tickCounter = 10;
    private int progressCounter;
    private int color;
    private int crystalLiquid;
    private boolean powered;
    private boolean poweredChecked;

    public TileLaser() {
        super(2, DeepResonanceConfig.laserRfMaximum, DeepResonanceConfig.laserRfPerTick);
    }

    public int getColor() {
        return color;
    }

    @Override
    public void onNeighborChanged() {
        powered = worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || --tickCounter > 0) {
            return;
        }
        if (!poweredChecked) {
            // Neighbour events cover later changes; the first check covers a laser placed next to a live signal.
            poweredChecked = true;
            onNeighborChanged();
        }
        tickCounter = 10;
        checkCrystal();
        LaserCatalysts.Bonus bonus = LaserCatalysts.get(slots[SLOT_CATALYST]);
        if (!powered || bonus == null || energy < DeepResonanceConfig.laserRfPerCatalyst
                || crystalLiquid < DeepResonanceConfig.laserLiquidPerCatalyst) {
            changeColor(0);
            return;
        }
        ForgeDirection facing = DeepResonanceContent.facing(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
        TileTank tank = findLensTank(facing);
        if (tank == null) {
            changeColor(0);
            return;
        }
        changeColor(bonus.color);
        if (--progressCounter > 0) {
            markChunkDirty();
            return;
        }
        progressCounter = DeepResonanceConfig.laserTicks10PerCatalyst;
        decrStackSize(SLOT_CATALYST, 1);
        useEnergy(DeepResonanceConfig.laserRfPerCatalyst);
        crystalLiquid -= DeepResonanceConfig.laserLiquidPerCatalyst;
        FluidStack stack = tank.drainInternal(DeepResonanceConfig.laserRclPerCatalyst, true);
        if (LiquidCrystal.is(stack)) {
            float quality = LiquidCrystal.get(stack, LiquidCrystal.QUALITY);
            float purity = bonus.purity.modify(LiquidCrystal.get(stack, LiquidCrystal.PURITY), quality);
            stack.tag.setFloat(LiquidCrystal.PURITY, purity);
            stack.tag.setFloat(LiquidCrystal.STRENGTH, bonus.strength.modify(LiquidCrystal.get(stack, LiquidCrystal.STRENGTH), quality));
            stack.tag.setFloat(LiquidCrystal.EFFICIENCY, bonus.efficiency.modify(LiquidCrystal.get(stack, LiquidCrystal.EFFICIENCY), quality));
            if (Math.abs(purity) < 0.01F) {
                stack.amount /= 10;
            }
            tank.fillInternal(stack, true);
        } else if (stack != null) {
            tank.fillInternal(stack, true);
        }
        markDirty();
    }

    /** Laser, one air block, a lens facing the same way, then the tank behind the lens. */
    private TileTank findLensTank(ForgeDirection dir) {
        int x = xCoord + dir.offsetX, z = zCoord + dir.offsetZ;
        if (!worldObj.isAirBlock(x, yCoord, z)) {
            return null;
        }
        x += dir.offsetX;
        z += dir.offsetZ;
        if (worldObj.getBlock(x, yCoord, z) != DeepResonanceContent.lens
                || DeepResonanceContent.facing(worldObj.getBlockMetadata(x, yCoord, z)) != dir) {
            return null;
        }
        TileTank tank = TileTank.at(worldObj, x + dir.offsetX, yCoord, z + dir.offsetZ);
        return tank != null && tank.acceptsLiquidCrystal() ? tank : null;
    }

    private void checkCrystal() {
        ItemStack stack = slots[SLOT_CRYSTAL];
        if (stack == null) {
            return;
        }
        float strength = stack.getTagCompound() == null ? 0.0F : stack.getTagCompound().getFloat("strength") / 100.0F;
        int add = (int) (DeepResonanceConfig.laserMinLiquidPerCrystal
                + strength * (DeepResonanceConfig.laserMaxLiquidPerCrystal - DeepResonanceConfig.laserMinLiquidPerCrystal));
        if (crystalLiquid + add <= DeepResonanceConfig.laserLiquidMaximum) {
            decrStackSize(SLOT_CRYSTAL, 1);
            crystalLiquid += add;
            markDirty();
        }
    }

    private void changeColor(int newColor) {
        if (newColor != color) {
            color = newColor;
            int meta = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
            worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, (meta & 3) | ((newColor == LaserCatalysts.YELLOW ? LaserCatalysts.RED : newColor) << 2), 2);
            markDirty();
            sync();
        }
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (stack == null) {
            return false;
        }
        return slot == SLOT_CRYSTAL ? stack.getItem() == Item.getItemFromBlock(DeepResonanceContent.crystal)
                : LaserCatalysts.get(stack) != null;
    }

    @Override
    public int getGuiValueCount() {
        return 1;
    }

    @Override
    public int getGuiValue(int index) {
        return crystalLiquid;
    }

    @Override
    protected void writeState(NBTTagCompound tag) {
        super.writeState(tag);
        tag.setInteger("progress", progressCounter);
        tag.setInteger("liquid", crystalLiquid);
        tag.setBoolean("powered", powered);
    }

    @Override
    protected void readState(NBTTagCompound tag) {
        super.readState(tag);
        progressCounter = tag.getInteger("progress");
        crystalLiquid = tag.getInteger("liquid");
        powered = tag.getBoolean("powered");
    }

    @Override
    protected void writeSync(NBTTagCompound tag) {
        tag.setByte("color", (byte) color);
    }

    @Override
    protected void readSync(NBTTagCompound tag) {
        color = tag.getByte("color");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(xCoord - 3, yCoord - 1, zCoord - 3, xCoord + 4, yCoord + 2, zCoord + 4);
    }
}
