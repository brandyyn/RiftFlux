package com.voidsrift.riftflux.bookpile;

import net.minecraft.block.Block;

public final class BookPileParticleHelper {
    private BookPileParticleHelper() {}

    public static boolean isBookPileBlockParticle(String particleName) {
        if (particleName == null || BookPileContent.bookPile == null) {
            return false;
        }

        int blockIdStart;
        if (particleName.startsWith("blockcrack_")) {
            blockIdStart = "blockcrack_".length();
        } else if (particleName.startsWith("blockdust_")) {
            blockIdStart = "blockdust_".length();
        } else {
            return false;
        }

        int idEnd = particleName.indexOf('_', blockIdStart);
        if (idEnd <= blockIdStart) {
            return false;
        }

        int particleBlockId = 0;
        for (int i = blockIdStart; i < idEnd; i++) {
            char digit = particleName.charAt(i);
            if (digit < '0' || digit > '9') {
                return false;
            }
            particleBlockId = particleBlockId * 10 + digit - '0';
        }
        return particleBlockId == Block.getIdFromBlock(BookPileContent.bookPile);
    }

}
