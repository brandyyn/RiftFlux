package com.voidsrift.riftflux.morecreeps.client.gui;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import com.voidsrift.riftflux.morecreeps.entity.EntityGuineaPig;
import com.voidsrift.riftflux.morecreeps.entity.EntityHotdog;
import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageLevelUpGuineaPigSkill;
import com.voidsrift.riftflux.morecreeps.network.MessageLevelUpHotdogSkill;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.InventoryHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import org.lwjgl.input.Keyboard;

/** Skill training for tamed Guinea Pigs (costs wheat) and Hotdogs (costs bones). */
@SideOnly(Side.CLIENT)
public class GuiTamableEntityTraining extends GuiScreen {
    private final EntityCreepBaseOwnable entity;

    public GuiTamableEntityTraining(EntityCreepBaseOwnable entityIn) {
        entity = entityIn;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        int byte0 = -16;
        buttonList.add(new GuiButton(2, width / 2 - 110, height / 4 + 8 + byte0, 98, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.6_f_attack_6")));
        buttonList.add(new GuiButton(3, width / 2 + 12, height / 4 + 8 + byte0, 98, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.6_f_defense_6")));
        buttonList.add(new GuiButton(4, width / 2 - 110, height / 4 + 65 + byte0, 98, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.6_f_healing_6")));
        buttonList.add(new GuiButton(5, width / 2 + 12, height / 4 + 65 + byte0, 98, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.6_f_speed_6")));
        buttonList.add(new GuiButton(0, width / 2 - 100, height / 4 + 158 + byte0, 98, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.back_2")));
        buttonList.add(new GuiButton(1, width / 2 + 2, height / 4 + 158 + byte0, 98, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.done")));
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
                mc.displayGuiScreen(new GuiTamableEntity(entity));
                break;
            case 1:
                mc.displayGuiScreen(null);
                break;
            case 2:
                levelSkill("attack");
                break;
            case 3:
                levelSkill("defend");
                break;
            case 4:
                levelSkill("healing");
                break;
            case 5:
                levelSkill("speed");
                break;
            default:
                break;
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        for (Object object : buttonList) {
            GuiButton button = (GuiButton) object;
            switch (button.id) {
                case 2:
                    button.enabled = entity.getSkillAttack() < 5;
                    break;
                case 3:
                    button.enabled = entity.getSkillDefend() < 5;
                    break;
                case 4:
                    button.enabled = entity.getSkillHealing() < 5;
                    break;
                case 5:
                    button.enabled = entity.getSkillSpeed() < 5;
                    break;
                default:
                    break;
            }
        }

        int byte0 = -16;
        int k = 0;
        drawWorldBackground(1);
        drawCenteredString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.6_s_s_training", entity.getCommandSenderName()), width / 2, height / 4 - 40, 0xffffff);
        drawCenteredString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.f_s_level_3_s", GuiTamableEntityName.getTypeName(entity), entity.getLevel()), width / 2, height / 4 - 25, 0xffffff);
        drawString(fontRendererObj, buildStat(entity.getSkillAttack()), width / 2 - 107 + k, height / 4 + 38 + byte0, 0xff8d13);
        drawString(fontRendererObj, buildStat(entity.getSkillDefend()), width / 2 + 16 + k, height / 4 + 38 + byte0, 0xff8d13);
        drawString(fontRendererObj, buildStat(entity.getSkillHealing()), width / 2 - 107 + k, height / 4 + 95 + byte0, 0xff8d13);
        drawString(fontRendererObj, buildStat(entity.getSkillSpeed()), width / 2 + 16 + k, height / 4 + 95 + byte0, 0xff8d13);

        // 1.12.2 switched on entity.getName(), which is the pet's custom name once tamed, so these lines never
        // showed; the creature type decides them instead.
        if (entity instanceof EntityGuineaPig) {
            drawCenteredString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.fwheat_remaining_3_s", InventoryHelper.getItemCount(mc.thePlayer.inventory, Items.wheat)), width / 2 + 2 + k, height / 4 + 120 + byte0, 0xff8d13);
            drawCenteredString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.6each_level_costs_five_wheat"), width / 2 + 2 + k, height / 4 + 140 + byte0, 0xff8d13);
        } else if (entity instanceof EntityHotdog) {
            drawCenteredString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.fbones_remaining_3_s", InventoryHelper.getItemCount(mc.thePlayer.inventory, Items.bone)), width / 2 + 2 + k, height / 4 + 120 + byte0, 0xff8d13);
            drawCenteredString(fontRendererObj, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.6each_level_costs_five_bones"), width / 2 + 2 + k, height / 4 + 140 + byte0, 0xff8d13);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private static String buildStat(int level) {
        StringBuilder builder = new StringBuilder();
        for (int j = 0; j < level; j++) {
            builder.append("\u00a73(*) ");
        }
        for (int j = level; j < 5; j++) {
            builder.append("\u00a78(*) ");
        }
        return builder.toString().trim();
    }

    private void levelSkill(String skill) {
        int requiredLevel = entity.getRequiredLevelForSkill(skill);
        if (entity instanceof EntityGuineaPig) {
            if (!checkTraining(Items.wheat, requiredLevel, CreepsSounds.guineaPigNoWheatSound,
                    CreepsSounds.guineaPig5LevelSound, CreepsSounds.guineaPig10LevelSound,
                    CreepsSounds.guineaPig15LevelSound, CreepsSounds.guineaPig20LevelSound)) {
                return;
            }
            CreepsNetwork.CHANNEL.sendToServer(new MessageLevelUpGuineaPigSkill(entity.getEntityId(), skill));
            mc.thePlayer.playSound(CreepsSounds.guineaPigTrainSound, 1.0F, 1.0F);
        } else if (entity instanceof EntityHotdog) {
            if (!checkTraining(Items.bone, requiredLevel, CreepsSounds.hotdogNoBonesSound,
                    CreepsSounds.hotdog5LevelSound, CreepsSounds.hotdog10LevelSound,
                    CreepsSounds.hotdog15LevelSound, CreepsSounds.hotdog20LevelSound)) {
                return;
            }
            CreepsNetwork.CHANNEL.sendToServer(new MessageLevelUpHotdogSkill(entity.getEntityId(), skill));
            mc.thePlayer.playSound(CreepsSounds.hotdogTrainSound, 1.0F, 1.0F);
        }
    }

    /** Plays the refusal line and returns false when the player lacks five of {@code cost} or the pet's level is too low. */
    private boolean checkTraining(Item cost, int requiredLevel, String noItemSound,
                                  String level5Sound, String level10Sound, String level15Sound, String level20Sound) {
        // 1.2.5 order: the level requirement first, then the five wheat or bones.
        if (entity.getLevel() < requiredLevel) {
            switch (requiredLevel) {
                case 5:
                    mc.thePlayer.playSound(level5Sound, 1.0F, 1.0F);
                    break;
                case 10:
                    mc.thePlayer.playSound(level10Sound, 1.0F, 1.0F);
                    break;
                case 15:
                    mc.thePlayer.playSound(level15Sound, 1.0F, 1.0F);
                    break;
                case 20:
                    mc.thePlayer.playSound(level20Sound, 1.0F, 1.0F);
                    break;
                default:
                    break;
            }
            return false;
        }

        if (InventoryHelper.getItemCount(mc.thePlayer.inventory, cost) < 5) {
            mc.thePlayer.playSound(noItemSound, 1.0F, 1.0F);
            return false;
        }
        return true;
    }
}
