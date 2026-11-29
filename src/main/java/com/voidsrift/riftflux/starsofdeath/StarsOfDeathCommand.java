package com.voidsrift.riftflux.starsofdeath;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentTranslation;

/**
 * {@code /riftflux deathstars <test|clear>} (alias root {@code /rf}). {@code test} remembers a death at the sender's
 * position (operators only); {@code clear} forgets the sender's own deaths.
 */
public final class StarsOfDeathCommand {
    public static final String USAGE = "commands.riftflux.deathstars.usage";
    private static final String[] COMPLETIONS = {"test", "clear"};

    private StarsOfDeathCommand() {
    }

    public static boolean isSubCommand(String value) {
        return "deathstars".equalsIgnoreCase(value) || "starsofdeath".equalsIgnoreCase(value);
    }

    public static List complete(String[] args, int offset) {
        if (args.length == offset + 1) {
            return CommandBase.getListOfStringsMatchingLastWord(args, COMPLETIONS);
        }
        return null;
    }

    public static void process(ICommandSender sender, String[] args) {
        if (args == null || args.length != 1) {
            throw new WrongUsageException(USAGE);
        }
        if (!StarsOfDeathConfig.enableModule) {
            sender.addChatMessage(new ChatComponentTranslation("text.riftflux.starsofdeath.disabled"));
            return;
        }
        if (!(sender instanceof EntityPlayerMP)) {
            sender.addChatMessage(new ChatComponentTranslation("text.riftflux.starsofdeath.players_only"));
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) sender;
        String action = args[0];
        if ("test".equalsIgnoreCase(action)) {
            if (!sender.canCommandSenderUseCommand(2, "riftflux")) {
                throw new CommandException("commands.generic.permission");
            }
            if (!StarsOfDeathConfig.showsInDimension(player.worldObj.provider.dimensionId)) {
                sender.addChatMessage(new ChatComponentTranslation("text.riftflux.starsofdeath.dimension_disabled"));
                return;
            }
            StarsOfDeath.recordDeath(player, StarsOfDeath.starAtPlayer(player));
            sender.addChatMessage(new ChatComponentTranslation("text.riftflux.starsofdeath.test"));
        } else if ("clear".equalsIgnoreCase(action)) {
            sender.addChatMessage(new ChatComponentTranslation(StarsOfDeath.clear(player)
                    ? "text.riftflux.starsofdeath.cleared"
                    : "text.riftflux.starsofdeath.empty"));
        } else {
            throw new WrongUsageException(USAGE);
        }
    }
}
