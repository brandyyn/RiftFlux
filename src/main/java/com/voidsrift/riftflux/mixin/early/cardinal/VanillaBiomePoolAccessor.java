package com.voidsrift.riftflux.mixin.early.cardinal;

import net.minecraft.world.gen.layer.GenLayerBiome;
import java.util.List;
import net.minecraftforge.common.BiomeManager.BiomeEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GenLayerBiome.class)
public interface VanillaBiomePoolAccessor {
    @Accessor(value = "biomes", remap = false)
    List<BiomeEntry>[] riftflux$getVanillaPools();
}
