/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.network.FMLNetworkEvent$ClientCustomPacketEvent
 *  cpw.mods.fml.common.network.FMLNetworkEvent$ServerCustomPacketEvent
 *  cpw.mods.fml.common.network.internal.FMLProxyPacket
 *  cpw.mods.fml.relauncher.Side
 *  io.netty.buffer.ByteBuf
 *  io.netty.buffer.Unpooled
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.network.NetHandlerPlayServer
 *  net.minecraftforge.common.config.Property
 */
package assets.levelup;

import assets.levelup.ClassBonus;
import assets.levelup.FMLEventHandler;
import assets.levelup.LevelUp;
import assets.levelup.PlayerExtendedProperties;
import com.voidsrift.riftflux.net.ClientPacketScheduler;
import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.common.network.internal.FMLProxyPacket;
import cpw.mods.fml.relauncher.Side;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraftforge.common.config.Property;

public final class SkillPacketHandler {
    public static final String[] CHAN = new String[]{"LEVELUPINIT", "LEVELUPCLASSES", "LEVELUPSKILLS", "LEVELUPCFG"};

    @SubscribeEvent
    public void onServerPacket(FMLNetworkEvent.ServerCustomPacketEvent event) {
        if (event == null || event.packet == null || !(event.handler instanceof NetHandlerPlayServer)) {
            return;
        }
        final String channel = event.packet.channel();
        final EntityPlayerMP player = ((NetHandlerPlayServer)event.handler).playerEntity;
        if (player == null) {
            return;
        }
        if (channel.equals(CHAN[1])) {
            final ByteBuf payload = event.packet.payload().copy();
            if (!payload.isReadable()) {
                payload.release();
                return;
            }
            final byte newClass = payload.readByte();
            payload.release();
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    handleClassChange(newClass, player);
                }
            });
        } else if (channel.equals(CHAN[2])) {
            final ByteBuf payload = event.packet.payload().copy();
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    try {
                        handlePacket(payload, channel, player);
                    } finally {
                        payload.release();
                    }
                }
            }, new Runnable() {
                @Override
                public void run() {
                    payload.release();
                }
            });
        }
    }

    private void handleClassChange(byte newClass, EntityPlayerMP entityPlayerMP) {
        if (ClassBonus.isValidClass(newClass) && LevelUpHUD.canSelectClass(entityPlayerMP)) {
            PlayerExtendedProperties.from((EntityPlayer)entityPlayerMP).setPlayerClass(newClass);
            FMLEventHandler.INSTANCE.loadPlayer((EntityPlayer)entityPlayerMP);
        }
    }

    @SubscribeEvent
    public void onClientPacket(FMLNetworkEvent.ClientCustomPacketEvent event) {
        final String channel = event.packet.channel();
        if (channel.equals(CHAN[0]) || channel.equals(CHAN[3])) {
            // FML custom-packet events run on Netty. Copy payload before returning;
            // FML releases the original buffer after this callback.
            final ByteBuf payload = event.packet.payload().copy();
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (channel.equals(CHAN[0])) {
                            EntityPlayer player = LevelUp.proxy.getPlayer();
                            if (player != null) {
                                handlePacket(payload, channel, player);
                            }
                        } else {
                            handleConfig(payload);
                        }
                    } finally {
                        payload.release();
                    }
                }
            });
        }
    }

    private void handlePacket(FMLProxyPacket packet, EntityPlayer player) {
        this.handlePacket(packet.payload(), packet.channel(), player);
    }

    private void handlePacket(ByteBuf buf, String channel, EntityPlayer player) {
        if (buf == null || !buf.isReadable() || player == null) {
            return;
        }
        byte button = buf.readByte();
        int[] data = null;
        int sum = 0;
        if (channel.equals(CHAN[0]) || button == -1) {
            data = new int[ClassBonus.skillNames.length];
            for (int i = 0; i < data.length; ++i) {
                data[i] = buf.readInt();
                sum += data[i];
            }
        }
        PlayerExtendedProperties properties = PlayerExtendedProperties.from(player);
        if (channel.equals(CHAN[2])) {
            if (properties.hasClass() && data != null && button == -1 && sum == 0 && data[data.length - 1] != 0 && -data[data.length - 1] <= properties.getSkillFromIndex("XP")) {
                for (int index = 0; index < data.length; ++index) {
                    if (data[index] > 0 && ClassBonus.isSkillRestricted(PlayerExtendedProperties.getPlayerClass(player), index)) {
                        return;
                    }
                }
                for (int index = 0; index < data.length; ++index) {
                    if (data[index] == 0) continue;
                    properties.addToSkill(ClassBonus.skillNames[index], data[index]);
                }
                FMLEventHandler.INSTANCE.loadPlayer(player);
            }
        } else if (channel.equals(CHAN[0]) && data != null) {
            properties.setPlayerClass(button);
            properties.setPlayerData(data);
        }
    }

    public static FMLProxyPacket getPacket(Side side, int channel, byte id, int ... dat) {
        ByteBuf buf = Unpooled.buffer();
        buf.writeByte((int)id);
        if ((id < 0 || channel == 0) && dat != null) {
            for (int da : dat) {
                buf.writeInt(da);
            }
        }
        FMLProxyPacket pkt = new FMLProxyPacket(buf, CHAN[channel]);
        pkt.setTarget(side);
        return pkt;
    }

    public static FMLProxyPacket getConfigPacket(Property ... dat) {
        ByteBuf buf = Unpooled.buffer();
        for (int i = 0; i < dat.length; ++i) {
            if (i == 2) {
                buf.writeDouble(dat[i].getDouble());
                continue;
            }
            if (i < 4) {
                buf.writeInt(dat[i].getInt());
                continue;
            }
            buf.writeBoolean(dat[i].getBoolean());
        }
        LevelUpTuning.writeTo(buf);
        FMLProxyPacket pkt = new FMLProxyPacket(buf, CHAN[3]);
        pkt.setTarget(Side.CLIENT);
        return pkt;
    }

    private void handleConfig(ByteBuf buf) {
        Property[] properties = LevelUp.instance.getServerProperties();
        for (int i = 0; i < properties.length; ++i) {
            if (i == 2) {
                properties[i].set(buf.readDouble());
                continue;
            }
            if (i < 4) {
                properties[i].set(buf.readInt());
                continue;
            }
            properties[i].set(buf.readBoolean());
        }
        LevelUp.instance.useServerProperties();
        LevelUpTuning.readFrom(buf);
    }
}
