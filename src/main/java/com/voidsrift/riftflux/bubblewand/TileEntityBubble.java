package com.voidsrift.riftflux.bubblewand;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public final class TileEntityBubble extends TileEntity {
    private static final int LIFETIME = 1200;

    private int age;
    private float previousScale = 0.1F;
    private float scale = 0.1F;

    @Override
    public void updateEntity() {
        if (this.worldObj == null) {
            return;
        }
        if (this.worldObj.isRemote) {
            this.previousScale = this.scale;
            this.scale = Math.min(1.0F, this.scale + 0.001F + (1.0F - this.scale) * 0.4F);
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
        if (this.age > LIFETIME && this.worldObj.rand.nextInt(500) == 0) {
            BlockBubble.breakBubble(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
        }
    }

    public float getScale(float partialTicks) {
        return this.previousScale + (this.scale - this.previousScale) * partialTicks;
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
