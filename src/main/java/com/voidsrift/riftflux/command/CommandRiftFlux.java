package com.voidsrift.riftflux.command;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.chatbubbles.ChatBubbleColorManager;
import com.voidsrift.riftflux.net.MsgSetChatBubblesConfig;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.mist.CelestialSpawnEvents;
import com.voidsrift.riftflux.morecreeps.command.MoreCreepsCommand;
import com.voidsrift.riftflux.server.CelestialFogEventServerEvents;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;
import net.nmccoy.legendgear.entity.EntityFallingStar;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CommandRiftFlux extends CommandBase {
    private enum Mode {
        ROOT,
        CHAT_BUBBLE,
        CHAT_BUBBLE_TEXT,
        CHAT_BUBBLE_SIZE
    }

    /** A command target; celestial texture identities are distinct events. */
    private static final class EventTarget {
        private final CelestialFogEventServerEvents.ManualEvent event;
        private final String texture;

        private EventTarget(CelestialFogEventServerEvents.ManualEvent event, String texture) {
            this.event = event;
            this.texture = texture;
        }

        private boolean hasTexture() {
            return texture != null;
        }
    }

    private static final String[] ROOT_COMPLETIONS = new String[]{
            "chatbubble",
            "chatbubblestext",
            "cbt",
            "chatbubblesize",
            "chatbubbles",
            "chatbubbleconfig",
            "chatbubblephoto",
            "cbp",
            "event",
            "fallingstar",
            "summonfallingstar",
            "mocreeps",
            "cardinal",
            "deathstars",
            "deepresonance",
            "campfire",
            "killunlocks",
            "spawns",
            "help"
    };
    private static final String ROOT_USAGE = "commands.riftflux.usage";
    private static final String[] CHAT_BUBBLE_DIRECT_COMPLETIONS = new String[]{
            "gold",
            "auto",
            "red",
            "green",
            "blue",
            "yellow",
            "orange",
            "black",
            "purple",
            "white",
            "cyan",
            "magenta",
            "gray",
            "light_gray",
            "color",
            "textcolor",
            "randomtextcolor",
            "size",
            "enabled",
            "showown",
            "background",
            "photomode",
            "gap",
            "blackbar",
            "blackbaropacity",
            "lifetime",
            "linelength",
            "config"
    };
    private static final String[] COLOR_COMPLETIONS = new String[]{
            "gold",
            "auto",
            "red",
            "green",
            "blue",
            "yellow",
            "orange",
            "black",
            "purple",
            "white",
            "cyan",
            "magenta",
            "gray",
            "light_gray"
    };
    private static final String[] SIZE_COMPLETIONS = new String[]{
            "0.75",
            "1.0",
            "1.25",
            "1.5",
            "2.0"
    };
    private static final String[] BOOLEAN_COMPLETIONS = new String[]{
            "true",
            "false"
    };
    private static final String[] GAP_COMPLETIONS = new String[]{
            "0",
            "1",
            "2"
    };
    private static final String[] OPACITY_COMPLETIONS = new String[]{
            "0.25",
            "0.5",
            "0.75",
            "1.0"
    };
    private static final String[] LIFETIME_COMPLETIONS = new String[]{
            "6",
            "12",
            "20"
    };
    private static final String[] LINE_LENGTH_COMPLETIONS = new String[]{
            "20",
            "30",
            "45"
    };
    private static final String[] CONFIG_SETTING_COMPLETIONS = new String[]{
            "enabled",
            "showown",
            "background",
            "photomode",
            "color",
            "textcolor",
            "randomtextcolor",
            "size",
            "gap",
            "blackbar",
            "blackbaropacity",
            "lifetime",
            "linelength"
    };
    private static final String[] EVENT_COMPLETIONS = new String[]{
            "fog",
            "day_fog",
            "night_fog",
            "weather_fog",
            "mist",
            "day_mist",
            "night_mist",
            "sun",
            "moon",
            "starshower",
            "clear"
    };
    private static final String[] EVENT_STATE_COMPLETIONS = new String[]{
            "toggle",
            "on",
            "off",
            "clear"
    };
    private static final String EVENT_USAGE = "commands.riftflux.event.usage";

    private final String commandName;
    private final Mode mode;
    private final List aliases;

    public CommandRiftFlux() {
        this("riftflux", Mode.ROOT, "rf");
    }

    private CommandRiftFlux(String commandName, Mode mode, String... aliases) {
        this.commandName = commandName;
        this.mode = mode;
        this.aliases = Arrays.asList(aliases);
    }

    public static CommandRiftFlux chatBubbleCommand() {
        return new CommandRiftFlux("chatbubble", Mode.CHAT_BUBBLE, "cb");
    }

    public static CommandRiftFlux chatBubbleSizeCommand() {
        return new CommandRiftFlux("chatbubblesize", Mode.CHAT_BUBBLE_SIZE, "cbs");
    }

    public static CommandRiftFlux chatBubbleTextCommand() {
        return new CommandRiftFlux("chatbubblestext", Mode.CHAT_BUBBLE_TEXT, "cbt");
    }

    @Override
    public String getCommandName() {
        return commandName;
    }

    @Override
    public List getCommandAliases() {
        return aliases;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        if (mode == Mode.CHAT_BUBBLE) {
            return net.minecraft.util.StatCollector.translateToLocal("commands.riftflux.chat_bubble.usage");
        }
        if (mode == Mode.CHAT_BUBBLE_TEXT) {
            return net.minecraft.util.StatCollector.translateToLocal("commands.riftflux.chat_bubble_text.usage");
        }
        if (mode == Mode.CHAT_BUBBLE_SIZE) {
            return net.minecraft.util.StatCollector.translateToLocalFormatted("commands.riftflux.chat_bubble_size.usage", ModConfig.CHAT_BUBBLES_TEXT_SCALE_MIN, ModConfig.CHAT_BUBBLES_TEXT_SCALE_MAX);
        }
        return ROOT_USAGE;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (mode == Mode.CHAT_BUBBLE) {
            processChatBubbleCommand(sender, args, getCommandUsage(sender));
        } else if (mode == Mode.CHAT_BUBBLE_TEXT) {
            processChatBubbleTextCommand(sender, args, getCommandUsage(sender));
        } else if (mode == Mode.CHAT_BUBBLE_SIZE) {
            processChatBubbleSizeCommand(sender, args, getCommandUsage(sender));
        } else {
            processRootCommand(sender, args);
        }
    }

    @Override
    public List addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args == null) {
            return null;
        }
        if (mode == Mode.CHAT_BUBBLE) {
            return completeChatBubble(args, 0);
        }
        if (mode == Mode.CHAT_BUBBLE_TEXT) {
            return completeChatBubbleText(args, 0);
        }
        if (mode == Mode.CHAT_BUBBLE_SIZE) {
            return completeChatBubbleSize(args, 0);
        }
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, ROOT_COMPLETIONS);
        }
        String subCommand = args[0];
        if (isChatBubbleSubCommand(subCommand)) {
            return completeChatBubble(args, 1);
        }
        if (isChatBubbleTextSubCommand(subCommand)) {
            return completeChatBubbleText(args, 1);
        }
        if (isChatBubbleSizeSubCommand(subCommand)) {
            return completeChatBubbleSize(args, 1);
        }
        if (isChatBubbleConfigSubCommand(subCommand)) {
            return completeChatBubbleConfig(args, 1);
        }
        if (isChatBubblePhotoSubCommand(subCommand)) {
            return completeChatBubblePhoto(args, 1);
        }
        if (isEventSubCommand(subCommand)) {
            return completeEvent(args, 1);
        }
        if (MoreCreepsCommand.isSubCommand(subCommand)) {
            return MoreCreepsCommand.complete(args, 1);
        }
        if (com.voidsrift.riftflux.starsofdeath.StarsOfDeathCommand.isSubCommand(subCommand)) {
            return com.voidsrift.riftflux.starsofdeath.StarsOfDeathCommand.complete(args, 1);
        }
        if (com.voidsrift.riftflux.spawning.KillUnlockCommand.isSubCommand(subCommand)) {
            return com.voidsrift.riftflux.spawning.KillUnlockCommand.complete(args, 1);
        }
        if (com.voidsrift.riftflux.spawning.SpawnRulesCommand.isSubCommand(subCommand)) {
            return com.voidsrift.riftflux.spawning.SpawnRulesCommand.complete(args, 1);
        }
        if (com.voidsrift.riftflux.campfire.CampfiresContent.isEnabled()
                && com.voidsrift.riftflux.campfire.util.CommandCampfireBackport.isSubCommand(subCommand)) {
            return com.voidsrift.riftflux.campfire.util.CommandCampfireBackport.complete(sender, args, 1);
        }
        return null;
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    private static void processRootCommand(ICommandSender sender, String[] args) {
        if (args == null || args.length == 0) {
            RiftFluxCommandHelp.send(sender);
            return;
        }

        String subCommand = args[0];
        if ("help".equalsIgnoreCase(subCommand) || "?".equals(subCommand)) {
            RiftFluxCommandHelp.send(sender);
            return;
        }
        String[] remaining = dropFirst(args);
        if (isChatBubbleSubCommand(subCommand)) {
            processChatBubbleCommand(sender, remaining, "commands.riftflux.chatbubble.usage");
        } else if (isChatBubbleTextSubCommand(subCommand)) {
            processChatBubbleTextCommand(sender, remaining, "commands.riftflux.chatbubblestext.usage");
        } else if (isChatBubbleSizeSubCommand(subCommand)) {
            processChatBubbleSizeCommand(sender, remaining, "commands.riftflux.chatbubblesize.usage");
        } else if (isChatBubbleConfigSubCommand(subCommand)) {
            processChatBubbleConfigCommand(sender, remaining, "commands.riftflux.chatbubbles.usage");
        } else if (isChatBubblePhotoSubCommand(subCommand)) {
            processChatBubblePhotoCommand(sender, remaining, "commands.riftflux.chatbubblephoto.usage");
        } else if (isEventSubCommand(subCommand)) {
            processEventCommand(sender, remaining, EVENT_USAGE);
        } else if (isFallingStarSubCommand(subCommand)) {
            processFallingStarCommand(sender, remaining);
        } else if (MoreCreepsCommand.isSubCommand(subCommand)) {
            MoreCreepsCommand.process(sender, remaining);
        } else if (com.voidsrift.riftflux.cardinal.CardinalCommand.isSubCommand(subCommand)) {
            com.voidsrift.riftflux.cardinal.CardinalCommand.process(sender, remaining);
        } else if (com.voidsrift.riftflux.starsofdeath.StarsOfDeathCommand.isSubCommand(subCommand)) {
            com.voidsrift.riftflux.starsofdeath.StarsOfDeathCommand.process(sender, remaining);
        } else if (com.voidsrift.riftflux.spawning.KillUnlockCommand.isSubCommand(subCommand)) {
            com.voidsrift.riftflux.spawning.KillUnlockCommand.process(sender, remaining);
        } else if (com.voidsrift.riftflux.spawning.SpawnRulesCommand.isSubCommand(subCommand)) {
            com.voidsrift.riftflux.spawning.SpawnRulesCommand.process(sender, remaining);
        } else if (com.voidsrift.riftflux.campfire.CampfiresContent.isEnabled()
                && com.voidsrift.riftflux.campfire.util.CommandCampfireBackport.isSubCommand(subCommand)) {
            com.voidsrift.riftflux.campfire.util.CommandCampfireBackport.process(sender, remaining);
        } else {
            throw new WrongUsageException(ROOT_USAGE);
        }
    }

    private static void processFallingStarCommand(ICommandSender sender, String[] args) {
        if (!sender.canCommandSenderUseCommand(2, "riftflux")) {
            throw new CommandException("commands.generic.permission");
        }
        if (args != null && args.length != 0) {
            throw new WrongUsageException("commands.riftflux.fallingstar.usage");
        }
        if (!ModConfig.enableLegendGearModule) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.legendgear_is_disabled_in_the_riftflux_config"));
            return;
        }
        if (!(sender instanceof EntityPlayer)) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.only_players_can_summon_a_falling_star"));
            return;
        }

        EntityPlayer player = (EntityPlayer) sender;
        EntityFallingStar star = new EntityFallingStar(player);
        if (player.worldObj.spawnEntityInWorld(star)) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.summoned_a_legendgear_falling_star"));
        }
    }

    private static void processEventCommand(ICommandSender sender, String[] args, String usage) {
        if (!sender.canCommandSenderUseCommand(2, "riftflux")) {
            throw new CommandException("commands.generic.permission");
        }
        if (args == null || args.length < 1 || args.length > 3 || args[0] == null) {
            throw new WrongUsageException(usage);
        }

        String eventName = args[0].trim();
        if (eventName.isEmpty()) {
            throw new WrongUsageException(usage);
        }
        if ("clear".equalsIgnoreCase(eventName) && args.length == 1) {
            World clearWorld = sender.getEntityWorld();
            if (clearWorld == null || clearWorld.provider == null || clearWorld.isRemote) {
                sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_event_overrides_can_only_be_changed_on"));
                return;
            }
            CelestialFogEventServerEvents.clearEventOverrides(clearWorld);
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_celestial_event_overrides_cleared"));
            return;
        }

        EventTarget target = resolveEvent(eventName);
        int stateIndex = 1;
        if (target != null && !target.hasTexture()
                && (target.event == CelestialFogEventServerEvents.ManualEvent.SUN
                || target.event == CelestialFogEventServerEvents.ManualEvent.MOON)
                && args.length >= 2 && !isEventState(args[1])) {
            target = resolveEvent(eventName + ":" + args[1]);
            stateIndex = 2;
        }
        if (target == null || (args.length > stateIndex + 1)) {
            throw new WrongUsageException(usage);
        }

        boolean toggle = true;
        boolean active = false;
        boolean clear = false;
        if (args.length > stateIndex) {
            String state = args[stateIndex] == null ? "" : args[stateIndex].trim();
            if ("on".equalsIgnoreCase(state) || "true".equalsIgnoreCase(state)) {
                active = true;
                toggle = false;
            } else if ("off".equalsIgnoreCase(state) || "false".equalsIgnoreCase(state)) {
                active = false;
                toggle = false;
            } else if ("clear".equalsIgnoreCase(state)) {
                clear = true;
                toggle = false;
            } else if (!"toggle".equalsIgnoreCase(state)) {
                throw new WrongUsageException(usage);
            }
        }

        World world = sender.getEntityWorld();
        if (world == null || world.provider == null || world.isRemote) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_events_can_only_be_changed_on_the_serve"));
            return;
        }

        if (clear) {
            if (target.hasTexture()) {
                CelestialFogEventServerEvents.clearEventTextureOverride(world, target.event == CelestialFogEventServerEvents.ManualEvent.SUN);
            } else {
                CelestialFogEventServerEvents.clearEventOverride(world, target.event);
            }
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_s_event_override_cleared", eventName));
        } else if (toggle) {
            active = target.hasTexture()
                    ? CelestialFogEventServerEvents.toggleEventTexture(world, target.event == CelestialFogEventServerEvents.ManualEvent.SUN, target.texture)
                    : CelestialFogEventServerEvents.toggleEvent(world, target.event);
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_s_event_s", eventName, (active ? "enabled" : "disabled")));
        } else {
            if (target.hasTexture()) {
                CelestialFogEventServerEvents.setEventTextureOverride(world, target.event == CelestialFogEventServerEvents.ManualEvent.SUN, target.texture, active);
            } else {
                CelestialFogEventServerEvents.setEventOverride(world, target.event, active);
            }
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_s_event_s", eventName, (active ? "enabled" : "disabled")));
        }
    }

    private static void processChatBubbleCommand(ICommandSender sender, String[] args, String usage) {
        if (args == null || args.length < 1 || args[0] == null || args[0].trim().isEmpty()) {
            throw new WrongUsageException(usage);
        }

        String first = args[0].trim();
        if ("config".equalsIgnoreCase(first) || "settings".equalsIgnoreCase(first)) {
            processChatBubbleConfigCommand(sender, dropFirst(args), "commands.riftflux.chatbubble_config.usage");
            return;
        }
        if (args.length == 2 && isColorConfigKey(first)) {
            processChatBubbleColorValue(sender, args[1]);
            return;
        }
        if (args.length == 2 && isTextColorConfigKey(first)) {
            processChatBubbleTextColorValue(sender, args[1]);
            return;
        }
        if (args.length == 2 && isSizeConfigKey(first)) {
            processClientConfigCommand(sender, "size", args[1]);
            return;
        }
        if (args.length == 2 && ModConfig.isChatBubblesConfigKey(first)) {
            processChatBubbleConfigCommand(sender, args, "commands.riftflux.chatbubble_setting.usage");
            return;
        }
        if (args.length == 1 && ModConfig.isChatBubblesConfigKey(first)) {
            throw new WrongUsageException("commands.riftflux.chatbubble_value.usage", first);
        }
        if (args.length == 1) {
            processChatBubbleColorValue(sender, first);
            return;
        }

        throw new WrongUsageException(usage);
    }

    private static void processChatBubbleSizeCommand(ICommandSender sender, String[] args, String usage) {
        if (args == null || args.length < 1 || args[0] == null || args[0].trim().isEmpty()) {
            throw new WrongUsageException(usage, ModConfig.CHAT_BUBBLES_TEXT_SCALE_MIN, ModConfig.CHAT_BUBBLES_TEXT_SCALE_MAX);
        }
        if (args.length == 1) {
            processClientConfigCommand(sender, "size", args[0]);
            return;
        }
        if (args.length == 2 && isSizeConfigKey(args[0])) {
            processClientConfigCommand(sender, "size", args[1]);
            return;
        }
        throw new WrongUsageException(usage, ModConfig.CHAT_BUBBLES_TEXT_SCALE_MIN, ModConfig.CHAT_BUBBLES_TEXT_SCALE_MAX);
    }

    private static void processChatBubbleTextCommand(ICommandSender sender, String[] args, String usage) {
        if (args == null || args.length < 1 || args[0] == null || args[0].trim().isEmpty()) {
            throw new WrongUsageException(usage);
        }
        if (args.length == 1) {
            processChatBubbleTextColorValue(sender, args[0]);
            return;
        }
        if (args.length == 2 && isTextColorConfigKey(args[0])) {
            processChatBubbleTextColorValue(sender, args[1]);
            return;
        }
        throw new WrongUsageException(usage);
    }

    private static void processChatBubbleConfigCommand(ICommandSender sender, String[] args, String usage) {
        if (args == null || args.length != 2 || args[0] == null || args[1] == null) {
            throw new WrongUsageException(usage);
        }

        String setting = args[0].trim();
        String normalized = ModConfig.normalizeChatBubblesConfigKey(setting);
        if (normalized == null) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.unknown_chat_bubble_config_s", setting));
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.use_enabled_showown_background_photomode_color_t"));
            return;
        }
        if ("color".equals(normalized)) {
            processChatBubbleColorValue(sender, args[1]);
        } else if ("textcolor".equals(normalized)) {
            processChatBubbleTextColorValue(sender, args[1]);
        } else {
            processClientConfigCommand(sender, normalized, args[1]);
        }
    }

    private static void processChatBubblePhotoCommand(ICommandSender sender, String[] args, String usage) {
        if (args == null || args.length != 1 || args[0] == null || args[0].trim().isEmpty()) {
            throw new WrongUsageException(usage);
        }
        processClientConfigCommand(sender, "photomode", args[0]);
    }

    private static void processChatBubbleColorValue(ICommandSender sender, String rawValue) {
        EntityPlayer player = requirePlayer(sender, "commands.riftflux.action.bubble_color");
        if (player == null) {
            return;
        }

        String raw = rawValue == null ? "" : rawValue.trim();
        String normalized = raw.toLowerCase(Locale.ROOT);
        if ("auto".equals(normalized) || "default".equals(normalized) || "clear".equals(normalized) || "random".equals(normalized)) {
            ChatBubbleColorManager.clearServerColor(player);
            sendClientConfig(player, "color", "AUTO");
            player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_chat_bubble_color_reset_to_automatic"));
            return;
        }

        Integer color = ModConfig.parseRgbColorOrNull(raw);
        if (color == null) {
            player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.unknown_chat_bubble_color_s", raw));
            player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.use_a_named_color_rrggbb_0xrrggbb_or_auto"));
            return;
        }

        ChatBubbleColorManager.setServerColor(player, color.intValue());
        sendClientConfig(player, "color", raw);
        player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_chat_bubble_color_set_to_s", ModConfig.describeRgbColorInput(raw, color.intValue())));
    }

    private static void processChatBubbleTextColorValue(ICommandSender sender, String rawValue) {
        EntityPlayer player = requirePlayer(sender, "commands.riftflux.action.bubble_text_color");
        if (player == null) {
            return;
        }

        String raw = rawValue == null ? "" : rawValue.trim();
        String normalized = raw.toLowerCase(Locale.ROOT);
        if ("auto".equals(normalized) || "default".equals(normalized) || "clear".equals(normalized) || "random".equals(normalized)) {
            ChatBubbleColorManager.clearServerTextColor(player);
            sendClientConfig(player, "textcolor", "AUTO");
            player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_chat_bubble_text_color_reset_to_automat"));
            return;
        }
        if ("true".equals(normalized) || "on".equals(normalized) || "yes".equals(normalized) || "1".equals(normalized)) {
            raw = "white";
        } else if ("false".equals(normalized) || "off".equals(normalized) || "no".equals(normalized) || "0".equals(normalized)) {
            raw = "black";
        }

        Integer color = ModConfig.parseRgbColorOrNull(raw);
        if (color == null) {
            player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.unknown_chat_bubble_text_color_s", raw));
            player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.use_a_named_color_rrggbb_0xrrggbb_or_auto"));
            return;
        }

        ChatBubbleColorManager.setServerTextColor(player, color.intValue());
        sendClientConfig(player, "textcolor", raw);
        player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_chat_bubble_text_color_set_to_s", ModConfig.describeRgbColorInput(raw, color.intValue())));
    }

    private static void processClientConfigCommand(ICommandSender sender, String setting, String value) {
        EntityPlayer player = requirePlayer(sender, "commands.riftflux.action.bubble_config");
        if (player == null) {
            return;
        }

        String result;
        try {
            result = ModConfig.validateChatBubblesConfigValue(setting, value);
        } catch (IllegalArgumentException e) {
            player.addChatComponentMessage(new ChatComponentText(e.getMessage()));
            return;
        }

        sendClientConfig(player, setting, value);
        player.addChatComponentMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.riftflux_chat_bubbles_s", result));
    }

    private static void sendClientConfig(EntityPlayer player, String setting, String value) {
        if (player instanceof EntityPlayerMP && RFNetwork.CH != null) {
            RFNetwork.CH.sendTo(new MsgSetChatBubblesConfig(setting, value), (EntityPlayerMP) player);
        } else {
            ModConfig.applyChatBubblesConfigValue(setting, value, true);
        }
    }

    private static EntityPlayer requirePlayer(ICommandSender sender, String actionKey) {
        if (!(sender instanceof EntityPlayer)) {
            sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.only_players_can_s", new net.minecraft.util.ChatComponentTranslation(actionKey)));
            return null;
        }
        return (EntityPlayer) sender;
    }

    private static List completeChatBubble(String[] args, int offset) {
        int remaining = args.length - offset;
        if (remaining == 1) {
            return getListOfStringsMatchingLastWord(args, CHAT_BUBBLE_DIRECT_COMPLETIONS);
        }
        if (remaining == 2) {
            String first = args[offset];
            if ("config".equalsIgnoreCase(first) || "settings".equalsIgnoreCase(first)) {
                return getListOfStringsMatchingLastWord(args, CONFIG_SETTING_COMPLETIONS);
            }
            return completeConfigValue(args, first);
        }
        if (remaining == 3 && ("config".equalsIgnoreCase(args[offset]) || "settings".equalsIgnoreCase(args[offset]))) {
            return completeConfigValue(args, args[offset + 1]);
        }
        return null;
    }

    private static List completeChatBubbleSize(String[] args, int offset) {
        int remaining = args.length - offset;
        if (remaining == 1) {
            return getListOfStringsMatchingLastWord(args, SIZE_COMPLETIONS);
        }
        if (remaining == 2 && isSizeConfigKey(args[offset])) {
            return getListOfStringsMatchingLastWord(args, SIZE_COMPLETIONS);
        }
        return null;
    }

    private static List completeChatBubbleText(String[] args, int offset) {
        int remaining = args.length - offset;
        if (remaining == 1) {
            return getListOfStringsMatchingLastWord(args, COLOR_COMPLETIONS);
        }
        if (remaining == 2 && isTextColorConfigKey(args[offset])) {
            return getListOfStringsMatchingLastWord(args, COLOR_COMPLETIONS);
        }
        return null;
    }

    private static List completeChatBubbleConfig(String[] args, int offset) {
        int remaining = args.length - offset;
        if (remaining == 1) {
            return getListOfStringsMatchingLastWord(args, CONFIG_SETTING_COMPLETIONS);
        }
        if (remaining == 2) {
            return completeConfigValue(args, args[offset]);
        }
        return null;
    }

    private static List completeChatBubblePhoto(String[] args, int offset) {
        int remaining = args.length - offset;
        if (remaining == 1) {
            return getListOfStringsMatchingLastWord(args, BOOLEAN_COMPLETIONS);
        }
        return null;
    }

    private static List completeEvent(String[] args, int offset) {
        int remaining = args.length - offset;
        if (remaining == 1) {
            return getListOfStringsMatchingLastWord(args, getEventCompletions());
        }
        EventTarget target = resolveEvent(args[offset]);
        if (remaining == 2 && target != null
                && !target.hasTexture()
                && (target.event == CelestialFogEventServerEvents.ManualEvent.SUN
                || target.event == CelestialFogEventServerEvents.ManualEvent.MOON)) {
            String[] textures = target.event == CelestialFogEventServerEvents.ManualEvent.SUN
                    ? CelestialSpawnEvents.getConfiguredSunEventTextures()
                    : CelestialSpawnEvents.getConfiguredMoonEventTextures();
            String[] names = target.event == CelestialFogEventServerEvents.ManualEvent.SUN
                    ? CelestialSpawnEvents.getConfiguredSunEventNames()
                    : CelestialSpawnEvents.getConfiguredMoonEventNames();
            ArrayList<String> choices = new ArrayList<String>(Arrays.asList(textures));
            choices.addAll(Arrays.asList(names));
            choices.addAll(Arrays.asList(EVENT_STATE_COMPLETIONS));
            return getListOfStringsMatchingLastWord(args, choices.toArray(new String[choices.size()]));
        }
        if (remaining == 2 && target != null) {
            return getListOfStringsMatchingLastWord(args, EVENT_STATE_COMPLETIONS);
        }
        if (remaining == 3 && target != null && target.hasTexture()) {
            return getListOfStringsMatchingLastWord(args, EVENT_STATE_COMPLETIONS);
        }
        if (remaining == 3 && target != null && !target.hasTexture()
                && (target.event == CelestialFogEventServerEvents.ManualEvent.SUN
                || target.event == CelestialFogEventServerEvents.ManualEvent.MOON)) {
            return getListOfStringsMatchingLastWord(args, EVENT_STATE_COMPLETIONS);
        }
        return null;
    }

    private static String[] getEventCompletions() {
        ArrayList<String> completions = new ArrayList<String>(Arrays.asList(EVENT_COMPLETIONS));
        addTextureCompletions(completions, true);
        addTextureCompletions(completions, false);
        return completions.toArray(new String[completions.size()]);
    }

    private static void addTextureCompletions(ArrayList<String> completions, boolean sun) {
        String[] textures = sun
                ? CelestialSpawnEvents.getConfiguredSunEventTextures()
                : CelestialSpawnEvents.getConfiguredMoonEventTextures();
        String prefix = sun ? "sun:" : "moon:";
        for (int i = 0; i < textures.length; i++) {
            if (textures[i] == null || textures[i].trim().isEmpty()) {
                continue;
            }
            completions.add(prefix + textures[i]);
            completions.add((sun ? "sun_event:" : "moon_event:") + textures[i]);
            completions.add((sun ? "sun_" : "moon_") + i);
        }
        String[] names = sun
                ? CelestialSpawnEvents.getConfiguredSunEventNames()
                : CelestialSpawnEvents.getConfiguredMoonEventNames();
        for (String name : names) {
            if (name != null && !name.trim().isEmpty()) {
                completions.add(name);
            }
        }
    }

    private static boolean isEventState(String value) {
        if (value == null) {
            return false;
        }
        String state = value.trim();
        return "on".equalsIgnoreCase(state) || "off".equalsIgnoreCase(state)
                || "true".equalsIgnoreCase(state) || "false".equalsIgnoreCase(state)
                || "toggle".equalsIgnoreCase(state) || "clear".equalsIgnoreCase(state);
    }

    private static EventTarget resolveEvent(String value) {
        if (value == null) {
            return null;
        }
        String raw = value.trim();
        String event = raw.toLowerCase(Locale.ROOT);
        int separator = event.indexOf(':');
        if (separator > 0) {
            String prefix = event.substring(0, separator);
            String texture = raw.substring(separator + 1).trim();
            if ("sun".equals(prefix) || "sun_event".equals(prefix) || "sunevent".equals(prefix)) {
                String canonical = CelestialSpawnEvents.getSunEventTextureForName(texture);
                if (canonical == null) {
                    canonical = CelestialSpawnEvents.canonicalSunEventTexture(texture);
                }
                return canonical == null ? null : new EventTarget(CelestialFogEventServerEvents.ManualEvent.SUN, canonical);
            }
            if ("moon".equals(prefix) || "moon_event".equals(prefix) || "moonevent".equals(prefix)) {
                String canonical = CelestialSpawnEvents.getMoonEventTextureForName(texture);
                if (canonical == null) {
                    canonical = CelestialSpawnEvents.canonicalMoonEventTexture(texture);
                }
                return canonical == null ? null : new EventTarget(CelestialFogEventServerEvents.ManualEvent.MOON, canonical);
            }
        }
        if (event.startsWith("sun_") || event.startsWith("moon_")) {
            boolean sun = event.startsWith("sun_");
            String indexValue = event.substring(sun ? 4 : 5);
            try {
                int index = Integer.parseInt(indexValue);
                String[] textures = sun
                        ? CelestialSpawnEvents.getConfiguredSunEventTextures()
                        : CelestialSpawnEvents.getConfiguredMoonEventTextures();
                if (index >= 0 && index < textures.length && textures[index] != null && !textures[index].trim().isEmpty()) {
                    return new EventTarget(sun
                            ? CelestialFogEventServerEvents.ManualEvent.SUN
                            : CelestialFogEventServerEvents.ManualEvent.MOON, textures[index]);
                }
            } catch (NumberFormatException ignored) {
                // Fall through to ordinary event aliases.
            }
        }
        String sunTexture = CelestialSpawnEvents.getSunEventTextureForName(raw);
        if (sunTexture != null) {
            return new EventTarget(CelestialFogEventServerEvents.ManualEvent.SUN, sunTexture);
        }
        String moonTexture = CelestialSpawnEvents.getMoonEventTextureForName(raw);
        if (moonTexture != null) {
            return new EventTarget(CelestialFogEventServerEvents.ManualEvent.MOON, moonTexture);
        }
        if ("fog".equals(event)) {
            return new EventTarget(CelestialFogEventServerEvents.ManualEvent.FOG, null);
        }
        if ("day_fog".equals(event) || "dayfog".equals(event)) {
            return new EventTarget(CelestialFogEventServerEvents.ManualEvent.DAY_FOG, null);
        }
        if ("night_fog".equals(event) || "nightfog".equals(event)) {
            return new EventTarget(CelestialFogEventServerEvents.ManualEvent.NIGHT_FOG, null);
        }
        if ("weather_fog".equals(event) || "weatherfog".equals(event)) {
            return new EventTarget(CelestialFogEventServerEvents.ManualEvent.WEATHER_FOG, null);
        }
        if ("mist".equals(event)) {
            return new EventTarget(CelestialFogEventServerEvents.ManualEvent.MIST, null);
        }
        if ("day_mist".equals(event) || "daymist".equals(event)) {
            return new EventTarget(CelestialFogEventServerEvents.ManualEvent.DAY_MIST, null);
        }
        if ("night_mist".equals(event) || "nightmist".equals(event)) {
            return new EventTarget(CelestialFogEventServerEvents.ManualEvent.NIGHT_MIST, null);
        }
        if ("sun".equals(event) || "sun_event".equals(event) || "sunevent".equals(event)) {
            return new EventTarget(CelestialFogEventServerEvents.ManualEvent.SUN, null);
        }
        if ("moon".equals(event) || "moon_event".equals(event) || "moonevent".equals(event)) {
            return new EventTarget(CelestialFogEventServerEvents.ManualEvent.MOON, null);
        }
        if ("starshower".equals(event) || "star_shower".equals(event)
                || "fallingstars".equals(event) || "falling_stars".equals(event)) {
            return new EventTarget(CelestialFogEventServerEvents.ManualEvent.STAR_SHOWER, null);
        }
        return null;
    }

    private static List completeConfigValue(String[] args, String setting) {
        String key = ModConfig.normalizeChatBubblesConfigKey(setting);
        if (key == null) {
            return null;
        }
        if ("color".equals(key) || "textcolor".equals(key)) {
            return getListOfStringsMatchingLastWord(args, COLOR_COMPLETIONS);
        }
        if ("size".equals(key)) {
            return getListOfStringsMatchingLastWord(args, SIZE_COMPLETIONS);
        }
        if ("gap".equals(key)) {
            return getListOfStringsMatchingLastWord(args, GAP_COMPLETIONS);
        }
        if ("blackbaropacity".equals(key)) {
            return getListOfStringsMatchingLastWord(args, OPACITY_COMPLETIONS);
        }
        if ("lifetime".equals(key)) {
            return getListOfStringsMatchingLastWord(args, LIFETIME_COMPLETIONS);
        }
        if ("linelength".equals(key)) {
            return getListOfStringsMatchingLastWord(args, LINE_LENGTH_COMPLETIONS);
        }
        return getListOfStringsMatchingLastWord(args, BOOLEAN_COMPLETIONS);
    }

    private static boolean isChatBubbleSubCommand(String value) {
        return "chatbubble".equalsIgnoreCase(value) || "cb".equalsIgnoreCase(value);
    }

    private static boolean isChatBubbleTextSubCommand(String value) {
        return "chatbubblestext".equalsIgnoreCase(value)
                || "chatbubbletext".equalsIgnoreCase(value)
                || "cbt".equalsIgnoreCase(value);
    }

    private static boolean isChatBubbleSizeSubCommand(String value) {
        return "chatbubblesize".equalsIgnoreCase(value) || "cbs".equalsIgnoreCase(value);
    }

    private static boolean isChatBubbleConfigSubCommand(String value) {
        return "chatbubbles".equalsIgnoreCase(value)
                || "chatbubbleconfig".equalsIgnoreCase(value)
                || "chatbubblesconfig".equalsIgnoreCase(value)
                || "config".equalsIgnoreCase(value);
    }

    private static boolean isChatBubblePhotoSubCommand(String value) {
        return "chatbubblephoto".equalsIgnoreCase(value)
                || "cbp".equalsIgnoreCase(value);
    }

    private static boolean isEventSubCommand(String value) {
        return "event".equalsIgnoreCase(value)
                || "events".equalsIgnoreCase(value);
    }

    private static boolean isFallingStarSubCommand(String value) {
        return "fallingstar".equalsIgnoreCase(value)
                || "summonfallingstar".equalsIgnoreCase(value)
                || "summonstar".equalsIgnoreCase(value);
    }

    private static boolean isColorConfigKey(String value) {
        return "color".equals(ModConfig.normalizeChatBubblesConfigKey(value));
    }

    private static boolean isTextColorConfigKey(String value) {
        return "textcolor".equals(ModConfig.normalizeChatBubblesConfigKey(value));
    }

    private static boolean isSizeConfigKey(String value) {
        return "size".equals(ModConfig.normalizeChatBubblesConfigKey(value));
    }

    private static String[] dropFirst(String[] args) {
        if (args == null || args.length <= 1) {
            return new String[0];
        }
        String[] out = new String[args.length - 1];
        System.arraycopy(args, 1, out, 0, out.length);
        return out;
    }
}
