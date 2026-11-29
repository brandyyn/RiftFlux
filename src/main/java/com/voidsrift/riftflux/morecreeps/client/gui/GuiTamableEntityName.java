package com.voidsrift.riftflux.morecreeps.client.gui;

import com.voidsrift.riftflux.morecreeps.MoreCreeps;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageChangeTamedEntityName;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

/** "Name your creature" screen shown right after taming. */
@SideOnly(Side.CLIENT)
public class GuiTamableEntityName extends GuiScreen {
    private static final int xSize = 256;
    private static final int ySize = 180;
    private static final ResourceLocation backgroundTexture = new ResourceLocation(MoreCreeps.MODID, "textures/gui/gui-screen.png");

    private final EntityCreepBase entity;
    private final String entityTypeName;
    private GuiTextField nameScreen;
    private GuiButton saveButton;

    public GuiTamableEntityName(EntityCreepBase entityIn) {
        entity = entityIn;

        String typeName = getTypeName(entityIn).toUpperCase();
        StringBuilder spacedName = new StringBuilder();
        for (char c : typeName.toCharArray()) {
            spacedName.append(c).append(' ');
        }
        entityTypeName = spacedName.toString().trim();
    }

    /** Translated creature type name ("Guinea Pig"), independent of any custom name tag. */
    static String getTypeName(Entity entity) {
        String s = EntityList.getEntityString(entity);
        if (s == null) {
            s = "generic";
        }
        return I18n.format("entity." + s + ".name");
    }

    @Override
    public void updateScreen() {
        nameScreen.updateCursorCounter();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        saveButton = new GuiButton(0, width / 2 - 100, height / 4 + 42, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.save"));
        buttonList.add(saveButton);
        buttonList.add(new GuiButton(1, width / 2 - 100, height / 4 + 72, I18n.format("gui.cancel")));

        nameScreen = new GuiTextField(fontRendererObj, width / 2 - 100, height / 4 + 10, 200, 20);
        nameScreen.setMaxStringLength(MessageChangeTamedEntityName.MAX_NAME_LENGTH);
        nameScreen.setCanLoseFocus(true);
        nameScreen.setText(entity.getCommandSenderName());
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

        mc.displayGuiScreen(null);

        if (button.id == 0) {
            CreepsNetwork.CHANNEL.sendToServer(new MessageChangeTamedEntityName(entity.getEntityId(), nameScreen.getText()));
        }
    }

    @Override
    protected void keyTyped(char c, int key) {
        nameScreen.textboxKeyTyped(c, key);
        if (key == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(null);
        } else if (c == '\r') {
            actionPerformed(saveButton);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(backgroundTexture);
        drawTexturedModalRect((width - xSize) / 2, (height - (ySize + 16)) / 2, 0, 0, xSize, ySize);
        drawCenteredString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.n_a_m_e_y_o_u_r_s", entityTypeName), width / 2, (height / 4 - 40) + 30, 0xffffff);
        nameScreen.drawTextBox();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
