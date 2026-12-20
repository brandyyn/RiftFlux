package com.voidsrift.riftflux.spawning;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.util.ChatComponentTranslation;

/**
 * {@code /riftflux spawns reload} (alias root {@code /rf}): operator-only. Re-reads the mob spawn Whitelist, Blacklist,
 * WhitelistOnlyBiomes and spawn tier options from the config file and rebuilds the rules without a restart.
 */
public final class SpawnRulesCommand {
    public static final String USAGE = "commands.riftflux.spawns.usage";
    private static final String[] ACTIONS = {"reload"};

    private SpawnRulesCommand() {
    }

    public static boolean isSubCommand(String value) {
        return "spawns".equalsIgnoreCase(value);
    }

    public static List complete(String[] args, int offset) {
        return args.length - offset == 1 ? CommandBase.getListOfStringsMatchingLastWord(args, ACTIONS) : null;
    }

    public static void process(ICommandSender sender, String[] args) {
        if (args.length != 1 || !"reload".equalsIgnoreCase(args[0])) {
            throw new WrongUsageException(USAGE);
        }
        if (!sender.canCommandSenderUseCommand(2, "riftflux")) {
            throw new CommandException("commands.generic.permission");
        }
        long start = System.nanoTime();
        ModConfig.config.load();
        ModConfig.loadMobSpawnRules(ModConfig.config);
        if (ModConfig.config.hasChanged()) {
            ModConfig.config.save();
        }
        int unrestored = ConfiguredMobSpawns.reload();
        // Mob cap types come partly from the spawn lists a reload just changed.
        SpawnTypeMobCapHandler.prewarm();
        long millis = (System.nanoTime() - start) / 1000000L;
        FMLLog.info("[RiftFlux] Mob spawn rules reloaded by %s in %d ms.", sender.getCommandSenderName(), millis);
        sender.addChatMessage(new ChatComponentTranslation("text.riftflux.spawns.reloaded", millis));
        if (unrestored > 0) {
            sender.addChatMessage(new ChatComponentTranslation("text.riftflux.spawns.unrestored", unrestored));
        }
    }
}
