package com.voidsrift.riftflux.vortex.client.gui;

import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import com.voidsrift.riftflux.vortex.item.ItemRucksack;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.container.ContainerRucksack;
import com.voidsrift.riftflux.vortex.network.ModPackets;
import com.voidsrift.riftflux.vortex.network.PacketRucksackGuiHandle;
import org.lwjgl.opengl.GL11;

public class GuiInventoryRucksack extends GuiInventory {
   public static final ResourceLocation texture = new ResourceLocation("riftflux", "textures/gui/inventoryrucksack.png");
   public static final ResourceLocation overlay = new ResourceLocation("riftflux", "textures/gui/inventoryrucksack_overlay.png");
   private static final int EXTENDED_HEIGHT = 224;
   private final EntityPlayer player;
   private final ItemStack rucksack;
   private Integer rucksackIdentityId;
   private int reopenCooldown = 0;
   private int syncRequestCooldown = 0;
   private boolean pendingReopen = false;

   public GuiInventoryRucksack(EntityPlayer player) {
      super(player);
      this.player = player;
      this.rucksack = ItemRucksack.getEquippedRucksack(player);
      this.inventorySlots = new ContainerRucksack(player);
      this.rucksackIdentityId = getRucksackGuiId(this.rucksack);
   }

   public void initGui() {
      // Keep the vanilla inventory position (GuiInventory uses ySize=166 for centering),
      // then extend the GUI downwards for the rucksack slots.
      this.ySize = 166;
      super.initGui();
      this.ySize = 166;
   }

   public void updateScreen() {
      super.updateScreen();
      if (this.reopenCooldown > 0) {
         --this.reopenCooldown;
      }
      if (this.syncRequestCooldown > 0) {
         --this.syncRequestCooldown;
      }
      ItemStack armor = ItemRucksack.getEquippedRucksack(this.player);
      boolean hasRucksack = armor != null && armor.getItem() == ModItems.rucksack;
      if (!hasRucksack) {
         this.closeRucksackGui();
         return;
      }
      Integer armorId = getRucksackGuiId(armor);
      if (this.rucksackIdentityId == null) {
         this.rucksackIdentityId = getRucksackGuiId(this.rucksack);
      }
      if (this.rucksackIdentityId == null && armorId != null) {
         this.rucksackIdentityId = armorId;
      }
      if (armorId == null || this.rucksackIdentityId == null) {
         if (this.syncRequestCooldown == 0) {
            // Ask server to ensure the equipped rucksack has an ID and reopen if needed.
            ModPackets.instance.sendToServer(new PacketRucksackGuiHandle(this.player, true));
            this.syncRequestCooldown = 20;
         }
         if (armor != this.rucksack) {
            this.pendingReopen = true;
         }
         return;
      }
      boolean sameRucksack = armorId.equals(this.rucksackIdentityId);
      if (!sameRucksack || this.pendingReopen) {
         // Avoid dropping the cursor stack if the player is mid-drag.
         if (this.player.inventory.getItemStack() != null) {
            this.pendingReopen = true;
            return;
         }
         if (this.reopenCooldown > 0) {
            return;
         }
         this.pendingReopen = false;
         this.reopenCooldown = 5;
         this.closeRucksackGui();
         ModPackets.instance.sendToServer(new PacketRucksackGuiHandle(this.player, true));
      }
      if (sameRucksack) {
         this.pendingReopen = false;
      }

   }

   private void closeRucksackGui() {
      if (this.player.openContainer instanceof ContainerRucksack) {
         ContainerRucksack containerRucksack = (ContainerRucksack)this.player.openContainer;

         for(int i = 0; i < 4; ++i) {
            ItemStack itemStack = containerRucksack.craftMatrix.getStackInSlotOnClosing(i);
            if (itemStack != null) {
               this.player.dropPlayerItemWithRandomChoice(itemStack, false);
            }
         }

         containerRucksack.craftResult.setInventorySlotContents(0, (ItemStack)null);
      }

      ModPackets.instance.sendToServer(new PacketRucksackGuiHandle(this.player, false));
      this.mc.displayGuiScreen(new GuiInventory(this.player));
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      int prev = this.ySize;
      this.ySize = EXTENDED_HEIGHT;
      try {
         super.mouseClicked(mouseX, mouseY, mouseButton);
      } finally {
         this.ySize = prev;
      }
   }

   protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
      int prev = this.ySize;
      this.ySize = EXTENDED_HEIGHT;
      try {
         super.mouseMovedOrUp(mouseX, mouseY, state);
      } finally {
         this.ySize = prev;
      }
   }

   protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      int prev = this.ySize;
      this.ySize = EXTENDED_HEIGHT;
      try {
         super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
      } finally {
         this.ySize = prev;
      }
   }

   protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(texture);
      this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
      GL11.glPushMatrix();
      this.mc.getTextureManager().bindTexture(overlay);
      int color = this.rucksack.getItem().getColorFromItemStack(this.rucksack, 0);
      float red = (float)(color >> 16 & 255) / 255.0F;
      float green = (float)(color >> 8 & 255) / 255.0F;
      float blue = (float)(color & 255) / 255.0F;
      GL11.glColor4f(red, green, blue, 1.0F);
      GL11.glPopMatrix();
      // Rucksack slot overlay: moved to bottom
      this.drawTexturedModalRect(this.guiLeft + 5, this.guiTop + 163, 0, 0, this.xSize, 76);
      func_147046_a(this.guiLeft + 51, this.guiTop + 75, 30, (float)(this.guiLeft + 51) - (float)mouseX, (float)(this.guiTop + 25) - (float)mouseY, this.mc.thePlayer);
   }

   private static Integer getRucksackGuiId(ItemStack stack) {
      if (stack == null) return null;
      NBTTagCompound tag = stack.getTagCompound();
      if (tag == null || !tag.hasKey("rucksackGuiId", 3)) return null;
      return tag.getInteger("rucksackGuiId");
   }
}
