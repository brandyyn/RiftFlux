package net.mcft.copy.betterstorage.network;

import io.netty.buffer.ByteBuf;

import java.io.IOException;

import net.mcft.copy.betterstorage.utils.PlayerUtils;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;

public abstract class AbstractPacket<T extends AbstractPacket<T>> implements IMessage, IMessageHandler<T, IMessage> {
	
	public abstract void encode(PacketBuffer buffer) throws IOException;
	
	public abstract void decode(PacketBuffer buffer) throws IOException;
	
	public abstract void handle(EntityPlayer player);
	
	// IMessage implementation
	
	@Override
	public final void fromBytes(ByteBuf buffer) {
		try { decode(new PacketBuffer(buffer)); }
		catch (IOException ex) { throw new RuntimeException(ex); }
	}
	
	@Override
	public final void toBytes(ByteBuf buffer) {
		try { encode(new PacketBuffer(buffer)); }
		catch (IOException ex) { throw new RuntimeException(ex); }
	}
	
	// IMessageHandler implementation
	
	@Override
	public final IMessage onMessage(final T message, MessageContext context) {
		if (context == null || message == null) {
			return null;
		}
		if (context.side.isClient()) {
			// SimpleNetworkWrapper invokes client handlers on a Netty thread. Queue every
			// client packet because several handlers touch world, GUI, and particle state.
			// In particular, particle packets must not mutate EffectRenderer while the
			// client render thread is iterating its particle lists.
			Minecraft.getMinecraft().func_152344_a(new Runnable() {
				@Override
				public void run() {
					EntityPlayer player = PlayerUtils.getLocalPlayer();
					if (player != null) {
						message.handle(player);
					}
				}
			});
		} else {
			final EntityPlayer player = context.getServerHandler() == null
					? null : context.getServerHandler().playerEntity;
			ServerPacketScheduler.enqueue(new Runnable() {
				@Override
				public void run() {
					if (player != null) {
						message.handle(player);
					}
				}
			});
		}
		return null;
	}
	
}
