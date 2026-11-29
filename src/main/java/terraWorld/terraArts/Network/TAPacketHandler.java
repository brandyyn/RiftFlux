package terraWorld.terraArts.Network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.player.EntityPlayerMP;
import terraWorld.terraArts.Utils.TAUtils;

public final class TAPacketHandler implements IMessageHandler<TAPacketIMSG, IMessage> {
    @Override
    public IMessage onMessage(TAPacketIMSG message, MessageContext context) {
        EntityPlayerMP player = context.getServerHandler().playerEntity;
        if (player == null) return null;
        message.bind(player);
        TAUtils.enqueueServerAction(message);
        return null;
    }
}
