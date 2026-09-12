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
    private ItemStack[] caughtStacks = new ItemStack[0];

    public MsgFishingCatch() {
    }

    public MsgFishingCatch(ItemStack caughtStack) {
        this(caughtStack == null ? null : new ItemStack[]{caughtStack});
    }

    public MsgFishingCatch(ItemStack[] caughtStacks) {
        int count = caughtStacks == null ? 0 : Math.min(MAX_CAUGHT_STACKS, caughtStacks.length);
        this.caughtStacks = new ItemStack[count];
        for (int index = 0; index < count; index++) {
            this.caughtStacks[index] = caughtStacks[index] == null ? null : caughtStacks[index].copy();
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        int count = Math.min(MAX_CAUGHT_STACKS, buf.readUnsignedByte());
        this.caughtStacks = new ItemStack[count];
        for (int index = 0; index < count; index++) {
            this.caughtStacks[index] = ByteBufUtils.readItemStack(buf);
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        int count = this.caughtStacks == null ? 0 : Math.min(MAX_CAUGHT_STACKS, this.caughtStacks.length);
        buf.writeByte(count);
        for (int index = 0; index < count; index++) {
            ByteBufUtils.writeItemStack(buf, this.caughtStacks[index]);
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
                        riftflux.proxy.showFishingCatch(message.caughtStacks);
                    }
                }
            });
            return null;
        }
    }
}
