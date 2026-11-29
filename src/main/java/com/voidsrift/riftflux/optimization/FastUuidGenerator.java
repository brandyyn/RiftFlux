package com.voidsrift.riftflux.optimization;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/** Fast, non-cryptographic UUID source for entity and attribute identity. */
public final class FastUuidGenerator {
    private static final boolean LEGACY_FORMATTING = legacyRuntime();
    public static boolean requiresLegacyFormatting() { return LEGACY_FORMATTING; }
    private static boolean legacyRuntime() {
        String version = System.getProperty("java.specification.version", "1.8");
        if (version.startsWith("1.")) return true;
        return Integer.parseInt(version) < 17;
    }
    private static final String HEX_DIGITS = "0123456789abcdef";
    private static final ThreadLocal<char[]> UUID_STRING_BUFFER = new ThreadLocal<char[]>() {
        @Override
        protected char[] initialValue() {
            return new char[36];
        }
    };

    private FastUuidGenerator() {
    }

    public static UUID randomUuid() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        long mostSignificantBits = random.nextLong();
        long leastSignificantBits = random.nextLong();

        // Keep the UUID version and variant contract used by UUID.randomUUID().
        mostSignificantBits = (mostSignificantBits & 0xffffffffffff0fffL) | 0x0000000000004000L;
        leastSignificantBits = (leastSignificantBits & 0x3fffffffffffffffL) | 0x8000000000000000L;
        return new UUID(mostSignificantBits, leastSignificantBits);
    }

    /**
     * Formats a UUID in the exact lowercase, hyphenated form returned by
     * {@link UUID#toString()}, with one reusable thread-local scratch buffer.
     *
     * <p>The returned String is still a new immutable value. The optimization
     * removes UUID.toString()'s intermediate hexadecimal strings and temporary
     * formatting objects; it does not change UUID contents or wire/NBT text.</p>
     */
    public static String format(UUID uuid) {
        if (!LEGACY_FORMATTING) return uuid.toString();
        long mostSignificantBits = uuid.getMostSignificantBits();
        long leastSignificantBits = uuid.getLeastSignificantBits();
        char[] buffer = UUID_STRING_BUFFER.get();

        writeHex(buffer, 0, mostSignificantBits >>> 32, 8);
        buffer[8] = '-';
        writeHex(buffer, 9, mostSignificantBits >>> 16, 4);
        buffer[13] = '-';
        writeHex(buffer, 14, mostSignificantBits, 4);
        buffer[18] = '-';
        writeHex(buffer, 19, leastSignificantBits >>> 48, 4);
        buffer[23] = '-';
        writeHex(buffer, 24, leastSignificantBits, 12);
        return new String(buffer);
    }

    private static void writeHex(char[] buffer, int offset, long value, int digits) {
        for (int index = offset + digits - 1; index >= offset; index--) {
            buffer[index] = HEX_DIGITS.charAt((int) (value & 0x0fL));
            value >>>= 4;
        }
    }
}
