package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.compat.hats.HatsPetGuiCompat;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;

/** Client-side mob-hat update for a pet. */
public final class MsgPetHatSync implements IMessage {
    private int entityId;
    private int dimension;
    private String hatName;
    private int colourR;
    private int colourG;
    private int colourB;
    private int alpha;

    public MsgPetHatSync() {
    }

    public MsgPetHatSync(int entityId, int dimension, String hatName, int colourR, int colourG, int colourB, int alpha) {
        this.entityId = entityId;
        this.dimension = dimension;
        this.hatName = hatName;
        this.colourR = colourR;
        this.colourG = colourG;
        this.colourB = colourB;
        this.alpha = alpha;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.dimension = buf.readInt();
        this.hatName = ByteBufUtils.readUTF8String(buf);
        this.colourR = buf.readInt();
        this.colourG = buf.readInt();
        this.colourB = buf.readInt();
        this.alpha = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeInt(this.dimension);
        ByteBufUtils.writeUTF8String(buf, this.hatName == null ? "" : this.hatName);
        buf.writeInt(this.colourR);
        buf.writeInt(this.colourG);
        buf.writeInt(this.colourB);
        buf.writeInt(this.alpha);
    }

    public static final class Handler implements IMessageHandler<MsgPetHatSync, IMessage> {
        @Override
        public IMessage onMessage(final MsgPetHatSync message, MessageContext context) {
            if (message == null) {
                return null;
            }
            Minecraft.getMinecraft().func_152344_a(new Runnable() {
                @Override
                public void run() {
                    if (Minecraft.getMinecraft().theWorld == null
                            || Minecraft.getMinecraft().theWorld.provider.dimensionId != message.dimension) {
                        return;
                    }
                    if (!com.voidsrift.riftflux.util.ModPresence.isLoaded("Hats")) {
                        return;
                    }
                    HatsPetGuiCompat.applyClientSync(
                            message.entityId,
                            message.hatName,
                            message.colourR,
                            message.colourG,
                            message.colourB,
                            message.alpha
                    );
                }
            });
            return null;
        }
    }
}
