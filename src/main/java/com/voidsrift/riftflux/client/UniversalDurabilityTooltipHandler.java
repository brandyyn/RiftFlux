package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

public class UniversalDurabilityTooltipHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onTooltip(ItemTooltipEvent event) {
        if (event == null || !ModConfig.enableUniversalDurabilityTooltip || event.toolTip == null) {
            return;
        }

        ItemStack stack = event.itemStack;
        if (stack == null || stack.getItem() == null) {
            return;
        }

        String durabilityLine = null;
        List toolTip = event.toolTip;
        for (int i = toolTip.size() - 1; i >= 0; i--) {
            Object lineObj = toolTip.get(i);
            if (lineObj instanceof String && isDurabilityLine((String) lineObj)) {
                if (durabilityLine == null) {
                    durabilityLine = (String) lineObj;
                }
                toolTip.remove(i);
            }
        }

        int max = stack.getMaxDamage();
        if (durabilityLine != null) {
            // Vanilla and other mods may already provide the line. Keep its
            // wording/colour, but make it the final tooltip entry.
            toolTip.add(durabilityLine);
            return;
        }

        if (isTConstructItem(stack)) {
            return;
        }

        if (max <= 0) {
            if (ModConfig.showInfiniteDurabilityTooltip && isInfiniteDurabilityCandidate(stack)) {
                String infiniteColor = ModConfig.infiniteDurabilityTooltipColor;
                if (infiniteColor == null) {
                    infiniteColor = "\u00A73";
                }
                toolTip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.sdurability_sinfinite", EnumChatFormatting.GRAY, infiniteColor));
            }
            return;
        }

        int remaining = Math.max(0, max - stack.getItemDamage());
        toolTip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.sdurability_s_s", EnumChatFormatting.GRAY, remaining, max));
    }

    private static boolean isInfiniteDurabilityCandidate(ItemStack stack) {
        Item item = stack.getItem();
        if (stack.getMaxStackSize() > 1 || item.getHasSubtypes()) {
            return false;
        }

        return item instanceof ItemFishingRod
                || item instanceof ItemTool
                || item instanceof ItemSword
                || item instanceof ItemBow;
    }

    /** Allocation-free durability-line match, shared with the item-specific tooltip handlers. */
    static boolean isDurabilityLine(String text) {
        if (text == null) {
            return false;
        }
        int length = text.length();
        int i = skipWhitespaceAndFormatting(text, 0, length);
        String label = "durability";
        for (int j = 0; j < label.length(); j++) {
            if (i >= length || Character.toLowerCase(text.charAt(i)) != label.charAt(j)) {
                return false;
            }
            i++;
        }
        i = skipWhitespaceAndFormatting(text, i, length);
        if (i >= length) {
            return false;
        }
        char colon = text.charAt(i);
        if (colon != ':' && colon != '\uFF1A') {
            return false;
        }
        i = skipWhitespaceAndFormatting(text, i + 1, length);
        int firstDigits = 0;
        while (i < length && Character.isDigit(text.charAt(i))) {
            i++;
            firstDigits++;
        }
        if (firstDigits <= 0) {
            return false;
        }
        i = skipWhitespaceAndFormatting(text, i, length);
        if (i >= length || text.charAt(i) != '/') {
            return false;
        }
        i = skipWhitespaceAndFormatting(text, i + 1, length);
        int secondDigits = 0;
        while (i < length && Character.isDigit(text.charAt(i))) {
            i++;
            secondDigits++;
        }
        if (secondDigits <= 0) {
            return false;
        }
        return skipWhitespaceAndFormatting(text, i, length) >= length;
    }

    private static int skipWhitespaceAndFormatting(String text, int index, int length) {
        int i = index;
        while (i < length) {
            char c = text.charAt(i);
            if (c == '\u00A7' && i + 1 < length) {
                i += 2;
            } else if (Character.isWhitespace(c)) {
                i++;
            } else {
                break;
            }
        }
        return i;
    }

    private static boolean isTConstructItem(ItemStack stack) {
        Item item = stack.getItem();
        if (item == null) {
            return false;
        }

        for (Class<?> cls = item.getClass(); cls != null; cls = cls.getSuperclass()) {
            String className = cls.getName();
            if (className != null && className.startsWith("tconstruct.")) {
                return true;
            }
        }

        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.hasKey("InfiTool");
    }
}
