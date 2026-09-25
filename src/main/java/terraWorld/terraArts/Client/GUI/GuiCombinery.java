package terraWorld.terraArts.Client.GUI;

import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;
import terraWorld.terraArts.API.CombineryRecipe;
import terraWorld.terraArts.API.TAApi;
import terraWorld.terraArts.Common.Tile.TileEntityTACombiner;
import terraWorld.terraArts.Network.TAPacketIMSG;

/** TerraArts' original Tinker's Table screen, with the combine action routed through RiftFlux. */
public final class GuiCombinery extends GuiContainer {
    public static final int TABLE_CLOTH_COLOR = 0xAB3838;
    public static final int EXPERIENCE_ORB_X = 50;
    public static final int EXPERIENCE_ORB_Y = 64;
    public static final int LEVEL_TEXT_X = 70;
    public static final int LEVEL_TEXT_Y = 68;
    private static final ResourceLocation DISPENSER_TEXTURE =
            new ResourceLocation("minecraft", "textures/gui/container/dispenser.png");
    private static final ResourceLocation FURNACE_TEXTURE =
            new ResourceLocation("minecraft", "textures/gui/container/furnace.png");
    private static final ResourceLocation EXPERIENCE_ORB_TEXTURE =
            new ResourceLocation("minecraft", "textures/entity/experience_orb.png");
    private final TileEntityTACombiner combiner;
    private float renderPartialTicks;

    public GuiCombinery(Container container, TileEntity tile) {
        super(container);
        this.combiner = (TileEntityTACombiner) tile;
    }

    @Override
    public void initGui() {
        super.initGui();
        buttonList.add(new CombineButton(0, guiLeft + 48, guiTop + 42, 80, 20,
                StatCollector.translateToLocal("gui.terraarts.combiner.combine")));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        renderPartialTicks = partialTicks;
        if (!buttonList.isEmpty()) {
            ((GuiButton) buttonList.get(0)).enabled = canCombine();
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 0 && canCombine()) {
            RFNetwork.CH.sendToServer(new TAPacketIMSG(TAPacketIMSG.COMBINE));
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        applyTableClothTint();
        mc.getTextureManager().bindTexture(DISPENSER_TEXTURE);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

        // GuiCommon masks the dispenser's native 3x3 grid from the center of
        // this screen. Without these panels, its slot frames show through the
        // Tinker's Table arrows and button.
        drawTexturedModalRect(guiLeft + 60, guiTop + 16, 6, 6, 28, 54);
        drawTexturedModalRect(guiLeft + 88, guiTop + 16, 6, 6, 28, 54);

        // TerraArts uses the furnace arrow artwork between the three table
        // slots; the output-side arrow is intentionally mirrored.
        applyTableClothTint();
        mc.getTextureManager().bindTexture(FURNACE_TEXTURE);
        drawTexturedModalRect(guiLeft + 56, guiTop + 22, 176, 14, 24, 17);
        drawMirroredArrow(guiLeft + 98, guiTop + 22);

        // Match DummyCore's GuiCommon slot-frame pass for every table and
        // player-inventory slot.
        applyTableClothTint();
        mc.getTextureManager().bindTexture(DISPENSER_TEXTURE);
        for (Object value : inventorySlots.inventorySlots) {
            if (!(value instanceof Slot)) {
                continue;
            }
            Slot slot = (Slot) value;
            if (slot.xDisplayPosition < 0 || slot.yDisplayPosition < 0
                    || slot.xDisplayPosition + 18 > xSize
                    || slot.yDisplayPosition + 18 > ySize) {
                continue;
            }
            drawTexturedModalRect(guiLeft + slot.xDisplayPosition - 1,
                    guiTop + slot.yDisplayPosition - 1, 7, 83, 18, 18);
        }
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void applyTableClothTint() {
        GL11.glColor4f(
                (TABLE_CLOTH_COLOR >> 16 & 255) / 255.0F,
                (TABLE_CLOTH_COLOR >> 8 & 255) / 255.0F,
                (TABLE_CLOTH_COLOR & 255) / 255.0F,
                1.0F
        );
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        boolean canCombine = canCombine();
        zLevel = 1.0F;
        fontRendererObj.drawString(
                StatCollector.translateToLocal("gui.terraarts.combiner.title"),
                52, 4, 0xFFFFFF);

        float max = 255.0F;
        float phase = (mc.thePlayer.ticksExisted + renderPartialTicks) / 2.0F;
        float red = (int) ((MathHelper.sin(phase) + 1.0F) * 0.5F * max);
        float green = max;
        float blue = (int) ((MathHelper.sin(phase + 4.1887903F) + 1.0F) * 0.1F * max);

        if (hasValidRecipe()) {
            mc.getTextureManager().bindTexture(EXPERIENCE_ORB_TEXTURE);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, 1.0F);
            GL11.glScalef(0.25F, 0.25F, 0.25F);
            if (canCombine) {
                GL11.glColor3f(red / 256.0F, green / 256.0F, blue / 256.0F);
            } else {
                GL11.glColor3f(red / 896.0F, green / 896.0F, blue / 896.0F);
            }
            drawTexturedModalRect(EXPERIENCE_ORB_X * 4, EXPERIENCE_ORB_Y * 4, 0, 64, 64, 64);
            GL11.glPopMatrix();
        }

        CombineryRecipe recipe = recipe();
        if (recipe != null) {
            boolean blendEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
            float timeIndex = (float) (mc.theWorld.getWorldTime() % 20L);
            if (timeIndex >= 10.0F) {
                timeIndex = 10.0F - (float) (mc.theWorld.getWorldTime() % 20L - 10L);
            }
            float pulse = timeIndex / 10.0F;
            GL11.glColor4f(pulse, pulse, pulse, 1.0F);
            drawItemStack(recipe.result, 81, 23, "");
            if (!blendEnabled) {
                GL11.glDisable(GL11.GL_BLEND);
            }
            int costColor = canCombine
                    ? getExperienceTextColor(mc.thePlayer.ticksExisted + renderPartialTicks)
                    : 0xFF4444;
            fontRendererObj.drawStringWithShadow(
                    StatCollector.translateToLocalFormatted(
                            "gui.terraarts.combiner.levels", recipe.recCost),
                    LEVEL_TEXT_X, LEVEL_TEXT_Y, costColor);
        }

        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        zLevel = 0.0F;
    }

    public static int getExperienceTextColor(float ticks) {
        float max = 255.0F;
        float phase = ticks / 2.0F;
        int red = (int) ((MathHelper.sin(phase) + 1.0F) * 0.5F * max);
        int green = (int) max;
        int blue = (int) ((MathHelper.sin(phase + 4.1887903F) + 1.0F) * 0.1F * max);
        return red << 16 | green << 8 | blue;
    }

    private CombineryRecipe recipe() {
        return combiner.getStackInSlot(2) == null
                ? TAApi.getRecipeByCP(combiner.getStackInSlot(0), combiner.getStackInSlot(1))
                : null;
    }

    private boolean canCombine() {
        CombineryRecipe recipe = recipe();
        return recipe != null && (mc.thePlayer.capabilities.isCreativeMode
                || mc.thePlayer.experienceLevel >= recipe.recCost);
    }

    private boolean hasValidRecipe() {
        return recipe() != null;
    }

    private void drawItemStack(ItemStack stack, int x, int y, String text) {
        FontRenderer font = stack == null ? null : stack.getItem().getFontRenderer(stack);
        if (font == null) {
            font = fontRendererObj;
        }
        itemRender.renderWithColor = false;
        itemRender.renderItemAndEffectIntoGUI(font, mc.getTextureManager(), stack, x, y);
        itemRender.renderItemOverlayIntoGUI(font, mc.getTextureManager(), stack, x, y, text);
        itemRender.renderWithColor = true;
    }

    private void drawMirroredArrow(int x, int y) {
        final float scale = 1.0F / 256.0F;
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + 17, zLevel, 200.0F * scale, 31.0F * scale);
        tessellator.addVertexWithUV(x + 24, y + 17, zLevel, 176.0F * scale, 31.0F * scale);
        tessellator.addVertexWithUV(x + 24, y, zLevel, 176.0F * scale, 14.0F * scale);
        tessellator.addVertexWithUV(x, y, zLevel, 200.0F * scale, 14.0F * scale);
        tessellator.draw();
    }

    /** The combine action uses the same dark-red tint as the Hellforge UI. */
    private static final class CombineButton extends GuiButton {
        private CombineButton(int id, int x, int y, int width, int height, String text) {
            super(id, x, y, width, height, text);
        }

        @Override
        public void drawButton(Minecraft minecraft, int mouseX, int mouseY) {
            if (!visible) {
                return;
            }

            field_146123_n = mouseX >= xPosition && mouseY >= yPosition
                    && mouseX < xPosition + width && mouseY < yPosition + height;
            int configuredRed = ModConfig.rpgInventoryHellforgeGuiColor & 0xFFFFFF;
            int background = enabled
                    ? lighten(configuredRed, field_146123_n ? 2.05F : 1.75F)
                    : configuredRed;
            int border = 0x260808;
            int textColor = enabled ? 0xFFFFFF : 0xA0A0A0;

            drawRect(xPosition, yPosition, xPosition + width, yPosition + height, 0xFF000000 | border);
            drawRect(xPosition + 1, yPosition + 1, xPosition + width - 1,
                    yPosition + height - 1, 0xFF000000 | background);
            drawCenteredString(minecraft.fontRenderer, displayString,
                    xPosition + width / 2, yPosition + (height - 8) / 2, textColor);
        }

        private static int lighten(int color, float amount) {
            int red = Math.min(255, (int) (((color >> 16) & 255) * amount));
            int green = Math.min(255, (int) (((color >> 8) & 255) * amount));
            int blue = Math.min(255, (int) ((color & 255) * amount));
            return red << 16 | green << 8 | blue;
        }
    }
}
