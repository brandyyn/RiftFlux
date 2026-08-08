package invmod.common;

import com.voidsrift.riftflux.ModConfig;
import gravestone.block.BlockGSGraveStone;
import invmod.common.entity.EntityIMBoulder;
import invmod.common.entity.EntityIMPrimedTNT;
import invmod.common.entity.night.INightInvasionMob;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.Iterator;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.world.Explosion;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

/** One authority for Invasion mining and explosion block protection. */
public final class InvasionDestructionPolicy {
    private static volatile BlockBlacklistCache blockBlacklistCache =
            new BlockBlacklistCache(null, new ReferenceOpenHashSet<Block>());

    private InvasionDestructionPolicy() {
    }

    public static boolean canMineBlock(Entity source, World world, int x, int y, int z) {
        if (source instanceof INightInvasionMob && !ModConfig.invasionNightMobsCanMineBlocks) {
            return false;
        }
        return !isProtectedBlock(world, x, y, z);
    }

    public static boolean canDirectlyDestroyBlock(Entity source, World world, int x, int y, int z) {
        if (source instanceof INightInvasionMob && !ModConfig.invasionNightMobsCanDirectlyDestroyBlocks) {
            return false;
        }
        return !isProtectedBlock(world, x, y, z);
    }

    private static boolean isProtectedBlock(World world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (block instanceof BlockGSGraveStone) {
            return true;
        }
        return getBlockBlacklist().blocks.contains(block);
    }

    private static BlockBlacklistCache getBlockBlacklist() {
        String[] configuredNames = ModConfig.invasionBlockDestructionBlacklist;
        BlockBlacklistCache current = blockBlacklistCache;
        return current.source == configuredNames ? current : rebuildBlockBlacklist(configuredNames);
    }

    private static synchronized BlockBlacklistCache rebuildBlockBlacklist(String[] configuredNames) {
        BlockBlacklistCache current = blockBlacklistCache;
        if (current.source == configuredNames) {
            return current;
        }

        ReferenceOpenHashSet<Block> blocks = new ReferenceOpenHashSet<Block>();
        if (configuredNames != null) {
            for (int i = 0; i < configuredNames.length; i++) {
                Block block = resolveBlock(configuredNames[i]);
                if (block != null) {
                    blocks.add(block);
                }
            }
        }
        current = new BlockBlacklistCache(configuredNames, blocks);
        blockBlacklistCache = current;
        return current;
    }

    private static Block resolveBlock(String configuredName) {
        if (configuredName == null) {
            return null;
        }
        configuredName = configuredName.trim();
        if (configuredName.length() == 0) {
            return null;
        }

        Object candidate = Block.blockRegistry.getObject(configuredName);
        if (candidate instanceof Block) {
            Object resolvedName = Block.blockRegistry.getNameForObject(candidate);
            if (resolvedName != null && configuredName.equalsIgnoreCase(resolvedName.toString())) {
                return (Block) candidate;
            }
        }

        for (Object key : Block.blockRegistry.getKeys()) {
            if (configuredName.equalsIgnoreCase(key.toString())) {
                Object resolved = Block.blockRegistry.getObject(key.toString());
                return resolved instanceof Block ? (Block) resolved : null;
            }
        }
        return null;
    }

    private static final class BlockBlacklistCache {
        private final String[] source;
        private final ReferenceOpenHashSet<Block> blocks;

        private BlockBlacklistCache(String[] source, ReferenceOpenHashSet<Block> blocks) {
            this.source = source;
            this.blocks = blocks;
        }
    }

    public static void filterExplosionBlocks(World world, Explosion explosion) {
        if (!canExplosionDestroyBlocks(explosion.exploder)) {
            explosion.affectedBlockPositions.clear();
            return;
        }

        Iterator iterator = explosion.affectedBlockPositions.iterator();
        while (iterator.hasNext()) {
            ChunkPosition position = (ChunkPosition) iterator.next();
            if (isProtectedBlock(world, position.chunkPosX, position.chunkPosY, position.chunkPosZ)) {
                iterator.remove();
            }
        }
    }

    private static boolean canExplosionDestroyBlocks(Entity source) {
        if (source instanceof EntityIMBoulder) {
            if (((EntityIMBoulder) source).shootingEntity instanceof INightInvasionMob) {
                return ModConfig.invasionNightMobThrownExplosionsCanDestroyBlocks;
            }
            return true;
        }
        if (source instanceof EntityIMPrimedTNT) {
            if (((EntityIMPrimedTNT) source).shootingEntity instanceof INightInvasionMob) {
                return ModConfig.invasionNightMobThrownExplosionsCanDestroyBlocks;
            }
            return true;
        }
        if (source instanceof INightInvasionMob) {
            return ModConfig.invasionNightMobSelfExplosionsCanDestroyBlocks;
        }
        return true;
    }
}
