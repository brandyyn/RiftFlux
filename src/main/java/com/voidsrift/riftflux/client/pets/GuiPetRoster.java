package com.voidsrift.riftflux.client.pets;

import com.voidsrift.riftflux.Constants;
import com.voidsrift.riftflux.net.MsgPetRosterAction;
import com.voidsrift.riftflux.net.MsgPetPreviewRequest;
import com.voidsrift.riftflux.net.MsgPetRosterRequest;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.pets.ItemPetOcarina;
import com.voidsrift.riftflux.pets.PetBehaviorMode;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public final class GuiPetRoster extends GuiScreen {
    private static final ResourceLocation BOOK = new ResourceLocation(Constants.MODID, "textures/gui/pets/book_spread.png");
    private static final ResourceLocation POSITION_ICON = new ResourceLocation(Constants.MODID, "textures/gui/pets/pos_icon.png");
    private static final ResourceLocation HOME_ICON = new ResourceLocation(Constants.MODID, "textures/gui/pets/home_icon.png");
    private static final ResourceLocation COMMANDS = new ResourceLocation(Constants.MODID, "textures/gui/pets/command_buttons.png");
    private static final ResourceLocation CLOSE = new ResourceLocation(Constants.MODID, "textures/gui/pets/close_button.png");
    private static final ResourceLocation PICKUP_STAR = new ResourceLocation(Constants.MODID, "textures/gui/pickup_star.png");
    private static final int GUI_WIDTH = 296;
    private static final int GUI_HEIGHT = 180;
    private static final int VISIBLE_ROWS = 12;
    private static final int LIST_TOP = 24;
    private static final int LIST_HEIGHT = 130;
    private static final int ROW_HEIGHT = 11;
    private static final int[] NAME_COLORS = {
            0x000000, 0x0000AA, 0x00AA00, 0x00AAAA,
            0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
            0x555555, 0x5555FF, 0x55FF55, 0x55FFFF,
            0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF
    };
    private static final String[] PAW_MASK = {
            "  ##   ##  ",
            " #### #### ",
            " #### #### ",
            "##       ##",
            "##       ##",
            "   #####   ",
            "  #######  ",
            " ######### ",
            "  #######  ",
            "   #####   ",
            "           "
    };
    private static final int[][] EXTRA_PAWS = {
            {62, 54, 0}, {72, 64, 0}, {115, 78, 1},
            {47, 113, 3}, {57, 124, 3}, {113, 143, 2},
            {277, 71, 3}, {267, 81, 3}, {277, 111, 0}, {144, 149, 2}
    };
    private final GuiScreen parent;
    private UUID selectedUuid;
    private int scrollOffset;
    private GuiTextField radiusField;
    private GuiTextField nameField;
    private EntityLivingBase previewEntity;
    private UUID previewRequestUuid;
    private GuiButton summonButton;
    private GuiButton homeButton;
    private GuiButton modeButton;
    private boolean colorPickerOpen;

    public GuiPetRoster(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        this.buttonList.clear();
        int left = (this.width - GUI_WIDTH) / 2;
        int top = (this.height - GUI_HEIGHT) / 2;
        this.buttonList.add(new PetCloseButton(0, left + 267, top + 7));
        this.summonButton = new PetCommandButton(1, left + 224, top + 41, false);
        this.homeButton = new PetCommandButton(2, left + 224, top + 64, true);
        this.modeButton = new BookTextButton(3, left + 158, top + 130, 120, 16, "");
        this.buttonList.add(this.summonButton);
        this.buttonList.add(this.homeButton);
        this.buttonList.add(this.modeButton);
        this.buttonList.add(new BookTextButton(4, left + 255, top + 149, 28, 16, "Set"));
        this.radiusField = new GuiTextField(this.fontRendererObj, left + 225, top + 150, 28, 14);
        this.radiusField.setMaxStringLength(2);
        this.radiusField.setEnableBackgroundDrawing(false);
        this.radiusField.setTextColor(0x4B2517);
        this.radiusField.setDisabledTextColour(0x765B49);
        this.nameField = new GuiTextField(this.fontRendererObj, left + 168, top + 20, 80, 10);
        this.nameField.setMaxStringLength(32);
        this.nameField.setEnableBackgroundDrawing(false);
        this.nameField.setTextColor(0x4B2517);
        this.nameField.setDisabledTextColour(0x765B49);
        ensureSelection();
        updateSelectedState();
        if (RFNetwork.CH != null) {
            RFNetwork.CH.sendToServer(new MsgPetRosterRequest());
        }
    }

    public void onRosterUpdated() {
        ensureSelection();
        if (ClientPetRoster.getPreview(this.selectedUuid) == null) {
            this.previewRequestUuid = null;
        }
        updateSelectedState();
    }

    @Override
    public void onGuiClosed() {
        submitRename();
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void updateScreen() {
        this.radiusField.updateCursorCounter();
        this.nameField.updateCursorCounter();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        PetRosterEntry selected = getSelected();
        if (button.id == 0) {
            this.mc.displayGuiScreen(this.parent);
            return;
        }
        if (selected == null || RFNetwork.CH == null) {
            return;
        }
        switch (button.id) {
            case 1:
                RFNetwork.CH.sendToServer(new MsgPetRosterAction(selected.petUuid, MsgPetRosterAction.SUMMON, 0));
                break;
            case 2:
                RFNetwork.CH.sendToServer(new MsgPetRosterAction(selected.petUuid, MsgPetRosterAction.SEND_HOME, 0));
                break;
            case 3:
                selected.mode = selected.mode.next();
                RFNetwork.CH.sendToServer(new MsgPetRosterAction(selected.petUuid, MsgPetRosterAction.SET_MODE, selected.mode.ordinal()));
                updateSelectedState();
                break;
            case 4:
                try {
                    int radius = Integer.parseInt(this.radiusField.getText());
                    RFNetwork.CH.sendToServer(new MsgPetRosterAction(selected.petUuid, MsgPetRosterAction.SET_RADIUS, radius));
                } catch (NumberFormatException ignored) {
                    this.radiusField.setText(Integer.toString(selected.wanderRadius));
                }
                break;
            default:
                break;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        int left = (this.width - GUI_WIDTH) / 2;
        int top = (this.height - GUI_HEIGHT) / 2;
        if (button == 0 && handleNameColorClick(left, top, mouseX, mouseY)) {
            return;
        }
        if (button == 0) {
            this.colorPickerOpen = false;
        }
        if (button == 0 && this.nameField.isFocused()
                && !isInside(mouseX, mouseY, this.nameField.xPosition, this.nameField.yPosition,
                this.nameField.width, this.nameField.height)) {
            submitRename();
        }
        super.mouseClicked(mouseX, mouseY, button);
        this.radiusField.mouseClicked(mouseX, mouseY, button);
        this.nameField.mouseClicked(mouseX, mouseY, button);
        if (button != 0) {
            return;
        }
        if (mouseX < left + 25 || mouseX >= left + 132
                || mouseY < top + LIST_TOP || mouseY >= top + LIST_TOP + LIST_HEIGHT) {
            return;
        }
        int row = (mouseY - (top + LIST_TOP)) / ROW_HEIGHT;
        List<PetRosterEntry> pets = ClientPetRoster.getPets();
        int index = this.scrollOffset + row;
        if (index >= 0 && index < pets.size()) {
            PetRosterEntry entry = pets.get(index);
            boolean wasSelected = entry.petUuid.equals(this.selectedUuid);
            this.selectedUuid = entry.petUuid;
            if (wasSelected && mouseX >= left + 118 && mouseX < left + 129 && RFNetwork.CH != null) {
                RFNetwork.CH.sendToServer(new MsgPetRosterAction(
                        entry.petUuid,
                        MsgPetRosterAction.SET_PINNED,
                        entry.pinned ? 0 : 1
                ));
            }
            updateSelectedState();
        }
    }

    @Override
    protected void keyTyped(char character, int keyCode) {
        if (this.nameField.isFocused()) {
            if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
                submitRename();
                this.nameField.setFocused(false);
                return;
            }
            if (this.nameField.textboxKeyTyped(character, keyCode)) {
                return;
            }
        }
        if (this.radiusField.textboxKeyTyped(character, keyCode)) {
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            this.mc.displayGuiScreen(this.parent);
            return;
        }
        super.keyTyped(character, keyCode);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) {
            return;
        }
        int max = Math.max(0, ClientPetRoster.getPets().size() - VISIBLE_ROWS);
        this.scrollOffset = Math.max(0, Math.min(max, this.scrollOffset + (wheel < 0 ? 1 : -1)));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        int left = (this.width - GUI_WIDTH) / 2;
        int top = (this.height - GUI_HEIGHT) / 2;
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(BOOK);
        drawTexturedRect(left, top, 0, 0, GUI_WIDTH, GUI_HEIGHT, GUI_WIDTH, GUI_HEIGHT);
        drawExtraPaws(left, top);
        drawPetList(left, top, mouseX, mouseY);
        drawSelectedPet(left, top, mouseX, mouseY);
        drawBookField(left + 225, top + 149, 28, 16, this.radiusField.isFocused(), getSelected() != null);
        super.drawScreen(mouseX, mouseY, partialTicks);
        drawCenteredFieldText(this.radiusField, left + 225, top + 153, 28);
        this.nameField.drawTextBox();
        drawNameColorControl(left, top, mouseX, mouseY);
        drawStarTooltip(left, top, mouseX, mouseY);
        drawLocationTooltip(left, top, mouseX, mouseY);
    }

    private void drawPetList(int left, int top, int mouseX, int mouseY) {
        List<PetRosterEntry> pets = ClientPetRoster.getPets();
        this.fontRendererObj.drawString(
                StatCollector.translateToLocal("gui.riftflux.petRoster.title"),
                left + 25,
                top + 9,
                0x5A2D1B
        );
        if (pets.isEmpty()) {
            this.fontRendererObj.drawSplitString("No living tamed pets found.", left + 25, top + 40, 105, 0x5A2D1B);
            return;
        }
        int end = Math.min(pets.size(), this.scrollOffset + VISIBLE_ROWS);
        for (int i = this.scrollOffset; i < end; ++i) {
            PetRosterEntry entry = pets.get(i);
            int rowY = top + LIST_TOP + (i - this.scrollOffset) * ROW_HEIGHT;
            if (entry.petUuid.equals(this.selectedUuid)) {
                drawRect(left + 25, rowY - 1, left + 132, rowY + 9, 0x553C1F12);
            }
            String name = this.fontRendererObj.trimStringToWidth(entry.name, 86);
            this.fontRendererObj.drawString(name, left + 29, rowY, getListNameColor(entry));
            if (entry.petUuid.equals(this.selectedUuid)) {
                boolean starHovered = isInside(mouseX, mouseY, left + 118, rowY - 1, 11, 10);
                drawStarIcon(left + 119, rowY, entry.pinned, starHovered);
            }
        }
        if (pets.size() > VISIBLE_ROWS) {
            int trackHeight = LIST_HEIGHT;
            int thumbHeight = Math.max(12, trackHeight * VISIBLE_ROWS / pets.size());
            int maxScroll = pets.size() - VISIBLE_ROWS;
            int thumbY = top + LIST_TOP + (trackHeight - thumbHeight) * this.scrollOffset / Math.max(1, maxScroll);
            drawRect(left + 130, top + LIST_TOP, left + 132, top + LIST_TOP + LIST_HEIGHT, 0x553C1F12);
            drawRect(left + 130, thumbY, left + 132, thumbY + thumbHeight, 0xFF72331F);
        }
    }

    private void drawSelectedPet(int left, int top, int mouseX, int mouseY) {
        PetRosterEntry entry = getSelected();
        if (entry == null) {
            return;
        }
        if (this.previewEntity != null) {
            int scale = PetPreviewRenderHelper.getGuiScale(this.previewEntity);
            GuiInventory.func_147046_a(
                    left + 190,
                    top + 84,
                    scale,
                    (float) (left + 190 - mouseX),
                    (float) (top + 63 - mouseY),
                    this.previewEntity
            );
        }
        drawIcon(POSITION_ICON, left + 158, top + 106, 7, 10);
        this.fontRendererObj.drawString(
                this.fontRendererObj.trimStringToWidth(formatLocation(entry.dimension, entry.x, entry.y, entry.z), 108),
                left + 170,
                top + 107,
                0x4B2517
        );
        drawIcon(HOME_ICON, left + 157, top + 118, 9, 10);
        this.fontRendererObj.drawString(
                this.fontRendererObj.trimStringToWidth(
                        formatLocation(entry.homeDimension, entry.homeX, entry.homeY, entry.homeZ),
                        108
                ),
                left + 170,
                top + 119,
                0x4B2517
        );
        this.fontRendererObj.drawString("Roam Radius:", left + 155, top + 153, 0x4B2517);
    }

    private void updateSelectedState() {
        PetRosterEntry entry = getSelected();
        boolean hasPet = entry != null;
        boolean canTeleport = hasPet && (!ClientPetRoster.requiresOcarina()
                || ItemPetOcarina.playerHasTeleportItemFor(this.mc.thePlayer, entry));
        if (this.summonButton != null) {
            this.summonButton.enabled = canTeleport;
        }
        if (this.homeButton != null) {
            this.homeButton.enabled = canTeleport;
        }
        if (this.modeButton != null) {
            this.modeButton.enabled = hasPet;
            this.modeButton.displayString = hasPet ? "Mode: " + displayMode(entry.mode) : "Mode";
        }
        if (this.radiusField != null) {
            this.radiusField.setEnabled(hasPet);
            this.radiusField.setText(hasPet ? Integer.toString(entry.wanderRadius) : "");
        }
        if (this.nameField != null) {
            this.nameField.setEnabled(hasPet && ClientPetRoster.allowRenaming());
            this.nameField.setText(hasPet ? entry.name : "");
            this.nameField.setTextColor(hasPet && entry.nameColor >= 0
                    ? NAME_COLORS[entry.nameColor]
                    : 0x4B2517);
        }
        this.previewEntity = createPreview(entry);
        if (hasPet && ClientPetRoster.getPreview(entry.petUuid) == null
                && !entry.petUuid.equals(this.previewRequestUuid)
                && RFNetwork.CH != null) {
            this.previewRequestUuid = entry.petUuid;
            RFNetwork.CH.sendToServer(new MsgPetPreviewRequest(entry.petUuid));
        }
    }

    private void ensureSelection() {
        List<PetRosterEntry> pets = ClientPetRoster.getPets();
        if (pets.isEmpty()) {
            this.selectedUuid = null;
            this.previewEntity = null;
            return;
        }
        if (ClientPetRoster.get(this.selectedUuid) == null) {
            this.selectedUuid = pets.get(0).petUuid;
        }
    }

    private PetRosterEntry getSelected() {
        return ClientPetRoster.get(this.selectedUuid);
    }

    private EntityLivingBase createPreview(PetRosterEntry entry) {
        if (entry == null || this.mc.theWorld == null || entry.entityType == null || entry.entityType.isEmpty()) {
            return null;
        }
        for (Object object : this.mc.theWorld.loadedEntityList) {
            if (object instanceof EntityLivingBase && entry.petUuid.equals(((Entity) object).getUniqueID())) {
                return (EntityLivingBase) object;
            }
        }
        try {
            NBTTagCompound snapshot = ClientPetRoster.getPreview(entry.petUuid);
            if (snapshot == null || !snapshot.hasKey("id")) {
                return null;
            }
            Entity entity = EntityList.createEntityFromNBT((NBTTagCompound) snapshot.copy(), this.mc.theWorld);
            return entity instanceof EntityLivingBase ? (EntityLivingBase) entity : null;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private void submitRename() {
        PetRosterEntry entry = getSelected();
        if (entry == null || !ClientPetRoster.allowRenaming() || RFNetwork.CH == null || this.nameField == null) {
            return;
        }
        String requested = this.nameField.getText().trim();
        if (!requested.isEmpty() && !requested.equals(entry.name)) {
            RFNetwork.CH.sendToServer(new MsgPetRosterAction(entry.petUuid, MsgPetRosterAction.RENAME, requested));
        }
    }

    private boolean handleNameColorClick(int left, int top, int mouseX, int mouseY) {
        PetRosterEntry entry = getSelected();
        int buttonX = left + 251;
        int buttonY = top + 20;
        if (isInside(mouseX, mouseY, buttonX, buttonY, 12, 10)) {
            if (entry != null && ClientPetRoster.allowRenaming()) {
                submitRename();
                this.nameField.setFocused(false);
                this.colorPickerOpen = !this.colorPickerOpen;
            }
            return true;
        }
        if (!this.colorPickerOpen) {
            return false;
        }
        int paletteX = left + 209;
        int paletteY = top + 33;
        if (!isInside(mouseX, mouseY, paletteX, paletteY, 54, 27)) {
            return false;
        }
        int index = (mouseY - paletteY) / 9 * 6 + (mouseX - paletteX) / 9;
        if (index <= 16 && entry != null && RFNetwork.CH != null) {
            entry.nameColor = index - 1;
            this.nameField.setTextColor(entry.nameColor >= 0 ? NAME_COLORS[entry.nameColor] : 0x4B2517);
            RFNetwork.CH.sendToServer(new MsgPetRosterAction(
                    entry.petUuid,
                    MsgPetRosterAction.SET_NAME_COLOR,
                    entry.nameColor
            ));
        }
        this.colorPickerOpen = false;
        return true;
    }

    private void drawNameColorControl(int left, int top, int mouseX, int mouseY) {
        PetRosterEntry entry = getSelected();
        int buttonX = left + 251;
        int buttonY = top + 20;
        boolean enabled = entry != null && ClientPetRoster.allowRenaming();
        boolean hovered = isInside(mouseX, mouseY, buttonX, buttonY, 12, 10);
        int border = enabled ? (hovered ? 0xFF9A4C26 : 0xFF4B2517) : 0xFF765B49;
        drawRect(buttonX, buttonY, buttonX + 12, buttonY + 10, border);
        drawRect(buttonX + 1, buttonY + 1, buttonX + 11, buttonY + 9, 0xFFD2C09A);
        int swatch = entry != null && entry.nameColor >= 0
                ? NAME_COLORS[entry.nameColor]
                : 0x4B2517;
        drawRect(buttonX + 3, buttonY + 3, buttonX + 9, buttonY + 7, 0xFF000000 | swatch);

        if (this.colorPickerOpen && enabled) {
            drawNameColorPalette(left, top, entry);
        } else if (hovered) {
            this.drawHoveringText(
                    java.util.Collections.singletonList(
                            StatCollector.translateToLocal("gui.riftflux.petRoster.nameColor")
                    ),
                    mouseX,
                    mouseY,
                    this.fontRendererObj
            );
        }
    }

    private static void drawNameColorPalette(int left, int top, PetRosterEntry entry) {
        int paletteX = left + 209;
        int paletteY = top + 33;
        drawRect(paletteX - 2, paletteY - 2, paletteX + 56, paletteY + 29, 0xFF4B2517);
        drawRect(paletteX - 1, paletteY - 1, paletteX + 55, paletteY + 28, 0xFFD2C09A);
        for (int index = 0; index <= 16; ++index) {
            int x = paletteX + index % 6 * 9;
            int y = paletteY + index / 6 * 9;
            int color = index - 1;
            boolean selected = color == entry.nameColor;
            drawRect(x, y, x + 9, y + 9, selected ? 0xFFFFEE55 : 0xFF765B49);
            drawRect(x + 1, y + 1, x + 8, y + 8, color < 0
                    ? 0xFFC6B188
                    : 0xFF000000 | NAME_COLORS[color]);
            if (color < 0) {
                drawRect(x + 2, y + 2, x + 3, y + 7, 0xFF4B2517);
                drawRect(x + 6, y + 2, x + 7, y + 7, 0xFF4B2517);
                drawRect(x + 3, y + 3, x + 6, y + 6, 0xFF4B2517);
            }
        }
    }

    private static int getListNameColor(PetRosterEntry entry) {
        if (entry.nameColor >= 0 && entry.nameColor < NAME_COLORS.length) {
            return NAME_COLORS[entry.nameColor];
        }
        return entry.pinned ? 0xFFF04A : 0x4B2517;
    }

    private void drawCenteredFieldText(GuiTextField field, int x, int baselineY, int width) {
        String text = field.getText();
        this.fontRendererObj.drawString(
                text,
                x + (width - this.fontRendererObj.getStringWidth(text)) / 2,
                baselineY,
                0x4B2517
        );
    }

    private static boolean isInside(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
    }

    private static void drawExtraPaws(int left, int top) {
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_I(0x795A38, 35);
        for (int[] position : EXTRA_PAWS) {
            drawPaw(tessellator, left + position[0], top + position[1], position[2]);
        }
        tessellator.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static void drawPaw(Tessellator tessellator, int x, int y, int rotation) {
        int size = PAW_MASK.length;
        for (int sourceY = 0; sourceY < size; ++sourceY) {
            String row = PAW_MASK[sourceY];
            for (int sourceX = 0; sourceX < row.length(); ++sourceX) {
                if (row.charAt(sourceX) != '#') {
                    continue;
                }
                int drawX;
                int drawY;
                switch (rotation & 3) {
                    case 1:
                        drawX = size - 1 - sourceY;
                        drawY = sourceX;
                        break;
                    case 2:
                        drawX = size - 1 - sourceX;
                        drawY = size - 1 - sourceY;
                        break;
                    case 3:
                        drawX = sourceY;
                        drawY = size - 1 - sourceX;
                        break;
                    default:
                        drawX = sourceX;
                        drawY = sourceY;
                        break;
                }
                tessellator.addVertex(x + drawX, y + drawY + 1, 0.0D);
                tessellator.addVertex(x + drawX + 1, y + drawY + 1, 0.0D);
                tessellator.addVertex(x + drawX + 1, y + drawY, 0.0D);
                tessellator.addVertex(x + drawX, y + drawY, 0.0D);
            }
        }
    }

    private void drawStarIcon(int x, int y, boolean pinned, boolean hovered) {
        this.mc.getTextureManager().bindTexture(PICKUP_STAR);
        if (pinned) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        } else if (hovered) {
            GL11.glColor4f(0.9F, 0.75F, 0.45F, 1.0F);
        } else {
            GL11.glColor4f(0.55F, 0.42F, 0.32F, 1.0F);
        }
        drawTexturedRect(x, y, 0, 0, 16, 16, 16, 16);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void drawStarTooltip(int left, int top, int mouseX, int mouseY) {
        if (mouseX < left + 118 || mouseX >= left + 129
                || mouseY < top + LIST_TOP || mouseY >= top + LIST_TOP + LIST_HEIGHT) {
            return;
        }
        int row = (mouseY - (top + LIST_TOP)) / ROW_HEIGHT;
        int index = this.scrollOffset + row;
        List<PetRosterEntry> pets = ClientPetRoster.getPets();
        if (index < 0 || index >= pets.size()) {
            return;
        }
        PetRosterEntry entry = pets.get(index);
        if (!entry.petUuid.equals(this.selectedUuid)) {
            return;
        }
        String key = entry.pinned
                ? "gui.riftflux.petRoster.unstar"
                : "gui.riftflux.petRoster.star";
        this.drawHoveringText(
                java.util.Collections.singletonList(StatCollector.translateToLocal(key)),
                mouseX,
                mouseY,
                this.fontRendererObj
        );
    }

    private void drawLocationTooltip(int left, int top, int mouseX, int mouseY) {
        String key = null;
        if (isInside(mouseX, mouseY, left + 158, top + 106, 7, 10)) {
            key = "gui.riftflux.petRoster.currentLocation";
        } else if (isInside(mouseX, mouseY, left + 157, top + 118, 9, 10)) {
            key = "gui.riftflux.petRoster.homeLocation";
        }
        if (key != null) {
            this.drawHoveringText(
                    java.util.Collections.singletonList(StatCollector.translateToLocal(key)),
                    mouseX,
                    mouseY,
                    this.fontRendererObj
            );
        }
    }

    private void drawIcon(ResourceLocation texture, int x, int y, int width, int height) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(texture);
        drawTexturedRect(x, y, 0, 0, width, height, width, height);
    }

    private static void drawBookField(int x, int y, int width, int height, boolean focused, boolean enabled) {
        int border = enabled ? (focused ? 0xFF9A4C26 : 0xFF4B2517) : 0xFF765B49;
        drawRect(x, y, x + width, y + height, border);
        drawRect(x + 1, y + 1, x + width - 1, y + height - 1, 0xFFD2C09A);
        drawRect(x + 2, y + 2, x + width - 2, y + height - 2, 0xFFC6B188);
    }

    private static void drawTexturedRect(int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight) {
        Tessellator tessellator = Tessellator.instance;
        double minU = (double) u / textureWidth;
        double maxU = (double) (u + width) / textureWidth;
        double minV = (double) v / textureHeight;
        double maxV = (double) (v + height) / textureHeight;
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(x, y + height, 0.0D, minU, maxV);
        tessellator.addVertexWithUV(x + width, y + height, 0.0D, maxU, maxV);
        tessellator.addVertexWithUV(x + width, y, 0.0D, maxU, minV);
        tessellator.addVertexWithUV(x, y, 0.0D, minU, minV);
        tessellator.draw();
    }

    private static String formatLocation(int dimension, int x, int y, int z) {
        return x + ", " + y + ", " + z + " (" + dimension + ")";
    }

    private static String displayMode(PetBehaviorMode mode) {
        switch (mode) {
            case SITTING:
                return "Sitting";
            case WANDERING:
                return "Wandering";
            case FOLLOWING:
            default:
                return "Following";
        }
    }

    private static final class PetCommandButton extends GuiButton {
        private final boolean home;

        private PetCommandButton(int id, int x, int y, boolean home) {
            super(id, x, y, 42, 21, "");
            this.home = home;
        }

        @Override
        public void drawButton(Minecraft minecraft, int mouseX, int mouseY) {
            if (!this.visible) {
                return;
            }
            boolean hovered = mouseX >= this.xPosition && mouseY >= this.yPosition
                    && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
            int v = !this.enabled ? 42 : hovered ? 21 : 0;
            int u = this.home ? 42 : 0;
            minecraft.getTextureManager().bindTexture(COMMANDS);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            drawTexturedRect(this.xPosition, this.yPosition, u, v, 42, 21, 84, 63);
        }
    }

    private static final class PetCloseButton extends GuiButton {
        private PetCloseButton(int id, int x, int y) {
            super(id, x, y, 11, 11, "");
        }

        @Override
        public void drawButton(Minecraft minecraft, int mouseX, int mouseY) {
            if (!this.visible) {
                return;
            }
            boolean hovered = mouseX >= this.xPosition && mouseY >= this.yPosition
                    && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
            minecraft.getTextureManager().bindTexture(CLOSE);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            drawTexturedRect(this.xPosition, this.yPosition, 0, hovered ? 11 : 0, 11, 11, 11, 22);
        }
    }

    private static final class BookTextButton extends GuiButton {
        private BookTextButton(int id, int x, int y, int width, int height, String text) {
            super(id, x, y, width, height, text);
        }

        @Override
        public void drawButton(Minecraft minecraft, int mouseX, int mouseY) {
            if (!this.visible) {
                return;
            }
            boolean hovered = mouseX >= this.xPosition && mouseY >= this.yPosition
                    && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
            int border = 0xFF3D190C;
            int fill = !this.enabled ? 0xFF663614 : hovered ? 0xFFA36A3D : 0xFF82481B;
            int highlight = this.enabled ? 0xFFA36A3D : 0xFF804F2D;
            drawRect(this.xPosition, this.yPosition, this.xPosition + this.width, this.yPosition + this.height, border);
            drawRect(
                    this.xPosition + 1,
                    this.yPosition + 1,
                    this.xPosition + this.width - 1,
                    this.yPosition + this.height - 1,
                    fill
            );
            drawRect(
                    this.xPosition + 2,
                    this.yPosition + 2,
                    this.xPosition + this.width - 2,
                    this.yPosition + 3,
                    highlight
            );
            int textColor = this.enabled ? 0xFFE4D6B8 : 0xFF997B65;
            this.drawCenteredString(
                    minecraft.fontRenderer,
                    this.displayString,
                    this.xPosition + this.width / 2,
                    this.yPosition + (this.height - 8) / 2,
                    textColor
            );
        }
    }
}
