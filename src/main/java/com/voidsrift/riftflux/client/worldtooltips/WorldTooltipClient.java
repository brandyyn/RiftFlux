package com.voidsrift.riftflux.client.worldtooltips;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.voidsrift.riftflux.util.CaseInsensitiveString;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.item.Item;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.MinecraftForge;

@SideOnly(Side.CLIENT)
public final class WorldTooltipClient {
    private static final Object2ObjectOpenHashMap<String, String> ITEM_ID_TO_MOD_NAME =
            new Object2ObjectOpenHashMap<String, String>();
    private static final Reference2ObjectOpenHashMap<Item, String> ITEM_TO_MOD_NAME =
            new Reference2ObjectOpenHashMap<Item, String>();
    private static final Reference2IntOpenHashMap<EnumChatFormatting> RARITY_COLOR_CODES =
            new Reference2IntOpenHashMap<EnumChatFormatting>();
    private static final WorldTooltipRenderHandler RENDER_HANDLER = new WorldTooltipRenderHandler();
    private static boolean bootstrapped;
    private static boolean hideModNameForCompat;

    static {
        RARITY_COLOR_CODES.defaultReturnValue(Integer.MIN_VALUE);
    }

    private WorldTooltipClient() {
    }

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        hideModNameForCompat = com.voidsrift.riftflux.util.ModPresence.isLoaded("waila")
                || com.voidsrift.riftflux.util.ModPresence.isLoaded("nei")
                || com.voidsrift.riftflux.util.ModPresence.isLoaded("hwyla");
        populateModNameCache();
        populateRarityColors();
        MinecraftForge.EVENT_BUS.register(RENDER_HANDLER);
        FMLCommonHandler.instance().bus().register(RENDER_HANDLER);
    }

    public static String getModName(Item item) {
        if (item == null) {
            return "Unknown";
        }
        String cached = ITEM_TO_MOD_NAME.get(item);
        if (cached != null) {
            return cached;
        }

        String fullName = Item.itemRegistry.getNameForObject(item);
        if (fullName == null) {
            return "Unknown";
        }

        int separator = fullName.indexOf(':');
        if (separator <= 0) {
            ITEM_TO_MOD_NAME.put(item, fullName);
            return fullName;
        }

        String modId = fullName.substring(0, separator);
        String modName = ITEM_ID_TO_MOD_NAME.get(modId);
        if (modName == null) {
            for (Map.Entry<String, String> entry : ITEM_ID_TO_MOD_NAME.entrySet()) {
                if (CaseInsensitiveString.equals(entry.getKey(), modId)) {
                    modName = entry.getValue();
                    break;
                }
            }
        }
        if (modName == null || modName.trim().isEmpty()) {
            modName = prettifyModId(modId);
            ITEM_ID_TO_MOD_NAME.put(modId, modName);
        }
        ITEM_TO_MOD_NAME.put(item, modName);
        return modName;
    }

    public static void beginDeferredRenderFrame() {
        RENDER_HANDLER.beginDeferredRenderFrame();
    }

    public static void renderDeferred() {
        RENDER_HANDLER.renderDeferred();
    }

    public static int getRarityColor(EnumChatFormatting formatting, int fallback) {
        int color = RARITY_COLOR_CODES.getInt(formatting);
        return color != Integer.MIN_VALUE ? color : fallback;
    }

    public static boolean shouldHideModName() {
        return hideModNameForCompat;
    }

    private static void populateModNameCache() {
        Map indexedMods = Loader.instance().getIndexedModList();
        if (indexedMods == null) {
            return;
        }

        for (Object entryObject : indexedMods.entrySet()) {
            Map.Entry entry = (Map.Entry) entryObject;
            if (!(entry.getKey() instanceof String) || !(entry.getValue() instanceof ModContainer)) {
                continue;
            }

            String modId = (String) entry.getKey();
            String modName = ((ModContainer) entry.getValue()).getName();
            if (modName != null && !modName.trim().isEmpty()) {
                ITEM_ID_TO_MOD_NAME.put(modId, modName);
            }
        }
    }

    private static void populateRarityColors() {
        RARITY_COLOR_CODES.put(EnumChatFormatting.BLACK, 0x000000);
        RARITY_COLOR_CODES.put(EnumChatFormatting.DARK_BLUE, 0x0000AA);
        RARITY_COLOR_CODES.put(EnumChatFormatting.DARK_GREEN, 0x00AA00);
        RARITY_COLOR_CODES.put(EnumChatFormatting.DARK_AQUA, 0x00AAAA);
        RARITY_COLOR_CODES.put(EnumChatFormatting.DARK_RED, 0xAA0000);
        RARITY_COLOR_CODES.put(EnumChatFormatting.DARK_PURPLE, 0xAA00AA);
        RARITY_COLOR_CODES.put(EnumChatFormatting.GOLD, 0xFFAA00);
        RARITY_COLOR_CODES.put(EnumChatFormatting.GRAY, 0xAAAAAA);
        RARITY_COLOR_CODES.put(EnumChatFormatting.DARK_GRAY, 0x555555);
        RARITY_COLOR_CODES.put(EnumChatFormatting.BLUE, 0x5555FF);
        RARITY_COLOR_CODES.put(EnumChatFormatting.GREEN, 0x55FF55);
        RARITY_COLOR_CODES.put(EnumChatFormatting.AQUA, 0x55FFFF);
        RARITY_COLOR_CODES.put(EnumChatFormatting.RED, 0xFF5555);
        RARITY_COLOR_CODES.put(EnumChatFormatting.LIGHT_PURPLE, 0xFF55FF);
        RARITY_COLOR_CODES.put(EnumChatFormatting.YELLOW, 0xFFFF55);
        RARITY_COLOR_CODES.put(EnumChatFormatting.WHITE, 0xFFFFFF);
    }

    private static String prettifyModId(String modId) {
        if (modId == null || modId.isEmpty()) {
            return "Unknown";
        }

        String normalized = modId.replace('_', ' ').replace('-', ' ').trim();
        if (normalized.isEmpty()) {
            return modId;
        }

        StringBuilder out = new StringBuilder(normalized.length());
        boolean capitalize = true;
        for (int i = 0; i < normalized.length(); i++) {
            char c = normalized.charAt(i);
            if (Character.isWhitespace(c)) {
                capitalize = true;
                out.append(c);
            } else if (capitalize) {
                out.append(Character.toUpperCase(c));
                capitalize = false;
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
