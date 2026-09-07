/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.tileentity.TileEntity
 */
package tk.nukeduck.hearts.block;

import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import tk.nukeduck.hearts.HeartColorData;

public class TileEntityHeartCrystal
extends TileEntity {
    private int heartColor = HeartColorData.NO_TINT;
    private boolean naturallyGenerated;

    public boolean canUpdate() {
        return false;
    }

    public boolean isNaturallyGenerated() {
        return this.naturallyGenerated;
    }

    public void setNaturallyGenerated(boolean naturallyGenerated) {
        this.naturallyGenerated = naturallyGenerated;
    }

    public int getHeartColor() {
        return this.heartColor;
    }

    public void setHeartColor(int heartColor) {
        this.heartColor = heartColor == HeartColorData.NO_TINT
                ? HeartColorData.NO_TINT
                : heartColor & 0xFFFFFF;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.naturallyGenerated = tag.getBoolean("NaturallyGenerated");
        this.heartColor = tag.hasKey(HeartColorData.COLOR_TAG, 3)
                ? tag.getInteger(HeartColorData.COLOR_TAG) & 0xFFFFFF
                : HeartColorData.NO_TINT;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setBoolean("NaturallyGenerated", this.naturallyGenerated);
        if (this.heartColor != HeartColorData.NO_TINT) {
            tag.setInteger(HeartColorData.COLOR_TAG, this.heartColor);
        }
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.writeToNBT(tag);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 1, tag);
    }

    @Override
    public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
        this.readFromNBT(packet.func_148857_g());
    }
}
