package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLLog;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Locale;

public final class WindowIconReplacement {
    private static ByteBuffer[] configuredIcons;
    private static boolean loadAttempted;

    private WindowIconReplacement() {
    }

    public static ByteBuffer[] replace(ByteBuffer[] originalIcons) {
        ByteBuffer[] replacement = getConfiguredIcons();
        return replacement == null ? originalIcons : duplicate(replacement);
    }

    private static ByteBuffer[] getConfiguredIcons() {
        if (loadAttempted) {
            return configuredIcons;
        }
        loadAttempted = true;

        File iconFile = resolveIconFile(ModConfig.windowIconPath);
        if (!iconFile.isFile()) {
            FMLLog.warning("[RiftFlux] Window icon file not found: %s", iconFile.getAbsolutePath());
            return null;
        }

        try {
            BufferedImage source = ImageIO.read(iconFile);
            if (source == null) {
                FMLLog.warning("[RiftFlux] Window icon is not a readable image: %s", iconFile.getAbsolutePath());
                return null;
            }
            configuredIcons = createPlatformIcons(source);
            FMLLog.info("[RiftFlux] Loaded startup window icon: %s", iconFile.getAbsolutePath());
            return configuredIcons;
        } catch (IOException e) {
            FMLLog.warning("[RiftFlux] Failed to read window icon %s: %s", iconFile.getAbsolutePath(), e.getMessage());
            return null;
        }
    }

    private static File resolveIconFile(String configuredPath) {
        String path = configuredPath == null ? "" : configuredPath.trim();
        if (path.isEmpty()) {
            path = "config/itlt/icon.png";
        }
        File file = new File(path);
        return file.isAbsolute() ? file : new File(new File("."), path);
    }

    private static ByteBuffer[] createPlatformIcons(BufferedImage source) {
        String osName = System.getProperty("os.name", "").toUpperCase(Locale.ROOT);
        if (osName.contains("WIN")) {
            return new ByteBuffer[]{scaleToBuffer(source, 16), scaleToBuffer(source, 32)};
        }
        if (osName.contains("MAC")) {
            return new ByteBuffer[]{scaleToBuffer(source, 128)};
        }
        return new ByteBuffer[]{scaleToBuffer(source, 32)};
    }

    private static ByteBuffer scaleToBuffer(BufferedImage source, int size) {
        BufferedImage scaled = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = scaled.createGraphics();
        graphics.setComposite(AlphaComposite.Src);
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double scale = Math.min((double) size / source.getWidth(), (double) size / source.getHeight());
        int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(source.getHeight() * scale));
        int x = (size - width) / 2;
        int y = (size - height) / 2;
        graphics.drawImage(source, x, y, width, height, null);
        graphics.dispose();

        ByteBuffer buffer = ByteBuffer.allocateDirect(size * size * 4);
        for (int row = 0; row < size; row++) {
            for (int column = 0; column < size; column++) {
                int argb = scaled.getRGB(column, row);
                buffer.put((byte) (argb >> 16));
                buffer.put((byte) (argb >> 8));
                buffer.put((byte) argb);
                buffer.put((byte) (argb >> 24));
            }
        }
        buffer.flip();
        return buffer;
    }

    private static ByteBuffer[] duplicate(ByteBuffer[] icons) {
        ByteBuffer[] duplicates = new ByteBuffer[icons.length];
        for (int i = 0; i < icons.length; i++) {
            duplicates[i] = icons[i].duplicate();
            duplicates[i].rewind();
        }
        return duplicates;
    }
}
