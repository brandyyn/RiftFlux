package makamys.satchels.gui;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.opengl.GL11;

import makamys.satchels.ConfigSatchels;
import makamys.satchels.Satchels;
import makamys.satchels.inventory.ContainerSatchels;
import com.voidsrift.riftflux.vortex.item.ItemRucksack;
import com.voidsrift.riftflux.vortex.item.ModItems;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class GuiSatchelsInventory extends GuiInventory {

    boolean movedButtons = false;
    
    ContainerSatchels satchelsSlots;
    
    private int originalXSize, originalYSize;
    private int baseYSize;
    private int extendedYSize;
    Map<GuiButton, Pair<Integer, Integer>> originalButtonPositions = new HashMap<>();

    private boolean lastHasSatchel;
    private boolean lastHasRucksack;
    private int lastLeftPouchSlots;
    private int lastRightPouchSlots;
    
    public static final int playerX = 25,
                            playerY = 7,
                            playerW = 54,
                            playerH = 72;
    
    private static final ResourceLocation vanilla_chest_texture = new ResourceLocation("textures/gui/container/generic_54.png");
    private static final ResourceLocation chest_sidebar_corners = new ResourceLocation(Satchels.MODID, "generated/chest_sidebar_corners");
    private static final ResourceLocation custom_sidebar = new ResourceLocation(Satchels.MODID, "textures/gui/container/custom_sidebar.png");
    private static final ResourceLocation custom_sidebar_corners = new ResourceLocation(Satchels.MODID, "textures/gui/container/custom_sidebar_corners.png");
    private static final ResourceLocation custom_satchel_row = new ResourceLocation(Satchels.MODID, "textures/gui/container/custom_satchel_row.png");
    protected static final ResourceLocation rucksack_overlay = new ResourceLocation("riftflux", "textures/gui/inventoryrucksack_overlay.png");
    private static final int RUCKSACK_EXTRA_HEIGHT = 58;
    private static final int RUCKSACK_OVERLAY_HEIGHT = 76;
    
    
    public GuiSatchelsInventory(EntityPlayer p_i1094_1_) {
        super(p_i1094_1_);
        this.satchelsSlots = (ContainerSatchels)p_i1094_1_.inventoryContainer;
        
        originalXSize = this.xSize;
        originalYSize = this.ySize;
        baseYSize = this.ySize;
        extendedYSize = this.ySize;
        
        this.xSize += 2 * ContainerSatchels.GUI_SIDE_PADDING;
    }
    
    @Override
    public void initGui() {
        super.initGui();
        //if(satchelsSlots.dirty) {
        redoGui();
        //}
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        boolean equippedRucksack = hasEquippedRucksack();
        boolean hasSatchel = satchelsSlots.getSatchelProps().hasSatchel();
        int leftSlots = satchelsSlots.getSatchelProps().getLeftPouchSlotCount();
        int rightSlots = satchelsSlots.getSatchelProps().getRightPouchSlotCount();
        boolean needsRedoSlots = equippedRucksack != satchelsSlots.hasRucksack()
                || hasSatchel != lastHasSatchel
                || leftSlots != lastLeftPouchSlots
                || rightSlots != lastRightPouchSlots;
        if (needsRedoSlots) {
            satchelsSlots.redoSlots();
        }
        boolean hasRucksack = satchelsSlots.hasRucksack();
        if (hasSatchel != lastHasSatchel || hasRucksack != lastHasRucksack) {
            redoGui();
        } else {
            lastLeftPouchSlots = leftSlots;
            lastRightPouchSlots = rightSlots;
        }
    }
    
    private void redoGui() {
        boolean hasSatchel = satchelsSlots.getSatchelProps().hasSatchel();
        boolean hasRucksack = satchelsSlots.hasRucksack();
        this.ySize = originalYSize + (hasSatchel ? 16 : 0);
        this.baseYSize = this.ySize;
        this.extendedYSize = this.ySize + (hasRucksack ? RUCKSACK_EXTRA_HEIGHT : 0);
        this.lastHasSatchel = hasSatchel;
        this.lastHasRucksack = hasRucksack;
        this.lastLeftPouchSlots = satchelsSlots.getSatchelProps().getLeftPouchSlotCount();
        this.lastRightPouchSlots = satchelsSlots.getSatchelProps().getRightPouchSlotCount();
    }
    
    @Override
    protected void drawGuiContainerForegroundLayer(int p_146979_1_, int p_146979_2_) {
        this.fontRendererObj.drawString(I18n.format("container.crafting", new Object[0]),
                86 + ContainerSatchels.GUI_SIDE_PADDING, 16, 4210752);
    }
    
    @Override
    protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
        boolean hasSatchel = satchelsSlots.getSatchelProps().hasSatchel();
        
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(field_147001_a);
        int k = this.guiLeft + ContainerSatchels.GUI_SIDE_PADDING;
        int l = this.guiTop;
        
        int playerXOff = satchelsSlots.getArmorXOffset();
        
        this.drawTexturedModalRect(k, l, 0, 0, originalXSize, playerY);
        
        this.drawTexturedModalRect(k, l + playerY, 0, playerY, 7, playerH);
        this.drawTexturedModalRect(k + 7, l + playerY, 3, playerY, playerXOff, playerH);
        this.drawTexturedModalRect(k + 7 + playerXOff, l + playerY, 7, playerY, 18, playerH);
        this.drawTexturedModalRect(k + playerX + playerXOff, l + playerY, playerX, playerY, playerW / 2, playerH);
        this.drawTexturedModalRect(k + playerX + playerXOff + playerW / 2, l + playerY, playerX + playerW / 2 + playerXOff, playerY, playerW - playerW / 2 - playerXOff, playerH);
        this.drawTexturedModalRect(k + playerX + playerW, l + playerY, playerX + playerW, playerY, originalXSize - (playerX + playerW), playerH);
        
        this.drawTexturedModalRect(k, l + playerY + playerH, 0, playerY + playerH, originalXSize, 2);
        
        if(hasSatchel) {
            GL11.glPushAttrib(GL11.GL_CURRENT_BIT);
            ItemStack satchel = satchelsSlots.getSatchelProps().getSatchelStack();
            setGuiColor(satchel != null ? satchel.getItem().getColorFromItemStack(satchel, 0) : ConfigSatchels.satchelBgColorRgb);
            drawSatchelRow(k, l + 81);
            GL11.glPopAttrib();
        }
        
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(field_147001_a);
        this.drawTexturedModalRect(k, l + 80 + (hasSatchel ? 18 + 3 : 0), 0, 80 + (hasSatchel ? 3 : 0), originalXSize, this.ySize - 80 - (hasSatchel ? 16 + 3 : 0));
        
        GL11.glPushAttrib(GL11.GL_CURRENT_BIT);
        for(int side = 0; side < 2; side++) {
            List<Slot> pouchSlots = side == 0 ? satchelsSlots.getEnabledLeftPouchSlots() : satchelsSlots.getEnabledRightPouchSlots();
            if(!pouchSlots.isEmpty()) {
                ItemStack pouch = side == 0
                        ? satchelsSlots.getSatchelProps().getLeftPouchStack()
                        : satchelsSlots.getSatchelProps().getRightPouchStack();
                int pouchColor = pouch != null ? pouch.getItem().getColorFromItemStack(pouch, 0) : ConfigSatchels.pouchBgColorRgb;
                setGuiColor(pouchColor);
                Slot first = pouchSlots.get(0);
                int no = pouchSlots.size();
                
                boolean left = side == 0;
                
                int firstX = this.guiLeft + first.xDisplayPosition + (left ? -8 : -1);
                int firstY = l+first.yDisplayPosition-1;
                
                int u = left ? 0 : 151;
                int uOff = left ? 0 : 7;
                int edgeXOff = left ? 18 : 0;
                
                int bottomCornerU = left ? 0 : 7;
                int bottomCornerV = 0;
                int topCornerU = left ? 0 : 7;
                int topCornerV = no == 3 ? 7 : 14;
                
                this.mc.getTextureManager().bindTexture(getSidebarTexture());
                drawSidebarRect(firstX+uOff, firstY-18*no+11, u + uOff, 0, 18, 7,
                        left ? 0 : 25, 0);
                
                for(int i = 0; i < no; i++) {
                    drawSidebarBody(firstX, firstY-18*i, left);
                }
                drawSidebarBottom(firstX+uOff, firstY+18, left, u + uOff);
                
                if(no == 8 && !hasSatchel) {
                    drawSidebarRect(firstX+edgeXOff, firstY-18*no+11, left ? 169 : 0, 0, 7, 7,
                            left ? 0 : 7, 32);
                }
                
                GL11.glPushAttrib(GL11.GL_TEXTURE_BIT);
                this.mc.getTextureManager().bindTexture(getSidebarCornersTexture());
                setGuiColor(getCornerColor(left, true, pouchColor));
                func_146110_a(firstX + edgeXOff, firstY - 18 * no + 11, topCornerU, topCornerV,
                        7, 7, 14.0F, 21.0F);
                setGuiColor(getCornerColor(left, false, pouchColor));
                func_146110_a(firstX + edgeXOff, firstY + 18, bottomCornerU, bottomCornerV,
                        7, 7, 14.0F, 21.0F);
                GL11.glPopAttrib();
                GlTextureStateCompat.synchronizeCurrentBinding();
            }
        }
        
        GL11.glPopAttrib();

        if (satchelsSlots.hasRucksack() && !satchelsSlots.getRucksackSlots().isEmpty()) {
            Slot first = satchelsSlots.getRucksackSlots().get(0);
            int overlayX = this.guiLeft + first.xDisplayPosition - 3;
            int overlayY = this.guiTop + first.yDisplayPosition - 3;
            ItemStack rucksack = ItemRucksack.getEquippedRucksack(this.mc.thePlayer);
            int color = rucksack != null ? rucksack.getItem().getColorFromItemStack(rucksack, 0) : 0xFFFFFF;
            float red = (float)(color >> 16 & 255) / 255.0F;
            float green = (float)(color >> 8 & 255) / 255.0F;
            float blue = (float)(color & 255) / 255.0F;
            GL11.glColor4f(red, green, blue, 1.0F);
            this.mc.getTextureManager().bindTexture(rucksack_overlay);
            this.drawTexturedModalRect(overlayX, overlayY, 0, 0, originalXSize, RUCKSACK_OVERLAY_HEIGHT);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
        
        func_147046_a(k + playerX + 26, l + playerY + 68, 30, (float)(k + 51) - (float)p_146976_2_, (float)(l + 75 - 50) - (float)p_146976_3_, this.mc.thePlayer);
        
        for(int i = 0; i < this.buttonList.size(); i++) {
            GuiButton button = (GuiButton)this.buttonList.get(i);
            int supposedTop = (this.height - this.originalYSize) / 2;
            button.yPosition = getOriginalButtonPosition(button).getRight() + (guiTop - supposedTop);
        }
    }
    
    private Pair<Integer, Integer> getOriginalButtonPosition(GuiButton button) {
        Pair<Integer, Integer> originalPos = originalButtonPositions.get(button);
        if(originalPos == null) {
            originalButtonPositions.put(button, (originalPos = Pair.of(button.xPosition, button.yPosition)));
        }
        return originalPos;
    }

    private ResourceLocation getSidebarTexture() {
        switch (ConfigSatchels.sidebarTextureSource) {
            case INVENTORY:
                return field_147001_a;
            case CHEST:
                return vanilla_chest_texture;
            case CUSTOM:
            default:
                return custom_sidebar;
        }
    }

    private ResourceLocation getSidebarCornersTexture() {
        if (ConfigSatchels.sidebarTextureSource != ConfigSatchels.SidebarTextureSource.CHEST) {
            return custom_sidebar_corners;
        }
        if (this.mc.getTextureManager().getTexture(chest_sidebar_corners) == null) {
            this.mc.getTextureManager().loadTexture(chest_sidebar_corners,
                    new ChestSidebarCornersTexture(vanilla_chest_texture, custom_sidebar_corners));
        }
        return chest_sidebar_corners;
    }

    private void drawSatchelRow(int x, int y) {
        switch (ConfigSatchels.sidebarTextureSource) {
            case CHEST:
                this.mc.getTextureManager().bindTexture(vanilla_chest_texture);
                this.drawTexturedModalRect(x, y, 0, 15, originalXSize, 20);
                break;
            case CUSTOM:
                this.mc.getTextureManager().bindTexture(custom_satchel_row);
                func_146110_a(x, y, 0.0F, 0.0F, originalXSize, 20, 176.0F, 20.0F);
                break;
            case INVENTORY:
            default:
                this.mc.getTextureManager().bindTexture(field_147001_a);
                this.drawTexturedModalRect(x, y, 0, 81, originalXSize, 20);
                break;
        }
    }

    private static void setGuiColor(int color) {
        GL11.glColor4f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F,
                (color & 255) / 255.0F, 1.0F);
    }

    private static int getCornerColor(boolean left, boolean top, int inherited) {
        int configured;
        if (left) {
            configured = top ? ConfigSatchels.topLeftCornerColor : ConfigSatchels.bottomLeftCornerColor;
        } else {
            configured = top ? ConfigSatchels.topRightCornerColor : ConfigSatchels.bottomRightCornerColor;
        }
        return configured >= 0 ? configured : inherited;
    }

    private void drawSidebarRect(int x, int y, int u, int v, int width, int height, int customU, int customV) {
        if (ConfigSatchels.sidebarTextureSource == ConfigSatchels.SidebarTextureSource.CUSTOM) {
            func_146110_a(x, y, customU, customV, width, height, 50.0F, 39.0F);
        } else {
            this.drawTexturedModalRect(x, y, u, v, width, height);
        }
    }

    private void drawSidebarBody(int x, int y, boolean left) {
        if (ConfigSatchels.sidebarTextureSource == ConfigSatchels.SidebarTextureSource.CUSTOM) {
            func_146110_a(x, y, left ? 0.0F : 25.0F, 7.0F, 25, 18, 50.0F, 39.0F);
        } else if (ConfigSatchels.sidebarTextureSource == ConfigSatchels.SidebarTextureSource.CHEST) {
            this.drawTexturedModalRect(x, y, left ? 0 : 151, 17, 25, 18);
        } else {
            this.drawTexturedModalRect(x, y, left ? 0 : 151, 141, 25, 18);
        }
    }

    private void drawSidebarBottom(int x, int y, boolean left, int inventoryU) {
        if (ConfigSatchels.sidebarTextureSource == ConfigSatchels.SidebarTextureSource.CUSTOM) {
            func_146110_a(x, y, left ? 0.0F : 25.0F, 25.0F, 18, 7, 50.0F, 39.0F);
        } else {
            this.drawTexturedModalRect(x, y, inventoryU,
                    ConfigSatchels.sidebarTextureSource == ConfigSatchels.SidebarTextureSource.CHEST ? 215 : 159,
                    18, 7);
        }
    }

    private boolean hasEquippedRucksack() {
        ItemStack stack = this.mc != null && this.mc.thePlayer != null ? ItemRucksack.getEquippedRucksack(this.mc.thePlayer) : null;
        return stack != null && stack.getItem() == ModItems.rucksack;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        int prev = this.ySize;
        this.ySize = extendedYSize;
        try {
            super.mouseClicked(mouseX, mouseY, mouseButton);
        } finally {
            this.ySize = prev;
        }
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int state) {
        int prev = this.ySize;
        this.ySize = extendedYSize;
        try {
            super.mouseMovedOrUp(mouseX, mouseY, state);
        } finally {
            this.ySize = prev;
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        int prev = this.ySize;
        this.ySize = extendedYSize;
        try {
            super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        } finally {
            this.ySize = prev;
        }
    }

}
