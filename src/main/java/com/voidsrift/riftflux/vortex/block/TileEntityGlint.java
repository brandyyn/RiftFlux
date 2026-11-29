package com.voidsrift.riftflux.vortex.block;

import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

/** Non-ticking holder for a Glint Rune colour (rune metadata 0-15, or {@link #NONE}). */
public class TileEntityGlint extends TileEntity {
    public static final int NONE = -1;
    private static final String TAG = "GlintRune";

    private int glint = NONE;

    public int getGlint() {
        return this.glint;
    }

    /** Returns the rune's display RGB, or -1 when uncoloured. */
    public int getGlintRgb() {
        return GlintRuneColors.getRgb(this.glint);
    }

    public void setGlint(int glint) {
        this.glint = GlintRuneColors.isColoredRune(glint) ? glint : NONE;
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        if (this.glint != NONE) {
            tag.setByte(TAG, (byte) this.glint);
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.setGlint(tag.hasKey(TAG) ? tag.getByte(TAG) : NONE);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        this.writeToNBT(tag);
        return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        this.readFromNBT(packet.func_148857_g());
    }
}
