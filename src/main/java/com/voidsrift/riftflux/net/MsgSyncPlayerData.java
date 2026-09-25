package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksContent;
import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksPlayerData;
import com.voidsrift.riftflux.legendgear.locallooks.client.LocalLooksSkinClient;
import com.voidsrift.riftflux.net.sync.IPlayerSyncData;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class MsgSyncPlayerData implements IMessage {
    private int playerEntityId;
    private String syncKey;
    private NBTTagCompound tag;

    public MsgSyncPlayerData() {
    }

    public MsgSyncPlayerData(int playerEntityId, String syncKey, NBTTagCompound tag) {
        this.playerEntityId = playerEntityId;
        this.syncKey = syncKey;
        this.tag = tag;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.playerEntityId = buf.readInt();
        this.syncKey = ByteBufUtils.readUTF8String(buf);
        this.tag = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.playerEntityId);
        ByteBufUtils.writeUTF8String(buf, this.syncKey == null ? "" : this.syncKey);
        ByteBufUtils.writeTag(buf, this.tag);
    }

    public static class Handler implements IMessageHandler<MsgSyncPlayerData, IMessage> {
        @Override
        public IMessage onMessage(MsgSyncPlayerData message, MessageContext ctx) {
            final Minecraft mc = Minecraft.getMinecraft();
            if (mc == null) {
                return null;
            }
            final int playerEntityId = message.playerEntityId;
            final String syncKey = message.syncKey;
            final NBTTagCompound tag = message.tag == null
                    ? null
                    : (NBTTagCompound) message.tag.copy();
            mc.func_152344_a(new Runnable() {
                @Override
                public void run() {
                    World world = mc.theWorld;
                    if (world == null || syncKey == null || syncKey.isEmpty()) {
                        return;
                    }
                    Entity entity = world.getEntityByID(playerEntityId);
                    if (!(entity instanceof EntityPlayer) || tag == null) {
                        return;
                    }
                    Object properties = ((EntityPlayer) entity).getExtendedProperties(syncKey);
                    if (!(properties instanceof IPlayerSyncData)
                            && LocalLooksPlayerData.EXT_PROP_NAME.equals(syncKey)) {
                        properties = LocalLooksContent.get((EntityPlayer) entity);
                    }
                    if (properties instanceof IPlayerSyncData) {
                        ((IPlayerSyncData) properties).rf$readSyncData(tag);
                        if (LocalLooksPlayerData.EXT_PROP_NAME.equals(syncKey)) {
                            LocalLooksSkinClient.invalidate((EntityPlayer) entity);
                        }
                    }
                }
            });
            return null;
        }
    }
}
