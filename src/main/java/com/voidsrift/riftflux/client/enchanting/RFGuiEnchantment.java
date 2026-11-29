package com.voidsrift.riftflux.client.enchanting;

import com.voidsrift.riftflux.client.ScaledResolutionCache;
import com.voidsrift.riftflux.enchanting.EnchantingFuel;
import com.voidsrift.riftflux.enchanting.EnchantingPowerConfig;
import com.voidsrift.riftflux.enchanting.RFContainerEnchantment;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnchantmentNameParts;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.util.glu.Project;

/** 1.8-style enchanting menu for {@link RFContainerEnchantment}, ported from Et Futurum Requiem's menu. */
public class RFGuiEnchantment extends GuiContainer {
    private static final ResourceLocation TEXTURE = new ResourceLocation("riftflux", "textures/gui/container/enchanting_table.png");
    private static final ResourceLocation BOOK_TEXTURE = new ResourceLocation("textures/entity/enchanting_table_book.png");
    private static final ModelBook BOOK = new ModelBook();

    private final InventoryPlayer playerInventory;
    private final RFContainerEnchantment container;
    private final String customName;
    private final ItemStack fuelStack;
    private final Random random = new Random();
    private ItemStack last;
    private float flip;
    private float oFlip;
    private float flipT;
    private float flipA;
    private float open;
    private float oOpen;

    public RFGuiEnchantment(InventoryPlayer inventory, World world, int x, int y, int z, String customName) {
        super(new RFContainerEnchantment(inventory, world, x, y, z));
        this.playerInventory = inventory;
        this.container = (RFContainerEnchantment) this.inventorySlots;
        this.customName = customName;
        this.fuelStack = EnchantingFuel.displayStack();
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRendererObj.drawString(this.customName == null ? I18n.format("container.enchant") : this.customName, 12, 5, 0x404040);
        this.fontRendererObj.drawString(I18n.format(this.playerInventory.getInventoryName()), 8, this.ySize - 96 + 2, 0x404040);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        this.animateBook();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        int left = (this.width - this.xSize) / 2;
        int top = (this.height - this.ySize) / 2;
        for (int option = 0; option < 3; option++) {
            int dx = mouseX - (left + 60);
            int dy = mouseY - (top + 14 + 19 * option);
            if (dx >= 0 && dy >= 0 && dx < 108 && dy < 19 && this.container.enchantItem(this.mc.thePlayer, option)) {
                this.mc.playerController.sendEnchantPacket(this.container.windowId, option);
            }
        }
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        int left = (this.width - this.xSize) / 2;
        int top = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(left, top, 0, 0, this.xSize, this.ySize);
        if (this.container.noFuel) {
            // One centred item slot instead of the texture's item and fuel slots.
            drawRect(left + 14, top + 46, left + 52, top + 64, 0xFFC6C6C6);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager().bindTexture(TEXTURE);
            this.drawTexturedModalRect(left + 24, top + 46, 14, 46, 18, 18);
        } else if (!EnchantingFuel.texturedFuelIcon()) {
            // The texture's fuel slot shows an amethyst shard; cover it with the plain item slot.
            this.drawTexturedModalRect(left + 34, top + 46, 14, 46, 18, 18);
        }
        this.drawBook(partialTicks);
        this.drawOptions(left, top, mouseX, mouseY);
        if (!this.container.noFuel && !EnchantingFuel.texturedFuelIcon() && this.container.table.getStackInSlot(1) == null) {
            this.drawFuelGhost(left + 35, top + 47);
        }
    }

    private void drawBook(float partialTicks) {
        GL11.glPushMatrix();
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        ScaledResolution scaled = ScaledResolutionCache.get(this.mc);
        int factor = scaled.getScaleFactor();
        GL11.glViewport((scaled.getScaledWidth() - 320) / 2 * factor, (scaled.getScaledHeight() - 240) / 2 * factor,
                320 * factor, 240 * factor);
        GL11.glTranslatef(-0.34F, 0.23F, 0.0F);
        Project.gluPerspective(90.0F, 1.3333334F, 9.0F, 80.0F);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glLoadIdentity();
        RenderHelper.enableStandardItemLighting();
        GL11.glTranslatef(0.0F, 3.3F, -16.0F);
        GL11.glScalef(5.0F, 5.0F, 5.0F);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(BOOK_TEXTURE);
        GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
        float openness = this.oOpen + (this.open - this.oOpen) * partialTicks;
        GL11.glTranslatef((1.0F - openness) * 0.2F, (1.0F - openness) * 0.1F, (1.0F - openness) * 0.25F);
        GL11.glRotatef(-(1.0F - openness) * 90.0F - 90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
        float left = this.oFlip + (this.flip - this.oFlip) * partialTicks + 0.25F;
        float right = this.oFlip + (this.flip - this.oFlip) * partialTicks + 0.75F;
        left = MathHelper.clamp_float((left - MathHelper.truncateDoubleToInt(left)) * 1.6F - 0.3F, 0.0F, 1.0F);
        right = MathHelper.clamp_float((right - MathHelper.truncateDoubleToInt(right)) * 1.6F - 0.3F, 0.0F, 1.0F);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        BOOK.render(null, 0.0F, left, right, openness, 0.0F, 0.0625F);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glViewport(0, 0, this.mc.displayWidth, this.mc.displayHeight);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();
        RenderHelper.disableStandardItemLighting();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void drawOptions(int left, int top, int mouseX, int mouseY) {
        EnchantmentNameParts.instance.reseedRandomGenerator(this.container.enchantmentSeed);
        int fuel = this.container.fuelAmount();
        boolean creative = this.mc.thePlayer.capabilities.isCreativeMode;
        for (int option = 0; option < 3; option++) {
            int x = left + 60;
            int textX = x + 20;
            int rowY = top + 14 + 19 * option;
            String runes = EnchantmentNameParts.instance.generateNewRandomName();
            this.zLevel = 0.0F;
            this.mc.getTextureManager().bindTexture(TEXTURE);
            int level = this.container.enchantLevels[option];
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (level == 0) {
                this.drawTexturedModalRect(x, rowY, 0, 185, 108, 19);
                continue;
            }
            String levelText = Integer.toString(level);
            FontRenderer galactic = this.mc.standardGalacticFontRenderer;
            int color;
            if (!(fuel >= option + 1 && (this.mc.thePlayer.experienceLevel >= level || creative))) {
                this.drawTexturedModalRect(x, rowY, 0, 185, 108, 19);
                this.drawTexturedModalRect(x + 1, rowY + 1, 16 * option, 239, 16, 16);
                galactic.drawSplitString(runes, textX, rowY + 2, 86, (6839882 & 0xFEFEFE) >> 1);
                color = 4226832;
            } else {
                int dx = mouseX - x;
                int dy = mouseY - rowY;
                int runeColor = 6839882;
                if (dx >= 0 && dy >= 0 && dx < 108 && dy < 19) {
                    this.drawTexturedModalRect(x, rowY, 0, 204, 108, 19);
                    runeColor = 0xFFFF80;
                } else {
                    this.drawTexturedModalRect(x, rowY, 0, 166, 108, 19);
                }
                this.drawTexturedModalRect(x + 1, rowY + 1, 16 * option, 223, 16, 16);
                galactic.drawSplitString(runes, textX, rowY + 2, 86, runeColor);
                color = 8453920;
            }
            FontRenderer font = this.mc.fontRenderer;
            font.drawStringWithShadow(levelText, textX + 86 - font.getStringWidth(levelText), rowY + 9, color);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    /** Faded fuel item in the empty fuel slot, for fuels without a texture icon. */
    private void drawFuelGhost(int x, int y) {
        RenderHelper.enableGUIStandardItemLighting();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        itemRender.renderItemAndEffectIntoGUI(this.fontRendererObj, this.mc.getTextureManager(), this.fuelStack, x, y);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        drawRect(x, y, x + 16, y + 16, 0xA08B8B8B);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        boolean creative = this.mc.thePlayer.capabilities.isCreativeMode;
        int fuel = this.container.fuelAmount();
        for (int option = 0; option < 3; option++) {
            int level = this.container.enchantLevels[option];
            if (level <= 0 || !this.func_146978_c(60, 14 + 19 * option, 108, 17, mouseX, mouseY)) {
                continue;
            }
            List<String> lines = new ArrayList<String>();
            int id = this.container.enchantmentIds[option];
            Enchantment enchantment = id < 0 || id >= Enchantment.enchantmentsList.length
                    || !EnchantingPowerConfig.showEnchantmentPreviews ? null : Enchantment.enchantmentsList[id];
            if (enchantment != null) {
                lines.add(EnumChatFormatting.WHITE.toString() + EnumChatFormatting.ITALIC + I18n.format("riftflux.enchant.clue",
                        enchantment.getTranslatedName(this.container.enchantmentClueLevels[option])));
            }
            int fuelCost = option + 1;
            // Creative skips levels but still needs fuel, so it only shows the fuel line, and only when short.
            boolean showFuel = !this.container.noFuel && (!creative || fuel < fuelCost);
            if (!creative || showFuel) {
                if (enchantment != null) {
                    lines.add("");
                }
                if (!creative && this.mc.thePlayer.experienceLevel < level) {
                    lines.add(EnumChatFormatting.RED + I18n.format("riftflux.enchant.level.required", level));
                } else {
                    if (showFuel) {
                        String fuelLabel = EnchantingFuel.acceptsAnyAmethystColor()
                                ? I18n.format(fuelCost == 1 ? "riftflux.enchant.fuel.amethyst.one"
                                        : "riftflux.enchant.fuel.amethyst.many", fuelCost)
                                : I18n.format("riftflux.enchant.fuel", fuelCost, this.fuelStack.getDisplayName());
                        lines.add((fuel >= fuelCost ? EnumChatFormatting.GRAY : EnumChatFormatting.RED)
                                + fuelLabel);
                    }
                    if (!creative) {
                        int xp = RFContainerEnchantment.xpCost(option, level);
                        lines.add(EnumChatFormatting.GRAY
                                + I18n.format(xp == 1 ? "riftflux.enchant.level.one" : "riftflux.enchant.level.many", xp));
                    }
                }
            }
            if (!lines.isEmpty()) {
                this.drawHoveringText(lines, mouseX, mouseY, this.fontRendererObj);
            }
            break;
        }
    }

    private void animateBook() {
        ItemStack stack = this.inventorySlots.getSlot(0).getStack();
        if (!ItemStack.areItemStacksEqual(stack, this.last)) {
            this.last = stack;
            do {
                this.flipT += this.random.nextInt(4) - this.random.nextInt(4);
            } while (this.flip <= this.flipT + 1.0F && this.flip >= this.flipT - 1.0F);
        }
        this.oFlip = this.flip;
        this.oOpen = this.open;
        boolean hasOption = false;
        for (int option = 0; option < 3; option++) {
            if (this.container.enchantLevels[option] != 0) {
                hasOption = true;
                break;
            }
        }
        this.open = MathHelper.clamp_float(this.open + (hasOption ? 0.2F : -0.2F), 0.0F, 1.0F);
        float target = MathHelper.clamp_float((this.flipT - this.flip) * 0.4F, -0.2F, 0.2F);
        this.flipA += (target - this.flipA) * 0.9F;
        this.flip += this.flipA;
    }
}
