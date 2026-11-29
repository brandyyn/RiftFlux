package com.voidsrift.riftflux.dualhotbar;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent.CustomPacketRegistrationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import io.netty.util.AttributeKey;
import net.minecraft.entity.player.EntityPlayerMP;

public final class DualHotbarNetwork {
    private static final String CHANNEL_NAME = "RFHotbar";
    private static final AttributeKey<Boolean> SUPPORTED = new AttributeKey<Boolean>("riftflux:hotbar");
    private static SimpleNetworkWrapper channel;

    private DualHotbarNetwork() {
    }

    public static void init() {
        if (!DualHotbarConfig.enable) {
            return;
        }
        channel = NetworkRegistry.INSTANCE.newSimpleChannel(CHANNEL_NAME);
        channel.registerMessage(SettingsHandler.class, Settings.class, 0, Side.CLIENT);
        FMLCommonHandler.instance().bus().register(new DualHotbarNetwork());
    }

    @SubscribeEvent
    public void onChannelRegistration(CustomPacketRegistrationEvent<?> event) {
        if (event.side == Side.SERVER && event.registrations.contains(CHANNEL_NAME)) {
            event.manager.channel().attr(SUPPORTED).set("REGISTER".equals(event.operation));
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerLoggedInEvent event) {
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        if (Boolean.TRUE.equals(player.playerNetServerHandler.netManager.channel().attr(SUPPORTED).get())) {
            channel.sendTo(new Settings(DualHotbarState.getConfiguredHotbarSize()), player);
        }
    }

    public static final class Settings implements IMessage {
        private int slots;

        public Settings() {
        }

        public Settings(int slots) {
            this.slots = slots;
        }

        @Override
        public void fromBytes(ByteBuf buffer) {
            slots = buffer.readUnsignedByte();
        }

        @Override
        public void toBytes(ByteBuf buffer) {
            buffer.writeByte(slots);
        }
    }

    public static final class SettingsHandler implements IMessageHandler<Settings, IMessage> {
        @Override
        public IMessage onMessage(final Settings message, final MessageContext context) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (context.getClientHandler() == net.minecraft.client.Minecraft.getMinecraft().getNetHandler()) {
                        DualHotbarState.setServerHotbarSize(message.slots);
                    }
                }
            });
            return null;
        }
    }
}
