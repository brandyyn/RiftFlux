package gravestone.core.commands;

import gravestone.core.logger.GSLogger;
import gravestone.tileentity.TileEntityGSGraveStone;
import java.util.ArrayList;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ChatComponentText;

public class CommandCustomGraveItems extends CommandBase {
   public String getCommandName() {
      return "fill_grave";
   }

   public String getCommandUsage(ICommandSender icommandsender) {
      return "commands.gravestone.customgraveitems.usage";
   }

   public void processCommand(ICommandSender icommandsender, String[] commandStr) {
      GSLogger.logInfo("Custom grave items command recieved");
      if (commandStr.length == 6) {
         try {
            int graveXCoord = Integer.parseInt(commandStr[0]);
            int graveYCoord = Integer.parseInt(commandStr[1]);
            int graveZCoord = Integer.parseInt(commandStr[2]);
            int chestXCoord = Integer.parseInt(commandStr[3]);
            int chestYCoord = Integer.parseInt(commandStr[4]);
            int chestZCoord = Integer.parseInt(commandStr[5]);
            TileEntity graveTE = icommandsender.getEntityWorld().getTileEntity(graveXCoord, graveYCoord, graveZCoord);
            TileEntity chestTE = icommandsender.getEntityWorld().getTileEntity(chestXCoord, chestYCoord, chestZCoord);
            if (graveTE != null && chestTE != null) {
               if (graveTE instanceof TileEntityGSGraveStone && chestTE instanceof TileEntityChest) {
                  ArrayList<ItemStack> items = new ArrayList<>();

                  for(int slot = 0; slot < ((TileEntityChest)chestTE).getSizeInventory(); ++slot) {
                     ItemStack item = ((TileEntityChest)chestTE).getStackInSlot(slot);
                     if (item != null) {
                        items.add(item.copy());
                     }
                  }

                  ((TileEntityGSGraveStone)graveTE).setAdditionalItems(items.toArray(new ItemStack[items.size()]));
               } else {
                  icommandsender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.this_coordinates_occupied_by_wrong_blocks"));
               }
            } else {
               icommandsender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.there_aren_t_any_blocks_at_this_coordinates"));
            }
         } catch (NumberFormatException var14) {
            icommandsender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.coordinates_error"));
         }
      } else {
         icommandsender.addChatMessage(new net.minecraft.util.ChatComponentTranslation("text.riftflux.wrong_number_of_parameters"));
      }

   }
}
