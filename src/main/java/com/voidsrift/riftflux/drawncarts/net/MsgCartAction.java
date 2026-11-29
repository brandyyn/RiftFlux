package com.voidsrift.riftflux.drawncarts.net;

import com.voidsrift.riftflux.drawncarts.entity.EntityDrawn;
import com.voidsrift.riftflux.drawncarts.entity.EntitySupplyCart;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/**
 * Client to server: one of the two player actions of the original's separate serverbound messages, selected by an
 * unsigned-byte discriminator.
 */
public final class MsgCartAction implements IMessage {
    /** The sprint key while riding: toggle the slow pace. */
    public static final int TOGGLE_SLOW = 0;
    /** The inventory key while riding a supply cart: open it. */
    public static final int OPEN_SUPPLY_CART = 1;
    private static final int ACTION_COUNT = 2;

    int action;

    public MsgCartAction() {
    }

    public MsgCartAction(int action) {
        this.action = action;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(this.action);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.action = buf.readUnsignedByte();
        if (this.action >= ACTION_COUNT) {
            throw new IllegalArgumentException("Unknown cart action " + this.action);
        }
    }

    public static final class Handler implements IMessageHandler<MsgCartAction, IMessage> {
        @Override
        public IMessage onMessage(final MsgCartAction message, MessageContext context) {
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (player.isDead) {
                        return;
                    }
                    switch (message.action) {
                        case TOGGLE_SLOW: {
                            EntityDrawn cart = EntityDrawn.getControlledCart(player);
                            if (cart != null) {
                                cart.toggleSlow();
                            }
                            break;
                        }
                        case OPEN_SUPPLY_CART:
                            if (player.ridingEntity instanceof EntitySupplyCart) {
                                player.displayGUIChest((EntitySupplyCart) player.ridingEntity);
                            }
                            break;
                        default:
                            break;
                    }
                }
            });
            return null;
        }
    }
}
