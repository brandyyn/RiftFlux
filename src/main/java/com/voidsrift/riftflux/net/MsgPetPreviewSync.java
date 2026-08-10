package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.client.pets.ClientPetRoster;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;

public final class MsgPetPreviewSync implements IMessage {
    private UUID petUuid;
    private NBTTagCompound snapshot;

    public MsgPetPreviewSync() {
    }

    public MsgPetPreviewSync(UUID petUuid, NBTTagCompound snapshot) {
        this.petUuid = petUuid;
        this.snapshot = snapshot;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.petUuid = new UUID(buf.readLong(), buf.readLong());
        this.snapshot = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(this.petUuid == null ? 0L : this.petUuid.getMostSignificantBits());
        buf.writeLong(this.petUuid == null ? 0L : this.petUuid.getLeastSignificantBits());
        ByteBufUtils.writeTag(buf, this.snapshot == null ? new NBTTagCompound() : this.snapshot);
    }

    public static final class Handler implements IMessageHandler<MsgPetPreviewSync, IMessage> {
        @Override
        public IMessage onMessage(MsgPetPreviewSync message, MessageContext context) {
            final UUID petUuid = message.petUuid;
            final NBTTagCompound snapshot = message.snapshot == null
                    ? new NBTTagCompound()
                    : (NBTTagCompound) message.snapshot.copy();
            Minecraft.getMinecraft().func_152344_a(new Runnable() {
                @Override
                public void run() {
                    ClientPetRoster.applyPreview(petUuid, snapshot);
                }
            });
            return null;
        }
    }
}
