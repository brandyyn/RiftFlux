package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.client.pets.ClientPetRoster;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

public final class MsgPetRosterUpdate implements IMessage {
    private NBTTagCompound entry;

    public MsgPetRosterUpdate() {
    }

    public MsgPetRosterUpdate(PetRosterEntry entry) {
        this.entry = entry == null ? new NBTTagCompound() : entry.writeToNBT(false);
    }

    public MsgPetRosterUpdate(EntityPlayerMP player, PetRosterEntry entry) {
        this.entry = entry == null ? new NBTTagCompound() : entry.writeToNBT(false);
        if (player != null && entry != null) {
            this.entry.setLong(
                    "TeleportCooldownUntil",
                    PetRosterService.getTeleportCooldownUntil(player.worldObj, entry)
            );
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entry = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeTag(buf, this.entry == null ? new NBTTagCompound() : this.entry);
    }

    public static final class Handler implements IMessageHandler<MsgPetRosterUpdate, IMessage> {
        @Override
        public IMessage onMessage(MsgPetRosterUpdate message, MessageContext context) {
            final NBTTagCompound entry = message.entry == null
                    ? new NBTTagCompound()
                    : (NBTTagCompound) message.entry.copy();
            Minecraft.getMinecraft().func_152344_a(new Runnable() {
                @Override
                public void run() {
                    ClientPetRoster.applyEntry(entry);
                }
            });
            return null;
        }
    }
}
