package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;

public final class MsgFishingCatch implements IMessage {
    private static final int MAX_CAUGHT_STACKS = 64;
    private static final int MAX_CAUGHT_ENTITIES = 64;
    private ItemStack[] caughtStacks = new ItemStack[0];
    /** Registered entity names; the client translates them for the catch message. */
    private String[] entityNames = new String[0];
    private int[] entityCounts = new int[0];

    public MsgFishingCatch() {
    }

    public MsgFishingCatch(ItemStack caughtStack) {
        this(caughtStack == null ? null : new ItemStack[]{caughtStack}, null, null);
    }

    public MsgFishingCatch(ItemStack[] caughtStacks) {
        this(caughtStacks, null, null);
    }

    public MsgFishingCatch(ItemStack[] caughtStacks, String[] entityNames, int[] entityCounts) {
        int count = caughtStacks == null ? 0 : Math.min(MAX_CAUGHT_STACKS, caughtStacks.length);
        this.caughtStacks = new ItemStack[count];
        for (int index = 0; index < count; index++) {
            this.caughtStacks[index] = caughtStacks[index] == null ? null : caughtStacks[index].copy();
        }
        int entities = entityNames == null || entityCounts == null
                ? 0
                : Math.min(MAX_CAUGHT_ENTITIES, Math.min(entityNames.length, entityCounts.length));
        this.entityNames = new String[entities];
        this.entityCounts = new int[entities];
        for (int index = 0; index < entities; index++) {
            this.entityNames[index] = entityNames[index] == null ? "" : entityNames[index];
            this.entityCounts[index] = entityCounts[index];
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        int count = Math.min(MAX_CAUGHT_STACKS, buf.readUnsignedByte());
        this.caughtStacks = new ItemStack[count];
        for (int index = 0; index < count; index++) {
            this.caughtStacks[index] = ByteBufUtils.readItemStack(buf);
        }
        int entities = Math.min(MAX_CAUGHT_ENTITIES, buf.readUnsignedByte());
        this.entityNames = new String[entities];
        this.entityCounts = new int[entities];
        for (int index = 0; index < entities; index++) {
            this.entityNames[index] = ByteBufUtils.readUTF8String(buf);
            this.entityCounts[index] = buf.readUnsignedByte();
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        int count = this.caughtStacks == null ? 0 : Math.min(MAX_CAUGHT_STACKS, this.caughtStacks.length);
        buf.writeByte(count);
        for (int index = 0; index < count; index++) {
            ByteBufUtils.writeItemStack(buf, this.caughtStacks[index]);
        }
        int entities = Math.min(MAX_CAUGHT_ENTITIES, this.entityNames.length);
        buf.writeByte(entities);
        for (int index = 0; index < entities; index++) {
            ByteBufUtils.writeUTF8String(buf, this.entityNames[index]);
            buf.writeByte(Math.max(0, Math.min(255, this.entityCounts[index])));
        }
    }

    public static final class Handler implements IMessageHandler<MsgFishingCatch, IMessage> {
        @Override
        public IMessage onMessage(final MsgFishingCatch message, MessageContext context) {
            if (message == null || riftflux.proxy == null) {
                return null;
            }
            Minecraft.getMinecraft().func_152344_a(new Runnable() {
                @Override
                public void run() {
                    if (riftflux.proxy != null) {
                        riftflux.proxy.showFishingCatch(
                                message.caughtStacks, message.entityNames, message.entityCounts);
                    }
                }
            });
            return null;
        }
    }
}
