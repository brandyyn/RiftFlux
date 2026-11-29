package com.voidsrift.riftflux.carvablepumpkins.client;

import com.voidsrift.riftflux.carvablepumpkins.PumpkinFaceData;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.TextureStitchEvent;

/** Resource-pack-aware masks, rebuilt only when the block atlas changes. */
public final class PumpkinPresets {
    public static final List<Preset> PRESETS = new ArrayList<Preset>();
    public static IIcon darkIcon, litIcon, tintIcon;
    @SubscribeEvent public void stitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() == 0) tintIcon = event.map.registerIcon("carvablepumpkins:carving_light");
    }
    @SubscribeEvent public void stitched(TextureStitchEvent.Post event) {
        if (event.map.getTextureType() != 0) return;
        darkIcon = event.map.getAtlasSprite("pumpkin_face_off");
        litIcon = event.map.getAtlasSprite("pumpkin_face_on");
        int previousCount=PRESETS.size();
        PRESETS.clear();
        PRESETS.add(new Preset(net.minecraft.util.StatCollector.translateToLocal("gui.riftflux.pumpkin_preset.blank"), new int[16]));
        int[] normal = mask("minecraft:pumpkin_face_off");
        PRESETS.add(new Preset(net.minecraft.util.StatCollector.translateToLocal("gui.riftflux.pumpkin_preset.normal"), normal == null ? PumpkinFaceData.vanillaFace() : normal));
        if (Loader.isModLoaded("Botania")) {
            int[] fel = mask("botania:felPumpkin");
            if (fel != null && !empty(fel)) PRESETS.add(new Preset(net.minecraft.util.StatCollector.translateToLocal("gui.riftflux.pumpkin_preset.fel"), fel));
        }
        for (Object entry : Block.blockRegistry) {
            Block block = (Block) entry;
            String name = Block.blockRegistry.getNameForObject(block);
            if (name == null || !name.startsWith("chisel:") || !name.toLowerCase(java.util.Locale.ROOT).contains("pumpkin")) continue;
            List<ItemStack> variants = new ArrayList<ItemStack>();
            block.getSubBlocks(Item.getItemFromBlock(block), block.getCreativeTabToDisplayOn(), variants);
            for (ItemStack variant : variants) {
                for (int side = 2; side <= 5; side++) {
                    IIcon icon = block.getIcon(side, variant.getItemDamage());
                    if (icon == null) continue;
                    // Chisel's other horizontal sides are pumpkin skin, not presets.
                    if (!icon.getIconName().contains("face") || !icon.getIconName().endsWith("_off")) continue;
                    int[] rows = mask(icon.getIconName());
                    if (rows == null || empty(rows) || contains(rows)) continue;
                    PRESETS.add(new Preset(variant.getItemDamage() == 0
                            ? net.minecraft.util.StatCollector.translateToLocalFormatted("gui.riftflux.pumpkin_preset.chisel", name.substring(name.indexOf(':') + 1))
                            : net.minecraft.util.StatCollector.translateToLocalFormatted("gui.riftflux.pumpkin_preset.chisel_variant", name.substring(name.indexOf(':') + 1), variant.getItemDamage()), rows));
                }
            }
        }
        PumpkinClient.presetsReloaded(previousCount);
    }
    private static boolean empty(int[] rows) { for (int row : rows) if (row != 0) return false; return true; }
    private static boolean contains(int[] rows) { for (Preset preset : PRESETS) if (Arrays.equals(rows, preset.rows)) return true; return false; }
    private static int[] mask(String iconName) {
        ResourceLocation icon = new ResourceLocation(iconName);
        ResourceLocation location = new ResourceLocation(icon.getResourceDomain(), "textures/blocks/" + icon.getResourcePath() + ".png");
        try (InputStream stream = Minecraft.getMinecraft().getResourceManager().getResource(location).getInputStream()) {
            BufferedImage image = ImageIO.read(stream);
            if (image == null) return null;
            int[] rows = new int[16];
            for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
                int rgb = image.getRGB(x * image.getWidth() / 16, y * image.getWidth() / 16);
                int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
                if ((rgb >>> 24) > 127 && r < 100 && g < 70 && b < 60) rows[y] |= 1 << x;
            }
            return rows;
        } catch (IOException ex) {
            FMLLog.warning("[Carvable Pumpkins] Cannot read preset texture %s: %s", location, ex.getMessage());
            return null;
        }
    }
    public static final class Preset {
        public final String name; public final int[] rows;
        Preset(String name, int[] rows) { this.name = name; this.rows = rows; }
    }
}
