package com.voidsrift.riftflux.util;

import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

/**
 * Word-wraps config comments so the written file stays readable. Forge writes
 * each embedded line break as its own "#" line, so wrapping here keeps every
 * description in the code as one sentence-oriented string.
 */
public final class ConfigCommentWrapper {
    static final int WIDTH = 100;

    private ConfigCommentWrapper() {
    }

    public static void wrapAll(Configuration configuration) {
        for (String categoryName : configuration.getCategoryNames()) {
            ConfigCategory category = configuration.getCategory(categoryName);
            String categoryComment = category.getComment();
            if (categoryComment != null) {
                category.setComment(wrap(categoryComment));
            }
            for (Property property : category.getOrderedValues()) {
                if (property.comment != null) {
                    property.comment = wrap(property.comment);
                }
            }
        }
    }

    /** Wraps each existing line at word boundaries; words longer than the width stay whole. */
    static String wrap(String text) {
        String[] lines = text.split("\n", -1);
        StringBuilder result = new StringBuilder(text.length() + 16);
        for (int index = 0; index < lines.length; index++) {
            if (index > 0) {
                result.append('\n');
            }
            wrapLine(lines[index], result);
        }
        return result.toString();
    }

    private static void wrapLine(String line, StringBuilder result) {
        if (line.length() <= WIDTH) {
            result.append(line);
            return;
        }
        int lineStart = result.length();
        int position = 0;
        int length = line.length();
        boolean first = true;
        while (position < length) {
            int wordEnd = line.indexOf(' ', position);
            if (wordEnd < 0) {
                wordEnd = length;
            }
            int wordLength = wordEnd - position;
            int currentLength = result.length() - lineStart;
            if (!first && currentLength + 1 + wordLength > WIDTH) {
                result.append('\n');
                lineStart = result.length();
                first = true;
            }
            if (!first) {
                result.append(' ');
            }
            result.append(line, position, wordEnd);
            first = false;
            position = wordEnd + 1;
            while (position < length && line.charAt(position) == ' ') {
                position++;
            }
        }
    }
}
