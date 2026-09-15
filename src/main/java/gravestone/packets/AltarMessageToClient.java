package gravestone.packets;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

public class AltarMessageToClient implements IMessage, IMessageHandler<AltarMessageToClient, IMessage> {
   public void fromBytes(ByteBuf buf) {
   }

   public void toBytes(ByteBuf buf) {
   }

   public IMessage onMessage(AltarMessageToClient message, MessageContext ctx) {
      if (ctx.side.isClient()) {
         ClientPacketScheduler.enqueue(new Runnable() {
            @Override
            public void run() {
               Minecraft.getMinecraft().displayGuiScreen((GuiScreen)null);
            }
         });
      }

      return null;
   }
}
