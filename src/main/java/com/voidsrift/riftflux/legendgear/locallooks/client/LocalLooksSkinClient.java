package com.voidsrift.riftflux.legendgear.locallooks.client;

import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksPlayerData;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.IImageBuffer;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.net.URL;
import java.net.URLConnection;
import java.security.MessageDigest;
import java.util.UUID;

import javax.imageio.ImageIO;

/** Client-side texture cache for server-authoritative LocalLooks state. */
public final class LocalLooksSkinClient {
    private static final Int2ObjectOpenHashMap<CachedSkin> CACHE = new Int2ObjectOpenHashMap<CachedSkin>();
    private static World cachedWorld;

    private LocalLooksSkinClient() {
    }

    public static ResourceLocation getSkinForPlayer(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        if (player.worldObj != cachedWorld) {
            clearCache();
            cachedWorld = player.worldObj;
        }
        LocalLooksPlayerData data = LocalLooksPlayerData.get(player);
        if (data == null || !data.hasCustomSkin()) {
            return null;
        }

        int entityId = player.getEntityId();
        UUID uuid = player.getUniqueID();
        CachedSkin cached = CACHE.get(entityId);
        if (cached != null && uuid.equals(cached.uuid) && cached.version == data.getStateVersion()) {
            return cached.location;
        }
        if (cached != null && cached.uuid.equals(uuid)) {
            Minecraft.getMinecraft().renderEngine.deleteTexture(cached.location);
        }

        ResourceLocation location = new ResourceLocation(
                "riftflux",
                "locallooks/skins/player_" + entityId
        );
        ITextureObject texture = createTexture(player, data, location);
        if (texture == null) {
            return null;
        }
        Minecraft.getMinecraft().renderEngine.loadTexture(location, texture);
        CACHE.put(entityId, new CachedSkin(uuid, data.getStateVersion(), location));
        return location;
    }

    public static void applyLocalPreview(EntityPlayer player, boolean customSkin, String url,
            boolean slimArms, byte[] skinBytes) {
        LocalLooksPlayerData data = LocalLooksPlayerData.get(player);
        if (data == null) {
            LocalLooksPlayerData.register(player);
            data = LocalLooksPlayerData.get(player);
        }
        if (data != null) {
            data.setState(customSkin, url, slimArms, skinBytes);
        }
        invalidate(player);
    }

    public static void invalidate(EntityPlayer player) {
        if (player == null) {
            return;
        }
        CachedSkin cached = CACHE.remove(player.getEntityId());
        if (cached != null && cached.uuid.equals(player.getUniqueID())) {
            Minecraft.getMinecraft().renderEngine.deleteTexture(cached.location);
        }
    }

    /**
     * Releases both Java references and the DynamicTexture/GL texture for every
     * player from the previous client world.  Entity ids are reused between worlds,
     * so retaining this cache across a world change is both stale and needlessly
     * keeps downloaded skin resources alive.
     */
    public static void clearCache() {
        cachedWorld = null;
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft != null && minecraft.renderEngine != null) {
            for (CachedSkin cached : CACHE.values()) {
                if (cached != null) {
                    minecraft.renderEngine.deleteTexture(cached.location);
                }
            }
        }
        CACHE.clear();
    }

    /** Registered only when LocalLooks is enabled; no tick or render polling. */
    public static final class LifecycleEvents {
        @SubscribeEvent
        public void onWorldUnload(WorldEvent.Unload event) {
            if (event.world.isRemote && event.world == cachedWorld) {
                clearCache();
            }
        }
    }

    public static File getSkinFolder() {
        File folder = new File(Minecraft.getMinecraft().mcDataDir, "locallooks/skins");
        if (!folder.exists()) {
            folder.mkdirs();
        }
        return folder;
    }

    public static boolean hasSlimArms(EntityPlayer player) {
        LocalLooksPlayerData data = LocalLooksPlayerData.get(player);
        return data != null && data.hasCustomSkin() && data.hasSlimArms();
    }

    /**
     * Converts the 1.7.10 64x32 atlas to the 64x64 atlas SkinPort models use.
     * Keep the stored/server bytes untouched; this is only the client render
     * representation.
     */
    public static BufferedImage prepareSkinImage(BufferedImage image) {
        if (image == null || image.getWidth() != 64 || image.getHeight() != 32) {
            return image;
        }

        BufferedImage converted = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics graphics = converted.getGraphics();
        graphics.drawImage(image, 0, 0, null);
        graphics.setColor(new Color(0, 0, 0, 0));
        graphics.fillRect(0, 32, 64, 32);

        // Copy the legacy leg and arm regions into the modern layout. The
        // reversed destination X coordinates intentionally mirror each part,
        // matching SkinPort's LegacyConversion implementation.
        drawLegacyPart(graphics, converted, 24, 48, 20, 52, 4, 16, 8, 20);
        drawLegacyPart(graphics, converted, 28, 48, 24, 52, 8, 16, 12, 20);
        drawLegacyPart(graphics, converted, 20, 52, 16, 64, 8, 20, 12, 32);
        drawLegacyPart(graphics, converted, 24, 52, 20, 64, 4, 20, 8, 32);
        drawLegacyPart(graphics, converted, 28, 52, 24, 64, 0, 20, 4, 32);
        drawLegacyPart(graphics, converted, 32, 52, 28, 64, 12, 20, 16, 32);
        drawLegacyPart(graphics, converted, 40, 48, 36, 52, 44, 16, 48, 20);
        drawLegacyPart(graphics, converted, 44, 48, 40, 52, 48, 16, 52, 20);
        drawLegacyPart(graphics, converted, 36, 52, 32, 64, 48, 20, 52, 32);
        drawLegacyPart(graphics, converted, 40, 52, 36, 64, 44, 20, 48, 32);
        drawLegacyPart(graphics, converted, 44, 52, 40, 64, 40, 20, 44, 32);
        drawLegacyPart(graphics, converted, 48, 52, 44, 64, 52, 20, 56, 32);
        graphics.dispose();

        int[] pixels = ((DataBufferInt) converted.getRaster().getDataBuffer()).getData();
        setAreaOpaque(pixels, 0, 0, 32, 16);
        if (!hasTransparentPixel(pixels, 32, 0, 64, 32)) {
            setAreaTransparent(pixels, 32, 0, 64, 32);
        }
        setAreaOpaque(pixels, 0, 16, 64, 32);
        setAreaOpaque(pixels, 16, 48, 48, 64);
        return converted;
    }

    private static void drawLegacyPart(Graphics graphics, BufferedImage image,
            int destinationX1, int destinationY1, int destinationX2, int destinationY2,
            int sourceX1, int sourceY1, int sourceX2, int sourceY2) {
        graphics.drawImage(image,
                destinationX1, destinationY1, destinationX2, destinationY2,
                sourceX1, sourceY1, sourceX2, sourceY2, null);
    }

    private static boolean hasTransparentPixel(int[] pixels, int x1, int y1, int x2, int y2) {
        for (int y = y1; y < y2; y++) {
            for (int x = x1; x < x2; x++) {
                if ((pixels[x + y * 64] >>> 24 & 0xFF) < 128) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void setAreaOpaque(int[] pixels, int x1, int y1, int x2, int y2) {
        for (int y = y1; y < y2; y++) {
            for (int x = x1; x < x2; x++) {
                int index = x + y * 64;
                pixels[index] |= 0xFF000000;
            }
        }
    }

    private static void setAreaTransparent(int[] pixels, int x1, int y1, int x2, int y2) {
        for (int y = y1; y < y2; y++) {
            for (int x = x1; x < x2; x++) {
                int index = x + y * 64;
                pixels[index] &= 0x00FFFFFF;
            }
        }
    }

    public static int testURL(String urlString) {
        try {
            URL url = new URL(urlString);
            URLConnection connection = url.openConnection();
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.addRequestProperty("User-Agent", "RiftFlux LocalLooks");
            String contentType = connection.getContentType();
            if (contentType != null && contentType.toLowerCase().contains("image")) {
                return 0;
            }
            return ImageIO.read(url) == null ? 1 : 0;
        } catch (java.net.MalformedURLException exception) {
            return 2;
        } catch (Exception exception) {
            return 3;
        }
    }

    private static ITextureObject createTexture(EntityPlayer player, LocalLooksPlayerData data,
            ResourceLocation location) {
        Minecraft minecraft = Minecraft.getMinecraft();
        byte[] skinBytes = data.getSkinBytes();
        if (skinBytes != null) {
            try {
                BufferedImage image = prepareSkinImage(
                        ImageIO.read(new ByteArrayInputStream(skinBytes))
                );
                return image == null ? null : new DynamicTexture(image);
            } catch (Exception exception) {
                return null;
            }
        }

        String url = data.getSkinUrl();
        if (url.length() == 0) {
            return null;
        }
        String hash = sha1(url);
        File cacheDirectory = new File(minecraft.mcDataDir, "locallooks/cache");
        File cacheFile = new File(cacheDirectory, hash + ".png");
        if (!cacheDirectory.exists() && !cacheDirectory.mkdirs()) {
            return null;
        }
        return new ThreadDownloadImageData(
                cacheFile,
                url,
                AbstractClientPlayer.locationStevePng,
                new IImageBuffer() {
                    @Override
                    public BufferedImage parseUserSkin(BufferedImage image) {
                        return prepareSkinImage(image);
                    }

                    @Override
                    public void func_152634_a() {
                    }
                }
        );
    }

    private static String sha1(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-1").digest(value.getBytes("UTF-8"));
            StringBuilder result = new StringBuilder(digest.length * 2);
            for (int i = 0; i < digest.length; i++) {
                result.append(String.format("%02x", digest[i] & 0xFF));
            }
            return result.toString();
        } catch (Exception exception) {
            return Integer.toHexString(value.hashCode());
        }
    }

    private static final class CachedSkin {
        private final UUID uuid;
        private final int version;
        private final ResourceLocation location;

        private CachedSkin(UUID uuid, int version, ResourceLocation location) {
            this.uuid = uuid;
            this.version = version;
            this.location = location;
        }
    }
}
