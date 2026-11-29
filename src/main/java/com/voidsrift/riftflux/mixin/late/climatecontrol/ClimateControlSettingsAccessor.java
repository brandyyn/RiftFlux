package com.voidsrift.riftflux.mixin.late.climatecontrol;

import climateControl.api.ClimateControlSettings;
import climateControl.api.DistributionPartitioner;
import java.util.ArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Climate Control's public partitioners() returns a copy of this list, and it has no add method, so Cardinal Biomes
 * reaches the live list here. Loaded only when Climate Control is present and Cardinal Biomes is enabled.
 */
@Mixin(value = ClimateControlSettings.class, remap = false)
public interface ClimateControlSettingsAccessor {
    @Accessor("partitioners")
    ArrayList<DistributionPartitioner> riftflux$getPartitioners();
}
