package com.voidsrift.riftflux.morecreeps.client.gui;

import net.minecraft.util.EnumChatFormatting;
import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.entity.EntitySneakySal;
import com.voidsrift.riftflux.morecreeps.item.CreepsItems;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageBuyItemFromSal;
import com.voidsrift.riftflux.morecreeps.network.MessageRipOffSal;
import com.voidsrift.riftflux.morecreeps.util.InventoryHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Sneaky Sal's shop (1.2.5 {@code CREEPSGUISneakySal}): ten offers with item icons, "RIPOFF SAL" and "DONE". As in
 * 1.2.5 the screen stays open between purchases; ripping Sal off or pressing DONE closes it. Purchases are decided on
 * the server; the cash line and offers follow the synced inventory and shop state.
 */
@SideOnly(Side.CLIENT)
public class GuiSneakySal extends GuiScreen {
    private static final ResourceLocation backgroundTexture = new ResourceLocation(MoreCreeps.MODID, "textures/gui/gui-screensal.png");

    private static final int[] ROWS = {8, 35, 65, 95, 125};
    private static final int TOP_OFFSET = -18;

    private static ItemStack[] icons;

    private final EntitySneakySal sal;
    private int shownRestock;
    private float shownPrice;
    private int shownCash = -1;
    private String cashLine = "";

    public GuiSneakySal(EntitySneakySal salIn) {
        sal = salIn;
    }

    private static ItemStack icon(int item) {
        if (icons == null) {
            icons = new ItemStack[EntitySneakySal.itemDefinitions.length];
            for (int i = 0; i < icons.length; i++) {
                icons[i] = new ItemStack(EntitySneakySal.itemDefinitions[i]);
            }
        }
        return icons[item];
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        int[] shopItems = sal.getShopItems();
        shownRestock = sal.getRestockCount();
        shownPrice = sal.getSalePrice();

        for (int slot = 0; slot < EntitySneakySal.SHOWN_ITEMS; slot++) {
            buttonList.add(new GuiButton(slot + 2, slotX(slot) - 10, slotY(slot), 155, 20, shopLabel(sal, slot, shopItems[slot])));
        }

        buttonList.add(new GuiButton(0, width / 2 - 100, height / 4 + 158 + TOP_OFFSET, 98, 20, I18n.format("gui.morecreeps.sal.ripoff")));
        buttonList.add(new GuiButton(1, width / 2 + 2, height / 4 + 158 + TOP_OFFSET, 98, 20, I18n.format("gui.morecreeps.sal.done")));
    }

    /** Left edge of the item icon of {@code slot}; its button starts 10 pixels further left. */
    private int slotX(int slot) {
        return (slot % 2 == 0) ? width / 2 - 160 : width / 2 + 12;
    }

    private int slotY(int slot) {
        return height / 4 + ROWS[slot / 2] + TOP_OFFSET;
    }

    private static String shopLabel(EntitySneakySal sal, int slot, int item) {
        return EnumChatFormatting.DARK_GREEN + "    $" + EnumChatFormatting.GOLD + sal.getPrice(slot) + " " + EnumChatFormatting.WHITE
                + I18n.format(EntitySneakySal.itemDefinitions[item].getUnlocalizedName() + ".name");
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        CreepsNetwork.CHANNEL.sendToServer(new MessageBuyItemFromSal(sal.getEntityId(), MessageBuyItemFromSal.CLOSE_SHOP));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (!button.enabled) {
            return;
        }

        if (button.id == 1) {
            mc.displayGuiScreen(null);
        } else if (button.id == 0) {
            CreepsNetwork.CHANNEL.sendToServer(new MessageRipOffSal(sal.getEntityId()));
            mc.displayGuiScreen(null);
        } else if (button.id > 1 && button.id < EntitySneakySal.SHOWN_ITEMS + 2) {
            CreepsNetwork.CHANNEL.sendToServer(new MessageBuyItemFromSal(sal.getEntityId(), button.id - 2));
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (!sal.isEntityAlive() || sal.getDissedMax() < 1) {
            mc.displayGuiScreen(null);
        } else if (sal.getRestockCount() != shownRestock || sal.getSalePrice() != shownPrice) {
            initGui();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawWorldBackground(1);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(backgroundTexture);
        drawTexturedModalRect(0, 0, 0, 0, width + 400, height);

        int cash = InventoryHelper.getItemCount(mc.thePlayer.inventory, CreepsItems.money);
        if (cash != shownCash) {
            shownCash = cash;
            cashLine = I18n.format("gui.morecreeps.sal.cash", cash);
        }

        drawCenteredString(fontRendererObj, I18n.format("gui.morecreeps.sal.welcome"), width / 2, height / 4 - 40, 0xffffff);
        drawCenteredString(fontRendererObj, cashLine, width / 2, height / 4 - 25, 0xffffff);
        if (sal.isBlackFriday()) {
            drawCenteredString(fontRendererObj, I18n.format("gui.morecreeps.sal.blackfriday"), width / 2, height / 4 - 55, 0xffffff);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);

        drawIcons();
    }

    private void drawIcons() {
        int[] shopItems = sal.getShopItems();
        GL11.glPushMatrix();
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        itemRender.zLevel = 200.0F;
        for (int slot = 0; slot < EntitySneakySal.SHOWN_ITEMS; slot++) {
            itemRender.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), icon(shopItems[slot]),
                    slotX(slot), slotY(slot) + 2);
        }
        itemRender.zLevel = 0.0F;
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
        GL11.glPopMatrix();
    }
}
