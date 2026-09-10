package com.voidsrift.riftflux.optimization;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/** Fast, non-cryptographic UUID source for entity and attribute identity. */
public final class FastUuidGenerator {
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
}
