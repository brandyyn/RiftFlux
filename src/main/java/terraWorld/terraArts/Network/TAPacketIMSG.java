package terraWorld.terraArts.Network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import terraWorld.terraArts.Common.Inventory.ContainerCombinery;
import terraWorld.terraArts.Utils.TAUtils;

/**
 * Client-to-server accessory action.  The decoded message is also the task
 * queued for the server thread, so handling it allocates nothing beyond the
 * message Netty already created.
 */
public final class TAPacketIMSG implements IMessage, Runnable {
    public static final byte DOUBLE_JUMP = 0;
    public static final byte HOLD_FLIGHT = 1;
    public static final byte COMBINE = 2;
    public static final byte RELEASE_FLIGHT = 3;

    private byte action;
    private EntityPlayerMP sender;

    public TAPacketIMSG() { }

    public TAPacketIMSG(byte action) {
        this.action = action;
    }

    public byte getAction() { return action; }

    void bind(EntityPlayerMP player) {
        sender = player;
    }

    @Override
    public void run() {
        EntityPlayerMP player = sender;
        sender = null;
        switch (action) {
            case DOUBLE_JUMP:
                TAUtils.performDoubleJump(player);
                break;
            case HOLD_FLIGHT:
                TAUtils.state(player).flightHeld = true;
                break;
            case RELEASE_FLIGHT:
                TAUtils.state(player).flightHeld = false;
                break;
            case COMBINE:
                if (player.openContainer instanceof ContainerCombinery) {
                    ((ContainerCombinery) player.openContainer).combine(player);
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        action = buffer.readByte();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeByte(action);
    }
}
