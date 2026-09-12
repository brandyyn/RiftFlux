package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.fishing.FishingSpot;
import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;

public final class MsgFishingState implements IMessage {
    private static final int MAX_SPOTS = 64;
    private int ownerEntityId;
    private boolean active;
    private long seed;
    private int searchRadius;
    private int activeHookCount;
    private boolean attachedHook;
    private String hookTexture;
    private FishingSpot[] spots;

    public MsgFishingState() {
    }

    public MsgFishingState(
            int ownerEntityId,
            boolean active,
            long seed,
            int searchRadius,
            int activeHookCount,
            boolean attachedHook,
            String hookTexture,
            FishingSpot[] spots
    ) {
        this.ownerEntityId = ownerEntityId;
        this.active = active;
        this.seed = seed;
        this.searchRadius = searchRadius;
        this.activeHookCount = activeHookCount;
        this.attachedHook = attachedHook;
        this.hookTexture = hookTexture == null ? "" : hookTexture;
        this.spots = spots == null ? new FishingSpot[0] : spots;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.ownerEntityId = buf.readInt();
        this.active = buf.readBoolean();
        this.seed = buf.readLong();
        this.searchRadius = buf.readInt();
        this.activeHookCount = Math.max(0, Math.min(16, buf.readUnsignedByte()));
        this.attachedHook = buf.readBoolean();
        this.hookTexture = ByteBufUtils.readUTF8String(buf);
        int count = Math.max(0, Math.min(MAX_SPOTS, buf.readUnsignedByte()));
        this.spots = new FishingSpot[count];
        for (int index = 0; index < count; index++) {
            this.spots[index] = new FishingSpot(
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readInt(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readFloat(),
                    buf.readLong(),
                    buf.readLong(),
                    buf.readLong(),
                    buf.readBoolean()
            );
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.ownerEntityId);
        buf.writeBoolean(this.active);
        buf.writeLong(this.seed);
        buf.writeInt(this.searchRadius);
        buf.writeByte(Math.max(0, Math.min(16, this.activeHookCount)));
        buf.writeBoolean(this.attachedHook);
        ByteBufUtils.writeUTF8String(buf, this.hookTexture == null ? "" : this.hookTexture);
        int count = this.spots == null ? 0 : Math.min(MAX_SPOTS, this.spots.length);
        buf.writeByte(count);
        for (int index = 0; index < count; index++) {
            FishingSpot spot = this.spots[index];
            buf.writeInt(spot.id);
            buf.writeInt(spot.blockX);
            buf.writeInt(spot.blockY);
            buf.writeInt(spot.blockZ);
            buf.writeInt(spot.targetBlockX);
            buf.writeInt(spot.targetBlockY);
            buf.writeInt(spot.targetBlockZ);
            buf.writeDouble(spot.startX);
            buf.writeDouble(spot.startZ);
            buf.writeDouble(spot.targetX);
            buf.writeDouble(spot.targetZ);
            buf.writeFloat(spot.movementSpeed);
            buf.writeLong(spot.movementStartTick);
            buf.writeLong(spot.movementEndTick);
            buf.writeLong(spot.pauseUntilTick);
            buf.writeBoolean(spot.moving);
        }
    }

    public static final class Handler implements IMessageHandler<MsgFishingState, IMessage> {
        @Override
        public IMessage onMessage(final MsgFishingState message, MessageContext context) {
            if (message == null || riftflux.proxy == null) {
                return null;
            }
            // SimpleNetworkWrapper decodes client packets on Netty.  State is
            // read by the render and client-tick threads, so apply it on the
            // Minecraft client thread instead of mutating the session map from
            // the channel thread.
            Minecraft.getMinecraft().func_152344_a(new Runnable() {
                @Override
                public void run() {
                    if (riftflux.proxy != null) {
                        riftflux.proxy.applyFishingStateSync(
                                message.ownerEntityId,
                                message.active,
                                message.seed,
                                message.searchRadius,
                                message.activeHookCount,
                                message.attachedHook,
                                message.hookTexture,
                                message.spots
                        );
                    }
                }
            });
            return null;
        }
    }
}
