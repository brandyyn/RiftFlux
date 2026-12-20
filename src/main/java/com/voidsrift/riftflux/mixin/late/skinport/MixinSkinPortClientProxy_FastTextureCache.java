package com.voidsrift.riftflux.mixin.late.skinport;

import com.mojang.authlib.GameProfile;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces SkinPort's per-frame WeakHashMap<ByteBuffer, CustomSkinTexture> containsKey+get lookups
 * (which hash and compare 16 KB of RGBA pixel bytes twice per skin/cape lookup) with a small
 * weak-reference identity cache invalidated on skin removal, and caches per-player getLocationSkin
 * and getSkinType results briefly (250 ms TTL, invalidated on skin eviction) so first-person hand
 * rendering does not hit Guava LocalLoadingCache + ConcurrentLinkedQueue.offer 3x every frame.
 */
@Pseudo
@Mixin(targets = "lain.mods.skinport.init.forge.ClientProxy", remap = false)
public abstract class MixinSkinPortClientProxy_FastTextureCache {
    @Unique
    private static final int RIFTFLUX_CACHE_SIZE = 16;
    @Unique
    private static final WeakReference<ByteBuffer>[] RIFTFLUX_KEYS = new WeakReference[RIFTFLUX_CACHE_SIZE];
    @Unique
    private static final Object[] RIFTFLUX_VALUES = new Object[RIFTFLUX_CACHE_SIZE];
    @Unique
    private static int riftflux$nextSlot;

    @Unique
    private static final int RIFTFLUX_PLAYER_SLOTS = 8;
    @Unique
    private static final long RIFTFLUX_PLAYER_TTL_NS = 250_000_000L;
    @Unique
    private static final WeakReference<AbstractClientPlayer>[] RIFTFLUX_PLAYERS = new WeakReference[RIFTFLUX_PLAYER_SLOTS];
    @Unique
    private static final GameProfile[] RIFTFLUX_PROFILES = new GameProfile[RIFTFLUX_PLAYER_SLOTS];
    @Unique
    private static final ResourceLocation[] RIFTFLUX_SKIN_LOCS = new ResourceLocation[RIFTFLUX_PLAYER_SLOTS];
    @Unique
    private static final String[] RIFTFLUX_SKIN_TYPES = new String[RIFTFLUX_PLAYER_SLOTS];
    @Unique
    private static final long[] RIFTFLUX_LOC_TIMES = new long[RIFTFLUX_PLAYER_SLOTS];
    @Unique
    private static final long[] RIFTFLUX_TYPE_TIMES = new long[RIFTFLUX_PLAYER_SLOTS];
    @Unique
    private static int riftflux$nextPlayerSlot;

    @Unique
    private static int riftflux$findPlayerSlot(AbstractClientPlayer player, GameProfile profile) {
        for (int i = 0; i < RIFTFLUX_PLAYER_SLOTS; i++) {
            WeakReference<AbstractClientPlayer> ref = RIFTFLUX_PLAYERS[i];
            if (ref != null && ref.get() == player && RIFTFLUX_PROFILES[i] == profile) {
                return i;
            }
        }
        return -1;
    }

    @Unique
    private static int riftflux$allocPlayerSlot(AbstractClientPlayer player, GameProfile profile) {
        int empty = -1;
        for (int i = 0; i < RIFTFLUX_PLAYER_SLOTS; i++) {
            WeakReference<AbstractClientPlayer> ref = RIFTFLUX_PLAYERS[i];
            AbstractClientPlayer existing = ref != null ? ref.get() : null;
            if (existing == player) {
                RIFTFLUX_PROFILES[i] = profile;
                return i;
            }
            if (existing == null && empty < 0) {
                empty = i;
            }
        }
        int slot = empty >= 0 ? empty : (riftflux$nextPlayerSlot++ & (RIFTFLUX_PLAYER_SLOTS - 1));
        RIFTFLUX_PLAYERS[slot] = new WeakReference<AbstractClientPlayer>(player);
        RIFTFLUX_PROFILES[slot] = profile;
        RIFTFLUX_LOC_TIMES[slot] = 0L;
        RIFTFLUX_TYPE_TIMES[slot] = 0L;
        return slot;
    }

    @Inject(
            method = "getLocationSkin(Lnet/minecraft/client/entity/AbstractClientPlayer;Lnet/minecraft/util/ResourceLocation;)Lnet/minecraft/util/ResourceLocation;",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void riftflux$fastGetLocationSkinHead(
            AbstractClientPlayer player,
            ResourceLocation fallback,
            CallbackInfoReturnable<ResourceLocation> cir
    ) {
        if (player == null) {
            return;
        }
        GameProfile profile = player.getGameProfile();
        int slot = riftflux$findPlayerSlot(player, profile);
        if (slot >= 0) {
            long ts = RIFTFLUX_LOC_TIMES[slot];
            if (ts != 0L && (System.nanoTime() - ts) < RIFTFLUX_PLAYER_TTL_NS) {
                ResourceLocation loc = RIFTFLUX_SKIN_LOCS[slot];
                cir.setReturnValue(loc != null ? loc : fallback);
            }
        }
    }

    @Inject(
            method = "getLocationSkin(Lnet/minecraft/client/entity/AbstractClientPlayer;Lnet/minecraft/util/ResourceLocation;)Lnet/minecraft/util/ResourceLocation;",
            at = @At("RETURN"),
            require = 0
    )
    private static void riftflux$fastGetLocationSkinReturn(
            AbstractClientPlayer player,
            ResourceLocation fallback,
            CallbackInfoReturnable<ResourceLocation> cir
    ) {
        if (player == null) {
            return;
        }
        ResourceLocation res = cir.getReturnValue();
        // Only cache resolved SkinPort textures (different from fallback) so pending async loads resolve immediately.
        if (res != null && res != fallback) {
            GameProfile profile = player.getGameProfile();
            int slot = riftflux$allocPlayerSlot(player, profile);
            RIFTFLUX_SKIN_LOCS[slot] = res;
            RIFTFLUX_LOC_TIMES[slot] = System.nanoTime();
        }
    }

    @Inject(
            method = "getSkinType(Lnet/minecraft/client/entity/AbstractClientPlayer;)Ljava/lang/String;",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void riftflux$fastGetSkinTypeHead(
            AbstractClientPlayer player,
            CallbackInfoReturnable<String> cir
    ) {
        if (player == null) {
            return;
        }
        GameProfile profile = player.getGameProfile();
        int slot = riftflux$findPlayerSlot(player, profile);
        if (slot >= 0) {
            long ts = RIFTFLUX_TYPE_TIMES[slot];
            if (ts != 0L && (System.nanoTime() - ts) < RIFTFLUX_PLAYER_TTL_NS) {
                String type = RIFTFLUX_SKIN_TYPES[slot];
                if (type != null) {
                    cir.setReturnValue(type);
                }
            }
        }
    }

    @Inject(
            method = "getSkinType(Lnet/minecraft/client/entity/AbstractClientPlayer;)Ljava/lang/String;",
            at = @At("RETURN"),
            require = 0
    )
    private static void riftflux$fastGetSkinTypeReturn(
            AbstractClientPlayer player,
            CallbackInfoReturnable<String> cir
    ) {
        if (player == null) {
            return;
        }
        String type = cir.getReturnValue();
        if (type != null) {
            GameProfile profile = player.getGameProfile();
            int slot = riftflux$findPlayerSlot(player, profile);
            if (slot >= 0 && RIFTFLUX_LOC_TIMES[slot] != 0L) {
                RIFTFLUX_SKIN_TYPES[slot] = type;
                RIFTFLUX_TYPE_TIMES[slot] = System.nanoTime();
            }
        }
    }

    @Inject(
            method = "getOrCreateTexture(Ljava/nio/ByteBuffer;Llain/mods/skins/api/interfaces/ISkin;)Llain/mods/skins/impl/forge/CustomSkinTexture;",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private static void riftflux$fastGetOrCreateTextureHead(
            ByteBuffer data,
            @Coerce Object skin,
            CallbackInfoReturnable<Object> cir
    ) {
        if (data == null) {
            return;
        }
        for (int i = 0; i < RIFTFLUX_CACHE_SIZE; i++) {
            WeakReference<ByteBuffer> ref = RIFTFLUX_KEYS[i];
            if (ref != null && ref.get() == data) {
                Object cached = RIFTFLUX_VALUES[i];
                if (cached != null) {
                    cir.setReturnValue(cached);
                    return;
                }
            }
        }
    }

    @Inject(
            method = "getOrCreateTexture(Ljava/nio/ByteBuffer;Llain/mods/skins/api/interfaces/ISkin;)Llain/mods/skins/impl/forge/CustomSkinTexture;",
            at = @At("RETURN"),
            require = 1
    )
    private static void riftflux$fastGetOrCreateTextureReturn(
            ByteBuffer data,
            @Coerce Object skin,
            CallbackInfoReturnable<Object> cir
    ) {
        Object result = cir.getReturnValue();
        if (data == null || result == null) {
            return;
        }
        int emptySlot = -1;
        for (int i = 0; i < RIFTFLUX_CACHE_SIZE; i++) {
            WeakReference<ByteBuffer> ref = RIFTFLUX_KEYS[i];
            ByteBuffer existing = ref != null ? ref.get() : null;
            if (existing == data) {
                RIFTFLUX_VALUES[i] = result;
                return;
            }
            if (existing == null && emptySlot < 0) {
                emptySlot = i;
            }
        }
        int slot = emptySlot >= 0 ? emptySlot : (riftflux$nextSlot++ & (RIFTFLUX_CACHE_SIZE - 1));
        RIFTFLUX_KEYS[slot] = new WeakReference<ByteBuffer>(data);
        RIFTFLUX_VALUES[slot] = result;
    }

    @Inject(
            method = "lambda$null$0(Llain/mods/skins/impl/forge/CustomSkinTexture;Ljava/nio/ByteBuffer;)V",
            at = @At("HEAD"),
            require = 1
    )
    private static void riftflux$evictRemovedSkin(
            @Coerce Object texture,
            ByteBuffer data,
            CallbackInfo ci
    ) {
        if (data == null) {
            return;
        }
        for (int i = 0; i < RIFTFLUX_CACHE_SIZE; i++) {
            WeakReference<ByteBuffer> ref = RIFTFLUX_KEYS[i];
            ByteBuffer existing = ref != null ? ref.get() : null;
            if (existing == null || existing == data) {
                RIFTFLUX_KEYS[i] = null;
                RIFTFLUX_VALUES[i] = null;
            }
        }
        for (int i = 0; i < RIFTFLUX_PLAYER_SLOTS; i++) {
            RIFTFLUX_LOC_TIMES[i] = 0L;
            RIFTFLUX_TYPE_TIMES[i] = 0L;
        }
    }
}
