package com.voidsrift.riftflux.morecreeps.network;

import com.voidsrift.riftflux.morecreeps.entity.EntitySneakySal;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;

/**
 * Client to server: buys shop slot {@code itemId} from Sneaky Sal, or with {@link #CLOSE_SHOP} tells him the shop screen
 * was closed (Sal is invulnerable to his customer only while the screen is open).
 */
public class MessageBuyItemFromSal implements IMessage {
    /**
     * The shop screen does not pause the game, so the player may drift a little while it is open. 1.12.2
     * accepted shop packets from any distance; 16 blocks keeps the screen usable without remote trading.
     */
    private static final double MAX_SHOP_DISTANCE_SQ = 16.0D * 16.0D;

    /** Slot value sent when the shop screen closes. */
    public static final int CLOSE_SHOP = -1;

    private int entityId;
    private int itemId;

    public MessageBuyItemFromSal() {
    }

    public MessageBuyItemFromSal(int entityIdIn, int itemIdIn) {
        entityId = entityIdIn;
        itemId = itemIdIn;
    }

    static boolean isNearSal(EntityPlayerMP player, Entity sal) {
        return sal.isEntityAlive() && player.getDistanceSqToEntity(sal) <= MAX_SHOP_DISTANCE_SQ;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeShort(itemId);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        itemId = buf.readShort();
    }

    public static class Handler implements IMessageHandler<MessageBuyItemFromSal, IMessage> {
        @Override
        public IMessage onMessage(MessageBuyItemFromSal message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final int entityId = message.entityId;
            final int itemId = message.itemId;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    Entity entity = player.worldObj.getEntityByID(entityId);
                    if (entity instanceof EntitySneakySal && (itemId == CLOSE_SHOP || isNearSal(player, entity))) {
                        if (itemId == CLOSE_SHOP) {
                            ((EntitySneakySal) entity).onShopClosed(player);
                        } else {
                            ((EntitySneakySal) entity).buyItem(player, itemId);
                        }
                    }
                }
            });
            return null;
        }
    }
}
