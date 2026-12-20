package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.ExplosionBlockCache;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Memoizes block lookups, explosion resistance and ChunkPosition instances inside the
 * doExplosionA ray loop. The per-block power check (Entity.func_145774_a) depends on the ray's
 * remaining power and is never cached. The cache exists only while doExplosionA runs: it is created
 * at HEAD and released at RETURN, so a finished Explosion holds no extra memory.
 * Registered only when CacheExplosionBlocks is enabled.
 */
@Mixin(Explosion.class)
public abstract class MixinExplosion_BlockCache {
    @Unique
    private ExplosionBlockCache riftflux$blockCache;
    @Shadow public float explosionSize;

    @Inject(method = "doExplosionA", at = @At("HEAD"))
    private void riftflux$createBlockCache(CallbackInfo ci) {
        this.riftflux$blockCache = new ExplosionBlockCache(explosionSize);
    }

    @Inject(method = "doExplosionA", at = @At("RETURN"))
    private void riftflux$releaseBlockCache(CallbackInfo ci) {
        this.riftflux$blockCache = null;
    }

    @Redirect(
            method = "doExplosionA",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;")
    )
    private Block riftflux$cachedBlock(World world, int x, int y, int z) {
        ExplosionBlockCache.Entry entry = this.riftflux$blockCache.lookup(x, y, z);
        Block block = entry.block;
        if (block == null) {
            block = world.getBlock(x, y, z);
            entry.block = block;
        }
        return block;
    }

    @Redirect(
            method = "doExplosionA",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;func_145772_a(Lnet/minecraft/world/Explosion;Lnet/minecraft/world/World;IIILnet/minecraft/block/Block;)F"
            )
    )
    private float riftflux$cachedExploderResistance(Entity exploder, Explosion explosion, World world,
                                                     int x, int y, int z, Block block) {
        ExplosionBlockCache cache = this.riftflux$blockCache;
        float cached = cache.cachedResistance(x, y, z);
        if (ExplosionBlockCache.hasResistance(cached)) {
            return cached;
        }
        return cache.storeResistance(x, y, z, exploder.func_145772_a(explosion, world, x, y, z, block));
    }

    @Redirect(
            method = "doExplosionA",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/Block;getExplosionResistance(Lnet/minecraft/entity/Entity;Lnet/minecraft/world/World;IIIDDD)F"
            )
    )
    private float riftflux$cachedBlockResistance(Block block, Entity exploder, World world, int x, int y, int z,
                                                 double explosionX, double explosionY, double explosionZ) {
        ExplosionBlockCache cache = this.riftflux$blockCache;
        float cached = cache.cachedResistance(x, y, z);
        if (ExplosionBlockCache.hasResistance(cached)) {
            return cached;
        }
        return cache.storeResistance(x, y, z,
                block.getExplosionResistance(exploder, world, x, y, z, explosionX, explosionY, explosionZ));
    }

    @Redirect(method = "doExplosionA", at = @At(value = "NEW", target = "net/minecraft/world/ChunkPosition"))
    private ChunkPosition riftflux$cachedPosition(int x, int y, int z) {
        return this.riftflux$blockCache.position(x, y, z);
    }
}
