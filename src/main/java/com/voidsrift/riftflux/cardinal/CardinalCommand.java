package com.voidsrift.riftflux.cardinal;

import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

/** {@code /riftflux cardinal} (alias root {@code /rf}): reports the Overworld's sector layout and the sender's sector. */
public final class CardinalCommand {
    public static final String USAGE = "commands.riftflux.cardinal.usage";
    private static final String[] COMPASS_16 = {
            "N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"
    };

    private CardinalCommand() {
    }

    public static boolean isSubCommand(String value) {
        return "cardinal".equalsIgnoreCase(value) || "cardinalbiomes".equalsIgnoreCase(value);
    }

    public static void process(ICommandSender sender, String[] args) {
        if (args != null && args.length != 0) {
            throw new WrongUsageException(USAGE);
        }
        if (!CardinalBiomesConfig.enableModule) {
            sender.addChatMessage(new ChatComponentTranslation("text.riftflux.cardinal.disabled"));
            return;
        }
        World overworld = MinecraftServer.getServer().worldServerForDimension(0);
        CardinalBiomeLayout layout = CardinalBiomes.activeLayout();
        if (layout == null) {
            sender.addChatMessage(new ChatComponentTranslation("text.riftflux.cardinal.inactive",
                    overworld.getWorldInfo().getTerrainType().getWorldTypeName()));
            return;
        }

        IChatComponent list = new ChatComponentTranslation("text.riftflux.cardinal.layout");
        for (int sector = 0; sector < layout.sectorCount(); sector++) {
            list.appendSibling(new ChatComponentText(sector == 0 ? " " : ", "));
            list.appendSibling(new ChatComponentText(direction(sector, layout.sectorCount()) + ": "));
            list.appendSibling(groupName(layout, sector));
        }
        sender.addChatMessage(list);

        if (sender.getEntityWorld() == overworld) {
            ChunkCoordinates position = sender.getPlayerCoordinates();
            int sector = layout.sectorAt(position.posX, position.posZ);
            if (sector < 0) {
                sender.addChatMessage(new ChatComponentTranslation("text.riftflux.cardinal.here_center"));
            } else {
                sender.addChatMessage(new ChatComponentTranslation("text.riftflux.cardinal.here",
                        direction(sector, layout.sectorCount()), groupName(layout, sector)));
            }
        }
    }

    /** Group names come from the user's config, so they are shown as written. */
    private static IChatComponent groupName(CardinalBiomeLayout layout, int sector) {
        int group = layout.sectorGroup(sector);
        return group < 0 ? new ChatComponentTranslation("text.riftflux.cardinal.random")
                : new ChatComponentText(layout.groupName(group));
    }

    /** Compass abbreviation for 4, 8 and 16 sectors; the centre bearing in degrees otherwise. */
    public static String direction(int sector, int sectorCount) {
        if (16 % sectorCount == 0) {
            return COMPASS_16[sector * (16 / sectorCount)];
        }
        return Math.round(sector * 360.0D / sectorCount) + "°";
    }
}
