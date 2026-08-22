package terraWorld.terraArts.Network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

public final class TAPacketIMSG implements IMessage {
    public static final byte DOUBLE_JUMP = 0;
    public static final byte HOLD_FLIGHT = 1;
    public static final byte COMBINE = 2;

    private byte action;

    public TAPacketIMSG() { }

    public TAPacketIMSG(byte action) {
        this.action = action;
    }

    public byte getAction() { return action; }

    @Override
    public void fromBytes(ByteBuf buffer) {
        action = buffer.readByte();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeByte(action);
    }
}
