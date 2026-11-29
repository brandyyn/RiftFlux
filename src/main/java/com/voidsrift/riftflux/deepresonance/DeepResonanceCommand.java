package com.voidsrift.riftflux.deepresonance;

import com.voidsrift.riftflux.deepresonance.radiation.RadiationManager;
import com.voidsrift.riftflux.deepresonance.radiation.RadiationSource;
import com.voidsrift.riftflux.deepresonance.tile.TileCrystal;
import java.util.List;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

/**
 * {@code /riftflux deepresonance <info|crystal [kind] [colour]|listradiation|cleanradiation>} (alias root {@code /rf}).
 * Kinds as in the original: 0 random, 1 average, 2 best random, 3 maximum, 4 maximum but impure, 5 overcharged.
 */
public final class DeepResonanceCommand {
    public static final String USAGE = "commands.riftflux.deepresonance.usage";
    private static final String[] COMPLETIONS = {"info", "crystal", "listradiation", "cleanradiation"};

    private DeepResonanceCommand() {
    }

    public static boolean isSubCommand(String value) {
        return "deepresonance".equalsIgnoreCase(value);
    }

    @SuppressWarnings("rawtypes")
    public static List complete(String[] args, int offset) {
        if (args.length == offset + 1) {
            return CommandBase.getListOfStringsMatchingLastWord(args, COMPLETIONS);
        }
        if (args.length == offset + 3 && "crystal".equalsIgnoreCase(args[offset])) {
            return CommandBase.getListOfStringsMatchingLastWord(args, DeepResonanceConfig.COLOR_NAMES);
        }
        return null;
    }

    public static void process(ICommandSender sender, String[] args) {
        if (args == null || args.length < 1) {
            throw new WrongUsageException(USAGE);
        }
        if (!DeepResonanceContent.isEnabled()) {
            sender.addChatMessage(new ChatComponentTranslation("riftflux.deepresonance.command.disabled"));
            return;
        }
        String action = args[0];
        if ("info".equalsIgnoreCase(action)) {
            info(sender);
            return;
        }
        if (!sender.canCommandSenderUseCommand(2, "riftflux")) {
            throw new CommandException("commands.generic.permission");
        }
        World world = sender.getEntityWorld();
        if ("crystal".equalsIgnoreCase(action)) {
            if (!(sender instanceof EntityPlayer)) {
                sender.addChatMessage(new ChatComponentTranslation("riftflux.deepresonance.command.players_only"));
                return;
            }
            int kind = args.length > 1 ? CommandBase.parseIntBounded(sender, args[1], 0, 5) : 0;
            int color = args.length > 2 ? DRColor.byName(args[2]) : DRColor.NATURAL;
            if (color < 0) {
                throw new WrongUsageException(USAGE);
            }
            EntityPlayer player = (EntityPlayer) sender;
            int x = (int) Math.floor(player.posX), y = (int) Math.floor(player.posY), z = (int) Math.floor(player.posZ);
            TileCrystal.spawnRandom(world, world.rand, x, y, z, color, 1, kind == 5);
            TileCrystal crystal = TileCrystal.at(world, x, y, z);
            if (crystal != null && kind > 0 && kind < 5) {
                if (kind >= 3) {
                    crystal.setStats(100.0F, 100.0F, 100.0F, kind == 4 ? 1.0F : 100.0F);
                } else {
                    float f = kind == 1 ? 0.5F : 1.0F;
                    crystal.setStats(f * 3.0F + 0.01F, f * 60.0F + 0.2F, f * 3.0F + 0.1F, f * 10.0F + 5.0F);
                }
            }
        } else if ("listradiation".equalsIgnoreCase(action)) {
            int count = 0;
            for (RadiationSource source : RadiationManager.get(world).all()) {
                sender.addChatMessage(new ChatComponentTranslation("riftflux.deepresonance.command.radiation_source",
                        source.x, source.y, source.z, (int) source.getRadius(), (int) source.getStrength()));
                count++;
            }
            if (count == 0) {
                sender.addChatMessage(new ChatComponentTranslation("riftflux.deepresonance.radiation.none"));
            }
        } else if ("cleanradiation".equalsIgnoreCase(action)) {
            sender.addChatMessage(new ChatComponentTranslation("riftflux.deepresonance.command.radiation_cleared",
                    RadiationManager.get(world).clear()));
        } else {
            throw new WrongUsageException(USAGE);
        }
    }

    /** Total power, RF/t and lifetime of the held crystal. */
    private static void info(ICommandSender sender) {
        ItemStack held = sender instanceof EntityPlayer ? ((EntityPlayer) sender).getHeldItem() : null;
        if (held == null || held.getItem() != Item.getItemFromBlock(DeepResonanceContent.crystal) || held.getTagCompound() == null) {
            sender.addChatMessage(new ChatComponentTranslation("riftflux.deepresonance.command.hold_crystal"));
            return;
        }
        float strength = held.getTagCompound().getFloat("strength");
        float efficiency = held.getTagCompound().getFloat("efficiency");
        float purity = held.getTagCompound().getFloat("purity");
        float total = TileCrystal.getTotalPower(strength, purity);
        int rfPerTick = TileCrystal.getRfPerTick(efficiency, purity);
        int seconds = (int) (total / rfPerTick / 20);
        sender.addChatMessage(new ChatComponentTranslation("riftflux.deepresonance.command.info", (long) total, rfPerTick, seconds, seconds / 60));
    }
}
