package gravestone.tileentity;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;

public class TileEntityGSPileOfBones extends TileEntity {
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

   private byte direction = 0;

   public byte getDirection() {
      return this.direction;
   }

   public void setDirection(byte direction) {
      this.direction = direction;
   }

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.direction = nbt.getByte("Direction");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setByte("Direction", this.direction);
   }

   public boolean canUpdate() {
      return false;
   }

   public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
      this.readFromNBT(packet.func_148857_g());
   }

   public Packet getDescriptionPacket() {
      NBTTagCompound nbtTag = new NBTTagCompound();
      this.writeToNBT(nbtTag);
      return new S35PacketUpdateTileEntity(this.xCoord, this.yCoord, this.zCoord, 1, nbtTag);
   }
}
