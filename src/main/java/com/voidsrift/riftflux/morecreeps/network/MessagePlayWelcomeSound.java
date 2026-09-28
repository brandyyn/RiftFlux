package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.client.CreepsClientEffects;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: plays the More Creeps welcome sound on login. */
public class MessagePlayWelcomeSound implements IMessage {
    public MessagePlayWelcomeSound() {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    @Override
    public void fromBytes(ByteBuf buf) {
    }

    public static class Handler implements IMessageHandler<MessagePlayWelcomeSound, IMessage> {
        @Override
        public IMessage onMessage(MessagePlayWelcomeSound message, MessageContext context) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    // 1.12.2 also honoured the client's own setting.
                    if (MoreCreepsConfig.playWelcomeSound) {
                        CreepsClientEffects.playSoundAtPlayer(CreepsSounds.welcomeSound, 0.5F, 1.0F);
                    }
                }
            });
            return null;
        }
    }
}
