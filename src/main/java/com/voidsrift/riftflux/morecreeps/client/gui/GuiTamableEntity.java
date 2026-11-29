package com.voidsrift.riftflux.morecreeps.client.gui;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageChangeTamedEntityName;
import com.voidsrift.riftflux.morecreeps.network.MessageSetEntityWanderState;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Keyboard;

/** Command center for a tamed creature: rename, fight/stay/wander, and the training screen. */
@SideOnly(Side.CLIENT)
public class GuiTamableEntity extends GuiScreen {
    private final EntityCreepBaseOwnable entity;
    private GuiTextField nameScreen;
    private GuiButton saveButton;

    public GuiTamableEntity(EntityCreepBaseOwnable entityIn) {
        entity = entityIn;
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
        int byte0 = -16;
        buttonList.add(new GuiButton(2, width / 2 - 100, height / 4 + 108 + byte0, 98, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.6xx_f_fight_6xx")));
        buttonList.add(new GuiButton(3, width / 2 + 2, height / 4 + 108 + byte0, 98, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.6_f_stay_6")));
        buttonList.add(new GuiButton(4, width / 2 - 100, height / 4 + 128 + byte0, 98, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.6_f_wander_6")));
        buttonList.add(new GuiButton(5, width / 2 + 2, height / 4 + 128 + byte0, 98, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.6_f_train_6")));
        saveButton = new GuiButton(0, width / 2 - 100, height / 4 + 158 + byte0, 98, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.save"));
        buttonList.add(saveButton);
        buttonList.add(new GuiButton(1, width / 2 + 2, height / 4 + 158 + byte0, 98, 20, I18n.format("gui.cancel")));

        nameScreen = new GuiTextField(fontRendererObj, width / 2 - 100, height / 4 - 20, 200, 20);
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

        int entityId = entity.getEntityId();
        if (button.id != 1 && button.id != 5) {
            CreepsNetwork.CHANNEL.sendToServer(new MessageChangeTamedEntityName(entityId, nameScreen.getText()));
        }

        switch (button.id) {
            case 2:
                CreepsNetwork.CHANNEL.sendToServer(new MessageSetEntityWanderState(entityId, 2));
                break;
            case 3:
                CreepsNetwork.CHANNEL.sendToServer(new MessageSetEntityWanderState(entityId, 0));
                break;
            case 4:
                CreepsNetwork.CHANNEL.sendToServer(new MessageSetEntityWanderState(entityId, 1));
                break;
            case 5:
                mc.displayGuiScreen(new GuiTamableEntityTraining(entity));
                break;
            default:
                break;
        }
    }

    @Override
    protected void keyTyped(char c, int key) {
        nameScreen.textboxKeyTyped(c, key);
        if (key == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(null);
        } else if (c == '\r') {
            // 1.12.2 pressed buttonList.get(0), which is FIGHT on this screen; Enter is meant to save the name.
            actionPerformed(saveButton);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int byte0 = -16;
        int k = 0;
        drawWorldBackground(1);
        drawCenteredString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.s_command_center", entity.getCommandSenderName().toUpperCase()), width / 2, height / 4 - 40, 0xffffff);
        nameScreen.drawTextBox();
        drawString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.6level_f_s", entity.getLevel()), (width / 2 - 100) + k, height / 4 + 28 + byte0, 0xff8d13);
        drawString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.6next_lvl_f_s_3_f_s", entity.getTotalDamage(), entity.getLevelDamage()), width / 2 + 2 + k, height / 4 + 28 + byte0, 0xff8d13);
        // 1.2.5 showed whole numbers: health, attack strength and "speed" as moveSpeed * 100 - 50.
        drawString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.6health_f_s_3_f_s", MathHelper.ceiling_float_int(entity.getHealth()), MathHelper.ceiling_float_int(entity.getMaxHealth())), (width / 2 - 100) + k, height / 4 + 43 + byte0, 0xff8d13);
        drawString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.6experience_f_s", entity.getExperience()), width / 2 + 2 + k, height / 4 + 43 + byte0, 0xff8d13);
        drawString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.6attack_f_s", (int) entity.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue()), (width / 2 - 100) + k, height / 4 + 58 + byte0, 0xff8d13);
        drawString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.6speed_f_s", getLegacySpeedRating()), width / 2 + 2 + k, height / 4 + 58 + byte0, 0xff8d13);
        drawCenteredString(fontRendererObj, "\u00a73" + entity.getLevelName(), width / 2 + 2 + k, height / 4 + 73 + byte0, 0xff8d13);
        drawCenteredString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.7attack_6_f_s_6_7defense_6_f_s_6_7healing_6_f_s", entity.getSkillAttack(), entity.getSkillDefend(), entity.getSkillHealing(), entity.getSkillSpeed()),
                width / 2 + 2 + k, height / 4 + 90 + byte0, 0xff8d13);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    /**
     * The 1.2.5 speed rating ({@code moveSpeed * 100 - 50}). Pets store the 1.7.10 movement attribute, which is
     * {@code sqrt(0.1 * moveSpeed)}; the sugar cane boost is left out as 1.2.5 did.
     */
    private int getLegacySpeedRating() {
        double attribute = entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getBaseValue();
        double legacy = attribute * attribute / 0.1D;
        if (entity.getSpeedBoost() > 0) {
            legacy -= 0.5D;
        }
        return (int) (legacy * 100.0D) - 50;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
