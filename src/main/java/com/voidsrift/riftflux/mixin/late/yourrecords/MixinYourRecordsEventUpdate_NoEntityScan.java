package com.voidsrift.riftflux.mixin.late.yourrecords;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.voidsrift.riftflux.optimization.YourRecordsJoinFilter;
import cpw.mods.fml.common.gameevent.TickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Replaces Your Records Mod's EventUpdate.onWorldUpdate(WorldTickEvent) — which scans every entity
 * in world.loadedEntityList 40 times per second per dimension just to remove out-of-range dropped
 * ItemCustomRecords — with a zero-overhead EntityJoinWorldEvent listener checking only EntityItems.
 */
@Pseudo
@Mixin(targets = "com.webs.arkif.main.EventUpdate", remap = false)
public abstract class MixinYourRecordsEventUpdate_NoEntityScan {
    @WrapMethod(method = "onWorldUpdate")
    private void riftflux$skipGlobalEntityScan(TickEvent.WorldTickEvent event, Operation<Void> original) {
        if (!YourRecordsJoinFilter.isAvailable()) {
            original.call(event);
            return;
        }
        YourRecordsJoinFilter.ensureRegistered();
    }
}
