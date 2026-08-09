/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.internal.FMLNetworkHandler
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.common.network.simpleimpl.IMessageHandler
 *  cpw.mods.fml.common.network.simpleimpl.MessageContext
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.world.World
 */
package rpgInventory.handlers.packets;

import cpw.mods.fml.common.network.internal.FMLNetworkHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import rpgInventory.RpgInventoryMod;
import com.voidsrift.riftflux.riftflux;

public class PacketOpenRpgInventory
implements IMessage {
    public void fromBytes(ByteBuf buf) {
    }

    public void toBytes(ByteBuf buf) {
    }

    public static class HandlerOpenRpgInventory
    implements IMessageHandler<PacketOpenRpgInventory, IMessage> {
        public IMessage onMessage(PacketOpenRpgInventory message, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().playerEntity;
            World world = p.worldObj;
            FMLNetworkHandler.openGui(
                    (EntityPlayer) p,
                    (Object) riftflux.instance,
                    rpgInventory.handlers.GuiHandler.RPG_INVENTORY_ID,
                    (World) world,
                    (int) p.posX,
                    (int) p.posY,
                    (int) p.posZ
            );
            return null;
        }
    }
}
