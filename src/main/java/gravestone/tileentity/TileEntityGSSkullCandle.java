package gravestone.tileentity;

import gravestone.core.CandleColorData;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

public class TileEntityGSSkullCandle extends TileEntity {
   // Cached frustum bounds: the inherited implementation looks the block up and allocates a
   // collision box for every tile entity every frame.
   private net.minecraft.util.AxisAlignedBB renderBounds;

   @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
   @Override
   public net.minecraft.util.AxisAlignedBB getRenderBoundingBox() {
      if (this.renderBounds == null || this.renderBounds.minX != this.xCoord + (0.0D)
            || this.renderBounds.minY != this.yCoord || this.renderBounds.minZ != this.zCoord + (0.0D)) {
         this.renderBounds = net.minecraft.util.AxisAlignedBB.getBoundingBox(
               this.xCoord + (0.0D), this.yCoord, this.zCoord + (0.0D),
               this.xCoord + (1.0D), this.yCoord + (1.0D), this.zCoord + (1.0D));
      }
      return this.renderBounds;
   }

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
