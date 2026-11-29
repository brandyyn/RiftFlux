package com.voidsrift.riftflux.enchanting;

import cpw.mods.fml.common.registry.GameRegistry;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.Arrays;
import net.minecraft.block.Block;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Per-block enchanting power from {@link EnchantingPowerConfig#blockPowers}, in the shared config item-rule syntax
 * ({@code modid:block[@meta]|power}). Resolved on the server thread at the first scan after the list changes, so block
 * registration is complete; unknown blocks are logged and skipped.
 */
final class EnchantPowerRules {
    private static final Logger LOG = LogManager.getLogger("RiftFluxEnchanting");
    private static final float UNSET = Float.NaN;

    /** Per block, the power for each of the 16 metadata values; NaN = keep the block's own power. */
    private static Reference2ObjectOpenHashMap<Block, float[]> powers = new Reference2ObjectOpenHashMap<Block, float[]>();
    private static boolean anyNegative;
    private static String[] resolvedFrom;

    private EnchantPowerRules() {
    }

    /** The configured powers per metadata for {@code block}, or null when it has no entry. */
    static float[] powersOf(Block block) {
        return powers.get(block);
    }

    /** A negative entry can lower the total later in a scan, so the scan may not stop early at the cap. */
    static boolean anyNegative() {
        return anyNegative;
    }

    static void ensureResolved() {
        String[] entries = EnchantingPowerConfig.blockPowers;
        if (entries == resolvedFrom) {
            return;
        }
        resolvedFrom = entries;
        Reference2ObjectOpenHashMap<Block, float[]> out = new Reference2ObjectOpenHashMap<Block, float[]>();
        boolean negative = false;
        for (String raw : entries) {
            String text = raw == null ? "" : raw.trim();
            if (text.isEmpty()) {
                continue;
            }
            int bar = text.lastIndexOf('|');
            if (bar <= 0) {
                LOG.warn("BlockPowers: missing |power in \"{}\"", raw);
                continue;
            }
            float power;
            try {
                power = Float.parseFloat(text.substring(bar + 1).trim());
            } catch (NumberFormatException e) {
                LOG.warn("BlockPowers: invalid power in \"{}\"", raw);
                continue;
            }
            String id = text.substring(0, bar).trim();
            int meta = 0;
            int at = id.indexOf('@');
            if (at >= 0) {
                String metaText = id.substring(at + 1).trim();
                id = id.substring(0, at).trim();
                if ("*".equals(metaText)) {
                    meta = -1;
                } else {
                    try {
                        meta = Integer.parseInt(metaText);
                    } catch (NumberFormatException e) {
                        meta = -2;
                    }
                    if (meta < 0 || meta > 15) {
                        LOG.warn("BlockPowers: invalid metadata in \"{}\"", raw);
                        continue;
                    }
                }
            }
            int colon = id.indexOf(':');
            Block block = colon <= 0 || colon >= id.length() - 1 ? null
                    : GameRegistry.findBlock(id.substring(0, colon), id.substring(colon + 1));
            if (block == null) {
                LOG.warn("BlockPowers: unknown block \"{}\"", raw);
                continue;
            }
            float[] byMeta = out.get(block);
            if (byMeta == null) {
                byMeta = new float[16];
                Arrays.fill(byMeta, UNSET);
                out.put(block, byMeta);
            }
            if (meta < 0) {
                // A wildcard fills only metadata without an exact entry, regardless of entry order.
                for (int m = 0; m < 16; m++) {
                    if (Float.isNaN(byMeta[m])) {
                        byMeta[m] = power;
                    }
                }
            } else {
                byMeta[meta] = power;
            }
            negative |= power < 0.0F;
        }
        powers = out;
        anyNegative = negative;
    }
}
