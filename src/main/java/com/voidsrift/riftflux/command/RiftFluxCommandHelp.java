package com.voidsrift.riftflux.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.command.ICommand;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

/** Commands owned by RiftFlux and its integrated modules. */
public final class RiftFluxCommandHelp {
    private static final List<Entry> COMMANDS = new ArrayList<Entry>();

    private RiftFluxCommandHelp() {
    }

    /** Reset the index when a new server instance begins. */
    public static synchronized void clear() {
        COMMANDS.clear();
    }

    /** Register one canonical command for the RiftFlux-only help page. */
    public static synchronized void register(ICommand command, String module) {
        if (command == null || command.getCommandName() == null
                || command.getCommandName().trim().isEmpty()) {
            return;
        }
        String name = command.getCommandName();
        for (Entry entry : COMMANDS) {
            if (entry.command.getCommandName().equalsIgnoreCase(name)) {
                return;
            }
        }
        COMMANDS.add(new Entry(command, module == null ? "RiftFlux" : module));
    }

    /** Send the current RiftFlux/module command index to a command sender. */
    public static void send(ICommandSender sender) {
        if (sender == null) {
            return;
        }

        List<Entry> entries;
        synchronized (RiftFluxCommandHelp.class) {
            entries = new ArrayList<Entry>(COMMANDS);
        }
        for (int index = entries.size() - 1; index >= 0; index--) {
            if (!entries.get(index).command.canCommandSenderUseCommand(sender)) {
                entries.remove(index);
            }
        }
        Collections.sort(entries, new Comparator<Entry>() {
            @Override
            public int compare(Entry first, Entry second) {
                return first.command.getCommandName().compareToIgnoreCase(
                        second.command.getCommandName());
            }
        });

        sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_commands")
                .setChatStyle(new net.minecraft.util.ChatStyle().setColor(EnumChatFormatting.DARK_GREEN)));
        for (Entry entry : entries) {
            String usage = net.minecraft.util.StatCollector.translateToLocal(entry.command.getCommandUsage(sender));
            if (usage == null || usage.trim().isEmpty()) {
                usage = "/" + entry.command.getCommandName();
            }
            StringBuilder line = new StringBuilder(usage);
            List aliases = entry.command.getCommandAliases();
            if (aliases != null && !aliases.isEmpty()) {
                line.append(" (alias");
                for (Object alias : aliases) {
                    if (alias != null && !alias.toString().trim().isEmpty()) {
                        line.append(" /").append(alias.toString());
                    }
                }
                line.append(")");
            }
            line.append(" [").append(entry.module).append(']');
            sender.addChatMessage(new ChatComponentText(line.toString()));
        }
        if (entries.isEmpty()) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.no_riftflux_module_commands_are_enabled"));
        }
    }

    private static final class Entry {
        private final ICommand command;
        private final String module;

        private Entry(ICommand command, String module) {
            this.command = command;
            this.module = module;
        }
    }
}
