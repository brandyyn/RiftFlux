package com.voidsrift.riftflux.legendgear.locallooks.client;

import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksContent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public final class SkinListWidget extends GuiSlot {
    private final List<Entry> entries = new ArrayList<Entry>();
    private String[] knownFilePaths = new String[0];
    private long[] knownFileLengths = new long[0];
    private long[] knownFileTimes = new long[0];
    private int selected = -1;

    public SkinListWidget(Minecraft minecraft, int width, int height) {
        super(minecraft, width, height, 30, height - 55 + 4, 70);
        this.setShowSelectionBox(true);
        this.repopulate();
    }

    public void repopulate() {
        this.repopulate(this.listSkinFiles());
    }

    /** Refreshes only when the skin folder contents or file metadata changed. */
    public void refreshIfChanged() {
        File[] files = this.listSkinFiles();
        if (!this.hasSameFiles(files)) {
            this.repopulate(files);
        }
    }

    private void repopulate(File[] files) {
        File selectedFile = this.getSelectedFile();
        for (Entry entry : this.entries) {
            entry.close();
        }
        this.entries.clear();
        this.selected = -1;

        this.rememberFiles(files);
        int index = 0;
        for (File file : files) {
            this.entries.add(new Entry(file, index));
            if (selectedFile != null && selectedFile.equals(file)) {
                this.selected = index;
            }
            index++;
        }
    }

    private File[] listSkinFiles() {
        File folder = LocalLooksSkinClient.getSkinFolder();
        File[] files = folder == null ? null : folder.listFiles();
        if (files == null || files.length == 0) {
            return new File[0];
        }
        List<File> skinFiles = new ArrayList<File>(files.length);
        for (File file : files) {
            String name = file.getName().toLowerCase();
            if (file.isFile() && (name.endsWith(".png") || name.endsWith(".jpg"))) {
                skinFiles.add(file);
            }
        }
        File[] result = skinFiles.toArray(new File[skinFiles.size()]);
        Arrays.sort(result, new Comparator<File>() {
            @Override
            public int compare(File first, File second) {
                return first.getName().compareToIgnoreCase(second.getName());
            }
        });
        return result;
    }

    private boolean hasSameFiles(File[] files) {
        if (files.length != this.knownFilePaths.length) {
            return false;
        }
        for (int i = 0; i < files.length; i++) {
            if (!files[i].getAbsolutePath().equals(this.knownFilePaths[i])
                    || files[i].length() != this.knownFileLengths[i]
                    || files[i].lastModified() != this.knownFileTimes[i]) {
                return false;
            }
        }
        return true;
    }

    private void rememberFiles(File[] files) {
        this.knownFilePaths = new String[files.length];
        this.knownFileLengths = new long[files.length];
        this.knownFileTimes = new long[files.length];
        for (int i = 0; i < files.length; i++) {
            this.knownFilePaths[i] = files[i].getAbsolutePath();
            this.knownFileLengths[i] = files[i].length();
            this.knownFileTimes[i] = files[i].lastModified();
        }
    }

    public File getSelectedFile() {
        return this.selected >= 0 && this.selected < this.entries.size()
                ? this.entries.get(this.selected).file
                : null;
    }

    public boolean hasSelection() {
        return this.getSelectedFile() != null && this.entries.get(this.selected).valid;
    }

    public void click(int mouseX, int mouseY, int button) {
        if (button != 0) {
            return;
        }
        int index = this.func_148124_c(mouseX, mouseY);
        if (index >= 0 && index < this.entries.size()) {
            this.elementClicked(index, false, mouseX, mouseY);
        }
    }

    @Override
    protected int getSize() {
        return this.entries.size();
    }

    @Override
    protected void elementClicked(int index, boolean doubleClick, int mouseX, int mouseY) {
        this.selected = index;
    }

    @Override
    protected boolean isSelected(int index) {
        return index == this.selected;
    }

    @Override
    protected void drawBackground() {
        LocalLooksGuiRender.drawTiled(LocalSkinSelectionScreen.BACKGROUND_LOCATION, this.width, this.height);
    }

    @Override
    protected void drawSlot(int index, int left, int top, int height, Tessellator tessellator, int mouseX, int mouseY) {
        if (index < 0 || index >= this.entries.size()) {
            return;
        }
        this.entries.get(index).draw(left, top);
    }

    private static final class Entry {
        private final File file;
        private final ResourceLocation location;
        private DynamicTexture texture;
        private boolean valid;

        private Entry(File file, int index) {
            this.file = file;
            this.location = new ResourceLocation("riftflux", "locallooks/file_" + index);
            this.load();
        }

        private void load() {
            try {
                BufferedImage image = LocalLooksSkinClient.prepareSkinImage(ImageIO.read(this.file));
                if (image != null && LocalLooksContent.isSupportedSkinSize(
                        image.getWidth(), image.getHeight())) {
                    this.texture = new DynamicTexture(image);
                    Minecraft.getMinecraft().renderEngine.loadTexture(this.location, this.texture);
                    this.valid = true;
                }
            } catch (Exception ignored) {
                this.valid = false;
            }
        }

        private void draw(int left, int top) {
            if (this.valid) {
                LocalLooksGuiRender.drawTexture(this.location, left, top, 64, 64, 1.0F);
            } else {
                LocalLooksGuiRender.drawTexture(
                        new ResourceLocation("locallooks", "textures/gui/missing_skin.png"),
                        left,
                        top,
                        64,
                        64,
                        1.0F
                );
            }
            Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(
                    this.file.getName(),
                    left + 70,
                    top + 8,
                    this.valid ? 0xFFFFFF : 0xFF5555
            );
            if (!this.valid) {
                Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(net.minecraft.util.StatCollector.translateToLocal("text.riftflux.invalid_skin"),
                        left + 70,
                        top + 28,
                        0xFF5555
                );
            }
        }

        private void close() {
            if (this.texture != null) {
                Minecraft.getMinecraft().renderEngine.deleteTexture(this.location);
            }
        }
    }
}
