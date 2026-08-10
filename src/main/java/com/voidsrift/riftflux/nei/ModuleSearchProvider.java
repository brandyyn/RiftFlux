package com.voidsrift.riftflux.nei;

import codechicken.nei.SearchField;
import codechicken.nei.SearchTokenParser;
import codechicken.nei.api.ItemFilter;
import com.voidsrift.riftflux.diversity.DiversityConfig;
import com.voidsrift.riftflux.vortex.block.ModBlocks;
import com.voidsrift.riftflux.vortex.item.ModItems;
import diversity.suppliers.EnumBlock;
import diversity.suppliers.EnumItem;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Adds original RiftFlux module names to NEI's normal, unprefixed search. */
final class ModuleSearchProvider implements SearchTokenParser.ISearchParserProvider {
    private static final String RIFTFLUX_PACKAGE = "com.voidsrift.riftflux.";
    private static final String[] NON_MODULE_PACKAGES = {
            "client", "compat", "config", "mixin", "nei", "network", "proxy", "util"
    };

    private final Map<Item, String> moduleNames = new IdentityHashMap<Item, String>();

    ModuleSearchProvider() {
        for (Object value : Item.itemRegistry) {
            if (value instanceof Item) {
                Item item = (Item) value;
                String module = findModule(item);
                if (module != null) {
                    this.moduleNames.put(item, module);
                }
            }
        }
        this.tagKnownModules();
    }

    @Override
    public ItemFilter getFilter(String searchText) {
        final Pattern pattern = SearchField.getPattern(searchText);
        if (pattern == null) {
            return new ItemFilter() {
                @Override
                public boolean matches(ItemStack stack) {
                    return false;
                }
            };
        }
        return new ItemFilter() {
            @Override
            public boolean matches(ItemStack stack) {
                if (stack == null) {
                    return false;
                }
                String module = moduleNames.get(stack.getItem());
                return module != null && pattern.matcher(module).find();
            }
        };
    }

    @Override
    public char getPrefix() {
        return '\0';
    }

    @Override
    public EnumChatFormatting getHighlightedColor() {
        return EnumChatFormatting.GRAY;
    }

    @Override
    public SearchTokenParser.SearchMode getSearchMode() {
        return SearchTokenParser.SearchMode.ALWAYS;
    }

    private static String findModule(Item item) {
        Block block = Block.getBlockFromItem(item);
        if (block != null && block != Blocks.air) {
            String module = moduleFromClass(block.getClass());
            if (module != null) {
                return module;
            }
        }

        return moduleFromClass(item.getClass());
    }

    private void tagKnownModules() {
        if (DiversityConfig.enableDiversity) {
            for (EnumItem value : EnumItem.values()) {
                this.tag(value.item, "diversity");
            }
            for (EnumBlock value : EnumBlock.values()) {
                this.tag(Item.getItemFromBlock(value.block), "diversity");
            }
        }

        this.tag(ModItems.butterflyKnife, "vortex");
        this.tag(ModItems.highlandSpirit, "vortex");
        this.tag(ModItems.rucksack, "vortex");
        this.tag(ModItems.focusBand, "vortex");
        this.tag(ModItems.toolbelt, "vortex");
        this.tag(ModItems.runeThanatos, "vortex");
        this.tag(ModItems.glintRune, "vortex");
        this.tag(ModItems.gluttonyCharm, "vortex");
        this.tag(ModItems.poptart, "vortex");
        this.tag(Item.getItemFromBlock(ModBlocks.glowCarpet), "vortex");
        this.tag(Item.getItemFromBlock(ModBlocks.voidFlux), "vortex");
    }

    private void tag(Item item, String module) {
        if (item != null) {
            this.moduleNames.put(item, module);
        }
    }

    private static String moduleFromClass(Class<?> type) {
        String name = type.getName();
        if (name.startsWith("diversity.")) {
            return "diversity";
        }
        if (!name.startsWith(RIFTFLUX_PACKAGE)) {
            return null;
        }
        int start = RIFTFLUX_PACKAGE.length();
        int end = name.indexOf('.', start);
        if (end <= start) {
            return null;
        }
        String candidate = name.substring(start, end).toLowerCase(Locale.ROOT);
        for (String excluded : NON_MODULE_PACKAGES) {
            if (excluded.equals(candidate)) {
                return null;
            }
        }
        return candidate;
    }
}
