package com.voidsrift.riftflux.morecreeps.client.gui;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.entity.EntityPony;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageChangeTamedEntityName;
import com.voidsrift.riftflux.morecreeps.network.MessagePonyCommand;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

/**
 * 1.2.5 {@code CREEPSGUIPonyname}. 1.2.5 shipped it without opening it anywhere; here it is the naming screen for
 * baby ponies (sneak and right-click your baby). The "NAME YOUR PONY" title is part of the background texture.
 */
@SideOnly(Side.CLIENT)
public class GuiPonyName extends GuiScreen {
    private static final int X_SIZE = 256;
    private static final int Y_SIZE = 180;
    private static final ResourceLocation BACKGROUND = new ResourceLocation(MoreCreeps.MODID, "textures/gui/gui-ponyname.png");

    private final EntityPony pony;
    private GuiTextField nameScreen;
    private GuiButton saveButton;
    private boolean sent;

    public GuiPonyName(EntityPony ponyIn) {
        pony = ponyIn;
    }

    @Override
    public void updateScreen() {
        nameScreen.updateCursorCounter();
        if (!pony.isEntityAlive()) {
            mc.displayGuiScreen(null);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        buttonList.add(new GuiButton(1, width / 2 - 100, height / 4 + 62 + 12, I18n.format("gui.cancel")));
        saveButton = new GuiButton(0, width / 2 - 100, height / 4 + 42, I18n.format("gui.morecreeps.pony.save"));
        buttonList.add(saveButton);

        nameScreen = new GuiTextField(fontRendererObj, width / 2 - 100, height / 4 + 10, 200, 20);
        nameScreen.setMaxStringLength(MessageChangeTamedEntityName.MAX_NAME_LENGTH);
        nameScreen.setFocused(true);
        nameScreen.setText(pony.getCommandSenderName());
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        nameScreen.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (!button.enabled) {
            return;
        }
        if (button.id == 0 && !sent) {
            sent = true;
            CreepsNetwork.CHANNEL.sendToServer(new MessagePonyCommand(pony.getEntityId(), EntityPony.COMMAND_SAVE, nameScreen.getText().trim()));
        }
        mc.displayGuiScreen(null);
    }

    @Override
    protected void keyTyped(char c, int key) {
        nameScreen.textboxKeyTyped(c, key);
        if (c == '\r') {
            actionPerformed(saveButton);
        } else if (key == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(null);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(BACKGROUND);
        drawTexturedModalRect((width - X_SIZE) / 2, (height - (Y_SIZE + 16)) / 2, 0, 0, X_SIZE, Y_SIZE);
        nameScreen.drawTextBox();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
