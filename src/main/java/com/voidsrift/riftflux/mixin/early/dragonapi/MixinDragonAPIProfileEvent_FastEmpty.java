package com.voidsrift.riftflux.mixin.early.dragonapi;

import Reika.DragonAPI.Instantiable.Data.Maps.MultiMap;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Collection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Short-circuits DragonAPI's ProfileEvent.fire(String) (hooked into every Profiler.startSection call)
 * with a zero-allocation length bitmask and reference-equality fast check before DragonAPI's
 * MultiMap.get lookup.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.ProfileEvent", remap = false)
public abstract class MixinDragonAPIProfileEvent_FastEmpty {
    @Unique private static final int SMALL_TAG_LIMIT = 8;
    @Unique private static volatile int riftflux$tagCount;
    @Unique private static volatile long riftflux$lengthMask;
    @Unique private static volatile boolean riftflux$hasLongTag;
    @Unique private static volatile String riftflux$singleTag;
    @Unique private static volatile String[] riftflux$smallTags;
    @Unique private static volatile ObjectOpenHashSet<String> riftflux$tagSet;

    @Inject(method = "registerHandler", at = @At("HEAD"), require = 1)
    private static void riftflux$trackWatchedTag(String tag, @Coerce Object watcher, CallbackInfo ci) {
        if (tag == null) {
            return;
        }
        synchronized (MixinDragonAPIProfileEvent_FastEmpty.class) {
            int len = tag.length();
            if (len < 64) {
                riftflux$lengthMask |= (1L << len);
            } else {
                riftflux$hasLongTag = true;
            }
            int count = riftflux$tagCount;
            if (count == 0) {
                riftflux$singleTag = tag;
                riftflux$smallTags = new String[] { tag };
                riftflux$tagCount = 1;
                return;
            }
            ObjectOpenHashSet<String> current = riftflux$tagSet;
            if (current != null) {
                if (!current.contains(tag)) {
                    ObjectOpenHashSet<String> next = new ObjectOpenHashSet<String>(current);
                    next.add(tag);
                    riftflux$tagSet = next;
                    riftflux$tagCount = next.size();
                }
                return;
            }
            String[] existing = riftflux$smallTags;
            for (int i = 0; i < existing.length; i++) {
                if (existing[i].equals(tag)) {
                    return;
                }
            }
            int nextCount = existing.length + 1;
            if (nextCount <= SMALL_TAG_LIMIT) {
                String[] nextArr = new String[nextCount];
                System.arraycopy(existing, 0, nextArr, 0, existing.length);
                nextArr[existing.length] = tag;
                riftflux$smallTags = nextArr;
                riftflux$tagCount = nextCount;
            } else {
                ObjectOpenHashSet<String> next = new ObjectOpenHashSet<String>(nextCount * 2);
                for (int i = 0; i < existing.length; i++) {
                    next.add(existing[i]);
                }
                next.add(tag);
                riftflux$tagSet = next;
                riftflux$smallTags = null;
                riftflux$tagCount = nextCount;
            }
        }
    }

    @Redirect(
            method = "fire(Ljava/lang/String;)V",
            at = @At(
                    value = "INVOKE",
                    target = "LReika/DragonAPI/Instantiable/Data/Maps/MultiMap;get(Ljava/lang/Object;)Ljava/util/Collection;"
            ),
            require = 1
    )
    @SuppressWarnings({ "rawtypes", "unchecked" })
    private static Collection<?> riftflux$fastLookupWatchedTag(
            MultiMap map,
            Object key
    ) {
        if (!(key instanceof String)) {
            return null;
        }
        String tag = (String) key;
        int len = tag.length();
        long mask = riftflux$lengthMask;
        if (len < 64) {
            if ((mask & (1L << len)) == 0L) {
                return null;
            }
        } else if (!riftflux$hasLongTag) {
            return null;
        }
        int count = riftflux$tagCount;
        if (count == 0) {
            return null;
        }
        if (count == 1) {
            String only = riftflux$singleTag;
            if (only != tag && !only.equals(tag)) {
                return null;
            }
        } else {
            String[] small = riftflux$smallTags;
            if (small != null) {
                boolean matched = false;
                for (int i = 0; i < small.length; i++) {
                    String candidate = small[i];
                    if (candidate == tag || candidate.equals(tag)) {
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    return null;
                }
            } else {
                ObjectOpenHashSet<String> set = riftflux$tagSet;
                if (set != null && !set.contains(tag)) {
                    return null;
                }
            }
        }
        return map.get(key);
    }
}
