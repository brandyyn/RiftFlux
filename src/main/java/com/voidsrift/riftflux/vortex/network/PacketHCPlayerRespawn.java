package com.voidsrift.riftflux.vortex.network;

import com.voidsrift.riftflux.net.ServerPacketScheduler;
import com.voidsrift.riftflux.vortex.respawn.RespawnDelayHelper;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import com.voidsrift.riftflux.vortex.lib.helper.WorldHelper;

public class PacketHCPlayerRespawn implements IMessage, IMessageHandler<PacketHCPlayerRespawn, IMessage> {
   private int dim;
   private String playerUuid;
   private boolean doToggle;
   private boolean disableGui;

   public PacketHCPlayerRespawn() {
   }

   public PacketHCPlayerRespawn(EntityPlayer player, boolean doToggle, boolean disableGui) {
      this.dim = player.worldObj.provider.dimensionId;
      this.playerUuid = player.getPersistentID().toString();
      this.doToggle = doToggle;
      this.disableGui = disableGui;
   }

   public PacketHCPlayerRespawn(EntityPlayer player) {
      this(player, true, true);
   }

   public void fromBytes(ByteBuf buf) {
      this.dim = buf.readInt();
      this.playerUuid = ByteBufUtils.readUTF8String(buf);
      this.doToggle = buf.readBoolean();
      this.disableGui = buf.readBoolean();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.dim);
      ByteBufUtils.writeUTF8String(buf, this.playerUuid);
      buf.writeBoolean(this.doToggle);
      buf.writeBoolean(this.disableGui);
   }

   public IMessage onMessage(final PacketHCPlayerRespawn message, MessageContext ctx) {
      if (message == null || ctx == null || ctx.getServerHandler() == null) {
         return null;
      }
      final EntityPlayer player = ctx.getServerHandler().playerEntity;
      if (!(player instanceof EntityPlayerMP) || message.playerUuid == null) {
         return null;
      }
      final int dimension = message.dim;
      final boolean doToggle = message.doToggle;
      final boolean disableGui = message.disableGui;
      final UUID requestedPlayer;
      try {
         requestedPlayer = UUID.fromString(message.playerUuid);
      } catch (IllegalArgumentException ignored) {
         return null;
      }
      if (!player.getPersistentID().equals(requestedPlayer)) {
         return null;
      }
      ServerPacketScheduler.enqueue(new Runnable() {
         @Override
         public void run() {
            respawn((EntityPlayerMP) player, dimension, doToggle, disableGui);
         }
      });
      return null;
   }

   private void respawn(EntityPlayerMP player, int dimension, boolean doToggle, boolean disableGui) {
      World world = DimensionManager.getWorld(dimension);
      if (world == null) {
         return;
      }
      EntityPlayerMP reviver = MinecraftServer.getServer().getConfigurationManager()
            .respawnPlayer(player, dimension, false);
      reviver.playerNetServerHandler.playerEntity = reviver;
      RespawnDelayHelper.clearDeathTimer(reviver);
      RespawnDelayHelper.sync(reviver);
      RespawnDelayHelper.markPendingSync(reviver, 10);
      if (doToggle) {
         WorldHelper.setPlayerHCRevive(reviver, false);
         ModPackets.instance.sendTo(
               new PacketWorldDataSync(WorldHelper.getGlobalCustomData(world).getData(), disableGui),
               reviver
         );
      }
   }
}
