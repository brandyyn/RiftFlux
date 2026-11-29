package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.MoreCreepsConfig;
import com.voidsrift.riftflux.morecreeps.client.CreepsClientEffects;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.concurrent.ThreadLocalRandom;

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
                    // 1.12.2 also honoured the client's own setting. Unpositioned: this arrives before the client has its
                    // spawn position, so a sound placed at the player was left behind (cut off) when the position came in.
                    if (MoreCreepsConfig.playWelcomeSound && MoreCreepsConfig.welcomeSoundChance > 0.0F
                            && (MoreCreepsConfig.welcomeSoundChance >= 100.0F
                            || ThreadLocalRandom.current().nextDouble() * 100.0D < MoreCreepsConfig.welcomeSoundChance)) {
                        CreepsClientEffects.playSoundUnpositioned(CreepsSounds.welcomeSound, 0.5F, 1.0F);
                    }
                }
            });
            return null;
        }
    }
}
