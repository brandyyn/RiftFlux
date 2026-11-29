package gravestone.tileentity;

import net.minecraft.tileentity.TileEntity;

public class TileEntityGSSpawner extends TileEntity {
   // Cached frustum bounds: the inherited implementation looks the block up and allocates a
   // collision box for every tile entity every frame.
   private net.minecraft.util.AxisAlignedBB renderBounds;

   @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
   @Override
   public net.minecraft.util.AxisAlignedBB getRenderBoundingBox() {
      if (this.renderBounds == null || this.renderBounds.minX != this.xCoord + (-1.0D)
            || this.renderBounds.minY != this.yCoord || this.renderBounds.minZ != this.zCoord + (-1.0D)) {
         this.renderBounds = net.minecraft.util.AxisAlignedBB.getBoundingBox(
               this.xCoord + (-1.0D), this.yCoord, this.zCoord + (-1.0D),
               this.xCoord + (2.0D), this.yCoord + (1.0D), this.zCoord + (2.0D));
      }
      return this.renderBounds;
   }

   protected GSMobSpawner spawner = new GSMobSpawner(this);

   public void updateEntity() {
      this.spawner.updateEntity();
   }
}
