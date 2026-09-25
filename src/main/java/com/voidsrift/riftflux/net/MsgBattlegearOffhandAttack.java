package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.battlegear.BattlegearDualWieldAttack;
import com.voidsrift.riftflux.compat.BattlegearCompat;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** An attack request, not an inventory update or an entity-interaction request. */
public final class MsgBattlegearOffhandAttack implements IMessage {
    private int dimension;
    private int slot;
    private int targetId;

    public MsgBattlegearOffhandAttack() {}

    public MsgBattlegearOffhandAttack(int dimension, int slot, int targetId) {
        this.dimension = dimension;
        this.slot = slot;
        this.targetId = targetId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        dimension = buf.readInt();
        slot = buf.readInt();
        targetId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(dimension);
        buf.writeInt(slot);
        buf.writeInt(targetId);
    }

    public static final class Handler implements IMessageHandler<MsgBattlegearOffhandAttack, IMessage> {
        @Override
        public IMessage onMessage(final MsgBattlegearOffhandAttack message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (BattlegearCompat.isAvailable()) {
                        BattlegearDualWieldAttack.attackOffhand(player, message.dimension, message.slot, message.targetId);
                    }
                }
            });
            return null;
        }
    }
}
