package com.voidsrift.riftflux.util;

/**
 * Shared metadata-separator lookup for config item IDs.
 *
 * <p>Configs accept {@code modid:item@meta} and the NEI-style {@code modid:item:meta}. A trailing colon
 * only counts as a metadata separator when it follows the namespace colon and is followed by metadata
 * characters (digits, plus list and range separators), so plain {@code modid:item} IDs are unaffected.
 */
public final class ConfigItemId {

    private ConfigItemId() {
    }

    /** Index of the metadata separator in {@code id}, or -1 when the ID carries no metadata. */
    public static int metadataSeparator(String id) {
        int at = id.lastIndexOf('@');
        if (at >= 0) {
            return at;
        }
        int lastColon = id.lastIndexOf(':');
        if (lastColon <= id.indexOf(':') || lastColon == id.length() - 1) {
            return -1;
        }
        boolean digit = false;
        for (int index = lastColon + 1; index < id.length(); index++) {
            char c = id.charAt(index);
            if (c >= '0' && c <= '9') {
                digit = true;
            } else if (c != ',' && c != '-' && c != ';' && c != ' ') {
                return -1;
            }
        }
        return digit ? lastColon : -1;
    }
}
