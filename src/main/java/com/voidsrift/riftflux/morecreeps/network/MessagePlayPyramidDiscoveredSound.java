package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.client.CreepsClientEffects;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: plays the pyramid discovery jingle. */
public class MessagePlayPyramidDiscoveredSound implements IMessage {
    public MessagePlayPyramidDiscoveredSound() {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    @Override
    public void fromBytes(ByteBuf buf) {
    }

    public static class Handler implements IMessageHandler<MessagePlayPyramidDiscoveredSound, IMessage> {
        @Override
        public IMessage onMessage(MessagePlayPyramidDiscoveredSound message, MessageContext context) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    CreepsClientEffects.playSoundAtPlayer(CreepsSounds.pyramidDiscoveredSound, 1.0F, 1.0F);
                }
            });
            return null;
        }
    }
}
