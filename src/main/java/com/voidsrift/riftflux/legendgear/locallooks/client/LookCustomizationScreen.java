package com.voidsrift.riftflux.legendgear.locallooks.client;

import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksPlayerData;
import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksContent;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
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
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public final class LookCustomizationScreen extends GuiScreen {
    private static final ResourceLocation MIRROR_TEXTURE =
            new ResourceLocation("locallooks", "textures/gui/mirror.png");
    private static final ResourceLocation MIRROR_SHEEN_TEXTURE =
            new ResourceLocation("locallooks", "textures/gui/mirror_sheen.png");
    private static final int SIZE_PX = 250;
    // GuiInventory's helper starts the model at Z=50. Keep the enlarged
    // preview in front of the mirror background instead of pushing it behind
    // the GUI depth plane, where the body gets clipped away.
    private static final float PLAYER_PREVIEW_Z_OFFSET = 100.0F;
    private static final int[] MIRROR_FRAME_PIXELS = {
            0x15, 0x16, 0x17, 0x18, 0x19, 0x1A,
            0x24, 0x25, 0x26, 0x27, 0x28, 0x29, 0x2A, 0x2B,
            0x33, 0x34, 0x35, 0x3A, 0x3B, 0x3C,
            0x42, 0x43, 0x44, 0x4B, 0x4C, 0x4D,
            0x52, 0x53, 0x5C, 0x5D,
            0x62, 0x63, 0x6C, 0x6D,
            0x72, 0x73, 0x7C, 0x7D,
            0x82, 0x83, 0x8C, 0x8D,
            0x92, 0x93, 0x9C, 0x9D,
            0xA2, 0xA3, 0xAC, 0xAD,
            0xB2, 0xB3, 0xB4, 0xBB, 0xBC, 0xBD,
            0xC3, 0xC4, 0xC5, 0xCA, 0xCB, 0xCC,
            0xD4, 0xD5, 0xD6, 0xD7, 0xD8, 0xD9, 0xDA, 0xDB,
            0xE5, 0xE6, 0xE7, 0xE8, 0xE9, 0xEA
        };

    private final boolean offhand;
    private GuiTextField skinUrlField;
    private String enteredUrl;
    private boolean customSkin;
    private boolean smallArms;
    private byte[] skinBytes;
    private File localSkinFile;
    private int loadingWarning;
    private float sheenProgress;
    private float previousSheenProgress;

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

    /** Opens the editor with a skin chosen from the kill-trophy collection. */
    public LookCustomizationScreen(boolean offhand, String url, boolean slimArms, byte[] skinBytes) {
        this(offhand);
        this.customSkin = true;
        this.smallArms = slimArms;
        this.skinBytes = skinBytes == null ? null : skinBytes.clone();
        this.enteredUrl = this.skinBytes == null && url != null ? url : "";
        this.localSkinFile = null;
    }

    private boolean loadLocalFile(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }
        try {
            byte[] bytes = readFile(file);
            java.awt.image.BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(bytes));
            if (bytes.length <= com.voidsrift.riftflux.legendgear.locallooks.LocalLooksContent.MAX_SKIN_BYTES
                    && image != null
                    && LocalLooksContent.isSupportedSkinSize(image.getWidth(), image.getHeight())) {
                this.localSkinFile = file.getAbsoluteFile();
                this.skinBytes = bytes;
                // Keep the selected file source visible in the field, as the
                // reference LocalLooks screen does. The raw bytes remain the
                // authoritative payload sent to the server.
                this.enteredUrl = file.toURI().toString();
                this.customSkin = true;
                if (this.skinUrlField != null) {
                    this.skinUrlField.setText(this.enteredUrl);
                }
                return true;
            }
        } catch (Exception ignored) {
        }
        return false;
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
        // Keep control positions identical to the original LocalLooks screen.
        // The mirror itself is drawn with a separate, shifted origin below so
        // the controls sit to its right instead of on top of it.
        int left = (this.width - SIZE_PX) / 2;
        int top = (this.height - SIZE_PX) / 2;
        this.skinUrlField = new GuiTextField(this.fontRendererObj, left + 130, top + 50, 180, 20);
        this.skinUrlField.setMaxStringLength(512);
        this.skinUrlField.setText(this.enteredUrl);
        // Keep every control centered under the URL field.  The URL field is
        // 180px wide at left + 130, so a 140px button column starts at
        // left + 150 and shares the same center.
        int buttonLeft = left + 150;
        int buttonTop = top + 75;
        int buttonStep = 25;
        this.buttonList.add(new GuiButton(1, buttonLeft, buttonTop, 140, 20,
                StatCollector.translateToLocal("gui.locallooks.select_file")));
        this.buttonList.add(new GuiButton(5, buttonLeft, buttonTop + buttonStep, 140, 20,
                StatCollector.translateToLocal("gui.locallooks.trophies")));
        this.buttonList.add(new GuiButton(0, buttonLeft, buttonTop + buttonStep * 2, 140, 20,
                StatCollector.translateToLocal("gui.locallooks.refresh")));
        this.buttonList.add(new GuiButton(2, buttonLeft, buttonTop + buttonStep * 3, 140, 20,
                StatCollector.translateToLocal("gui.locallooks.toggle_arms")));
        this.buttonList.add(new GuiButton(3, buttonLeft, buttonTop + buttonStep * 4, 140, 20,
                StatCollector.translateToLocal("gui.locallooks.reset")));
        this.buttonList.add(new GuiButton(4, buttonLeft, buttonTop + buttonStep * 5, 140, 20,
                StatCollector.translateToLocal("gui.done")));
        this.updateButtonState();
        if (this.customSkin && (this.skinBytes != null || this.enteredUrl.length() > 0)) {
            // The selected-file constructor runs before GuiScreen assigns mc.
            // Apply the byte-backed preview once the screen is fully initialized.
            this.applyPreview();
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (this.skinUrlField != null) {
            this.skinUrlField.updateCursorCounter();
        }
        this.previousSheenProgress = this.sheenProgress;
        if (this.sheenProgress > 0.0F) {
            this.sheenProgress -= 0.5F;
        }
        this.updateButtonState();
    }

    private void updateButtonState() {
        if (this.skinUrlField == null) {
            return;
        }
        for (Object entry : this.buttonList) {
            if (entry instanceof GuiButton && ((GuiButton) entry).id == 0) {
                ((GuiButton) entry).enabled = this.skinUrlField.getText().length() > 0;
                return;
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (this.mc.gameSettings.keyBindInventory.getKeyCode() == keyCode) {
            // Treat the inventory key like Done so changes are sent before the
            // mirror screen closes. Otherwise the preview is local-only and the
            // server restores the previous skin after the next login.
            this.saveAndClose();
            return;
        }
        if (this.skinUrlField != null && this.skinUrlField.textboxKeyTyped(typedChar, keyCode)) {
            this.enteredUrl = this.skinUrlField.getText();
            this.localSkinFile = null;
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
            if (this.localSkinFile != null) {
                if (this.loadLocalFile(this.localSkinFile)) {
                    this.loadingWarning = 0;
                    this.applyPreview();
                }
                return;
            }
            this.loadingWarning = LocalLooksSkinClient.testURL(this.enteredUrl);
            if (this.loadingWarning == 0) {
                this.customSkin = true;
                this.skinBytes = null;
                this.applyPreview();
            }
        } else if (button.id == 1) {
            this.mc.displayGuiScreen(new LocalSkinSelectionScreen(this.offhand));
        } else if (button.id == 5) {
            this.mc.displayGuiScreen(new TrophySkinScreen(this.offhand));
        } else if (button.id == 2) {
            this.smallArms = !this.smallArms;
            this.applyPreview();
        } else if (button.id == 3) {
            this.customSkin = false;
            this.enteredUrl = "";
            this.localSkinFile = null;
            this.skinBytes = null;
            this.skinUrlField.setText("");
            this.loadingWarning = 0;
            this.applyPreview();
        } else if (button.id == 4) {
            this.saveAndClose();
        }
    }

    private void applyPreview() {
        this.sheenProgress = 1.0F;
        LocalLooksSkinClient.applyLocalPreview(
                this.mc.thePlayer,
                this.customSkin,
                this.skinBytes == null ? this.enteredUrl : "",
                this.smallArms,
                this.skinBytes
        );
    }

    private void saveAndClose() {
        if (this.skinUrlField != null) {
            this.enteredUrl = this.skinUrlField.getText().trim();
        } else if (this.enteredUrl == null) {
            this.enteredUrl = "";
        }

        // A selected local file is represented by its bytes. A typed URL does not
        // need the Refresh button before it becomes an active custom skin.
        this.customSkin = this.skinBytes != null || !this.enteredUrl.isEmpty();
        this.applyPreview();

        if (RFNetwork.CH != null) {
            RFNetwork.CH.sendToServer(new MsgSetLocalLooks(
                    this.customSkin,
                    this.smallArms,
                    this.offhand,
                    this.skinBytes == null ? this.enteredUrl : "",
                    this.skinBytes
            ));
        }
        this.mc.displayGuiScreen(null);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        // The original screen draws the widgets first, then the mirror and
        // player preview over that background.
        super.drawScreen(mouseX, mouseY, partialTicks);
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
        // The glass reflection is translucent and belongs in front of the
        // player. The opaque colored frame is drawn last so it also covers
        // anything that reaches the rim, without clipping the model inside
        // the opening.
        this.drawMirrorSheen(left, top, partialTicks);
        LocalLooksGuiRender.drawTexturePixels(
                MIRROR_TEXTURE,
                left,
                top,
                SIZE_PX,
                SIZE_PX,
                1.0F,
                MIRROR_FRAME_PIXELS,
                16,
                100.0D
        );
        if (this.skinUrlField != null) {
            this.skinUrlField.drawTextBox();
        }
    }

    private void drawMirrorSheen(int left, int top, float partialTicks) {
        float pulse = 0.3F;
        if (this.mc.thePlayer != null) {
            pulse += (float) Math.sin((this.mc.thePlayer.ticksExisted + partialTicks) * 0.01F) * 0.1F;
        }
        float transition = this.previousSheenProgress
                + (this.sheenProgress - this.previousSheenProgress) * partialTicks;
        float alpha = pulse + (0.2F * transition) * (1.0F - pulse);
        LocalLooksGuiRender.drawTexture(
                MIRROR_SHEEN_TEXTURE,
                left,
                top,
                SIZE_PX,
                SIZE_PX,
                Math.max(0.0F, Math.min(1.0F, alpha)),
                20.0D
        );
    }

    private void drawPlayerPreview(int left, int top, int mouseX, int mouseY) {
        EntityClientPlayerMP player = this.mc.thePlayer;
        if (player == null) {
            return;
        }
        int previewX = left + 125;
        int previewY = top + 195;
        // The legacy helper performs the atan/yaw/pitch conversion itself.
        // Pass the cursor offset from the model center, matching vanilla GUI
        // inventory previews, so the head follows the actual mouse position.
        float cursorX = (float) previewX - (float) mouseX;
        float cursorY = (float) (previewY - 50) - (float) mouseY;
        float previewYawOffset = (float) Math.atan(cursorX / 40.0F) * 20.0F;
        float previewYaw = (float) Math.atan(cursorX / 40.0F) * 40.0F;
        float previewPitch = -(float) Math.atan(cursorY / 40.0F) * 20.0F;
        float oldPrevRenderYawOffset = player.prevRenderYawOffset;
        float oldPrevRotationYaw = player.prevRotationYaw;
        float oldPrevRotationPitch = player.prevRotationPitch;
        // GuiInventory updates the current pose but not these previous-frame
        // values. Keep interpolation from blending the mirror pose with the
        // player's live world pose while the model is being drawn.
        player.prevRenderYawOffset = previewYawOffset;
        player.prevRotationYaw = previewYaw;
        player.prevRotationPitch = previewPitch;
        try {
            // GuiInventory's helper always translates the model to Z=50. The
            // mirror uses a much larger preview scale than vanilla inventory,
            // so keep the whole preview in front of the mirror background while
            // retaining the vanilla renderer, pose, lighting, and equipment
            // layers.
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 0.0F, PLAYER_PREVIEW_Z_OFFSET);
            if (ModConfig.skinPortRenderArmBackfaces) {
                SkinPortBackfaceRenderState.begin();
            }
            try {
                GuiInventory.func_147046_a(previewX, previewY, 70, cursorX, cursorY, player);
            } finally {
                if (ModConfig.skinPortRenderArmBackfaces) {
                    SkinPortBackfaceRenderState.end();
                }
                GL11.glPopMatrix();
            }
        } finally {
            player.prevRenderYawOffset = oldPrevRenderYawOffset;
            player.prevRotationYaw = oldPrevRotationYaw;
            player.prevRotationPitch = oldPrevRotationPitch;
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
