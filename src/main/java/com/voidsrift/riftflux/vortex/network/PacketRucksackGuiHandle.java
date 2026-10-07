package com.voidsrift.riftflux.vortex.network;

import com.voidsrift.riftflux.net.ServerPacketScheduler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.container.ContainerRucksack;
import com.voidsrift.riftflux.vortex.lib.helper.ItemHelper;
import com.voidsrift.riftflux.vortex.proxy.GuiProxy;

public class PacketRucksackGuiHandle implements IMessage, IMessageHandler<PacketRucksackGuiHandle, IMessage> {
   private int dim;
   private int playerID;
   private boolean open;

   public PacketRucksackGuiHandle() {
   }

   public PacketRucksackGuiHandle(EntityPlayer player, boolean open) {
      this.dim = player.worldObj.provider.dimensionId;
      this.playerID = player.getEntityId();
      this.open = open;
   }

   public void fromBytes(ByteBuf buf) {
      this.dim = buf.readInt();
      this.playerID = buf.readInt();
      this.open = buf.readBoolean();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.dim);
      buf.writeInt(this.playerID);
      buf.writeBoolean(this.open);
   }

   public IMessage onMessage(final PacketRucksackGuiHandle message, MessageContext ctx) {
      if (message == null || ctx == null || ctx.getServerHandler() == null) {
         return null;
      }
      final EntityPlayer sender = ctx.getServerHandler().playerEntity;
      final int dimension = message.dim;
      final int playerId = message.playerID;
      final boolean open = message.open;
      ServerPacketScheduler.enqueue(new Runnable() {
         @Override
         public void run() {
            World world = DimensionManager.getWorld(dimension);
            if (world == null || sender == null
                  || (sender.getEntityId() != playerId)) {
               return;
            }
            Entity entity = world.getEntityByID(playerId);
            if (!(entity instanceof EntityPlayer)) {
               return;
            }
            EntityPlayer player = (EntityPlayer)entity;
            if (open) {
               ItemStack armor = com.voidsrift.riftflux.vortex.item.ItemRucksack.getEquippedRucksack(player);
               if (armor != null && armor.getItem() == ModItems.rucksack) {
                  try {
                     NBTTagCompound tag = armor.getTagCompound();
                     if (tag == null) {
                        tag = new NBTTagCompound();
                        armor.setTagCompound(tag);
                     }
                     if (!tag.hasKey("rucksackGuiId", 3)) {
                        int id = new java.util.Random().nextInt();
                        tag.setInteger("rucksackGuiId", id);
                        makamys.satchels.Satchels.onEquipmentChanged(player);
                        if (player instanceof net.minecraft.entity.player.EntityPlayerMP) {
                           net.minecraft.entity.player.EntityPlayerMP mp = (net.minecraft.entity.player.EntityPlayerMP) player;
                           ModPackets.instance.sendTo(new PacketRucksackSync(player, id), mp);
                        }
                     }
                  } catch (Throwable ignored) {
                  }
                  player.openGui(riftflux.instance, GuiProxy.rucksackId, world, 0, 0, 0);
               }
            } else {
               if (player.openContainer instanceof ContainerRucksack) {
                  ContainerRucksack containerRucksack = (ContainerRucksack)player.openContainer;

                  for(int i = 0; i < 4; ++i) {
                     ItemStack itemStack = containerRucksack.craftMatrix.getStackInSlotOnClosing(i);
                     if (itemStack != null) {
                        player.dropPlayerItemWithRandomChoice(itemStack, false);
                     }
                  }

                  containerRucksack.craftResult.setInventorySlotContents(0, (ItemStack)null);
               }

               player.openContainer = player.inventoryContainer;
            }
         }
      });
      return null;
   }
}
