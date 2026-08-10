package com.voidsrift.riftflux.util;

/** Allocation-free case-insensitive matching for runtime hot paths. */
public final class CaseInsensitiveString {

    private CaseInsensitiveString() {}

    public static boolean equals(String left, String right) {
        return left == right || left != null && right != null
                && left.length() == right.length()
                && matchesAt(left, 0, right);
    }

    public static boolean contains(String value, String search) {
        if (value == null || search == null) {
            return false;
        }
        int searchLength = search.length();
        if (searchLength == 0) {
            return true;
        }
        int lastStart = value.length() - searchLength;
        for (int i = 0; i <= lastStart; i++) {
            if (matchesAt(value, i, search)) {
                return true;
            }
        }
        return false;
    }

    public static boolean startsWith(String value, String prefix) {
        return value != null && prefix != null
                && value.length() >= prefix.length()
                && matchesAt(value, 0, prefix);
    }

    public static boolean endsWith(String value, String suffix) {
        return value != null && suffix != null
                && value.length() >= suffix.length()
                && matchesAt(value, value.length() - suffix.length(), suffix);
    }

    private static boolean matchesAt(String value, int offset, String search) {
        for (int i = 0; i < search.length(); i++) {
            char left = value.charAt(offset + i);
            char right = search.charAt(i);
            if (left == right) {
                continue;
            }
            if (left <= 0x7F && right <= 0x7F) {
                if (toLowerAscii(left) != toLowerAscii(right)) {
                    return false;
                }
                continue;
            }
            char upperLeft = Character.toUpperCase(left);
            char upperRight = Character.toUpperCase(right);
            if (upperLeft != upperRight
                    && Character.toLowerCase(upperLeft) != Character.toLowerCase(upperRight)) {
                return false;
            }
        }
        return true;
    }

    private static char toLowerAscii(char value) {
        return value >= 'A' && value <= 'Z' ? (char) (value + ('a' - 'A')) : value;
    }
}
