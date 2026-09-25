package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.event.DimensionManagerFastLookupCache;
import cpw.mods.fml.common.FMLCommonHandler;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Arrays;

@Mixin(DimensionManager.class)
public abstract class MixinDimensionManager_FastLookups {
    @Unique
    private static final Int2ObjectOpenHashMap<WorldServer> riftflux$worlds =
            new Int2ObjectOpenHashMap<WorldServer>();

    @Unique
    private static final IntOpenHashSet riftflux$loadedDimensionIds = new IntOpenHashSet();

    @Unique
    private static Integer[] riftflux$loadedDimensionIdSnapshot = new Integer[0];

    @Unique
    private static boolean riftflux$loadedDimensionIdSnapshotDirty = true;

    @Inject(method = "getWorld", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void riftflux$readWorldCache(
            int dimensionId,
            CallbackInfoReturnable<WorldServer> cir) {
        if (!riftflux$isEnabled()) {
            return;
        }
        WorldServer cached = riftflux$worlds.get(dimensionId);
        if (cached != null) {
            cir.setReturnValue(cached);
        }
    }

    @Inject(method = "getWorld", at = @At("RETURN"), require = 0, remap = false)
    private static void riftflux$rememberWorldLookup(
            int dimensionId,
            CallbackInfoReturnable<WorldServer> cir) {
        if (riftflux$isEnabled() && cir.getReturnValue() != null) {
            WorldServer world = cir.getReturnValue();
            if (riftflux$worlds.put(dimensionId, world) != world) {
                riftflux$loadedDimensionIds.add(dimensionId);
                riftflux$loadedDimensionIdSnapshotDirty = true;
                riftflux$rebuildDimensionSnapshot();
            }
        }
    }

    @Inject(method = "setWorld", at = @At("TAIL"), require = 0, remap = false)
    private static void riftflux$updateWorldCache(int dimensionId, WorldServer world, CallbackInfo ci) {
        if (!riftflux$isEnabled()) {
            return;
        }
        if (world == null) {
            riftflux$worlds.remove(dimensionId);
            riftflux$loadedDimensionIds.remove(dimensionId);
            riftflux$loadedDimensionIdSnapshotDirty = true;
            riftflux$rebuildDimensionSnapshot();
        } else {
            if (riftflux$worlds.put(dimensionId, world) != world) {
                riftflux$loadedDimensionIds.add(dimensionId);
                riftflux$loadedDimensionIdSnapshotDirty = true;
                riftflux$rebuildDimensionSnapshot();
            }
        }
    }

    @Inject(method = "getIDs()[Ljava/lang/Integer;", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void riftflux$readDimensionSnapshot(CallbackInfoReturnable<Integer[]> cir) {
        if (riftflux$isEnabled() && !riftflux$loadedDimensionIdSnapshotDirty) {
            cir.setReturnValue(riftflux$loadedDimensionIdSnapshot.clone());
        }
    }

    @Inject(method = "getIDs()[Ljava/lang/Integer;", at = @At("RETURN"), require = 0, remap = false)
    private static void riftflux$rememberDimensionSnapshot(CallbackInfoReturnable<Integer[]> cir) {
        if (riftflux$isEnabled() && riftflux$loadedDimensionIdSnapshotDirty) {
            Integer[] ids = cir.getReturnValue();
            riftflux$loadedDimensionIds.clear();
            if (ids != null) {
                for (Integer id : ids) {
                    if (id != null) {
                        riftflux$loadedDimensionIds.add(id.intValue());
                    }
                }
            }
            riftflux$rebuildDimensionSnapshot();
        }
    }

    @Unique
    private static void riftflux$rebuildDimensionSnapshot() {
        int[] ids = riftflux$loadedDimensionIds.toIntArray();
        Arrays.sort(ids);
        Integer[] snapshot = new Integer[ids.length];
        for (int index = 0; index < ids.length; index++) {
            snapshot[index] = Integer.valueOf(ids[index]);
        }
        riftflux$loadedDimensionIdSnapshot = snapshot;
        DimensionManagerFastLookupCache.publishLoadedDimensionIds(ids);
        riftflux$loadedDimensionIdSnapshotDirty = false;
    }

    @Unique
    private static boolean riftflux$isEnabled() {
        return ModConfig.fastDimensionManagerLookupsEnabled
                && FMLCommonHandler.instance().getEffectiveSide().isServer();
    }
}
