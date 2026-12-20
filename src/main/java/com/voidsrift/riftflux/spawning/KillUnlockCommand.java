package com.voidsrift.riftflux.spawning;

import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;

/**
 * {@code /riftflux killunlocks [list [player]]} shows a player's spawn tier kill counts (alias root {@code /rf}).
 * In shared mode (KillUnlockShared) every action reads and changes the one server-wide record. Operators can also {@code set <player> <mob> <count>}, {@code grant|revoke <player> <mob>} (to the highest required
 * count, or to 0) and {@code reset <player>}.
 */
public final class KillUnlockCommand {
    public static final String USAGE = "commands.riftflux.killunlocks.usage";
    private static final String[] ACTIONS = {"list", "set", "grant", "revoke", "reset"};

    private KillUnlockCommand() {
    }

    public static boolean isSubCommand(String value) {
        return "killunlocks".equalsIgnoreCase(value) || "killunlock".equalsIgnoreCase(value);
    }

    public static List complete(String[] args, int offset) {
        int index = args.length - offset;
        if (index == 1) {
            return CommandBase.getListOfStringsMatchingLastWord(args, ACTIONS);
        }
        if (index == 2) {
            return CommandBase.getListOfStringsMatchingLastWord(args, MinecraftServer.getServer().getAllUsernames());
        }
        String action = args[offset];
        if (index == 3 && ("set".equalsIgnoreCase(action) || "grant".equalsIgnoreCase(action)
                || "revoke".equalsIgnoreCase(action))) {
            List<String> names = KillUnlockSpawns.allKillNames();
            return CommandBase.getListOfStringsMatchingLastWord(args, names.toArray(new String[names.size()]));
        }
        return null;
    }

    public static void process(ICommandSender sender, String[] args) {
        if (!KillUnlockSpawns.isActive()) {
            sender.addChatMessage(new ChatComponentTranslation("text.riftflux.killunlocks.disabled"));
            return;
        }
        String action = args.length == 0 ? "list" : args[0];
        if ("list".equalsIgnoreCase(action)) {
            if (args.length > 2) {
                throw new WrongUsageException(USAGE);
            }
            if (args.length == 2) {
                requireOperator(sender);
            }
            EntityPlayerMP player = args.length == 2
                    ? CommandBase.getPlayer(sender, args[1])
                    : CommandBase.getCommandSenderAsPlayer(sender);
            if (KillUnlockSpawns.isShared()) {
                sender.addChatMessage(new ChatComponentTranslation("text.riftflux.killunlocks.shared"));
            }
            StringBuilder kills = new StringBuilder();
            for (int mob = 0, n = KillUnlockSpawns.mobCount(); mob < n; mob++) {
                int count = KillUnlockSpawns.killsOf(player, mob);
                if (count > 0) {
                    if (kills.length() > 0) {
                        kills.append(", ");
                    }
                    kills.append(KillUnlockSpawns.mobName(mob)).append(' ')
                            .append(count).append('/').append(KillUnlockSpawns.mobCap(mob));
                }
            }
            if (kills.length() == 0) {
                sender.addChatMessage(new ChatComponentTranslation("text.riftflux.killunlocks.none", player.getCommandSenderName()));
            } else {
                sender.addChatMessage(new ChatComponentTranslation("text.riftflux.killunlocks.list",
                        player.getCommandSenderName(), kills.toString()));
            }
            return;
        }
        requireOperator(sender);
        if ("reset".equalsIgnoreCase(action)) {
            if (args.length != 2) {
                throw new WrongUsageException(USAGE);
            }
            EntityPlayerMP player = CommandBase.getPlayer(sender, args[1]);
            KillUnlockSpawns.reset(player);
            sender.addChatMessage(new ChatComponentTranslation("text.riftflux.killunlocks.reset", player.getCommandSenderName()));
            return;
        }
        boolean set = "set".equalsIgnoreCase(action);
        boolean grant = "grant".equalsIgnoreCase(action);
        if (!set && !grant && !"revoke".equalsIgnoreCase(action) || args.length != (set ? 4 : 3)) {
            throw new WrongUsageException(USAGE);
        }
        EntityPlayerMP player = CommandBase.getPlayer(sender, args[1]);
        int mob = KillUnlockSpawns.resolveKillMob(args[2]);
        if (mob < 0) {
            sender.addChatMessage(new ChatComponentTranslation("text.riftflux.killunlocks.unknown", args[2]));
            return;
        }
        int cap = KillUnlockSpawns.mobCap(mob);
        int kills = set ? CommandBase.parseIntBounded(sender, args[3], 0, cap) : grant ? cap : 0;
        KillUnlockSpawns.setKills(player, mob, kills);
        sender.addChatMessage(new ChatComponentTranslation("text.riftflux.killunlocks.set",
                player.getCommandSenderName(), KillUnlockSpawns.mobName(mob), kills, cap));
    }

    private static void requireOperator(ICommandSender sender) {
        if (!sender.canCommandSenderUseCommand(2, "riftflux")) {
            throw new CommandException("commands.generic.permission");
        }
    }
}
