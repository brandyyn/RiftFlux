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
        buttonList.add(new GuiButton(2, width / 2 - 100, height / 4 + 108 + byte0, 98, 20, "§6XX§f FIGHT §6XX"));
        buttonList.add(new GuiButton(3, width / 2 + 2, height / 4 + 108 + byte0, 98, 20, "§6|| §f STAY §6||"));
        buttonList.add(new GuiButton(4, width / 2 - 100, height / 4 + 128 + byte0, 98, 20, "§6<<§f WANDER §6>>"));
        buttonList.add(new GuiButton(5, width / 2 + 2, height / 4 + 128 + byte0, 98, 20, "§6-[§f TRAIN §6]-"));
        saveButton = new GuiButton(0, width / 2 - 100, height / 4 + 158 + byte0, 98, 20, "Save");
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
        drawCenteredString(fontRendererObj, entity.getCommandSenderName().toUpperCase() + " COMMAND CENTER", width / 2, height / 4 - 40, 0xffffff);
        nameScreen.drawTextBox();
        drawString(fontRendererObj, "§6LEVEL  §f" + entity.getLevel(), (width / 2 - 100) + k, height / 4 + 28 + byte0, 0xff8d13);
        drawString(fontRendererObj, "§6NEXT LVL  §f" + entity.getTotalDamage() + "§3/§f" + entity.getLevelDamage(), width / 2 + 2 + k, height / 4 + 28 + byte0, 0xff8d13);
        // 1.2.5 showed whole numbers: health, attack strength and "speed" as moveSpeed * 100 - 50.
        drawString(fontRendererObj, "§6HEALTH  §f" + MathHelper.ceiling_float_int(entity.getHealth()) + "§3/§f" + MathHelper.ceiling_float_int(entity.getMaxHealth()), (width / 2 - 100) + k, height / 4 + 43 + byte0, 0xff8d13);
        drawString(fontRendererObj, "§6EXPERIENCE  §f" + entity.getExperience(), width / 2 + 2 + k, height / 4 + 43 + byte0, 0xff8d13);
        drawString(fontRendererObj, "§6ATTACK  §f" + (int) entity.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue(), (width / 2 - 100) + k, height / 4 + 58 + byte0, 0xff8d13);
        drawString(fontRendererObj, "§6SPEED  §f" + getLegacySpeedRating(), width / 2 + 2 + k, height / 4 + 58 + byte0, 0xff8d13);
        drawCenteredString(fontRendererObj, "§3" + entity.getLevelName(), width / 2 + 2 + k, height / 4 + 73 + byte0, 0xff8d13);
        drawCenteredString(fontRendererObj, "§7ATTACK §6[§f" + entity.getSkillAttack() + "§6]  §7DEFENSE §6[§f" + entity.getSkillDefend()
                        + "§6]  §7HEALING §6[§f" + entity.getSkillHealing() + "§6]  §7SPEED §6[§f" + entity.getSkillSpeed() + "§6]",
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
