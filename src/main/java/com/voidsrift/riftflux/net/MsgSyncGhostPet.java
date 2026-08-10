package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.pets.GhostPetState;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public final class MsgSyncGhostPet implements IMessage {
    private int entityId;
    private boolean ghost;

    public MsgSyncGhostPet() {
    }

    public MsgSyncGhostPet(int entityId, boolean ghost) {
        this.entityId = entityId;
        this.ghost = ghost;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.ghost = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeBoolean(this.ghost);
    }

    public static final class Handler implements IMessageHandler<MsgSyncGhostPet, IMessage> {
        @Override
        public IMessage onMessage(MsgSyncGhostPet message, MessageContext context) {
            GhostPetState.applyClientSync(message.entityId, message.ghost);
            return null;
        }
    }
}
