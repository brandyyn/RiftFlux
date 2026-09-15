package com.voidsrift.riftflux.legendgear.locallooks.client;

import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksPlayerData;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.EntityPlayer;

import java.awt.image.BufferedImage;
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

    private LocalLooksSkinClient() {
    }

    public static ResourceLocation getSkinForPlayer(EntityPlayer player) {
        LocalLooksPlayerData data = LocalLooksPlayerData.get(player);
        if (player == null || data == null || !data.hasCustomSkin()) {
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
                BufferedImage image = ImageIO.read(new ByteArrayInputStream(skinBytes));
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
                null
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
