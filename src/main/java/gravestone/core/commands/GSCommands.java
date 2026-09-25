package gravestone.core.commands;

import cpw.mods.fml.common.event.FMLServerStartingEvent;
import com.voidsrift.riftflux.command.RiftFluxCommandHelp;
import net.minecraft.command.CommandHandler;
import net.minecraft.server.MinecraftServer;

public class GSCommands {
   private static GSCommands instance;

   private GSCommands(FMLServerStartingEvent event) {
      instance = this;
      this.initCommands(event.getServer());
   }

   public static GSCommands getInstance(FMLServerStartingEvent event) {
      return instance == null ? new GSCommands(event) : instance;
   }

   private void initCommands(MinecraftServer server) {
      CommandHandler commandManager = (CommandHandler)server.getCommandManager();
      CommandStructuresGenerator structures = new CommandStructuresGenerator();
      commandManager.registerCommand(structures);
      RiftFluxCommandHelp.register(structures, "Gravestone");
      CommandCustomGraveItems graveItems = new CommandCustomGraveItems();
      commandManager.registerCommand(graveItems);
      RiftFluxCommandHelp.register(graveItems, "Gravestone");
   }
}
