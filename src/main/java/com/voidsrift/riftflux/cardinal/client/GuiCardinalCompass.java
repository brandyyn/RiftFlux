package com.voidsrift.riftflux.cardinal.client;

import com.voidsrift.riftflux.cardinal.CardinalCommand;
import com.voidsrift.riftflux.cardinal.CardinalCompassPacket;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

/**
 * Compass rose of the Overworld's Cardinal Biomes sectors (north up). Clicking a lane lists the biomes that can spawn
 * there; the buttons list ocean biomes (never restricted) and land biomes that only appear in random lanes and the
 * centre.
 */
final class GuiCardinalCompass extends GuiScreen {
    private static final int[] GROUP_COLORS = {
            0xA05CFF, 0xBFE8FF, 0xD9773A, 0x7CD13A, 0x3FA88C, 0x3E9E3E, 0x9A8F80,
            0xE04A6A, 0xE0C040, 0x4A7AE0, 0xE08AD0, 0x60D0E0
    };
    private static final int RANDOM_COLOR = 0x707070;
    private static final int SELECT_SEAS = -10;
    private static final int SELECT_LANE_ONLY = -11;
    private static final int BUTTON_SEAS = 0;
    private static final int BUTTON_LANE_ONLY = 1;
    private static final int BUTTON_DONE = 2;
    private static final int ROW_HEIGHT = 10;
    /** Radians left empty between wedges so lanes read as separate. */
    private static final double WEDGE_GAP = 0.025D;

    private final CardinalCompassPacket data;
    private int selection;
    private int scroll;

    private int centerX;
    private int centerY;
    private int radius;
    private int innerRadius;
    private int listLeft;
    private int listRight;
    private int listTop;
    private int listBottom;

    GuiCardinalCompass(CardinalCompassPacket data) {
        this.data = data;
        this.selection = data.playerSector >= 0 ? data.playerSector : CardinalCompassPacket.SECTOR_CENTRE;
    }

    @Override
    public void initGui() {
        radius = Math.max(40, Math.min(80, (height - 80) / 2));
        innerRadius = Math.max(10, radius / 4);
        centerX = Math.max(radius + 70, width / 4);
        centerY = height / 2 - 4;
        listLeft = centerX + radius + 74;
        listRight = width - 12;
        listTop = 40;
        listBottom = height - 50;
        buttonList.clear();
        int buttonY = Math.min(height - 26, centerY + radius + 22);
        buttonList.add(new GuiButton(BUTTON_SEAS, centerX - 102, buttonY, 100, 20,
                I18n.format("gui.riftflux.cardinal.button.seas")));
        buttonList.add(new GuiButton(BUTTON_LANE_ONLY, centerX + 2, buttonY, 100, 20,
                I18n.format("gui.riftflux.cardinal.button.lane_only")));
        buttonList.add(new GuiButton(BUTTON_DONE, width - 112, height - 26, 100, 20, I18n.format("gui.done")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == BUTTON_SEAS) {
            select(SELECT_SEAS);
        } else if (button.id == BUTTON_LANE_ONLY) {
            select(SELECT_LANE_ONLY);
        } else if (button.id == BUTTON_DONE) {
            mc.displayGuiScreen(null);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        if (button != 0) {
            return;
        }
        int hit = sectorAt(mouseX, mouseY);
        if (hit != Integer.MIN_VALUE) {
            select(hit);
        }
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scroll += wheel > 0 ? -3 : 3;
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private void select(int value) {
        selection = value;
        scroll = 0;
    }

    /** Sector under the mouse, SECTOR_CENTRE inside the centre disc, MIN_VALUE outside the rose. */
    private int sectorAt(int mouseX, int mouseY) {
        double dx = mouseX - centerX;
        double dy = mouseY - centerY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        if (distance > radius) {
            return Integer.MIN_VALUE;
        }
        if (distance < innerRadius) {
            return CardinalCompassPacket.SECTOR_CENTRE;
        }
        int count = data.sectorGroups.length;
        double angle = Math.atan2(dx, -dy);
        int sector = (int) Math.floor(angle * count / (Math.PI * 2.0D) + 0.5D) % count;
        return sector < 0 ? sector + count : sector;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, I18n.format("gui.riftflux.cardinal.title"), width / 2, 8, 0xFFFFFF);
        drawCenteredString(fontRendererObj, playerLine(), width / 2, 20, 0xC0C0C0);

        int hover = sectorAt(mouseX, mouseY);
        drawRose(hover);
        drawLabels();
        drawList();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private String playerLine() {
        if (data.playerSector == CardinalCompassPacket.SECTOR_ELSEWHERE) {
            return I18n.format("gui.riftflux.cardinal.elsewhere");
        }
        if (data.playerSector == CardinalCompassPacket.SECTOR_CENTRE) {
            return I18n.format("text.riftflux.cardinal.here_center");
        }
        return I18n.format("text.riftflux.cardinal.here", direction(data.playerSector), laneName(data.playerSector));
    }

    private void drawRose(int hover) {
        int count = data.sectorGroups.length;
        double step = Math.PI * 2.0D / count;
        int segments = Math.max(4, 64 / count);
        Tessellator tessellator = Tessellator.instance;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        tessellator.startDrawing(GL11.GL_TRIANGLES);
        for (int sector = 0; sector < count; sector++) {
            int alpha = sector == selection ? 0xF0 : sector == hover ? 0xC0 : 0x90;
            tessellator.setColorRGBA_I(sectorColor(sector), alpha);
            double start = (sector - 0.5D) * step + WEDGE_GAP;
            double end = (sector + 0.5D) * step - WEDGE_GAP;
            for (int segment = 0; segment < segments; segment++) {
                double a0 = start + (end - start) * segment / segments;
                double a1 = start + (end - start) * (segment + 1) / segments;
                quad(tessellator, a0, a1, innerRadius + 1, radius);
            }
        }
        int centreAlpha = selection == CardinalCompassPacket.SECTOR_CENTRE ? 0xF0
                : hover == CardinalCompassPacket.SECTOR_CENTRE ? 0xC0 : 0x90;
        tessellator.setColorRGBA_I(0x303030, centreAlpha);
        for (int segment = 0; segment < 32; segment++) {
            double a0 = Math.PI * 2.0D * segment / 32;
            double a1 = Math.PI * 2.0D * (segment + 1) / 32;
            quad(tessellator, a0, a1, 0, innerRadius);
        }
        if (data.playerSector != CardinalCompassPacket.SECTOR_ELSEWHERE) {
            // Minecraft yaw 180 faces north (-Z); the rose is drawn north-up and clockwise.
            double facing = Math.toRadians(mc.thePlayer.rotationYaw - 180.0F);
            tessellator.setColorRGBA_I(0xFFFFFF, 0xFF);
            triangle(tessellator, point(facing, innerRadius - 2), point(facing + 2.5D, 4), point(facing - 2.5D, 4));
        }
        tessellator.draw();
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void quad(Tessellator tessellator, double a0, double a1, double inner, double outer) {
        double[] p0 = point(a0, inner);
        double[] p1 = point(a0, outer);
        double[] p2 = point(a1, outer);
        double[] p3 = point(a1, inner);
        triangle(tessellator, p0, p1, p2);
        triangle(tessellator, p0, p2, p3);
    }

    /** Emits both windings so the shape shows whatever the current face-culling state is. */
    private static void triangle(Tessellator tessellator, double[] a, double[] b, double[] c) {
        tessellator.addVertex(a[0], a[1], 0.0D);
        tessellator.addVertex(b[0], b[1], 0.0D);
        tessellator.addVertex(c[0], c[1], 0.0D);
        tessellator.addVertex(a[0], a[1], 0.0D);
        tessellator.addVertex(c[0], c[1], 0.0D);
        tessellator.addVertex(b[0], b[1], 0.0D);
    }

    /** Screen point at a compass angle (clockwise from north) and distance from the rose centre. */
    private double[] point(double angle, double distance) {
        return new double[]{centerX + Math.sin(angle) * distance, centerY - Math.cos(angle) * distance};
    }

    private void drawLabels() {
        int count = data.sectorGroups.length;
        double step = Math.PI * 2.0D / count;
        for (int sector = 0; sector < count; sector++) {
            double angle = sector * step;
            double[] inside = point(angle, (innerRadius + radius) / 2.0D);
            String direction = direction(sector);
            fontRendererObj.drawStringWithShadow(direction, (int) inside[0] - fontRendererObj.getStringWidth(direction) / 2,
                    (int) inside[1] - 4, 0xFFFFFF);

            String name = fontRendererObj.trimStringToWidth(laneName(sector), 66);
            double[] outside = point(angle, radius + 6);
            double sin = Math.sin(angle);
            int textWidth = fontRendererObj.getStringWidth(name);
            int x = sin > 0.2D ? (int) outside[0] : sin < -0.2D ? (int) outside[0] - textWidth : (int) outside[0] - textWidth / 2;
            int y = (int) (outside[1] - 4 - Math.cos(angle) * 4);
            int color = sector == selection ? 0xFFFF55 : 0xFFFFFF;
            fontRendererObj.drawStringWithShadow(name, x, y, color);
        }
    }

    private void drawList() {
        drawRect(listLeft - 6, listTop - 6, listRight + 6, listBottom + 6, 0xA0000000);
        String title;
        String note;
        String[] entries;
        int titleColor = 0xFFFF55;
        if (selection == SELECT_SEAS) {
            entries = data.seaBiomes;
            title = I18n.format("gui.riftflux.cardinal.seas", entries.length);
            note = I18n.format("gui.riftflux.cardinal.seas_note");
        } else if (selection == SELECT_LANE_ONLY) {
            entries = data.laneOnlyBiomes;
            title = I18n.format("gui.riftflux.cardinal.lane_only", entries.length);
            note = I18n.format("gui.riftflux.cardinal.lane_only_note");
        } else if (selection == CardinalCompassPacket.SECTOR_CENTRE) {
            entries = data.laneOnlyBiomes;
            title = I18n.format("gui.riftflux.cardinal.centre");
            note = I18n.format("gui.riftflux.cardinal.any_note");
        } else if (data.sectorGroups[selection] < 0) {
            entries = data.laneOnlyBiomes;
            title = I18n.format("gui.riftflux.cardinal.random", direction(selection));
            note = I18n.format("gui.riftflux.cardinal.any_note");
        } else {
            int group = data.sectorGroups[selection];
            entries = data.groupBiomes[group];
            title = I18n.format("gui.riftflux.cardinal.group", direction(selection), data.groupNames[group], entries.length);
            note = I18n.format("gui.riftflux.cardinal.group_note");
            titleColor = groupColor(group);
        }

        int width = listRight - listLeft;
        int y = listTop;
        fontRendererObj.drawStringWithShadow(fontRendererObj.trimStringToWidth(title, width - 50), listLeft, y, titleColor);
        y += ROW_HEIGHT + 2;
        for (Object line : fontRendererObj.listFormattedStringToWidth(note, width)) {
            fontRendererObj.drawStringWithShadow((String) line, listLeft, y, 0xA0A0A0);
            y += ROW_HEIGHT;
        }
        y += 4;

        List<?> footer = fontRendererObj.listFormattedStringToWidth(I18n.format("gui.riftflux.cardinal.post_gen"), width);
        int footerTop = listBottom - footer.size() * ROW_HEIGHT;
        int visibleRows = Math.max(1, (footerTop - 4 - y) / ROW_HEIGHT);
        scroll = Math.max(0, Math.min(scroll, entries.length - visibleRows));
        for (int row = 0; row < visibleRows && scroll + row < entries.length; row++) {
            fontRendererObj.drawString(fontRendererObj.trimStringToWidth(entries[scroll + row], width), listLeft,
                    y + row * ROW_HEIGHT, 0xE0E0E0);
        }
        if (entries.length > visibleRows) {
            String more = I18n.format("gui.riftflux.cardinal.scroll", scroll + 1,
                    Math.min(entries.length, scroll + visibleRows), entries.length);
            fontRendererObj.drawString(more, listRight - fontRendererObj.getStringWidth(more), listTop, 0x808080);
        }
        int footerY = footerTop;
        for (Object line : footer) {
            fontRendererObj.drawString((String) line, listLeft, footerY, 0x808080);
            footerY += ROW_HEIGHT;
        }
    }

    private String direction(int sector) {
        return CardinalCommand.direction(sector, data.sectorGroups.length);
    }

    private String laneName(int sector) {
        int group = data.sectorGroups[sector];
        return group < 0 ? I18n.format("text.riftflux.cardinal.random") : data.groupNames[group];
    }

    private int sectorColor(int sector) {
        int group = data.sectorGroups[sector];
        return group < 0 ? RANDOM_COLOR : groupColor(group);
    }

    private static int groupColor(int group) {
        return GROUP_COLORS[group % GROUP_COLORS.length];
    }
}
