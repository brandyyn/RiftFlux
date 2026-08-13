package com.voidsrift.riftflux.bubblewand;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public final class TileEntityBubble extends TileEntity {
    private int age;

    @Override
    public void updateEntity() {
        if (this.worldObj == null) {
            return;
        }
        if (this.worldObj.isRemote || this.worldObj.getBlockMetadata(this.xCoord, this.yCoord, this.zCoord) != 0) {
            return;
        }

        this.age++;
        if ((this.age + 5) % 20 == 0) {
            for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
                if (this.worldObj.getBlock(
                        this.xCoord + direction.offsetX,
                        this.yCoord + direction.offsetY,
                        this.zCoord + direction.offsetZ
                ) == BubbleWandContent.soapBlock) {
                    this.age = 0;
                    return;
                }
            }
        }
        int lifetime = Math.max(1, Math.round(ModConfig.bubbleWandStasisBlockLifetimeSeconds * 20.0F));
        if (this.age >= lifetime) {
            BlockBubble.breakBubble(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("age", this.age);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.age = tag.getInteger("age");
    }
}
