package gravestone.tileentity;

import gravestone.core.CandleColorData;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

public class TileEntityGSSkullCandle extends TileEntity {
   private byte rotation;
   private int dayFlameColor = CandleColorData.NO_TINT;
   private int nightFlameColor = CandleColorData.NO_TINT;

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setByte("Rotation", this.rotation);
      if (this.dayFlameColor != CandleColorData.NO_TINT) {
         nbt.setInteger(CandleColorData.DAY_FLAME_COLOR_TAG, this.dayFlameColor);
      }
      if (this.nightFlameColor != CandleColorData.NO_TINT) {
         nbt.setInteger(CandleColorData.NIGHT_FLAME_COLOR_TAG, this.nightFlameColor);
      }
   }

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.rotation = nbt.getByte("Rotation");
      this.dayFlameColor = nbt.hasKey(CandleColorData.DAY_FLAME_COLOR_TAG, 3)
         ? nbt.getInteger(CandleColorData.DAY_FLAME_COLOR_TAG) & 0xFFFFFF : CandleColorData.NO_TINT;
      this.nightFlameColor = nbt.hasKey(CandleColorData.NIGHT_FLAME_COLOR_TAG, 3)
         ? nbt.getInteger(CandleColorData.NIGHT_FLAME_COLOR_TAG) & 0xFFFFFF : CandleColorData.NO_TINT;
   }

   public Packet getDescriptionPacket() {
      NBTTagCompound nbt = new NBTTagCompound();
      this.writeToNBT(nbt);
      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 4, nbt);
   }

   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
      this.readFromNBT(packet.func_148857_g());
   }

   public boolean canUpdate() {
      return false;
   }

   public byte getRotation() {
      return this.rotation;
   }

   public void setRotation(byte rotation) {
      this.rotation = rotation;
   }

   public int getDayFlameColor() {
      return this.dayFlameColor;
   }

   public int getNightFlameColor() {
      return this.nightFlameColor;
   }

   public void setDayFlameColor(int color) {
      this.dayFlameColor = color == CandleColorData.NO_TINT ? CandleColorData.NO_TINT : color & 0xFFFFFF;
   }

   public void setNightFlameColor(int color) {
      this.nightFlameColor = color == CandleColorData.NO_TINT ? CandleColorData.NO_TINT : color & 0xFFFFFF;
   }
}
