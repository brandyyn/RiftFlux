package com.voidsrift.riftflux.morecreeps.client.gui;

import com.voidsrift.riftflux.morecreeps.entity.EntityPony;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessagePonyTrain;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;

/**
 * 1.2.5 {@code CREEPSGUIPonyTraining}: each lesson costs two experience levels and needs five pony levels per skill
 * level already learned. The server decides (see {@code EntityPony.train}); the screen shows the synced skills.
 */
@SideOnly(Side.CLIENT)
public class GuiPonyTraining extends GuiScreen {
    private static final int TEXT_COLOR = 16747795;

    private final EntityPony pony;

    public GuiPonyTraining(EntityPony ponyIn) {
        pony = ponyIn;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        int byte0 = -16;
        buttonList.add(new GuiButton(2, width / 2 - 110, height / 4 + 8 + byte0, 98, 20, I18n.format("gui.morecreeps.pony.training.attack")));
        buttonList.add(new GuiButton(3, width / 2 + 12, height / 4 + 8 + byte0, 98, 20, I18n.format("gui.morecreeps.pony.training.defense")));
        buttonList.add(new GuiButton(4, width / 2 - 110, height / 4 + 65 + byte0, 98, 20, I18n.format("gui.morecreeps.pony.training.healing")));
        buttonList.add(new GuiButton(5, width / 2 + 12, height / 4 + 65 + byte0, 98, 20, I18n.format("gui.morecreeps.pony.training.speed")));
        buttonList.add(new GuiButton(0, width / 2 - 100, height / 4 + 158 + byte0, 98, 20, I18n.format("gui.morecreeps.pony.training.back")));
        buttonList.add(new GuiButton(1, width / 2 + 2, height / 4 + 158 + byte0, 98, 20, I18n.format("gui.morecreeps.pony.training.done")));
    }

    @Override
    public void updateScreen() {
        if (!pony.isEntityAlive()) {
            mc.displayGuiScreen(null);
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (!button.enabled) {
            return;
        }
        switch (button.id) {
            case 0:
                mc.displayGuiScreen(new GuiPony(pony));
                break;
            case 1:
                mc.displayGuiScreen(null);
                break;
            case 2:
                train(EntityPony.SKILL_ATTACK, pony.getSkillAttack());
                break;
            case 3:
                train(EntityPony.SKILL_DEFEND, pony.getSkillDefend());
                break;
            case 4:
                train(EntityPony.SKILL_HEALING, pony.getSkillHealing());
                break;
            case 5:
                train(EntityPony.SKILL_SPEED, pony.getSkillSpeed());
                break;
            default:
                break;
        }
    }

    private void train(int skill, int current) {
        if (current < 5) {
            CreepsNetwork.CHANNEL.sendToServer(new MessagePonyTrain(pony.getEntityId(), skill));
        }
    }

    /** 1.2.5 skill meter: learned lessons in cyan, the rest in grey. */
    private static String buildStat(int skill) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            builder.append(i < skill ? "\u00a73(*) " : "\u00a78(*) ");
        }
        return builder.toString();
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(null);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int byte0 = -16;
        drawWorldBackground(1);
        drawCenteredString(fontRendererObj, I18n.format("gui.morecreeps.pony.training.title", pony.getCommandSenderName()),
                width / 2, height / 4 - 40, 0xFFFFFF);
        drawCenteredString(fontRendererObj, I18n.format("gui.morecreeps.pony.training.ponylevel", pony.getLevel()),
                width / 2, height / 4 - 25, 0xFFFFFF);
        drawString(fontRendererObj, buildStat(pony.getSkillAttack()), width / 2 - 107, height / 4 + 38 + byte0, TEXT_COLOR);
        drawString(fontRendererObj, buildStat(pony.getSkillDefend()), width / 2 + 16, height / 4 + 38 + byte0, TEXT_COLOR);
        drawString(fontRendererObj, buildStat(pony.getSkillHealing()), width / 2 - 107, height / 4 + 95 + byte0, TEXT_COLOR);
        drawString(fontRendererObj, buildStat(pony.getSkillSpeed()), width / 2 + 16, height / 4 + 95 + byte0, TEXT_COLOR);
        drawCenteredString(fontRendererObj, I18n.format("gui.morecreeps.pony.training.xpleft", mc.thePlayer.experienceLevel),
                width / 2 + 2, height / 4 + 120 + byte0, TEXT_COLOR);
        drawCenteredString(fontRendererObj, I18n.format("gui.morecreeps.pony.training.cost"), width / 2 + 2, height / 4 + 140 + byte0, TEXT_COLOR);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
