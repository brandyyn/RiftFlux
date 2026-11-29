package com.voidsrift.riftflux.vortex.proxy;

import com.voidsrift.riftflux.chester.ChesterContent;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.chester.ChesterGuiHandler;
import com.voidsrift.riftflux.furniture.FurnitureGuiIds;
import com.voidsrift.riftflux.minecart.MinecartConfig;
import com.voidsrift.riftflux.minecart.pattern.ContainerPatternPress;
import com.voidsrift.riftflux.minecart.pattern.PatternContent;
import com.voidsrift.riftflux.minecart.pattern.client.GuiPatternPress;
import com.voidsrift.riftflux.invasion.InvasionContent;
import com.voidsrift.riftflux.furniture.client.gui.GuiBedsideCabinet;
import com.voidsrift.riftflux.furniture.client.gui.GuiCabinet;
import com.voidsrift.riftflux.furniture.container.ContainerBedsideCabinet;
import com.voidsrift.riftflux.furniture.container.ContainerCabinet;
import com.voidsrift.riftflux.furniture.tileentity.TileEntityBedsideCabinet;
import com.voidsrift.riftflux.furniture.tileentity.TileEntityCabinet;
import com.voidsrift.riftflux.wolfarmor.WolfArmourStorageContent;
import com.voidsrift.riftflux.terraarts.TerraArtsContent;
import com.voidsrift.riftflux.terramine.TerrariaContent;
import com.attributestudios.wolfarmor.client.gui.GuiWolfInventory;
import com.attributestudios.wolfarmor.common.inventory.ContainerWolfInventory;
import com.attributestudios.wolfarmor.entity.passive.WolfArmorCarrier;
import cpw.mods.fml.common.network.IGuiHandler;
import gravestone.core.GSGuiHandler;
import invmod.common.mod_Invasion;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import com.voidsrift.riftflux.vortex.client.gui.GuiInventoryToolbelt;
import com.voidsrift.riftflux.vortex.hellforge.HellforgeContent;
import com.voidsrift.riftflux.vortex.lib.container.ContainerToolbelt;
import com.voidsrift.riftflux.vortex.item.ModItems;
import makamys.satchels.GuiHandler;
import makamys.satchels.gui.GuiSatchelsInventory;
import makamys.satchels.gui.GuiChestGeneric;
import makamys.satchels.gui.GuiEquipment;
import makamys.satchels.inventory.ContainerSatchels;
import makamys.satchels.inventory.ContainerEquipment;
import makamys.satchels.item.ItemPouch;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import terraWorld.terraArts.Common.Inventory.ContainerChest;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;

public class GuiProxy implements IGuiHandler {
   public static final int toolbeltId = 0;
   public static final int rucksackId = 1;
   private static final ChesterGuiHandler CHESTER_GUI_HANDLER = new ChesterGuiHandler();
   private static final GSGuiHandler GRAVESTONE_GUI_HANDLER = new GSGuiHandler();
   private static final invmod.common.GuiHandler INVASION_GUI_HANDLER = new invmod.common.GuiHandler();
   private static final rpgInventory.handlers.GuiHandler RPG_INVENTORY_GUI_HANDLER =
           new rpgInventory.handlers.GuiHandler();
   private static final terraWorld.terraArts.Network.Proxy.CommonProxy TERRA_ARTS_GUI_HANDLER =
           new terraWorld.terraArts.Network.Proxy.CommonProxy();

   static {
      Int2ObjectMap<String> claimedIds = new Int2ObjectOpenHashMap<String>();
      claimGuiId(claimedIds, toolbeltId, "Vortex toolbelt");
      claimGuiId(claimedIds, rucksackId, "Vortex rucksack");
      claimGuiId(claimedIds, GuiHandler.ID_EQUIPMENT, "Satchels equipment");
      claimGuiId(claimedIds, GuiHandler.ID_POUCH, "Satchels pouch");
      claimGuiId(claimedIds, FurnitureGuiIds.CABINET, "Furniture cabinet");
      claimGuiId(claimedIds, FurnitureGuiIds.BEDSIDE_CABINET, "Furniture bedside cabinet");
      claimGuiId(claimedIds, ChesterContent.GUI_ID, "Chester");
      if (MinecartConfig.patterns()) {
         claimGuiId(claimedIds, PatternContent.PRESS_GUI_ID, "Pattern Press");
      }
      if (com.voidsrift.riftflux.ModConfig.enableWolfArmourStorageModule) {
         claimGuiId(claimedIds, WolfArmourStorageContent.GUI_ID, "Wolf Armour Storage");
      }
      claimGuiId(claimedIds, HellforgeContent.GUI_ID, "Vortex Hellforge");
      claimGuiId(claimedIds, com.voidsrift.riftflux.deepresonance.DeepResonanceContent.GUI_ID, "Deep Resonance machines");
      if (com.voidsrift.riftflux.drawncarts.DrawnCartsConfig.enableModule) {
         claimGuiId(claimedIds, com.voidsrift.riftflux.drawncarts.DrawnCartsContent.GUI_ID, "Drawn Carts plow");
      }
      claimGuiId(claimedIds, GSGuiHandler.GRAVE_INVENTORY_GUI_ID, "Gravestone inventory");
      claimGuiId(claimedIds, GSGuiHandler.ALTAR_GUI_ID, "Gravestone altar");
      if (InvasionContent.isEnabled()) {
         claimGuiId(claimedIds, mod_Invasion.getGuiIdNexus(), "Invasion nexus");
      }
      if (TerraArtsContent.isEnabled()) {
         claimGuiId(claimedIds, TerraArtsContent.BLOCK_GUI_ID, "TerraArts blocks");
      }
      if (ModConfig.enableTerraModule) {
         claimGuiId(claimedIds, TerrariaContent.TERRA_MINE_CHEST_GUI_ID, "TerraMine chests");
      }
   }

   private static void claimGuiId(Int2ObjectMap<String> claimedIds, int id, String owner) {
      String existing = claimedIds.put(id, owner);
      if (existing != null) {
         throw new IllegalStateException("RiftFlux GUI ID collision at " + id + " between " + existing + " and " + owner);
      }
   }

   public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
      if (id == com.voidsrift.riftflux.drawncarts.DrawnCartsContent.GUI_ID && com.voidsrift.riftflux.drawncarts.DrawnCartsContent.isEnabled()) {
         Entity entity = world.getEntityByID(x);
         return entity instanceof com.voidsrift.riftflux.drawncarts.entity.EntityPlow
                 ? new com.voidsrift.riftflux.drawncarts.gui.ContainerPlow(player.inventory,
                         (com.voidsrift.riftflux.drawncarts.entity.EntityPlow) entity)
                 : null;
      }
      if (id == com.voidsrift.riftflux.deepresonance.DeepResonanceContent.GUI_ID) {
         TileEntity tileEntity = world.getTileEntity(x, y, z);
         return tileEntity instanceof com.voidsrift.riftflux.deepresonance.tile.TileDRInventory
                 ? new com.voidsrift.riftflux.deepresonance.gui.ContainerDR(player.inventory,
                         (com.voidsrift.riftflux.deepresonance.tile.TileDRInventory) tileEntity)
                 : null;
      }
      if (ModConfig.enableTerraModule && id == TerrariaContent.TERRA_MINE_CHEST_GUI_ID) {
         TileEntity tileEntity = world.getTileEntity(x, y, z);
         return tileEntity instanceof TileEntityTAChest
                 ? new ContainerChest(player.inventory, (TileEntityTAChest) tileEntity)
                 : null;
      }
      if (TerraArtsContent.isEnabled() && id == TerraArtsContent.BLOCK_GUI_ID) {
         return TERRA_ARTS_GUI_HANDLER.getServerGuiElement(id, player, world, x, y, z);
      }
      if (id == HellforgeContent.GUI_ID) {
         return RPG_INVENTORY_GUI_HANDLER.getServerGuiElement(id, player, world, x, y, z);
      }
      Object gravestoneGui = GRAVESTONE_GUI_HANDLER.getServerGuiElement(id, player, world, x, y, z);
      if (gravestoneGui != null) {
         return gravestoneGui;
      }
      if (InvasionContent.isEnabled()) {
         Object invasionGui = INVASION_GUI_HANDLER.getServerGuiElement(id, player, world, x, y, z);
         if (invasionGui != null) {
            return invasionGui;
         }
      }
      switch(id) {
      case 0:
         return player.getHeldItem() != null && player.getHeldItem().getItem() == ModItems.toolbelt
                 ? new ContainerToolbelt(player) : null;
      case 1:
         return player.inventoryContainer;
      case FurnitureGuiIds.CABINET: {
         TileEntity tileEntity = world.getTileEntity(x, y, z);
         return tileEntity instanceof TileEntityCabinet
                 ? new ContainerCabinet(player.inventory, (TileEntityCabinet) tileEntity)
                 : null;
      }
      case FurnitureGuiIds.BEDSIDE_CABINET: {
         TileEntity tileEntity = world.getTileEntity(x, y, z);
         return tileEntity instanceof TileEntityBedsideCabinet
                 ? new ContainerBedsideCabinet(player.inventory, (TileEntityBedsideCabinet) tileEntity)
                 : null;
      }
      case GuiHandler.ID_EQUIPMENT:
         return new ContainerEquipment(player.inventory, !player.worldObj.isRemote, player);
      case GuiHandler.ID_POUCH: {
         net.minecraft.inventory.IInventory pouchInv = ItemPouch.getInventory(player.getHeldItem(), world);
         return pouchInv == null ? null : ItemPouch.constructUpgradesContainer(player.inventory, pouchInv);
      }
      case ChesterContent.GUI_ID:
         return CHESTER_GUI_HANDLER.getServerGuiElement(id, player, world, x, y, z);
      case PatternContent.PRESS_GUI_ID:
         return MinecartConfig.patterns() ? new ContainerPatternPress(player, world, x, y, z) : null;
      case WolfArmourStorageContent.GUI_ID: {
         Entity entity = world.getEntityByID(x);
         if (!com.voidsrift.riftflux.ModConfig.enableWolfArmourStorageModule
                 || !(entity instanceof EntityWolf)
                 || !(entity instanceof WolfArmorCarrier)) {
            return null;
         }
         WolfArmorCarrier carrier = (WolfArmorCarrier) entity;
         return new ContainerWolfInventory(player.inventory, carrier.wolfarmor$getInventory(), (EntityWolf) entity);
      }
      default:
         return null;
      }
   }

   public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
      if (id == com.voidsrift.riftflux.drawncarts.DrawnCartsContent.GUI_ID && com.voidsrift.riftflux.drawncarts.DrawnCartsContent.isEnabled()) {
         Entity entity = world.getEntityByID(x);
         return entity instanceof com.voidsrift.riftflux.drawncarts.entity.EntityPlow
                 ? new com.voidsrift.riftflux.drawncarts.client.GuiPlow(player.inventory,
                         (com.voidsrift.riftflux.drawncarts.entity.EntityPlow) entity)
                 : null;
      }
      if (id == com.voidsrift.riftflux.deepresonance.DeepResonanceContent.GUI_ID) {
         TileEntity tileEntity = world.getTileEntity(x, y, z);
         return tileEntity instanceof com.voidsrift.riftflux.deepresonance.tile.TileDRInventory
                 ? new com.voidsrift.riftflux.deepresonance.gui.GuiDR(player.inventory,
                         (com.voidsrift.riftflux.deepresonance.tile.TileDRInventory) tileEntity)
                 : null;
      }
      if (ModConfig.enableTerraModule && id == TerrariaContent.TERRA_MINE_CHEST_GUI_ID) {
         TileEntity tileEntity = world.getTileEntity(x, y, z);
         return tileEntity instanceof TileEntityTAChest
                 ? new terraWorld.terraArts.Client.GUI.GuiTAChest(
                         player.inventory, (TileEntityTAChest) tileEntity)
                 : null;
      }
      if (TerraArtsContent.isEnabled() && id == TerraArtsContent.BLOCK_GUI_ID) {
         return com.voidsrift.riftflux.riftflux.proxy.getTerraArtsClientGui(id, player, world, x, y, z);
      }
      if (id == HellforgeContent.GUI_ID) {
         return RPG_INVENTORY_GUI_HANDLER.getClientGuiElement(id, player, world, x, y, z);
      }
      Object gravestoneGui = GRAVESTONE_GUI_HANDLER.getClientGuiElement(id, player, world, x, y, z);
      if (gravestoneGui != null) {
         return gravestoneGui;
      }
      if (InvasionContent.isEnabled()) {
         Object invasionGui = INVASION_GUI_HANDLER.getClientGuiElement(id, player, world, x, y, z);
         if (invasionGui != null) {
            return invasionGui;
         }
      }
      switch(id) {
      case 0:
         return new GuiInventoryToolbelt(player);
      case 1:
         return (player.inventoryContainer instanceof ContainerSatchels) ? new GuiSatchelsInventory(player) : new net.minecraft.client.gui.inventory.GuiInventory(player);
      case FurnitureGuiIds.CABINET: {
         TileEntity tileEntity = world.getTileEntity(x, y, z);
         return tileEntity instanceof TileEntityCabinet
                 ? new GuiCabinet(player.inventory, (TileEntityCabinet) tileEntity)
                 : null;
      }
      case FurnitureGuiIds.BEDSIDE_CABINET: {
         TileEntity tileEntity = world.getTileEntity(x, y, z);
         return tileEntity instanceof TileEntityBedsideCabinet
                 ? new GuiBedsideCabinet(player.inventory, (TileEntityBedsideCabinet) tileEntity)
                 : null;
      }
      case GuiHandler.ID_EQUIPMENT:
         return new GuiEquipment(player);
      case GuiHandler.ID_POUCH: {
         net.minecraft.inventory.IInventory pouchInv = ItemPouch.getInventory(player.getHeldItem(), world);
         return pouchInv == null ? null : new GuiChestGeneric(player.inventory, pouchInv);
      }
      case ChesterContent.GUI_ID:
         return CHESTER_GUI_HANDLER.getClientGuiElement(id, player, world, x, y, z);
      case PatternContent.PRESS_GUI_ID:
         return MinecartConfig.patterns() ? new GuiPatternPress(player, world, x, y, z) : null;
      case WolfArmourStorageContent.GUI_ID: {
         Entity entity = world.getEntityByID(x);
         if (!com.voidsrift.riftflux.ModConfig.enableWolfArmourStorageModule
                 || !(entity instanceof EntityWolf)
                 || !(entity instanceof WolfArmorCarrier)) {
            return null;
         }
         WolfArmorCarrier carrier = (WolfArmorCarrier) entity;
         return new GuiWolfInventory(player.inventory, carrier.wolfarmor$getInventory(), (EntityWolf) entity);
      }
      default:
         return null;
      }
   }
}
