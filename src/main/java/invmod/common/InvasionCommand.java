package invmod.common;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;

public class InvasionCommand extends CommandBase {
	
	public void processCommand(ICommandSender sender, String[] args) {
		String username = sender.getCommandSenderName();
		if ((args.length > 0) && (args.length <= 7)) {
			if (args[0].equalsIgnoreCase("help")) {
				sendCommandHelp(sender);
			} else if (args[0].equalsIgnoreCase("begin") || args[0].equalsIgnoreCase("start")) {
				if (args.length == 2) {
					int startWave = Integer.parseInt(args[1]);
					if (mod_Invasion.getFocusNexus() != null) {
						if(startWave > 0) {
							mod_Invasion.getFocusNexus().debugStartInvasion(startWave);
						} else {
							sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.there_are_no_waves_before_the_first_wave").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
						}
					}
				}
			} else if (args[0].equalsIgnoreCase("end") || args[0].equalsIgnoreCase("stop")) {
				if (mod_Invasion.getActiveNexus() != null) {
					mod_Invasion.getActiveNexus().emergencyStop();
					mod_Invasion.broadcastTranslationToAll(EnumChatFormatting.RED, "text.riftflux.invasion.ended_by", username);
				} else {
					sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.there_is_no_invasion_to_end").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
				}
			} else if (args[0].equalsIgnoreCase("wave") || args[0].equalsIgnoreCase("skip")) {
				if (args.length != 2) {
					sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.usage_invasion_wave_number").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
				} else if (mod_Invasion.getActiveNexus() == null) {
					sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.there_is_no_active_invasion").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
				} else {
					try {
						int wave = Integer.parseInt(args[1]);
						if (wave < 1) {
							sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.wave_number_must_be_at_least_1").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
						} else if (mod_Invasion.getActiveNexus().skipToWave(wave)) {
							sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.skipped_the_invasion_to_wave_s_s", EnumChatFormatting.DARK_GREEN, wave).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GREEN)));
						} else {
							sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.the_invasion_is_not_currently_spawning_waves").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
						}
					} catch (NumberFormatException e) {
						sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.wave_number_must_be_a_whole_number").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
					}
				}
			} else if (args[0].equalsIgnoreCase("range")) {
				if (args.length == 2) {
					int radius = Integer.parseInt(args[1]);
					if (mod_Invasion.getFocusNexus() != null) {
						if ((radius >= 32) && (radius <= 128)) {
							if (mod_Invasion.getFocusNexus().setSpawnRadius(radius)) {
								sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.set_nexus_range_to_s_s", EnumChatFormatting.DARK_GREEN, radius).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GREEN)));
							} else {
								sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.can_t_change_range_while_nexus_is_active").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
							}
						} else {
							sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.range_must_be_between_32_and_128").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
						}
					} else {
						sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.right_click_the_nexus_first_to_set_target_for_co").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GOLD)));
					}
				}
			} else if (args[0].equalsIgnoreCase("spawnertest")) {
				int startWave = 1;
				int endWave = 11;

				if (args.length >= 4)
					return;
				if (args.length >= 3)
					endWave = Integer.parseInt(args[2]);
				if (args.length >= 2) {
					startWave = Integer.parseInt(args[1]);
				}
				Tester tester = new Tester();
				tester.doWaveSpawnerTest(startWave, endWave);
			} else if (args[0].equalsIgnoreCase("pointcontainertest")) {
				Tester tester = new Tester();
				tester.doSpawnPointSelectionTest();
			} else if (args[0].equalsIgnoreCase("wavebuildertest")) {
				float difficulty = 1.0F;
				float tierLevel = 1.0F;
				int lengthSeconds = 160;

				if (args.length >= 5)
					return;
				if (args.length >= 4)
					lengthSeconds = Integer.parseInt(args[3]);
				if (args.length >= 3)
					tierLevel = Float.parseFloat(args[2]);
				if (args.length >= 2) {
					difficulty = Float.parseFloat(args[1]);
				}
				Tester tester = new Tester();
				tester.doWaveBuilderTest(difficulty, tierLevel, lengthSeconds);
			} else if (args[0].equalsIgnoreCase("nexusstatus")) {
				if (mod_Invasion.getFocusNexus() != null)
					mod_Invasion.getFocusNexus().debugStatus();
			} else if (args[0].equalsIgnoreCase("bolt")) {
				if (mod_Invasion.getFocusNexus() != null) {
					int x = mod_Invasion.getFocusNexus().getXCoord();
					int y = mod_Invasion.getFocusNexus().getYCoord();
					int z = mod_Invasion.getFocusNexus().getZCoord();
					int time = 40;
					if (args.length >= 6)
						return;
					if (args.length >= 5)
						time = Integer.parseInt(args[4]);
					if (args.length >= 4)
						z += Integer.parseInt(args[3]);
					if (args.length >= 3)
						y += Integer.parseInt(args[2]);
					if (args.length >= 2) {
						x += Integer.parseInt(args[1]);
					}
					mod_Invasion.getFocusNexus().createBolt(x, y, z, time);
				}
			} else if (args[0].equalsIgnoreCase("status")) {
				sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.nexus_status_s_s", EnumChatFormatting.DARK_GREEN, mod_Invasion.getFocusNexus().isActive()).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GREEN)));
			}else{
				sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.command_not_recognized_use_invasion_help_for_a_l").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED)));
			}
				
		} else {
			sendCommandHelp(sender);
		}
	}

	public String getCommandName() {
		return "invasion";
	}

	public String getCommandUsage(ICommandSender icommandsender) {
		return "";
	}
	
	public static void sendCommandHelp(ICommandSender sender) {
		sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.showing_invasion_help_page_1_of_1").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.DARK_GREEN)));
		sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.invasion_begin_x_s_start_a_wave", EnumChatFormatting.GRAY).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GREEN)));
		sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.invasion_end_s_end_the_current_invasion", EnumChatFormatting.GRAY).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GREEN)));
		sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.invasion_wave_x_s_skip_the_active_invasion_to_a", EnumChatFormatting.GRAY).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GREEN)));
		sender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.invasion_range_x_s_set_the_spawn_range", EnumChatFormatting.GRAY).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.GREEN)));
	}
	
}
