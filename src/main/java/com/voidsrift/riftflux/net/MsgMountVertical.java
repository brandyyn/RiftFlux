package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.aquaticabyss.entity.EntityAquaticCreature;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client to server: the rider holds jump (1, rise), sprint (-1, dive) or neither (0) on a swimming mount. */
public class MsgMountVertical implements IMessage {
    private int direction;

    public MsgMountVertical() {
    }

    public MsgMountVertical(int direction) {
        this.direction = direction;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(direction);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        direction = Math.max(-1, Math.min(1, buf.readByte()));
    }

    public static class Handler implements IMessageHandler<MsgMountVertical, IMessage> {
        @Override
        public IMessage onMessage(MsgMountVertical message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (player.ridingEntity instanceof EntityAquaticCreature) {
                ((EntityAquaticCreature) player.ridingEntity).riderVertical = message.direction;
            }
            return null;
        }
    }
}
