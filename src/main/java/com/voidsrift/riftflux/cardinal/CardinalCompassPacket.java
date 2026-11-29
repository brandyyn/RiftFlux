package com.voidsrift.riftflux.cardinal;

import com.voidsrift.riftflux.net.ClientPacketScheduler;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Server to client: the Overworld's sector layout and biome lists, opening the Cardinal Compass screen. */
public final class CardinalCompassPacket implements IMessage {
    /** Player sector value when the player stands inside the unrestricted centre. */
    public static final int SECTOR_CENTRE = -1;
    /** Player sector value when the player is not in the Overworld. */
    public static final int SECTOR_ELSEWHERE = -2;
    private static final int MAX_SECTORS = 64;
    /** Biome ids fit in 256 slots, so no list can be longer. */
    private static final int MAX_LIST = 256;

    public int playerSector;
    public String[] groupNames;
    /** Owning group per sector, -1 for random lanes. */
    public int[] sectorGroups;
    public String[][] groupBiomes;
    public String[] laneOnlyBiomes;
    public String[] seaBiomes;

    public CardinalCompassPacket() {
    }

    CardinalCompassPacket(CardinalBiomeLayout layout, int playerSector) {
        this.playerSector = playerSector;
        groupNames = new String[layout.groupCount()];
        groupBiomes = new String[layout.groupCount()][];
        for (int group = 0; group < groupNames.length; group++) {
            groupNames[group] = layout.groupName(group);
            groupBiomes[group] = layout.groupBiomes(group);
        }
        sectorGroups = new int[layout.sectorCount()];
        for (int sector = 0; sector < sectorGroups.length; sector++) {
            sectorGroups[sector] = layout.sectorGroup(sector);
        }
        laneOnlyBiomes = layout.laneOnlyBiomes();
        seaBiomes = layout.seaBiomes();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(playerSector);
        writeList(buf, groupNames);
        buf.writeByte(sectorGroups.length);
        for (int group : sectorGroups) {
            buf.writeByte(group);
        }
        for (String[] biomes : groupBiomes) {
            writeList(buf, biomes);
        }
        writeList(buf, laneOnlyBiomes);
        writeList(buf, seaBiomes);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        playerSector = buf.readByte();
        groupNames = readList(buf, MAX_SECTORS);
        int sectorCount = buf.readUnsignedByte();
        if (sectorCount == 0 || sectorCount > MAX_SECTORS) {
            throw new IllegalArgumentException("Invalid cardinal sector count " + sectorCount);
        }
        if (playerSector < SECTOR_ELSEWHERE || playerSector >= sectorCount) {
            throw new IllegalArgumentException("Invalid cardinal player sector " + playerSector);
        }
        sectorGroups = new int[sectorCount];
        for (int sector = 0; sector < sectorCount; sector++) {
            int group = buf.readByte();
            if (group < -1 || group >= groupNames.length) {
                throw new IllegalArgumentException("Invalid cardinal sector group " + group);
            }
            sectorGroups[sector] = group;
        }
        groupBiomes = new String[groupNames.length][];
        for (int group = 0; group < groupBiomes.length; group++) {
            groupBiomes[group] = readList(buf, MAX_LIST);
        }
        laneOnlyBiomes = readList(buf, MAX_LIST);
        seaBiomes = readList(buf, MAX_LIST);
    }

    private static void writeList(ByteBuf buf, String[] values) {
        buf.writeShort(values.length);
        for (String value : values) {
            ByteBufUtils.writeUTF8String(buf, value == null ? "" : value);
        }
    }

    private static String[] readList(ByteBuf buf, int limit) {
        int count = buf.readUnsignedShort();
        if (count > limit) {
            throw new IllegalArgumentException("Cardinal compass list too long: " + count);
        }
        String[] values = new String[count];
        for (int i = 0; i < count; i++) {
            values[i] = ByteBufUtils.readUTF8String(buf);
        }
        return values;
    }

    public static final class Handler implements IMessageHandler<CardinalCompassPacket, IMessage> {
        @Override
        public IMessage onMessage(final CardinalCompassPacket message, MessageContext context) {
            ClientPacketScheduler.enqueue(new Runnable() {
                @Override
                public void run() {
                    com.voidsrift.riftflux.cardinal.client.CardinalCompassClient.open(message);
                }
            });
            return null;
        }
    }
}
