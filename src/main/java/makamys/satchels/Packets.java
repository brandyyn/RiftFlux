package makamys.satchels;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import makamys.satchels.inventory.ContainerSatchels;
import net.minecraft.client.Minecraft;
import com.voidsrift.riftflux.riftflux;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

public class Packets {
    
    public static class HandlerOpenContainer implements IMessageHandler<MessageOpenContainer, IMessage> {

        @Override
        public IMessage onMessage(final MessageOpenContainer message, MessageContext ctx) {
            if (message == null || ctx == null || ctx.getServerHandler() == null) {
                return null;
            }
            final EntityPlayer player = ctx.getServerHandler().playerEntity;
            final int id = message.id;
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    // This packet opens only Satchels screens, not arbitrary RiftFlux GUIs.
                    if (player != null && player.isEntityAlive()
                            && (id == GuiHandler.ID_EQUIPMENT || id == GuiHandler.ID_POUCH)) {
                        player.openGui(riftflux.instance, id, player.worldObj,
                                (int) player.posX, (int) player.posY, (int) player.posZ);
                    }
                }
            });
            return null;
        }
        
    }
    
    public static class MessageOpenContainer implements IMessage {

        public int id;
        
        public MessageOpenContainer() {}
        
        public MessageOpenContainer(int id) {
            this.id = id;
        }
        
        @Override
        public void fromBytes(ByteBuf buf) {
            id = buf.readInt();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(id);
        }
        
    }
    
    public static class HandlerSyncEquipment implements IMessageHandler<MessageSyncEquipment, IMessage> {

        @Override
        public IMessage onMessage(MessageSyncEquipment message, MessageContext ctx) {
            final NBTTagCompound tag = message.tag == null
                    ? null
                    : (NBTTagCompound) message.tag.copy();
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    EntityPlayer player = getClientPlayer();
                    if (player == null || tag == null) {
                        return;
                    }
                    EntityPropertiesSatchels satchelsProps = EntityPropertiesSatchels.fromPlayer(player);
                    satchelsProps.loadNBTData(tag);
                }
            });
            return null;
        }
        
        @SideOnly(Side.CLIENT)
        private EntityPlayer getClientPlayer() {
            return Minecraft.getMinecraft().thePlayer;
        }
        
    }
    
    public static class MessageSyncEquipment implements IMessage {

        public NBTTagCompound tag;
        
        public MessageSyncEquipment() {}
        
        public MessageSyncEquipment(NBTTagCompound tag) {
            this.tag = tag;
        }
        
        @Override
        public void fromBytes(ByteBuf buf) {
            tag = ByteBufUtils.readTag(buf);
        }

        @Override
        public void toBytes(ByteBuf buf) {
            ByteBufUtils.writeTag(buf, tag);
        }
        
    }
    
}
