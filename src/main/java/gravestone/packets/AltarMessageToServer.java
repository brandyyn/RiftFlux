package gravestone.packets;

import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import gravestone.core.GSMessageHandler;
import gravestone.gui.container.AltarContainer;
import gravestone.item.ItemGSCorpse;
import gravestone.item.corpse.CorpseHelper;
import gravestone.tileentity.TileEntityGSAltar;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class AltarMessageToServer implements IMessage, IMessageHandler<AltarMessageToServer, IMessage> {
   private int playerID;
   private int dimensionID;
   private int x;
   private int y;
   private int z;
   private AltarMessageToServer.MOB_TYPE mobType;

   public AltarMessageToServer() {
   }

   public AltarMessageToServer(EntityPlayer player, int x, int y, int z, AltarMessageToServer.MOB_TYPE mobType) {
      this.playerID = player.getEntityId();
      this.dimensionID = player.worldObj.provider.dimensionId;
      this.x = x;
      this.y = y;
      this.z = z;
      this.mobType = mobType;
   }

   public void fromBytes(ByteBuf buf) {
      this.playerID = buf.readInt();
      this.dimensionID = buf.readInt();
      this.x = buf.readInt();
      this.y = buf.readInt();
      this.z = buf.readInt();
      this.mobType = AltarMessageToServer.MOB_TYPE.getMobType(buf.readInt());
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.playerID);
      buf.writeInt(this.dimensionID);
      buf.writeInt(this.x);
      buf.writeInt(this.y);
      buf.writeInt(this.z);
      buf.writeInt(this.mobType.ordinal());
   }

   public IMessage onMessage(AltarMessageToServer message, MessageContext ctx) {
      if (message == null || ctx == null || !ctx.side.isServer() || ctx.getServerHandler() == null
            || ctx.getServerHandler().playerEntity == null
            || ctx.getServerHandler().playerEntity.getEntityId() != message.playerID) {
         return null;
      }
      final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
      final int dimension = message.dimensionID;
      final int altarX = message.x;
      final int altarY = message.y;
      final int altarZ = message.z;
      ServerPacketScheduler.enqueue(new Runnable() {
         @Override
         public void run() {
            activate(player, dimension, altarX, altarY, altarZ);
         }
      });
      return null;
   }

   private static void activate(EntityPlayerMP player, int dimension, int x, int y, int z) {
         World world = player.worldObj;
         // The network sender and their current open container are authoritative.
         if (!player.isEntityAlive() || world.provider.dimensionId != dimension
               || !(player.openContainer instanceof AltarContainer) || !world.blockExists(x, y, z)) {
            return;
         }
         TileEntity te = world.getTileEntity(x, y, z);
         if (te != null && te instanceof TileEntityGSAltar) {
            TileEntityGSAltar tileEntity = (TileEntityGSAltar)te;
            if (!((AltarContainer)player.openContainer).isBoundTo(tileEntity)
                  || !tileEntity.isUseableByPlayer(player)) return;
            if (tileEntity.hasCorpse()) {
               ItemStack corpse = tileEntity.getCorpse();
               if (corpse != null && corpse.stackSize > 0 && corpse.getItem() instanceof ItemGSCorpse && CorpseHelper.tryTakeExperience(player, corpse)) {
                  // Consume before spawning: entity-join callbacks must not see a reusable corpse.
                  tileEntity.setCorpse(null);
                  boolean spawned = CorpseHelper.revive(corpse, tileEntity.getWorldObj(), tileEntity.xCoord, tileEntity.yCoord, tileEntity.zCoord);
                  if (spawned) {
                     GSMessageHandler.networkWrapper.sendTo(new AltarMessageToClient(), (EntityPlayerMP)player);
                  } else {
                     tileEntity.setCorpse(corpse);
                     CorpseHelper.refundExperience(player, corpse);
                  }
               }
            }
         }
   }

   public static enum MOB_TYPE {
      LIVED,
      ZOMBIE,
      SKELETON,
      GHOST;

      public static AltarMessageToServer.MOB_TYPE getMobType(int num) {
         return num < 0 || values().length <= num ? LIVED : values()[num];
      }
   }
}
