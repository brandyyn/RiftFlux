package com.voidsrift.riftflux.deepresonance.client;

import com.voidsrift.riftflux.deepresonance.DRColor;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** In-game manual. Page titles and text live in the lang file (riftflux.deepresonance.manual.<page>.title/.text). */
public class GuiManual extends GuiScreen {
    private static final String[] PAGES = {
            "ore", "crystals", "colors", "attributes", "radiation", "monitor", "frame", "generator", "collector",
            "controller", "rcl", "tank", "smelter", "purifier", "laser", "valve", "crystalizer", "pedestal"
    };
    private static final int W = 300;
    private static final int H = 210;
    private static final RenderItem ITEM_RENDER = new RenderItem();
    private static int lastPage;

    private int page = lastPage;
    private GuiButton prev;
    private GuiButton next;

    private static ItemStack icon(String page) {
        Object o;
        switch (page) {
            case "ore": o = DeepResonanceContent.ore; break;
            case "crystals": return new ItemStack(DeepResonanceContent.crystal, 1, DRColor.NATURAL);
            case "colors": return new ItemStack(DeepResonanceContent.crystal, 1, 14);
            case "attributes": return new ItemStack(DeepResonanceContent.crystal, 1, 11);
            case "radiation": o = DeepResonanceContent.poisonedDirt; break;
            case "monitor": o = DeepResonanceContent.radiationMonitor; break;
            case "frame": o = DeepResonanceContent.machineFrame; break;
            case "generator": o = DeepResonanceContent.generator; break;
            case "collector": o = DeepResonanceContent.collector; break;
            case "controller": o = DeepResonanceContent.controller; break;
            case "rcl": o = DeepResonanceContent.smelter; break;
            case "tank": o = DeepResonanceContent.tank; break;
            case "smelter": o = DeepResonanceContent.smelter; break;
            case "purifier": o = DeepResonanceContent.purifier; break;
            case "laser": o = DeepResonanceContent.laser; break;
            case "valve": o = DeepResonanceContent.valve; break;
            case "crystalizer": o = DeepResonanceContent.crystalizer; break;
            default: o = DeepResonanceContent.pedestal; break;
        }
        return o instanceof Block ? new ItemStack((Block) o) : new ItemStack((Item) o);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        int left = (width - W) / 2;
        int top = (height - H) / 2;
        prev = new GuiButton(0, left + 8, top + H - 26, 20, 20, "<");
        next = new GuiButton(1, left + W - 28, top + H - 26, 20, 20, ">");
        buttonList.add(prev);
        buttonList.add(next);
        updateButtons();
    }

    private void updateButtons() {
        prev.enabled = page > 0;
        next.enabled = page < PAGES.length - 1;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        page = Math.max(0, Math.min(PAGES.length - 1, page + (button.id == 0 ? -1 : 1)));
        lastPage = page;
        updateButtons();
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == 203 && page > 0) {
            actionPerformed(prev);
        } else if (key == 205 && page < PAGES.length - 1) {
            actionPerformed(next);
        } else {
            super.keyTyped(c, key);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int left = (width - W) / 2;
        int top = (height - H) / 2;
        drawRect(left, top, left + W, top + H, 0xF01A1426);
        drawRect(left + 2, top + 2, left + W - 2, top + H - 2, 0xF0282038);
        String key = "riftflux.deepresonance.manual." + PAGES[page];
        GL11.glPushMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.enableGUIStandardItemLighting();
        ITEM_RENDER.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), icon(PAGES[page]), left + 10, top + 8);
        RenderHelper.disableStandardItemLighting();
        GL11.glPopMatrix();
        fontRendererObj.drawStringWithShadow(StatCollector.translateToLocal(key + ".title"), left + 32, top + 12, 0xFFD27BFF);
        int y = top + 32;
        for (String paragraph : StatCollector.translateToLocal(key + ".text").split("\\\\n")) {
            @SuppressWarnings("unchecked")
            List<String> lines = fontRendererObj.listFormattedStringToWidth(paragraph, W - 20);
            for (String line : lines) {
                fontRendererObj.drawString(line, left + 10, y, 0xFFE8E0F0);
                y += 10;
            }
        }
        String counter = (page + 1) + " / " + PAGES.length;
        fontRendererObj.drawString(counter, left + (W - fontRendererObj.getStringWidth(counter)) / 2, top + H - 20, 0xFFB0A0C0);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
