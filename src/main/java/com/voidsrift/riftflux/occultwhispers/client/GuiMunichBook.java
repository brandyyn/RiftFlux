package com.voidsrift.riftflux.occultwhispers.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public final class GuiMunichBook extends GuiScreen {
    private static final int PAGE_WIDTH = 256;
    private static final int PAGE_HEIGHT = 180;
    private static final ResourceLocation BROKEN = page("broken");
    private static final ResourceLocation[] PAGES = {page("0"), page("1"), page("2"), page("3"), page("4"), page("5")};
    private final boolean restored;
    private int index;
    private GuiButton previous;
    private GuiButton next;

    public GuiMunichBook(boolean restored) {
        this.restored = restored;
    }

    private static ResourceLocation page(String suffix) {
        return new ResourceLocation("riftflux", "textures/gui/occultwhispers/munich_" + suffix + ".png");
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        if (restored) {
            int y = (height + PAGE_HEIGHT) / 2 - 20;
            previous = new GuiButton(0, (width - PAGE_WIDTH) / 2 + 14, y, 24, 18, "<");
            next = new GuiButton(1, (width + PAGE_WIDTH) / 2 - 38, y, 24, 18, ">");
            buttonList.add(previous);
            buttonList.add(next);
            changePage(0);
        }
    }

    @Override
    protected void keyTyped(char character, int key) {
        if (key == mc.gameSettings.keyBindInventory.getKeyCode()) {
            mc.displayGuiScreen(null);
        } else if (restored && key == Keyboard.KEY_LEFT) changePage(-1);
        else if (restored && key == Keyboard.KEY_RIGHT) changePage(1);
        else super.keyTyped(character, key);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (restored && button.enabled) changePage(button == previous ? -1 : 1);
    }

    private void changePage(int direction) {
        index = Math.max(0, Math.min(PAGES.length - 1, index + direction));
        previous.enabled = index > 0;
        next.enabled = index < PAGES.length - 1;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float ticks) {
        drawDefaultBackground();
        GL11.glColor4f(1, 1, 1, 1);
        mc.getTextureManager().bindTexture(restored ? PAGES[index] : BROKEN);
        drawTexturedModalRect((width - PAGE_WIDTH) / 2, (height - PAGE_HEIGHT) / 2, 0, 0, PAGE_WIDTH, PAGE_HEIGHT);
        super.drawScreen(mouseX, mouseY, ticks);
    }
}
