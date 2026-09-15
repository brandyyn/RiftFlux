package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.riftflux;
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

    public MsgSyncCelestialFogEvents() {
    }

    public MsgSyncCelestialFogEvents(int dimensionId, boolean dayFog, boolean nightFog, boolean weatherFog, boolean dayMist, boolean nightMist, int mistHeight, long eventSeed) {
        this.dayMist = dayMist;
        this.nightMist = nightMist;
        this.mistHeight = mistHeight;
            this.eventSeed = eventSeed;
        this.dimensionId = dimensionId;
        this.dayFog = dayFog;
        this.nightFog = nightFog;
        this.weatherFog = weatherFog;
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
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    if (riftflux.proxy != null) {
                        riftflux.proxy.applyCelestialFogEventSync(
                                dimensionId, dayFog, nightFog, weatherFog,
                                dayMist, nightMist, mistHeight, eventSeed
                        );
                    }
                }
            });
            return null;
        }
    }
}
