package diversity.world;

import com.voidsrift.riftflux.diversity.DiversityConfig;
import com.voidsrift.riftflux.glowshrooms.ErebusGlowshroomCompat;
import diversity.suppliers.EnumBlock;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

/**
 * Erebus glowshrooms on Diversity mushroom-cave floors. Surface glowshrooms are a
 * separate RiftFlux feature (com.voidsrift.riftflux.glowshrooms) with their own config.
 */
public final class GlowshroomGeneration {
    /** Null when disabled or The Erebus is absent; resolved once at post-init. */
    private static Block glowshroom;

    private GlowshroomGeneration() {
    }

    public static void postInit() {
        if (DiversityConfig.glowshroomCaveAttempts > 0) {
            glowshroom = ErebusGlowshroomCompat.glowshroom();
        }
    }

    public static boolean cavesActive() {
        return glowshroom != null;
    }

    /**
     * Places glowshrooms on fungal cave floor, matching the blue mushroom scan.
     * chunkBlockX/Z are the decorated chunk's block origin; the vanilla +8 offset
     * keeps placement inside the populated area.
     */
    public static void decorateCave(World world, Random random, int chunkBlockX, int chunkBlockZ) {
        Block fungal = EnumBlock.fungal.block;
        for (int attempt = DiversityConfig.glowshroomCaveAttempts; attempt > 0; --attempt) {
            int x = chunkBlockX + random.nextInt(16) + 8;
            int z = chunkBlockZ + random.nextInt(16) + 8;
            for (int y = 20; y < 50; ++y) {
                if (world.getBlock(x, y, z) != fungal) {
                    continue;
                }
                if (world.isAirBlock(x, y + 1, z)) {
                    world.setBlock(x, y + 1, z, glowshroom, 0, 2);
                }
                break;
            }
        }
    }
}
