package com.voidsrift.riftflux.vortex.network;

import baubles.api.BaublesApi;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.container.InventoryToolbelt;
import com.voidsrift.riftflux.vortex.lib.helper.ContainerHelper;
import com.voidsrift.riftflux.vortex.lib.helper.ItemHelper;
import com.voidsrift.riftflux.net.ServerPacketScheduler;

public class PacketToolbeltSwap implements IMessage, IMessageHandler<PacketToolbeltSwap, IMessage> {
   private int dim;
   private int playerID;
   private ItemStack toolbeltItem;
   private int mode;
   private int id;

   public PacketToolbeltSwap() {
   }

   public PacketToolbeltSwap(EntityPlayer player, int mode, int id, ItemStack toolbeltItem) {
      this.dim = player.worldObj.provider.dimensionId;
      this.playerID = player.getEntityId();
      this.mode = mode;
      this.id = id;
      this.toolbeltItem = toolbeltItem;
   }

   public void fromBytes(ByteBuf buf) {
      this.dim = buf.readInt();
      this.playerID = buf.readInt();
      this.mode = buf.readInt();
      this.id = buf.readInt();
      this.toolbeltItem = ByteBufUtils.readItemStack(buf);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.dim);
      buf.writeInt(this.playerID);
      buf.writeInt(this.mode);
      buf.writeInt(this.id);
      ByteBufUtils.writeItemStack(buf, this.toolbeltItem);
   }

   public IMessage onMessage(final PacketToolbeltSwap message, MessageContext ctx) {
      if (message == null || ctx == null || ctx.getServerHandler() == null) {
         return null;
      }
      final EntityPlayerMP sender = ctx.getServerHandler().playerEntity;
      if (sender == null) {
         return null;
      }
      final int dimension = message.dim;
      final int playerId = message.playerID;
      final int mode = message.mode;
      final int slotId = message.id;
      final ItemStack expectedItem = message.toolbeltItem == null ? null : message.toolbeltItem.copy();
      ServerPacketScheduler.enqueue(new Runnable() {
         @Override
         public void run() {
            swap(sender, dimension, playerId, mode, slotId, expectedItem);
         }
      });
      return null;
   }

   private void swap(EntityPlayerMP sender, int dimension, int playerId, int mode,
                     int slotId, ItemStack expectedItem) {
      World world = DimensionManager.getWorld(dimension);
      if (world == null || sender.getEntityId() != playerId) {
         return;
      }
      Entity entity = world.getEntityByID(playerId);
      if (!(entity instanceof EntityPlayer)) {
         return;
      }
      EntityPlayer player = (EntityPlayer)entity;
      if (!ItemHelper.hasBauble(player, ModItems.toolbelt)) {
         return;
      }

      int toolbeltSlot = ItemHelper.findBaubleSlot(player, ModItems.toolbelt);
      if (toolbeltSlot < 0) {
         return;
      }
      ItemStack toolbeltStack = BaublesApi.getBaubles(player).getStackInSlot(toolbeltSlot);
      if (toolbeltStack == null) {
         return;
      }
      InventoryToolbelt toolbelt = ContainerHelper.getToolbeltInventory(toolbeltStack);
      boolean changed = false;
      if (slotId < 0 || slotId >= toolbelt.getSizeInventory()) {
         return;
      }
      switch (mode) {
      case 0: { // withdraw
         ItemStack slotStack = toolbelt.getStackInSlot(slotId);
         if (ItemStack.areItemStacksEqual(slotStack, expectedItem)) {
            toolbelt.setInventorySlotContents(slotId, null);
            player.inventory.setInventorySlotContents(player.inventory.currentItem, expectedItem);
            changed = true;
         }
         break;
      }
      case 1: { // insert into first empty slot
         ItemStack held = player.inventory.getCurrentItem();
         if (held != null && ContainerHelper.toolbeltValid(held)) {
            for (int i = 0; i < toolbelt.getSizeInventory(); ++i) {
               if (toolbelt.getStackInSlot(i) == null) {
                  toolbelt.setInventorySlotContents(i, held);
                  player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                  changed = true;
                  break;
               }
            }
         }
         break;
      }
      case 2: { // swap
         ItemStack slotStack = toolbelt.getStackInSlot(slotId);
         if (expectedItem == null) {
            ItemStack held = player.inventory.getCurrentItem();
            if (held != null && !ContainerHelper.toolbeltValid(held)) {
               break;
            }
            if (slotStack != null || held != null) {
               toolbelt.setInventorySlotContents(slotId, held);
               player.inventory.setInventorySlotContents(player.inventory.currentItem, slotStack);
               changed = true;
            }
         } else if (ItemStack.areItemStacksEqual(slotStack, expectedItem)) {
            ItemStack held = player.inventory.getCurrentItem();
            if (held == null || ContainerHelper.toolbeltValid(held)) {
               toolbelt.setInventorySlotContents(slotId, held);
               player.inventory.setInventorySlotContents(player.inventory.currentItem, expectedItem);
               changed = true;
            }
         }
         break;
      }
      default:
         break;
      }

      if (changed) {
         player.inventory.markDirty();
         toolbelt.markDirty();
         try {
            // Force client sync of the updated bauble stack NBT.
            if (player instanceof EntityPlayerMP) {
               EntityPlayerMP mp = (EntityPlayerMP) player;
               ItemStack tb = BaublesApi.getBaubles(player).getStackInSlot(toolbeltSlot);
               ModPackets.instance.sendTo(new PacketToolbeltSync(player, tb), mp);
               try {
                  BaublesApi.getBaubles(player).markDirty();
               } catch (Throwable ignored) {
               }
            }
         } catch (Throwable ignored) {
         }

         if (player instanceof EntityPlayerMP) {
            EntityPlayerMP mp = (EntityPlayerMP) player;
            mp.inventoryContainer.detectAndSendChanges();
            mp.openContainer.detectAndSendChanges();
            try {
               mp.sendContainerToPlayer(mp.inventoryContainer);
            } catch (Throwable ignored) {
            }
            try {
               int hotbarSlot = 36 + mp.inventory.currentItem;
               ItemStack held = mp.inventory.getCurrentItem();
               mp.playerNetServerHandler.sendPacket(new S2FPacketSetSlot(0, hotbarSlot, held));
            } catch (Throwable ignored) {
            }
         }
      }
   }
}
