package com.voidsrift.riftflux.legendgear.locallooks.client;

import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksContent;
import com.voidsrift.riftflux.net.MsgRequestLocalLooksTrophies;
import com.voidsrift.riftflux.net.RFNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

/** Lists skins collected from killed players on this server. */
public final class TrophySkinScreen extends GuiScreen {
    private static final ResourceLocation MISSING_SKIN =
            new ResourceLocation("locallooks", "textures/gui/missing_skin.png");

    private final boolean offhand;
    private final List<Entry> entries = new ArrayList<Entry>();
    private TrophyList list;
    private GuiButton selectButton;
    private int expected = -1;
    private int selected = -1;

    public TrophySkinScreen(boolean offhand) {
        this.offhand = offhand;
    }

    private static TrophySkinScreen current() {
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        return screen instanceof TrophySkinScreen ? (TrophySkinScreen) screen : null;
    }

    public static void receiveCount(int count) {
        TrophySkinScreen screen = current();
        if (screen != null) {
            screen.clearEntries();
            screen.expected = count;
        }
    }

    public static void receiveTrophy(String victimName, String url, boolean slimArms, byte[] skinBytes) {
        TrophySkinScreen screen = current();
        if (screen != null) {
            screen.entries.add(new Entry(victimName, url, slimArms, skinBytes, screen.entries.size()));
        }
    }

    @Override
    public void initGui() {
        this.list = new TrophyList(this.mc, this.width, this.height);
        this.selectButton = new GuiButton(1, this.width / 2 + 10, this.height - 48, 120, 20,
                StatCollector.translateToLocal("gui.locallooks.select"));
        this.buttonList.add(new GuiButton(0, this.width / 2 - 130, this.height - 48, 120, 20,
                StatCollector.translateToLocal("gui.done")));
        this.buttonList.add(this.selectButton);
        if (this.expected < 0 && RFNetwork.CH != null) {
            RFNetwork.CH.sendToServer(new MsgRequestLocalLooksTrophies(this.offhand));
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (this.selectButton != null) {
            this.selectButton.enabled = this.selected >= 0 && this.selected < this.entries.size();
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
        } else if (button.id == 1 && this.selected >= 0 && this.selected < this.entries.size()) {
            Entry entry = this.entries.get(this.selected);
            this.mc.displayGuiScreen(new LookCustomizationScreen(
                    this.offhand, entry.url, entry.slimArms, entry.skinBytes));
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (this.list != null && button == 0) {
            int index = this.list.slotAt(mouseX, mouseY);
            if (index >= 0 && index < this.entries.size()) {
                this.selected = index;
            }
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onGuiClosed() {
        this.clearEntries();
    }

    private void clearEntries() {
        for (Entry entry : this.entries) {
            entry.close();
        }
        this.entries.clear();
        this.selected = -1;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        LocalLooksGuiRender.drawTiled(LocalSkinSelectionScreen.BACKGROUND_LOCATION, this.width, this.height);
        if (this.list != null) {
            this.list.drawScreen(mouseX, mouseY, partialTicks);
        }
        this.drawCenteredString(this.fontRendererObj,
                StatCollector.translateToLocal("gui.locallooks.trophies"),
                this.width / 2,
                8,
                0xFFFFFF);
        if (this.expected == 0) {
            this.drawCenteredString(this.fontRendererObj,
                    StatCollector.translateToLocal("gui.locallooks.trophies_empty"),
                    this.width / 2,
                    this.height / 2 - 20,
                    0xA0A0A0);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private final class TrophyList extends GuiSlot {
        private TrophyList(Minecraft minecraft, int width, int height) {
            super(minecraft, width, height, 30, height - 55 + 4, 70);
            this.setShowSelectionBox(true);
        }

        private int slotAt(int mouseX, int mouseY) {
            return this.func_148124_c(mouseX, mouseY);
        }

        @Override
        protected int getSize() {
            return TrophySkinScreen.this.entries.size();
        }

        @Override
        protected void elementClicked(int index, boolean doubleClick, int mouseX, int mouseY) {
            TrophySkinScreen.this.selected = index;
        }

        @Override
        protected boolean isSelected(int index) {
            return index == TrophySkinScreen.this.selected;
        }

        @Override
        protected void drawBackground() {
            LocalLooksGuiRender.drawTiled(LocalSkinSelectionScreen.BACKGROUND_LOCATION, this.width, this.height);
        }

        @Override
        protected void drawSlot(int index, int left, int top, int height, Tessellator tessellator,
                int mouseX, int mouseY) {
            if (index >= 0 && index < TrophySkinScreen.this.entries.size()) {
                TrophySkinScreen.this.entries.get(index).draw(left, top);
            }
        }
    }

    private static final class Entry {
        private final String victimName;
        private final String url;
        private final boolean slimArms;
        private final byte[] skinBytes;
        private final ResourceLocation location;
        private DynamicTexture texture;

        private Entry(String victimName, String url, boolean slimArms, byte[] skinBytes, int index) {
            this.victimName = victimName;
            this.url = url;
            this.slimArms = slimArms;
            this.skinBytes = skinBytes;
            this.location = new ResourceLocation("riftflux", "locallooks/trophy_" + index);
            // Byte-backed skins get a thumbnail. URL skins are only downloaded
            // once chosen, through the mirror preview.
            if (skinBytes != null) {
                try {
                    BufferedImage image = LocalLooksSkinClient.prepareSkinImage(
                            ImageIO.read(new ByteArrayInputStream(skinBytes)));
                    if (image != null && LocalLooksContent.isSupportedSkinSize(image.getWidth(), image.getHeight())) {
                        this.texture = new DynamicTexture(image);
                        Minecraft.getMinecraft().renderEngine.loadTexture(this.location, this.texture);
                    }
                } catch (Exception ignored) {
                    this.texture = null;
                }
            }
        }

        private void draw(int left, int top) {
            LocalLooksGuiRender.drawTexture(this.texture != null ? this.location : MISSING_SKIN,
                    left, top, 64, 64, 1.0F);
            Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(this.victimName, left + 70, top + 8, 0xFFFFFF);
            if (this.texture == null) {
                Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(
                        StatCollector.translateToLocal("gui.locallooks.trophy_web_skin"), left + 70, top + 28, 0xA0A0A0);
            }
        }

        private void close() {
            if (this.texture != null) {
                Minecraft.getMinecraft().renderEngine.deleteTexture(this.location);
            }
        }
    }
}
