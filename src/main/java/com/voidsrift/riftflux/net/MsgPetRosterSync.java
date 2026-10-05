package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.pets.ClientPetRoster;
import com.voidsrift.riftflux.pets.PetRosterData;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterOrdering;
import com.voidsrift.riftflux.pets.PetRosterService;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.Collections;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public final class MsgPetRosterSync implements IMessage {
    private NBTTagCompound payload;

    public MsgPetRosterSync() {
    }

    private MsgPetRosterSync(NBTTagCompound payload) {
        this.payload = payload;
    }

    public static MsgPetRosterSync forPlayer(EntityPlayerMP player) {
        NBTTagCompound payload = new NBTTagCompound();
        payload.setBoolean("RequiresOcarina", ModConfig.petTeleportRequiresLinkedOcarina);
        payload.setBoolean("AllowRenaming", ModConfig.allowPetRosterRenaming);
        NBTTagList list = new NBTTagList();
        PetRosterData data = PetRosterData.get(player.worldObj);
        List<PetRosterEntry> entries = data == null
                ? new ArrayList<PetRosterEntry>()
                : data.getForOwner(player.getUniqueID());
        Iterator<PetRosterEntry> iterator = entries.iterator();
        while (iterator.hasNext()) {
            if (!PetRosterService.isVisibleInRoster(iterator.next())) {
                iterator.remove();
            }
        }
        Collections.sort(entries, PetRosterOrdering.INSTANCE);
        for (PetRosterEntry entry : entries) {
            // Positions of loaded pets are read when the roster is sent, not polled.
            PetRosterService.refreshLoadedLocation(entry);
            NBTTagCompound entryTag = entry.writeToNBT(false);
            entryTag.setLong(
                    "TeleportCooldownUntil",
                    PetRosterService.getTeleportCooldownUntil(player.worldObj, entry)
            );
            list.appendTag(entryTag);
        }
        payload.setTag("Pets", list);
        return new MsgPetRosterSync(payload);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.payload = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeTag(buf, this.payload == null ? new NBTTagCompound() : this.payload);
    }

    public static final class Handler implements IMessageHandler<MsgPetRosterSync, IMessage> {
        @Override
        public IMessage onMessage(MsgPetRosterSync message, MessageContext context) {
            final NBTTagCompound payload = message.payload == null
                    ? new NBTTagCompound()
                    : (NBTTagCompound) message.payload.copy();
            Minecraft.getMinecraft().func_152344_a(new Runnable() {
                @Override
                public void run() {
                    ClientPetRoster.apply(payload);
                }
            });
            return null;
        }
    }
}
