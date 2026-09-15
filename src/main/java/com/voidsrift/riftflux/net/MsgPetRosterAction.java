package com.voidsrift.riftflux.net;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.pets.ItemPetOcarina;
import com.voidsrift.riftflux.pets.PetBehaviorMode;
import com.voidsrift.riftflux.pets.PetRosterData;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.pets.PetRosterService;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;

public final class MsgPetRosterAction implements IMessage {
    public static final int SUMMON = 0;
    public static final int SEND_HOME = 1;
    public static final int SET_MODE = 2;
    public static final int SET_RADIUS = 3;
    public static final int RENAME = 4;
    public static final int SET_PINNED = 5;
    public static final int SET_NAME_COLOR = 6;
    private UUID petUuid;
    private int action;
    private int value;
    private String text = "";

    public MsgPetRosterAction() {
    }

    public MsgPetRosterAction(UUID petUuid, int action, int value) {
        this.petUuid = petUuid;
        this.action = action;
        this.value = value;
    }

    public MsgPetRosterAction(UUID petUuid, int action, String text) {
        this.petUuid = petUuid;
        this.action = action;
        this.text = text == null ? "" : text;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.petUuid = new UUID(buf.readLong(), buf.readLong());
        this.action = buf.readUnsignedByte();
        this.value = buf.readInt();
        this.text = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(this.petUuid == null ? 0L : this.petUuid.getMostSignificantBits());
        buf.writeLong(this.petUuid == null ? 0L : this.petUuid.getLeastSignificantBits());
        buf.writeByte(this.action);
        buf.writeInt(this.value);
        ByteBufUtils.writeUTF8String(buf, this.text == null ? "" : this.text);
    }

    public static final class Handler implements IMessageHandler<MsgPetRosterAction, IMessage> {
        @Override
        public IMessage onMessage(MsgPetRosterAction message, MessageContext context) {
            if (message == null || context == null || context.getServerHandler() == null) {
                return null;
            }
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            final UUID petUuid = message.petUuid;
            final int action = message.action;
            final int value = message.value;
            final String text = message.text;
            if (player == null) {
                return null;
            }
            ServerPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    apply(player, petUuid, action, value, text);
                }
            });
            return null;
        }

        private void apply(EntityPlayerMP player, UUID petUuid, int action, int value, String text) {
            PetRosterData data = player == null ? null : PetRosterData.get(player.worldObj);
            PetRosterEntry entry = data == null ? null : data.get(petUuid);
            if (entry == null || !PetRosterService.owns(player, entry)) {
                return;
            }
            if ((action == SUMMON || action == SEND_HOME)
                    && ModConfig.petTeleportRequiresLinkedOcarina
                    && !ItemPetOcarina.playerHasTeleportItemFor(player, entry)) {
                player.addChatMessage(new ChatComponentText(
                        "You need " + entry.name + "'s linked "
                                + (PetRosterService.isAppa(entry) ? "Appa Whistle" : "ocarina") + " on you."
                ));
                return;
            }
            PetRosterService.TeleportResult teleportResult = null;
            switch (action) {
                case SUMMON:
                    teleportResult = PetRosterService.summon(player, entry);
                    if (teleportResult == PetRosterService.TeleportResult.SUCCESS) {
                        ItemPetOcarina.playTeleportSound(player);
                    }
                    break;
                case SEND_HOME:
                    teleportResult = PetRosterService.sendHome(player, entry);
                    if (teleportResult == PetRosterService.TeleportResult.SUCCESS) {
                        ItemPetOcarina.playTeleportSound(player);
                    }
                    break;
                case SET_MODE:
                    PetRosterService.setMode(player, entry, PetBehaviorMode.fromOrdinal(value));
                    break;
                case SET_RADIUS:
                    PetRosterService.setWanderRadius(player, entry, value);
                    break;
                case RENAME:
                    PetRosterService.rename(player, entry, text);
                    break;
                case SET_PINNED:
                    PetRosterService.setPinned(player, entry, value != 0);
                    break;
                case SET_NAME_COLOR:
                    PetRosterService.setNameColor(player, entry, value);
                    break;
                default:
                    return;
            }
            if (teleportResult == PetRosterService.TeleportResult.COOLDOWN) {
                player.addChatMessage(new ChatComponentText(
                        "Teleport cooldown active for "
                                + PetRosterService.getTeleportCooldownRemainingSeconds(player, entry) + "s."
                ));
            }
            if (teleportResult != null) {
                // A shared cooldown changes every pet row, so refresh all metadata.
                if (RFNetwork.CH != null) {
                    RFNetwork.CH.sendTo(MsgPetRosterSync.forPlayer(player), player);
                }
            } else if (RFNetwork.CH != null) {
                RFNetwork.CH.sendTo(new MsgPetRosterUpdate(player, entry), player);
            }
        }
    }
}
