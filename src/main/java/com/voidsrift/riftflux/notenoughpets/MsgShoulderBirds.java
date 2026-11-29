package com.voidsrift.riftflux.notenoughpets;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

/** Which birds sit on a player's shoulders; sent on change, login, dimension change and when tracking starts. */
public final class MsgShoulderBirds implements IMessage {
    private int entityId;
    private int leftKind;
    private int leftVariant;
    private int rightKind;
    private int rightVariant;
    private boolean leftChild;
    private boolean rightChild;

    public MsgShoulderBirds() {
    }

    MsgShoulderBirds(EntityPlayer player, ShoulderBirds data) {
        this.entityId = player.getEntityId();
        if (data != null) {
            this.leftKind = data.leftKind;
            this.leftVariant = data.leftVariant;
            this.rightKind = data.rightKind;
            this.rightVariant = data.rightVariant;
            this.leftChild = data.leftChild;
            this.rightChild = data.rightChild;
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        leftKind = buf.readUnsignedByte();
        leftVariant = buf.readUnsignedByte();
        rightKind = buf.readUnsignedByte();
        rightVariant = buf.readUnsignedByte();
        int children = buf.readUnsignedByte();
        leftChild = (children & 1) != 0;
        rightChild = (children & 2) != 0;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeByte(leftKind);
        buf.writeByte(leftVariant);
        buf.writeByte(rightKind);
        buf.writeByte(rightVariant);
        buf.writeByte((leftChild ? 1 : 0) | (rightChild ? 2 : 0));
    }

    public static final class Handler implements IMessageHandler<MsgShoulderBirds, IMessage> {
        @Override
        public IMessage onMessage(final MsgShoulderBirds message, MessageContext context) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (Minecraft.getMinecraft().theWorld == null) return;
                    Entity entity = Minecraft.getMinecraft().theWorld.getEntityByID(message.entityId);
                    if (!(entity instanceof EntityPlayer)) return;
                    ShoulderBirds data = ShoulderBirds.get((EntityPlayer) entity);
                    if (data == null) return;
                    data.leftKind = message.leftKind;
                    data.leftVariant = message.leftVariant;
                    data.rightKind = message.rightKind;
                    data.rightVariant = message.rightVariant;
                    data.leftChild = message.leftChild;
                    data.rightChild = message.rightChild;
                }
            });
            return null;
        }
    }
}
