package com.voidsrift.riftflux.mixin.late.hats;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Replaces Hats TickHandlerClient.worldTick's O(N) ArrayList.contains(Integer) scans over
 * requestMobHats and requestedMobHats with O(1) FastUtil IntOpenHashSet lookups.
 */
@Pseudo
@Mixin(targets = "hats.client.core.TickHandlerClient", remap = false)
public abstract class MixinHatsTickHandlerClient_FastMobLookup {

    @Shadow(remap = false)
    public ArrayList<?> requestMobHats;

    @Shadow(remap = false)
    public ArrayList<?> requestedMobHats;

    @Unique
    private final IntOpenHashSet riftflux$requestMobSet = new IntOpenHashSet();

    @Unique
    private int riftflux$requestMobSyncedSize;

    @Unique
    private final IntOpenHashSet riftflux$requestedMobSet = new IntOpenHashSet();

    @Unique
    private int riftflux$requestedMobSyncedSize;

    @Unique
    private boolean riftflux$fastContainsInt(ArrayList<?> list, Object target,
            IntOpenHashSet mirror, boolean isRequestList) {
        if (!(target instanceof Integer)) {
            return list.contains(target);
        }
        int id = ((Integer) target).intValue();
        int size = list.size();
        int synced = isRequestList ? this.riftflux$requestMobSyncedSize : this.riftflux$requestedMobSyncedSize;
        if (size < synced) {
            mirror.clear();
            synced = 0;
        }
        if (size > synced) {
            for (int i = synced; i < size; i++) {
                Object elem = list.get(i);
                if (elem instanceof Integer) {
                    mirror.add(((Integer) elem).intValue());
                }
            }
            if (isRequestList) {
                this.riftflux$requestMobSyncedSize = size;
            } else {
                this.riftflux$requestedMobSyncedSize = size;
            }
        } else if (size == 0 && synced != 0) {
            mirror.clear();
            if (isRequestList) {
                this.riftflux$requestMobSyncedSize = 0;
            } else {
                this.riftflux$requestedMobSyncedSize = 0;
            }
        }
        return mirror.contains(id);
    }

    @Redirect(
            method = "worldTick(Lcpw/mods/fml/common/gameevent/TickEvent$ClientTickEvent;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/ArrayList;contains(Ljava/lang/Object;)Z",
                    remap = false
            ),
            require = 1
    )
    private boolean riftflux$fastMobHatContains(ArrayList<?> list, Object target) {
        if (list == this.requestMobHats) {
            return this.riftflux$fastContainsInt(list, target, this.riftflux$requestMobSet, true);
        }
        if (list == this.requestedMobHats) {
            return this.riftflux$fastContainsInt(list, target, this.riftflux$requestedMobSet, false);
        }
        return list.contains(target);
    }
}
