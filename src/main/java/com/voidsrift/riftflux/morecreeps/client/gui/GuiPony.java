package com.voidsrift.riftflux.morecreeps.client.gui;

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
import org.lwjgl.input.Keyboard;

/** 1.2.5 {@code CREEPSGUIPony}: the Pony Command Center (rename, fight/stay/wander, stats, training). */
@SideOnly(Side.CLIENT)
public class GuiPony extends GuiScreen {
    private static final int TEXT_COLOR = 16747795;

    private final EntityPony pony;
    private GuiTextField nameScreen;
    private GuiButton saveButton;
    private boolean sent;

    public GuiPony(EntityPony ponyIn) {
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
        int byte0 = -16;
        buttonList.add(new GuiButton(2, width / 2 - 100, height / 4 + 108 + byte0, 98, 20, I18n.format("gui.morecreeps.pony.fight")));
        buttonList.add(new GuiButton(3, width / 2 + 2, height / 4 + 108 + byte0, 98, 20, I18n.format("gui.morecreeps.pony.stay")));
        buttonList.add(new GuiButton(4, width / 2 - 100, height / 4 + 128 + byte0, 98, 20, I18n.format("gui.morecreeps.pony.wander")));
        buttonList.add(new GuiButton(5, width / 2 + 2, height / 4 + 128 + byte0, 98, 20, I18n.format("gui.morecreeps.pony.train")));
        saveButton = new GuiButton(0, width / 2 - 100, height / 4 + 158 + byte0, 98, 20, I18n.format("gui.morecreeps.pony.save"));
        buttonList.add(saveButton);
        buttonList.add(new GuiButton(1, width / 2 + 2, height / 4 + 158 + byte0, 98, 20, I18n.format("gui.cancel")));

        nameScreen = new GuiTextField(fontRendererObj, width / 2 - 100, height / 4 - 20, 200, 20);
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
        switch (button.id) {
            case 0:
                send(EntityPony.COMMAND_SAVE);
                break;
            case 1:
                mc.displayGuiScreen(null);
                break;
            case 2:
                send(EntityPony.COMMAND_FIGHT);
                break;
            case 3:
                send(EntityPony.COMMAND_STAY);
                break;
            case 4:
                send(EntityPony.COMMAND_WANDER);
                break;
            case 5:
                // 1.2.5 opened the training screen without saving the typed name.
                mc.displayGuiScreen(new GuiPonyTraining(pony));
                break;
            default:
                break;
        }
    }

    private void send(int command) {
        if (!sent) {
            sent = true;
            CreepsNetwork.CHANNEL.sendToServer(new MessagePonyCommand(pony.getEntityId(), command, nameScreen.getText().trim()));
        }
        mc.displayGuiScreen(null);
    }

    @Override
    protected void keyTyped(char c, int key) {
        nameScreen.textboxKeyTyped(c, key);
        if (key == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(null);
        } else if (c == '\r') {
            // 1.2.5 pressed the first button (FIGHT) on Enter; Enter saves the name here.
            actionPerformed(saveButton);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int byte0 = -16;
        drawWorldBackground(1);
        drawCenteredString(fontRendererObj, I18n.format("gui.morecreeps.pony.title"), width / 2, height / 4 - 40, 0xFFFFFF);
        nameScreen.drawTextBox();

        int left = width / 2 - 100;
        int right = width / 2 + 2 - 10;
        fontRendererObj.drawString(I18n.format("gui.morecreeps.pony.level", pony.getLevel()), left, height / 4 + 28 + byte0, TEXT_COLOR);
        drawString(fontRendererObj, I18n.format("gui.morecreeps.pony.nextlevel", pony.getTotalDamage(), pony.getLevelDamage()),
                right, height / 4 + 28 + byte0, TEXT_COLOR);
        drawString(fontRendererObj, I18n.format("gui.morecreeps.pony.health", (int) Math.ceil(pony.getHealth()), (int) pony.getMaxHealth()),
                left, height / 4 + 43 + byte0, TEXT_COLOR);
        drawString(fontRendererObj, I18n.format("gui.morecreeps.pony.experience", pony.getExperience()), right, height / 4 + 43 + byte0, TEXT_COLOR);
        drawString(fontRendererObj, I18n.format("gui.morecreeps.pony.attack", pony.getAttackStrength()), left, height / 4 + 58 + byte0, TEXT_COLOR);
        drawString(fontRendererObj, I18n.format("gui.morecreeps.pony.breed", pony.getPonyBreed() + 1), right, height / 4 + 58 + byte0, TEXT_COLOR);
        drawCenteredString(fontRendererObj, I18n.format("gui.morecreeps.pony.skills",
                        pony.getSkillAttack(), pony.getSkillDefend(), pony.getSkillHealing(), pony.getSkillSpeed()),
                width / 2 + 2 + 36, height / 4 + 90 + byte0, TEXT_COLOR);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
