package gravestone.tileentity;

import gravestone.block.enums.EnumHangedMobs;
import gravestone.block.enums.EnumMemorials;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityGSMemorial extends TileEntityGSGrave {
   private EnumHangedMobs hangedMob = EnumHangedMobs.NONE;
   private int hangedVillagerProfession = 0;
   @SideOnly(Side.CLIENT)
   private AxisAlignedBB renderBounds;

   public TileEntityGSMemorial() {
   }

   public TileEntityGSMemorial(World world) {
      this();
      this.worldObj = world;
   }

   public boolean receiveClientEvent(int par1, int par2) {
      return true;
   }

   public void readFromNBT(NBTTagCompound nbtTag) {
      super.readFromNBT(nbtTag);
      this.readType(nbtTag);
      this.gSDeathText.readText(nbtTag);
      this.hangedMob = EnumHangedMobs.getByID(nbtTag.getByte("HangedMob"));
      this.hangedVillagerProfession = nbtTag.getInteger("HangedVillagerProfession");
   }

   public void writeToNBT(NBTTagCompound nbtTag) {
      super.writeToNBT(nbtTag);
      this.saveType(nbtTag);
      this.gSDeathText.saveText(nbtTag);
      nbtTag.setByte("HangedMob", (byte)this.hangedMob.ordinal());
      nbtTag.setInteger("HangedVillagerProfession", this.hangedVillagerProfession);
   }

   public void setMemorialContent(Random random) {
      this.gSDeathText.setRandomDeathTextAndName(random, this.graveType, true, true);
   }

   public void setRandomMob(Random random) {
      this.hangedMob = EnumHangedMobs.getRandom(random);
   }

   public GSGraveStoneDeathText getDeathTextComponent() {
      return this.gSDeathText;
   }

   public boolean canUpdate() {
      return false;
   }

   public EnumMemorials getMemorialType() {
      return EnumMemorials.getByID(this.graveType);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public AxisAlignedBB getRenderBoundingBox() {
      // Memorial models extend beyond their one-block tile position (crosses
      // reach roughly three blocks wide and five blocks high). The inherited
      // block-derived bounds can cull the TESR when the camera looks upward
      // from the base, making the cross pop out of view. Keep one stable
      // envelope for every memorial shape so frustum culling covers the model.
      if (this.renderBounds == null || this.renderBounds.minX != this.xCoord - 1.0D
            || this.renderBounds.minY != this.yCoord || this.renderBounds.minZ != this.zCoord - 1.0D) {
         this.renderBounds = AxisAlignedBB.getBoundingBox(
               this.xCoord - 1.0D, this.yCoord, this.zCoord - 1.0D,
               this.xCoord + 2.0D, this.yCoord + 5.0D, this.zCoord + 2.0D);
      }
      return this.renderBounds;
   }

   public int getHangedVillagerProfession() {
      return this.hangedVillagerProfession;
   }

   public void setHangedVillagerProfession(int hangedVillagerProfession) {
      this.hangedVillagerProfession = hangedVillagerProfession;
   }

   public EnumHangedMobs getHangedMob() {
      return this.hangedMob;
   }

   public void setHangedMob(EnumHangedMobs hangedMob) {
      this.hangedMob = hangedMob;
   }
}
