package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class MsgSyncCelestialFogEvents implements IMessage {
    private boolean dayMist;
    private boolean nightMist;
    private int mistHeight;
    private long eventSeed;
    private int dimensionId;
    private boolean dayFog;
    private boolean nightFog;
    private boolean weatherFog;
    private byte sunEventOverride;
    private byte moonEventOverride;
    private String sunEventTextureOverride;
    private String moonEventTextureOverride;

    public MsgSyncCelestialFogEvents() {
    }

    public MsgSyncCelestialFogEvents(int dimensionId, boolean dayFog, boolean nightFog, boolean weatherFog, boolean dayMist, boolean nightMist, int mistHeight, long eventSeed, byte sunEventOverride, byte moonEventOverride, String sunEventTextureOverride, String moonEventTextureOverride) {
        this.dayMist = dayMist;
        this.nightMist = nightMist;
        this.mistHeight = mistHeight;
            this.eventSeed = eventSeed;
        this.dimensionId = dimensionId;
        this.dayFog = dayFog;
        this.nightFog = nightFog;
        this.weatherFog = weatherFog;
        this.sunEventOverride = sunEventOverride;
        this.moonEventOverride = moonEventOverride;
        this.sunEventTextureOverride = sunEventTextureOverride;
        this.moonEventTextureOverride = moonEventTextureOverride;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.dimensionId = buf.readInt();
        this.dayFog = buf.readBoolean();
        this.nightFog = buf.readBoolean();
        this.weatherFog = buf.readBoolean();
        this.dayMist = buf.readBoolean();
        this.nightMist = buf.readBoolean();
        this.mistHeight = buf.readInt();
        this.eventSeed = buf.readLong();
        this.sunEventOverride = buf.readByte();
        this.moonEventOverride = buf.readByte();
        this.sunEventTextureOverride = emptyToNull(ByteBufUtils.readUTF8String(buf));
        this.moonEventTextureOverride = emptyToNull(ByteBufUtils.readUTF8String(buf));
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.dimensionId);
        buf.writeBoolean(this.dayFog);
        buf.writeBoolean(this.nightFog);
        buf.writeBoolean(this.weatherFog);
        buf.writeBoolean(this.dayMist);
        buf.writeBoolean(this.nightMist);
        buf.writeInt(this.mistHeight);
        buf.writeLong(this.eventSeed);
        buf.writeByte(this.sunEventOverride);
        buf.writeByte(this.moonEventOverride);
        ByteBufUtils.writeUTF8String(buf, this.sunEventTextureOverride == null ? "" : this.sunEventTextureOverride);
        ByteBufUtils.writeUTF8String(buf, this.moonEventTextureOverride == null ? "" : this.moonEventTextureOverride);
    }

    public static class Handler implements IMessageHandler<MsgSyncCelestialFogEvents, IMessage> {
        @Override
        public IMessage onMessage(MsgSyncCelestialFogEvents message, MessageContext ctx) {
            final int dimensionId = message.dimensionId;
            final boolean dayFog = message.dayFog;
            final boolean nightFog = message.nightFog;
            final boolean weatherFog = message.weatherFog;
            final boolean dayMist = message.dayMist;
            final boolean nightMist = message.nightMist;
            final int mistHeight = message.mistHeight;
            final long eventSeed = message.eventSeed;
            final byte sunEventOverride = message.sunEventOverride;
            final byte moonEventOverride = message.moonEventOverride;
            final String sunEventTextureOverride = message.sunEventTextureOverride;
            final String moonEventTextureOverride = message.moonEventTextureOverride;
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (riftflux.proxy != null) {
                        riftflux.proxy.applyCelestialFogEventSync(
                                dimensionId, dayFog, nightFog, weatherFog,
                                dayMist, nightMist, mistHeight, eventSeed,
                                sunEventOverride, moonEventOverride,
                                sunEventTextureOverride, moonEventTextureOverride
                        );
                    }
                }
            });
            return null;
        }
    }

    private static String emptyToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }
}
