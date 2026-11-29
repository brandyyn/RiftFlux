package com.voidsrift.riftflux.minecart.pattern.client;

import com.voidsrift.riftflux.minecart.pattern.ContainerPatternPress;
import com.voidsrift.riftflux.minecart.pattern.PatternColors;
import com.voidsrift.riftflux.net.MsgPatternChoice;
import com.voidsrift.riftflux.net.RFNetwork;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/**
 * Pattern Press screen. Arrows pick the pattern; the dye slot sets the pattern's colour (grey without one), shown on
 * the preview. Clicking the preview with a dye on the cursor tries that paint colour on the preview only.
 */
public class GuiPatternPress extends GuiContainer {
    private static final ResourceLocation TEXTURE = new ResourceLocation("riftflux", "textures/gui/pattern_press.png");
    private static int previewBase = 7;
    /** The pattern last picked, shown again when a press is next opened. */
    private static String lastPattern = "";
    /** Centre of the right-hand panel, for the title and pattern name. */
    private static final int PANEL_CENTRE = 128;

    private final ContainerPatternPress container;
    private final EntityPlayer player;
    private String pattern = "";

    public GuiPatternPress(EntityPlayer player, World world, int x, int y, int z) {
        super(new ContainerPatternPress(player, world, x, y, z));
        this.container = (ContainerPatternPress) inventorySlots;
        this.player = player;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        super.initGui();
        buttonList.add(new GuiButton(0, guiLeft + 7, guiTop + 58, 20, 20, "<"));
        buttonList.add(new GuiButton(1, guiLeft + 58, guiTop + 58, 20, 20, ">"));
        if (pattern.isEmpty() && !lastPattern.isEmpty() && PatternTextures.get(lastPattern) != null) {
            selectPattern(lastPattern);
        }
    }

    private void selectPattern(String chosen) {
        pattern = chosen;
        lastPattern = chosen;
        container.setPattern(chosen);
        RFNetwork.CH.sendToServer(new MsgPatternChoice(chosen));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        selectPattern(PatternTextures.cycle(pattern, button.id == 1));
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        int relX = x - guiLeft;
        int relY = y - guiTop;
        if (relX > 7 && relX < 78 && relY > 7 && relY < 56 && player.inventory.getItemStack() != null) {
            int dye = PatternColors.dyeIndex(player.inventory.getItemStack());
            if (dye >= 0) {
                previewBase = dye;
            }
        }
        super.mouseClicked(x, y, button);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = StatCollector.translateToLocal("tile.riftflux.pattern_press.name");
        fontRendererObj.drawString(title, PANEL_CENTRE - fontRendererObj.getStringWidth(title) / 2, 6, 0x404040);
        String name = pattern.isEmpty() ? StatCollector.translateToLocal("riftflux.pattern.none") : PatternTextures.displayName(pattern);
        fontRendererObj.drawString(name, PANEL_CENTRE - fontRendererObj.getStringWidth(name) / 2, 62, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(TEXTURE);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
        drawSlotHints();
        drawPreview(mouseX, mouseY);
    }

    /** Faded grey paper and dye icons in the empty input slots, showing what goes where. */
    private void drawSlotHints() {
        boolean dyeEmpty = !((Slot) inventorySlots.inventorySlots.get(ContainerPatternPress.DYE_SLOT)).getHasStack();
        boolean paintEmpty = !((Slot) inventorySlots.inventorySlots.get(ContainerPatternPress.PAINT_SLOT)).getHasStack();
        boolean paperEmpty = !((Slot) inventorySlots.inventorySlots.get(ContainerPatternPress.PAPER_SLOT)).getHasStack();
        if (!dyeEmpty && !paintEmpty && !paperEmpty) {
            return;
        }
        mc.getTextureManager().bindTexture(TextureMap.locationItemsTexture);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(0.55F, 0.55F, 0.55F, 0.45F);
        if (dyeEmpty) {
            drawTexturedModelRectFromIcon(guiLeft + 88, guiTop + 40, Items.dye.getIconFromDamage(8), 16, 16);
        }
        if (paintEmpty) {
            drawTexturedModelRectFromIcon(guiLeft + 88, guiTop + 22, Items.dye.getIconFromDamage(7), 16, 16);
        }
        if (paperEmpty) {
            drawTexturedModelRectFromIcon(guiLeft + 106, guiTop + 31, Items.paper.getIconFromDamage(0), 16, 16);
        }
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(GL11.GL_BLEND);
    }

    private void drawPreview(int mouseX, int mouseY) {
        float scale = 30.0F;
        float yaw = 90.0F + mouseX * 180.0F / width;
        float pitch = -30.0F + mouseY * 90.0F / height;
        GL11.glPushMatrix();
        GL11.glTranslatef(guiLeft + 42.0F, guiTop + 30.0F, 50.0F);
        GL11.glScalef(-scale, scale, scale);
        GL11.glTranslatef(0.0F, 0.35F, 0.0F);
        GL11.glRotatef(yaw, 0.0F, -1.0F, 0.0F);
        GL11.glRotatef(pitch, 1.0F, 0.0F, 0.0F);
        int paint = container.paintColor();
        PatternRenderer.render(null, paint >= 0 ? paint : previewBase, container.patternColor(), pattern);
        GL11.glPopMatrix();
    }
}
