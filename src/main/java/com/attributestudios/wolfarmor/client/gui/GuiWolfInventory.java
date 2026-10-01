package com.attributestudios.wolfarmor.client.gui;

import com.attributestudios.wolfarmor.WolfArmorMod;
import com.attributestudios.wolfarmor.common.inventory.ContainerWolfInventory;
import com.attributestudios.wolfarmor.entity.passive.WolfArmorCarrier;
import com.attributestudios.wolfarmor.item.ItemWolfArmor.WolfArmorMaterial;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.pets.ClientPetRoster;
import com.voidsrift.riftflux.compat.hats.HatsPetGuiCompat;
import com.voidsrift.riftflux.net.MsgPetRosterAction;
import com.voidsrift.riftflux.net.RFNetwork;
import com.voidsrift.riftflux.pets.PetRosterEntry;
import com.voidsrift.riftflux.util.ModPresence;
import com.voidsrift.riftflux.wolfarmor.WolfStorageItemMatcher;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nonnull;

/**
 * Graphical user interface for wolf inventories.
 */
@SideOnly(Side.CLIENT)
public class GuiWolfInventory extends GuiContainer {
    //region Fields

    private ResourceLocation TEXTURE_GUI_WOLF_INVENTORY = new ResourceLocation(WolfArmorMod.MOD_ID, "textures/gui/wolf.png");
    private static final ResourceLocation HAT_BUTTON = new ResourceLocation(
            "riftflux", "textures/gui/pets/hat_button.png"
    );
    private static final int[] NAME_COLORS = {
            0x000000, 0x0000AA, 0x00AA00, 0x00AAAA,
            0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
            0x555555, 0x5555FF, 0x55FF55, 0x55FFFF,
            0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF
    };

    private IInventory wolfInventory;
    private IInventory playerInventory;

    private EntityWolf theWolf;

    private float screenPositionX;
    private float screenPositionY;
    private boolean colorPickerOpen;
    private WolfNameColorButton nameColorButton;
    private WolfHatButton hatButton;

    //endregion Fields

    //region Constructors

    /**
     * Initializes a new wolf inventory GUI
     * @param playerInventory The player's inventory. Used to display player's current items
     * @param wolfInventory The wolf's inventory
     * @param theWolf The wolf in question
     */
    public GuiWolfInventory(@Nonnull IInventory playerInventory,
                            @Nonnull IInventory wolfInventory,
                            @Nonnull EntityWolf theWolf) {
        super(new ContainerWolfInventory(playerInventory, wolfInventory, theWolf));
        this.wolfInventory = wolfInventory;
        this.playerInventory = playerInventory;
        this.theWolf = theWolf;
        this.allowUserInput = false;
    }

    //endregion Constructors

    //region Public / Protected Methods

    @Override
    public void initGui() {
        super.initGui();
        int buttonY = this.guiTop + 5;
        // Match the pet roster: Hats first, then the name-colour swatch, with
        // the same 3-pixel gap between their 8x8 bounds.
        this.hatButton = new WolfHatButton(7, this.guiLeft + this.xSize - 25, buttonY);
        this.nameColorButton = new WolfNameColorButton(6, this.guiLeft + this.xSize - 14, buttonY);
        this.hatButton.visible = ModPresence.isLoaded("Hats");
        this.buttonList.add(this.nameColorButton);
        this.buttonList.add(this.hatButton);
    }

    @Override
    protected void actionPerformed(net.minecraft.client.gui.GuiButton button) {
        if (button == this.hatButton) {
            if (this.hatButton.enabled && ModPresence.isLoaded("Hats")) {
                HatsPetGuiCompat.openForPet(
                        this.theWolf.getUniqueID(),
                        this.theWolf,
                        this.theWolf
                );
            }
            return;
        }
        if (button == this.nameColorButton && canEditNameColor()) {
            this.colorPickerOpen = !this.colorPickerOpen;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (mouseButton == 0 && this.colorPickerOpen) {
            int localX = mouseX - this.guiLeft;
            int localY = mouseY - this.guiTop;
            int paletteX = this.xSize - 58;
            int paletteY = 18;
            if (isInside(localX, localY, paletteX, paletteY, 54, 27)) {
                int index = (localY - paletteY) / 9 * 6 + (localX - paletteX) / 9;
                if (index <= 16 && RFNetwork.CH != null) {
                    int color = index - 1;
                    PetRosterEntry entry = getRosterEntry();
                    if (entry != null) {
                        entry.nameColor = color;
                    }
                    RFNetwork.CH.sendToServer(new MsgPetRosterAction(
                            this.theWolf.getUniqueID(),
                            MsgPetRosterAction.SET_NAME_COLOR,
                            color
                    ));
                }
                this.colorPickerOpen = false;
                return;
            }
            this.colorPickerOpen = false;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    /**
     * Draws the foreground layer of the GUI
     * @param mouseX The X position of the mouse
     * @param mouseY The Y position of the mouse
     */
    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String wolfName = this.theWolf.hasCustomNameTag()
                ? this.theWolf.getCustomNameTag()
                : I18n.format("entity.wolfarmor.Wolf.name");

        this.fontRendererObj.drawString(this.wolfInventory.hasCustomInventoryName()
                ? this.wolfInventory.getInventoryName()
                : I18n.format(this.wolfInventory.getInventoryName(), wolfName), 8, 6, 0x404040);
        this.fontRendererObj.drawString(this.playerInventory.hasCustomInventoryName()
                ? this.playerInventory.getInventoryName()
                : I18n.format(this.playerInventory.getInventoryName()), 8, this.ySize - 94, 0x404040);

        this.drawWolfHealthAndArmor();
    }

    /**
     * Draws the screen and all components in it.
     * @param mouseX The X position of the mouse
     * @param mouseY The Y position of the mouse
     * @param partialTicks The tick state of the client.
     */
    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.screenPositionX = mouseX;
        this.screenPositionY = mouseY;
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (this.colorPickerOpen && canEditNameColor()) {
            drawNameColorPalette(
                    this.guiLeft + this.xSize - 58,
                    this.guiTop + 18,
                    getRosterEntry()
            );
        }
        drawControlTooltip(mouseX, mouseY);
    }

    /**
     * Draws the background layer of the inventory.
     * @param partialTicks The tick state of the client
     * @param mouseX The X position of the mouse
     * @param mouseY The Y position of the mouse
     */
    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glPushMatrix(); {
            GL11.glColor4f(1, 1, 1, 1);

            this.mc.getTextureManager().bindTexture(TEXTURE_GUI_WOLF_INVENTORY);

            int positionX = (this.width - this.xSize) / 2;
            int positionY = (this.height - this.ySize) / 2;
            this.drawTexturedModalRect(positionX, positionY, 0, 0, this.xSize, this.ySize);

            // Two configurable pouch slots below the armor slot.
            this.drawTexturedModalRect(positionX + 7, positionY + 35, this.xSize, 0, 18, 18);
            this.drawTexturedModalRect(positionX + 7, positionY + 53, this.xSize, 0, 18, 18);

            if (((WolfArmorCarrier) this.theWolf).wolfarmor$getArmor() != null) {
                this.drawTexturedModalRect(positionX + 7, positionY + 17, this.xSize, 36, 18, 18);
            }

            if (WolfStorageItemMatcher.isAllowed(this.wolfInventory.getStackInSlot(1))) {
                this.drawTexturedModalRect(positionX + 97, positionY + 17, this.xSize, 0, 54, 18);
            }
            if (WolfStorageItemMatcher.isAllowed(this.wolfInventory.getStackInSlot(2))) {
                this.drawTexturedModalRect(positionX + 97, positionY + 35, this.xSize, 18, 54, 18);
            }

            GuiInventory.func_147046_a(positionX + 51, positionY + 60, 30, (float) (positionX + 51) - this.screenPositionX,
                                       (float) (positionY - 50) - this.screenPositionY, this.theWolf);

        } GL11.glPopMatrix();
    }

    //endregion Public / Protected Methods

    //region Private Methods

    private boolean canEditNameColor() {
        return ModConfig.enablePetRosterSystem && RFNetwork.CH != null && this.theWolf != null;
    }

    private PetRosterEntry getRosterEntry() {
        return this.theWolf == null ? null : ClientPetRoster.get(this.theWolf.getUniqueID());
    }

    private int getCurrentNameColor() {
        PetRosterEntry entry = getRosterEntry();
        if (entry != null && entry.nameColor >= 0 && entry.nameColor < NAME_COLORS.length) {
            return NAME_COLORS[entry.nameColor];
        }
        String name = this.theWolf == null ? "" : this.theWolf.getCustomNameTag();
        int marker = name == null ? -1 : name.indexOf('\u00a7');
        if (marker >= 0 && marker + 1 < name.length()) {
            int color = Character.digit(name.charAt(marker + 1), 16);
            if (color >= 0 && color < NAME_COLORS.length) {
                return NAME_COLORS[color];
            }
        }
        return 0xFFFFFF;
    }

    private void drawControlTooltip(int mouseX, int mouseY) {
        String tooltip = null;
        if (this.hatButton != null && this.hatButton.visible
                && isInside(mouseX, mouseY, this.hatButton.xPosition, this.hatButton.yPosition, 8, 8)) {
            tooltip = I18n.format("gui.riftflux.petRoster.hat");
        } else if (this.nameColorButton != null
                && isInside(mouseX, mouseY, this.nameColorButton.xPosition, this.nameColorButton.yPosition, 8, 8)) {
            tooltip = I18n.format("gui.riftflux.petRoster.nameColor");
        }
        if (tooltip != null) {
            GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
            try {
                this.drawHoveringText(
                        java.util.Collections.singletonList(tooltip),
                        mouseX,
                        mouseY,
                        this.fontRendererObj
                );
            } finally {
                GL11.glPopAttrib();
            }
        }
    }

    private static boolean isInside(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
    }

    private static void drawNameColorPalette(int x, int y, PetRosterEntry entry) {
        Gui.drawRect(x - 2, y - 2, x + 56, y + 29, 0xFF4B2517);
        Gui.drawRect(x - 1, y - 1, x + 55, y + 28, 0xFFD2C09A);
        for (int index = 0; index <= 16; ++index) {
            int cellX = x + index % 6 * 9;
            int cellY = y + index / 6 * 9;
            int color = index - 1;
            boolean selected = entry != null && color == entry.nameColor;
            Gui.drawRect(cellX, cellY, cellX + 9, cellY + 9, selected ? 0xFFFFEE55 : 0xFF765B49);
            Gui.drawRect(cellX + 1, cellY + 1, cellX + 8, cellY + 8,
                    color < 0 ? 0xFFC6B188 : 0xFF000000 | NAME_COLORS[color]);
            if (color < 0) {
                Gui.drawRect(cellX + 2, cellY + 2, cellX + 3, cellY + 7, 0xFF4B2517);
                Gui.drawRect(cellX + 6, cellY + 2, cellX + 7, cellY + 7, 0xFF4B2517);
                Gui.drawRect(cellX + 3, cellY + 3, cellX + 6, cellY + 6, 0xFF4B2517);
            }
        }
    }

    private static void drawTexturedRect(int x, int y, int u, int v, int width, int height,
                                         int textureWidth, int textureHeight) {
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

    /**
     * Draws the wolf's current health and armor rating.
     */
    private void drawWolfHealthAndArmor() {
        GL11.glPushMatrix();
        {
            GL11.glColor4f(1, 1, 1, 1);

            this.mc.getTextureManager().bindTexture(Gui.icons);

            if (WolfArmorMod.getConfiguration().getIsWolfHealthDisplayEnabled()) {
                //TODO: Wolf potion effects should alter hearts like they do for the player GUI

                float maxHealth = Math.max(1.0F, this.theWolf.getMaxHealth());
                // One row of at most ten hearts. Extra rows used to be drawn on top of each other, so a wolf with
                // more than 20 max health (pet health bonus) showed only its last row. Above 20 max health the
                // row stands for the full max health and fills by the health fraction.
                int hearts = Math.max(1, Math.min(10, (int) Math.ceil(maxHealth / 2.0F)));
                int halfHearts = (int) Math.ceil(this.theWolf.getHealth() / maxHealth * hearts * 2.0F);

                int yPosition = 56;

                if (!WolfArmorMod.getConfiguration().getIsWolfArmorDisplayEnabled()
                        || ((WolfArmorCarrier) this.theWolf).wolfarmor$getArmor() == null) {
                    yPosition += 5;
                }

                for (int heart = hearts - 1; heart >= 0; heart--) {
                    int xPosition = (this.xSize / 2) + heart * 8 - 4;

                    this.drawTexturedModalRect(xPosition, yPosition, 16, 0, 9, 9);

                    if (heart * 2 + 1 < halfHearts) {
                        this.drawTexturedModalRect(xPosition, yPosition, 52, 0, 9, 9);
                    }

                    if (heart * 2 + 1 == halfHearts) {
                        this.drawTexturedModalRect(xPosition, yPosition, 61, 0, 9, 9);
                    }
                }
            }

            if (WolfArmorMod.getConfiguration().getIsWolfArmorDisplayEnabled()
                    && ((WolfArmorCarrier) this.theWolf).wolfarmor$getArmor() != null) {
                int yPosition = 66;

                if (!WolfArmorMod.getConfiguration().getIsWolfHealthDisplayEnabled()) {
                    yPosition -= 5;
                }

                int armor = this.theWolf.getTotalArmorValue();
                int maxArmor = WolfArmorMaterial.getMaxArmorValue();
                int rowOffset = (int) Math.min((maxArmor + 0.5F) / 2, 30);

                for (int columnOffset = 0; rowOffset > 0; columnOffset += 20) {
                    int rowIterate = Math.min(rowOffset, 10);
                    rowOffset -= rowIterate;

                    for (int row = rowIterate - 1; row >= 0; row--) {
                        int xPosition = (this.xSize / 2) + row * 8 - 4;

                        this.drawTexturedModalRect(xPosition, yPosition, 16, 9, 9, 9);

                        if (row * 2 + 1 + columnOffset < armor) {
                            this.drawTexturedModalRect(xPosition, yPosition, 34, 9, 9, 9);
                        }

                        if (row * 2 + 1 + columnOffset == armor) {
                            this.drawTexturedModalRect(xPosition, yPosition, 25, 9, 9, 9);
                        }
                    }
                }
            }
        }
        GL11.glPopMatrix();
    }

    private final class WolfNameColorButton extends net.minecraft.client.gui.GuiButton {
        private WolfNameColorButton(int id, int x, int y) {
            super(id, x, y, 8, 8, "");
        }

        @Override
        public void drawButton(net.minecraft.client.Minecraft minecraft, int mouseX, int mouseY) {
            if (!this.visible) {
                return;
            }
            boolean enabled = canEditNameColor();
            this.enabled = enabled;
            boolean hovered = enabled && isInside(mouseX, mouseY, this.xPosition, this.yPosition, 8, 8);
            int swatch = enabled ? getCurrentNameColor() : 0x765B49;
            Gui.drawRect(this.xPosition, this.yPosition, this.xPosition + 8, this.yPosition + 8,
                    hovered ? 0xFFFFEE55 : 0xFF4B2517);
            Gui.drawRect(this.xPosition + 1, this.yPosition + 1, this.xPosition + 7, this.yPosition + 7,
                    0xFF000000 | swatch);
        }
    }

    private static final class WolfHatButton extends net.minecraft.client.gui.GuiButton {
        private WolfHatButton(int id, int x, int y) {
            super(id, x, y, 8, 8, "");
        }

        @Override
        public void drawButton(net.minecraft.client.Minecraft minecraft, int mouseX, int mouseY) {
            if (!this.visible || !ModPresence.isLoaded("Hats")) {
                return;
            }
            boolean hovered = this.enabled && isInside(mouseX, mouseY, this.xPosition, this.yPosition, 8, 8);
            GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
            try {
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                minecraft.getTextureManager().bindTexture(HAT_BUTTON);
                drawTexturedRect(this.xPosition, this.yPosition, 0, 0, 8, 8, 8, 8);
                if (hovered) {
                    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
                    drawTexturedRect(this.xPosition, this.yPosition, 0, 0, 8, 8, 8, 8);
                }
            } finally {
                GL11.glPopAttrib();
            }
        }
    }

    //endregion Private Methods
}
