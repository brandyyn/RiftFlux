package com.voidsrift.riftflux.legendgear.locallooks.client;

import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksPlayerData;
import com.voidsrift.riftflux.net.MsgSetLocalLooks;
import com.voidsrift.riftflux.net.RFNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.MalformedURLException;

public final class LookCustomizationScreen extends GuiScreen {
    private static final ResourceLocation MIRROR_TEXTURE =
            new ResourceLocation("locallooks", "textures/gui/mirror.png");
    private static final ResourceLocation MIRROR_SHEEN_TEXTURE =
            new ResourceLocation("locallooks", "textures/gui/mirror_sheen.png");
    private static final int SIZE_PX = 250;

    private final boolean offhand;
    private GuiTextField skinUrlField;
    private String enteredUrl;
    private boolean customSkin;
    private boolean smallArms;
    private byte[] skinBytes;
    private int loadingWarning;
    private float sheenProgress;

    public LookCustomizationScreen(boolean offhand) {
        this.offhand = offhand;
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        LocalLooksPlayerData data = LocalLooksPlayerData.get(player);
        this.customSkin = data != null && data.hasCustomSkin();
        this.enteredUrl = data == null ? "" : data.getSkinUrl();
        this.smallArms = data != null && data.hasSlimArms();
        this.skinBytes = data == null || data.getSkinBytes() == null ? null : data.getSkinBytes().clone();
    }

    public LookCustomizationScreen(boolean offhand, File file) {
        this(offhand);
        this.loadLocalFile(file);
    }

    private void loadLocalFile(File file) {
        if (file == null || !file.isFile()) {
            return;
        }
        try {
            byte[] bytes = readFile(file);
            java.awt.image.BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(bytes));
            if (bytes.length <= com.voidsrift.riftflux.legendgear.locallooks.LocalLooksContent.MAX_SKIN_BYTES
                    && image != null && image.getWidth() == image.getHeight()) {
                this.skinBytes = bytes;
                this.enteredUrl = "";
                this.customSkin = true;
                this.applyPreview();
            }
        } catch (Exception ignored) {
        }
    }

    private static byte[] readFile(File file) throws IOException {
        FileInputStream input = new FileInputStream(file);
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream((int) Math.min(file.length(), 65536L));
            byte[] buffer = new byte[8192];
            int read;
            while ((read = input.read(buffer)) >= 0) {
                output.write(buffer, 0, read);
                if (output.size() > com.voidsrift.riftflux.legendgear.locallooks.LocalLooksContent.MAX_SKIN_BYTES) {
                    throw new IOException("skin is too large");
                }
            }
            return output.toByteArray();
        } finally {
            input.close();
        }
    }

    @Override
    public void initGui() {
        super.initGui();
        int left = (this.width - SIZE_PX - 200) / 2;
        int top = (this.height - SIZE_PX + 10) / 2;
        this.skinUrlField = new GuiTextField(this.fontRendererObj, left + 130, top + 50, 180, 20);
        this.skinUrlField.setMaxStringLength(512);
        this.skinUrlField.setText(this.enteredUrl);
        this.buttonList.add(new GuiButton(0, left + 128, top + 75, 100, 20,
                StatCollector.translateToLocal("gui.locallooks.refresh")));
        this.buttonList.add(new GuiButton(1, left + 128, top + 100, 100, 20,
                StatCollector.translateToLocal("gui.locallooks.select_file")));
        this.buttonList.add(new GuiButton(2, left + 150, top + 160, 140, 20,
                StatCollector.translateToLocal("gui.locallooks.toggle_arms")));
        this.buttonList.add(new GuiButton(3, left + 150, top + 190, 140, 20,
                StatCollector.translateToLocal("gui.locallooks.reset")));
        this.buttonList.add(new GuiButton(4, left + 150, top + 220, 140, 20,
                StatCollector.translateToLocal("gui.done")));
        this.updateButtonState();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (this.skinUrlField != null) {
            this.skinUrlField.updateCursorCounter();
        }
        this.sheenProgress += 0.5F;
        this.updateButtonState();
    }

    private void updateButtonState() {
        if (this.skinUrlField != null && this.buttonList.size() > 0) {
            ((GuiButton) this.buttonList.get(0)).enabled = this.skinUrlField.getText().length() > 0;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (this.skinUrlField != null && this.skinUrlField.textboxKeyTyped(typedChar, keyCode)) {
            this.enteredUrl = this.skinUrlField.getText();
            this.skinBytes = null;
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (this.skinUrlField != null) {
            this.skinUrlField.mouseClicked(mouseX, mouseY, button);
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 0) {
            this.enteredUrl = this.skinUrlField.getText();
            this.loadingWarning = LocalLooksSkinClient.testURL(this.enteredUrl);
            if (this.loadingWarning == 0) {
                this.customSkin = true;
                this.skinBytes = null;
                this.applyPreview();
            }
        } else if (button.id == 1) {
            this.mc.displayGuiScreen(new LocalSkinSelectionScreen(this.offhand));
        } else if (button.id == 2) {
            this.smallArms = !this.smallArms;
            this.applyPreview();
        } else if (button.id == 3) {
            this.customSkin = false;
            this.enteredUrl = "";
            this.skinBytes = null;
            this.skinUrlField.setText("");
            this.loadingWarning = 0;
            this.applyPreview();
        } else if (button.id == 4) {
            this.saveAndClose();
        }
    }

    private void applyPreview() {
        LocalLooksSkinClient.applyLocalPreview(
                this.mc.thePlayer,
                this.customSkin,
                this.enteredUrl,
                this.smallArms,
                this.skinBytes
        );
    }

    private void saveAndClose() {
        if (RFNetwork.CH != null) {
            RFNetwork.CH.sendToServer(new MsgSetLocalLooks(
                    this.customSkin,
                    this.smallArms,
                    this.offhand,
                    this.enteredUrl,
                    this.skinBytes
            ));
        }
        this.mc.displayGuiScreen(null);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        int left = (this.width - SIZE_PX - 200) / 2;
        int top = (this.height - SIZE_PX + 10) / 2;

        LocalLooksGuiRender.drawTexture(MIRROR_TEXTURE, left, top, SIZE_PX, SIZE_PX, 1.0F);
        this.drawString(this.fontRendererObj,
                StatCollector.translateToLocal("gui.locallooks.mirror_title"),
                left + 95,
                top + 4,
                0xA0A0A0);
        this.drawString(this.fontRendererObj,
                StatCollector.translateToLocal("gui.locallooks.enter_url"),
                left + 230,
                top + 30,
                0xA0A0A0);
        if (this.loadingWarning > 0) {
            this.drawString(this.fontRendererObj,
                    StatCollector.translateToLocal("gui.locallooks.url_warning_" + this.loadingWarning),
                    left + 320,
                    top + 77,
                    0xFF5555);
        }

        this.drawPlayerPreview(left, top, mouseX, mouseY);
        float alpha = 0.3F + (float) Math.sin(this.sheenProgress * 0.01F) * 0.1F;
        LocalLooksGuiRender.drawTexture(MIRROR_SHEEN_TEXTURE, left, top, SIZE_PX, SIZE_PX, alpha);
        if (this.skinUrlField != null) {
            this.skinUrlField.drawTextBox();
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawPlayerPreview(int left, int top, int mouseX, int mouseY) {
        EntityClientPlayerMP player = this.mc.thePlayer;
        if (player == null) {
            return;
        }
        float mouseYaw = (float) Math.atan((double) (-mouseX) / 40.0D);
        float mousePitch = (float) Math.atan((double) (-mouseY) / 40.0D);
        float oldRenderYawOffset = player.renderYawOffset;
        float oldRotationYaw = player.rotationYaw;
        float oldRotationPitch = player.rotationPitch;
        float oldRotationYawHead = player.rotationYawHead;
        float oldPrevRotationYawHead = player.prevRotationYawHead;
        player.renderYawOffset = 180.0F + mouseYaw * 20.0F;
        player.rotationYaw = 180.0F + mouseYaw * 40.0F;
        player.rotationPitch = -mousePitch * 20.0F;
        player.rotationYawHead = player.rotationYaw;
        player.prevRotationYawHead = player.rotationYaw;
        GuiInventory.func_147046_a(left + 125, top + 195, 70, player.rotationYaw, player.rotationPitch, player);
        player.renderYawOffset = oldRenderYawOffset;
        player.rotationYaw = oldRotationYaw;
        player.rotationPitch = oldRotationPitch;
        player.rotationYawHead = oldRotationYawHead;
        player.prevRotationYawHead = oldPrevRotationYawHead;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
