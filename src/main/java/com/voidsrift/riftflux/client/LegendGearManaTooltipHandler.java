package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.terramine.ItemIceRod;
import com.voidsrift.riftflux.bubblewand.ItemBubbleBlower;
import com.voidsrift.riftflux.terramine.TerrariaContent;
import com.voidsrift.riftflux.vortex.item.ModItems;
import rpgInventory.RpgInventoryMod;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.nmccoy.legendgear.LegendGear2;
import net.nmccoy.legendgear.item.MagicRing;
import net.nmccoy.legendgear.magic.IMana;

import java.util.List;
import java.util.Locale;

public class LegendGearManaTooltipHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onTooltip(ItemTooltipEvent event) {
        if (event == null || event.itemStack == null || event.toolTip == null) {
            return;
        }

        ItemStack stack = event.itemStack;
        Item item = stack.getItem();
        if (item == null) {
            return;
        }

        if (item == TerrariaContent.whoopieCushion) {
            this.addNumericTooltip(event.toolTip, "Mana Cost", ModConfig.whoopieCushionLegendGearManaCost);
        }

        if (item instanceof ItemIceRod
                && (!(item instanceof ItemBubbleBlower) || ItemBubbleBlower.hasStasis(stack))
                && ((ItemIceRod) item).isLegendGearManaEnabled()) {
            this.addNumericTooltip(event.toolTip, "Mana Cost", ((ItemIceRod) item).getConfiguredLegendGearManaCost());
        }

        if (item == ModItems.poptart) {
            this.addManaRestoreTooltip(event.toolTip, ModConfig.poptartLegendGearManaRestore);
        }

        if (!ModConfig.enableLegendGearModule) {
            this.orderManaCostLinesBeforeDurability(event.toolTip);
            return;
        }

        if (item == LegendGear2.spiritEmblem && stack.getItemDamage() <= 0) {
            this.orderManaCostLinesBeforeDurability(event.toolTip);
            return;
        }

        if (item == LegendGear2.spottingScope && !LegendGear2.CONFIG_SPOTTING_SCOPE_CONSUMES_MANA) {
            this.orderManaCostLinesBeforeDurability(event.toolTip);
            return;
        }

        if (item instanceof IMana) {
            float manaCost = ((IMana) item).getManaCost();
            if (event.entityPlayer != null) {
                manaCost = RpgInventoryMod.modifyLegendGearManaCost(event.entityPlayer, manaCost);
            }
            this.addNumericTooltip(event.toolTip, "Mana Cost", manaCost);
            this.orderManaCostLinesBeforeDurability(event.toolTip);
            return;
        }

        if (item == LegendGear2.magicRing) {
            this.addMagicRingManaTooltip(event.toolTip, stack);
        }

        this.orderManaCostLinesBeforeDurability(event.toolTip);
    }

    private void addNumericTooltip(List tooltip, String label, float value) {
        float clamped = Math.max(0.0F, value);
        if (clamped <= 0.0F) {
            return;
        }

        String prefix = label + ":";
        if (hasTooltipPrefix(tooltip, prefix)) {
            return;
        }

        EnumChatFormatting color = "Mana Cost".equalsIgnoreCase(label)
                ? EnumChatFormatting.AQUA
                : EnumChatFormatting.GRAY;
        this.addBeforeDurability(tooltip, color + prefix + " " + this.formatMana(clamped));
    }

    private void addManaRestoreTooltip(List tooltip, float value) {
        float clamped = Math.max(0.0F, value);
        if (clamped <= 0.0F) {
            return;
        }

        String line = "Restores " + this.formatMana(clamped) + " Mana";
        if (hasTooltipPrefix(tooltip, "Restores")) {
            return;
        }

        tooltip.add(EnumChatFormatting.AQUA + line);
    }

    private void addMagicRingManaTooltip(List tooltip, ItemStack stack) {
        MagicRing.RingType[] ringTypes = MagicRing.RingType.values();
        int meta = stack == null ? 0 : stack.getItemDamage();
        if (meta < 0 || meta >= ringTypes.length) {
            return;
        }

        MagicRing.RingType ringType = ringTypes[meta];
        switch (ringType) {
            case SPEED_RING:
                this.addUniqueLine(tooltip, "Mana Cost: " + this.formatMana(MagicRing.SPRINT_RING_COST) + "/tick while sprinting");
                break;
            case CONVECTION_RING:
                this.addUniqueLine(tooltip, "Mana Cost: " + this.formatMana(MagicRing.CONVECTION_RING_COST) + "/tick in lava");
                break;
            case SOFT_FALL_RING:
                this.addUniqueLine(tooltip, "Mana Cost: " + this.formatMana(MagicRing.FALL_RING_COST) + " per excess fall block");
                break;
            case COLDFEET_RING:
                this.addUniqueLine(tooltip, "Mana Cost: " + this.formatMana(MagicRing.COLDFEET_RING_COST) + " per frozen water block");
                break;
            case THIEF_RING:
                this.addUniqueLine(tooltip, "Mana Cost: " + this.formatMana(MagicRing.THIEF_RING_COST) + "/tick while sneaking");
                break;
            case WARRIOR_RING:
                this.addUniqueLine(tooltip, "Mana Cost: " + this.formatMana(MagicRing.WARRIOR_MANA_COST) + " per boosted hit");
                break;
            case PHOENIX_RING:
                this.addUniqueLine(tooltip, "Mana Cost: equals absorbed fire damage");
                break;
            default:
                break;
        }
    }

    private void addUniqueLine(List tooltip, String message) {
        if (message == null || message.isEmpty()) {
            return;
        }
        String target = this.normalizeTooltip(message);
        for (Object lineObj : tooltip) {
            if (!(lineObj instanceof String)) {
                continue;
            }
            if (target.equals(this.normalizeTooltip((String) lineObj))) {
                return;
            }
        }
        EnumChatFormatting color = target.startsWith("mana cost:")
                ? EnumChatFormatting.AQUA
                : EnumChatFormatting.GRAY;
        this.addBeforeDurability(tooltip, color + message);
    }

    private static void addBeforeDurability(List tooltip, String line) {
        int insertIndex = tooltip.size();
        for (int i = 0; i < tooltip.size(); i++) {
            Object lineObj = tooltip.get(i);
            if (lineObj instanceof String && isDurabilityLine((String) lineObj)) {
                insertIndex = i;
                break;
            }
        }
        tooltip.add(insertIndex, line);
    }

    private static void orderManaCostLinesBeforeDurability(List tooltip) {
        int firstDurabilityIndex = tooltip.size();
        for (int i = 0; i < tooltip.size(); i++) {
            Object lineObj = tooltip.get(i);
            if (lineObj instanceof String && isDurabilityLine((String) lineObj)) {
                firstDurabilityIndex = i;
                break;
            }
        }
        if (firstDurabilityIndex >= tooltip.size()) {
            return;
        }

        int insertIndex = firstDurabilityIndex;
        for (int i = firstDurabilityIndex + 1; i < tooltip.size();) {
            Object lineObj = tooltip.get(i);
            if (!(lineObj instanceof String) || !isManaCostLine((String) lineObj)) {
                i++;
                continue;
            }

            tooltip.remove(i);
            tooltip.add(insertIndex++, lineObj);
        }
    }

    private static boolean isManaCostLine(String text) {
        int length = text.length();
        int i = skipWhitespaceAndFormatting(text, 0, length);
        String label = "mana cost";
        for (int j = 0; j < label.length(); j++) {
            if (i >= length || Character.toLowerCase(text.charAt(i)) != label.charAt(j)) {
                return false;
            }
            i++;
        }
        i = skipWhitespaceAndFormatting(text, i, length);
        return i < length && (text.charAt(i) == ':' || text.charAt(i) == '\uFF1A');
    }

    private static boolean isDurabilityLine(String text) {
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
        if (i >= length || (text.charAt(i) != ':' && text.charAt(i) != '\uFF1A')) {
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
        return secondDigits > 0 && skipWhitespaceAndFormatting(text, i, length) >= length;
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

    private static boolean hasTooltipPrefix(List tooltip, String prefix) {
        if (tooltip == null || prefix == null || prefix.isEmpty()) {
            return false;
        }
        String normalizedPrefix = normalizeTooltip(prefix);
        for (Object lineObj : tooltip) {
            if (!(lineObj instanceof String)) {
                continue;
            }
            String normalized = normalizeTooltip((String) lineObj);
            if (normalized.startsWith(normalizedPrefix)) {
                return true;
            }
        }
        return false;
    }

    private String formatMana(float value) {
        String formatted = String.format(Locale.ROOT, "%.2f", Math.max(0.0F, value));
        int end = formatted.length();
        while (end > 0 && formatted.charAt(end - 1) == '0') {
            end--;
        }
        if (end > 0 && formatted.charAt(end - 1) == '.') {
            end--;
        }
        return end > 0 ? formatted.substring(0, end) : "0";
    }

    private static String normalizeTooltip(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder out = null;
        int start = 0;
        int end = value.length();
        while (start < end && Character.isWhitespace(value.charAt(start))) {
            start++;
        }
        while (end > start && Character.isWhitespace(value.charAt(end - 1))) {
            end--;
        }
        for (int i = start; i < end; i++) {
            char c = value.charAt(i);
            if (c == '\u00A7' && i + 1 < end) {
                if (out == null) {
                    out = new StringBuilder(end - start);
                    out.append(value, start, i);
                }
                i++;
            } else if (out != null) {
                out.append(c);
            }
        }
        String stripped = out == null ? value.substring(start, end) : out.toString();
        return stripped.toLowerCase(Locale.ROOT);
    }
}
