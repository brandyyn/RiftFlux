package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;

/** Server-authoritative rod settings used by the client charge bar and tooltip. */
public final class MsgFishingRodProfile implements IMessage {
    private int itemId;
    private boolean supported;
    private boolean requireJellybeans;
    private int jellybeanCost;
    private float minimumRange;
    private float maximumRange;
    private int chargeTicks;
    private int searchRadius;
    private int shadowCount;
    private String lootPoolId;
    private int maximumHooks;
    private float multiHookChargeThreshold;
    private int multiHookJellybeanCost;
    private float secondaryHookRangeReductionPercent;
    private String hookTexture;

    public MsgFishingRodProfile() {
    }

    public MsgFishingRodProfile(
            int itemId,
            boolean supported,
            boolean requireJellybeans,
            int jellybeanCost,
            float minimumRange,
            float maximumRange,
            int chargeTicks,
            int searchRadius,
            int shadowCount,
            String lootPoolId,
            int maximumHooks,
            float multiHookChargeThreshold,
            int multiHookJellybeanCost,
            float secondaryHookRangeReductionPercent,
            String hookTexture
    ) {
        this.itemId = itemId;
        this.supported = supported;
        this.requireJellybeans = requireJellybeans;
        this.jellybeanCost = jellybeanCost;
        this.minimumRange = minimumRange;
        this.maximumRange = maximumRange;
        this.chargeTicks = chargeTicks;
        this.searchRadius = searchRadius;
        this.shadowCount = shadowCount;
        this.lootPoolId = lootPoolId == null ? "standard" : lootPoolId;
        this.maximumHooks = maximumHooks;
        this.multiHookChargeThreshold = multiHookChargeThreshold;
        this.multiHookJellybeanCost = multiHookJellybeanCost;
        this.secondaryHookRangeReductionPercent = secondaryHookRangeReductionPercent;
        this.hookTexture = hookTexture == null ? "" : hookTexture;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.itemId = buf.readInt();
        this.supported = buf.readBoolean();
        this.requireJellybeans = buf.readBoolean();
        this.jellybeanCost = buf.readInt();
        this.minimumRange = buf.readFloat();
        this.maximumRange = buf.readFloat();
        this.chargeTicks = buf.readInt();
        this.searchRadius = buf.readInt();
        this.shadowCount = buf.readInt();
        this.lootPoolId = ByteBufUtils.readUTF8String(buf);
        this.maximumHooks = buf.readInt();
        this.multiHookChargeThreshold = buf.readFloat();
        this.multiHookJellybeanCost = buf.readInt();
        this.secondaryHookRangeReductionPercent = buf.readFloat();
        this.hookTexture = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.itemId);
        buf.writeBoolean(this.supported);
        buf.writeBoolean(this.requireJellybeans);
        buf.writeInt(this.jellybeanCost);
        buf.writeFloat(this.minimumRange);
        buf.writeFloat(this.maximumRange);
        buf.writeInt(this.chargeTicks);
        buf.writeInt(this.searchRadius);
        buf.writeInt(this.shadowCount);
        ByteBufUtils.writeUTF8String(buf, this.lootPoolId == null ? "standard" : this.lootPoolId);
        buf.writeInt(this.maximumHooks);
        buf.writeFloat(this.multiHookChargeThreshold);
        buf.writeInt(this.multiHookJellybeanCost);
        buf.writeFloat(this.secondaryHookRangeReductionPercent);
        ByteBufUtils.writeUTF8String(buf, this.hookTexture == null ? "" : this.hookTexture);
    }

    public static final class Handler implements IMessageHandler<MsgFishingRodProfile, IMessage> {
        @Override
        public IMessage onMessage(final MsgFishingRodProfile message, MessageContext context) {
            if (message == null || riftflux.proxy == null) {
                return null;
            }
            Minecraft.getMinecraft().func_152344_a(new Runnable() {
                @Override
                public void run() {
                    if (riftflux.proxy != null) {
                        riftflux.proxy.applyFishingRodProfile(
                                message.itemId,
                                message.supported,
                                message.requireJellybeans,
                                message.jellybeanCost,
                                message.minimumRange,
                                message.maximumRange,
                                message.chargeTicks,
                                message.searchRadius,
                                message.shadowCount,
                                message.lootPoolId,
                                message.maximumHooks,
                                message.multiHookChargeThreshold,
                                message.multiHookJellybeanCost,
                                message.secondaryHookRangeReductionPercent,
                                message.hookTexture
                        );
                    }
                }
            });
            return null;
        }
    }
}
