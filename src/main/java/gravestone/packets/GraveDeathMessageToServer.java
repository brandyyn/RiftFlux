package gravestone.packets;

import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import gravestone.tileentity.TileEntityGSGrave;
import gravestone.tileentity.TileEntityGSMemorial;
import io.netty.buffer.ByteBuf;
import java.util.Random;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;

public class GraveDeathMessageToServer implements IMessage, IMessageHandler<GraveDeathMessageToServer, IMessage> {
   private int dimensionID;
   private int x;
   private int y;
   private int z;
   private String text;
   private boolean randomText;

   public GraveDeathMessageToServer() {
   }

   public GraveDeathMessageToServer(World world, int x, int y, int z, String text, boolean randomText) {
      this.dimensionID = world.provider.dimensionId;
      this.x = x;
      this.y = y;
      this.z = z;
      this.text = text;
      this.randomText = randomText;
   }

   public void fromBytes(ByteBuf buf) {
      this.dimensionID = buf.readInt();
      this.x = buf.readInt();
      this.y = buf.readInt();
      this.z = buf.readInt();
      this.text = ByteBufUtils.readUTF8String(buf);
      this.randomText = buf.readBoolean();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.dimensionID);
      buf.writeInt(this.x);
      buf.writeInt(this.y);
      buf.writeInt(this.z);
      ByteBufUtils.writeUTF8String(buf, this.text);
      buf.writeBoolean(this.randomText);
   }

   public IMessage onMessage(GraveDeathMessageToServer message, MessageContext ctx) {
      if (message == null || ctx == null || !ctx.side.isServer()) {
         return null;
      }
      final int dimension = message.dimensionID;
      final int graveX = message.x;
      final int graveY = message.y;
      final int graveZ = message.z;
      final String deathText = message.text;
      final boolean useRandomText = message.randomText;
      ServerPacketScheduler.enqueue(new Runnable() {
         @Override
         public void run() {
            updateGrave(dimension, graveX, graveY, graveZ, deathText, useRandomText);
         }
      });
      return null;
   }

   private static void updateGrave(int dimension, int x, int y, int z, String text, boolean randomText) {
         World world = DimensionManager.getWorld(dimension);
         if (world != null) {
            TileEntity te = world.getTileEntity(x, y, z);
            if (te != null && te instanceof TileEntityGSGrave) {
               TileEntityGSGrave tileEntity = (TileEntityGSGrave)te;
               if (randomText) {
                  tileEntity.getDeathTextComponent().setRandomDeathTextAndName(new Random(), tileEntity.getGraveTypeNum(), tileEntity instanceof TileEntityGSMemorial, false);
               } else {
                  tileEntity.getDeathTextComponent().setDeathText(text);
               }

               world.markBlockForUpdate(x, y, z);
            }
         }
   }
}
