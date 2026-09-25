package com.voidsrift.riftflux.legendgear.locallooks.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import java.awt.Desktop;
import java.io.File;

public final class LocalSkinSelectionScreen extends GuiScreen {
    private static final int FOLDER_REFRESH_INTERVAL_TICKS = 40;
    public static final ResourceLocation BACKGROUND_LOCATION =
            new ResourceLocation("locallooks", "textures/gui/background.png");
    private final boolean offhand;
    private SkinListWidget list;
    private GuiButton selectButton;
    private int folderRefreshTicks;

    public LocalSkinSelectionScreen(boolean offhand) {
        this.offhand = offhand;
    }

    @Override
    public void initGui() {
        this.list = new SkinListWidget(this.mc, this.width, this.height);
        this.selectButton = new GuiButton(2, this.width / 2 + 80, this.height - 48, 120, 20,
                StatCollector.translateToLocal("gui.locallooks.select"));
        this.buttonList.add(new GuiButton(0, this.width / 2 - 200, this.height - 48, 120, 20,
                StatCollector.translateToLocal("gui.done")));
        this.buttonList.add(new GuiButton(1, this.width / 2 - 60, this.height - 48, 120, 20,
                StatCollector.translateToLocal("gui.locallooks.open_folder")));
        this.buttonList.add(this.selectButton);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (this.list != null && ++this.folderRefreshTicks >= FOLDER_REFRESH_INTERVAL_TICKS) {
            this.folderRefreshTicks = 0;
            this.list.refreshIfChanged();
        }
        if (this.selectButton != null) {
            this.selectButton.enabled = this.list != null && this.list.hasSelection();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (this.mc.gameSettings.keyBindInventory.getKeyCode() == keyCode) {
            this.mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 0) {
            this.mc.displayGuiScreen(new LookCustomizationScreen(this.offhand));
        } else if (button.id == 1) {
            File folder = LocalLooksSkinClient.getSkinFolder();
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(folder);
                }
            } catch (Exception ignored) {
            }
            this.list.repopulate();
        } else if (button.id == 2 && this.list.hasSelection()) {
            this.mc.displayGuiScreen(new LookCustomizationScreen(this.offhand, this.list.getSelectedFile()));
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (this.list != null) {
            this.list.click(mouseX, mouseY, button);
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        LocalLooksGuiRender.drawTiled(BACKGROUND_LOCATION, this.width, this.height);
        if (this.list != null) {
            this.list.drawScreen(mouseX, mouseY, partialTicks);
        }
        this.drawCenteredString(this.fontRendererObj,
                StatCollector.translateToLocal("gui.locallooks.local_skin_selection"),
                this.width / 2,
                8,
                0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
