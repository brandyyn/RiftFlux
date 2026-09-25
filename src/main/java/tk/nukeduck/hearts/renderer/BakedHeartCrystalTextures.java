package tk.nukeduck.hearts.renderer;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import tk.nukeduck.hearts.HeartColorData;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;

/** Pre-baked crystal variants shared by models, item renders, and particles. */
public final class BakedHeartCrystalTextures {
    private static final Int2ObjectOpenHashMap<IIcon> BLOCK_ICONS =
            new Int2ObjectOpenHashMap<IIcon>();
    private static final Int2ObjectOpenHashMap<ResourceLocation> MODEL_TEXTURES =
            new Int2ObjectOpenHashMap<ResourceLocation>();
    private static boolean bootstrapped;

    static {
        for (int metadata = 0; metadata < GlintRuneColors.BLANK_RUNE_METADATA; metadata++) {
            int color = HeartColorData.getHeartColorForRuneMetadata(metadata);
            String suffix = Integer.toHexString(color);
            MODEL_TEXTURES.put(color, new ResourceLocation(
                    "hearts",
                    "textures/models/heart_crystal_" + suffix + ".png"
            ));
        }
    }

    private BakedHeartCrystalTextures() {
    }

    public static void bootstrap() {
        if (!bootstrapped) {
            bootstrapped = true;
            MinecraftForge.EVENT_BUS.register(new BakedHeartCrystalTextures());
        }
    }

    @SubscribeEvent
    public void onTextureStitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) {
            return;
        }
        BLOCK_ICONS.clear();
        TextureMap map = event.map;
        for (int metadata = 0; metadata < GlintRuneColors.BLANK_RUNE_METADATA; metadata++) {
            int color = HeartColorData.getHeartColorForRuneMetadata(metadata);
            BLOCK_ICONS.put(color, map.registerIcon(
                    "hearts:heart_crystal_" + Integer.toHexString(color)
            ));
        }
    }

    public static IIcon getBlockIcon(int color) {
        int key = color & 0xFFFFFF;
        IIcon icon = BLOCK_ICONS.get(key);
        if (icon != null) {
            return icon;
        }

        // Keep particles on the baked atlas path even if another mod reloads
        // the atlas after our stitch callback and clears the local cache.
        ITextureObject texture = Minecraft.getMinecraft().getTextureManager()
                .getTexture(TextureMap.locationBlocksTexture);
        if (texture instanceof TextureMap) {
            IIcon atlasIcon = ((TextureMap) texture).getAtlasSprite(iconName(key));
            if (atlasIcon != null && !"missingno".equals(atlasIcon.getIconName())) {
                BLOCK_ICONS.put(key, atlasIcon);
                return atlasIcon;
            }
        }
        return null;
    }

    private static String iconName(int color) {
        return "hearts:heart_crystal_" + Integer.toHexString(color);
    }

    public static ResourceLocation getModelTexture(int color) {
        return MODEL_TEXTURES.get(color & 0xFFFFFF);
    }

}
