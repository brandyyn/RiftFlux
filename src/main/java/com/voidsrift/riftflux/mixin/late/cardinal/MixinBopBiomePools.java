package com.voidsrift.riftflux.mixin.late.cardinal;

import com.voidsrift.riftflux.cardinal.BopBiomePools;
import java.util.List;
import net.minecraftforge.common.BiomeManager.BiomeEntry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "biomesoplenty.common.world.layer.GenLayerBiomeBOP", remap = false)
public abstract class MixinBopBiomePools implements BopBiomePools {
    @Shadow @Final
    public List<BiomeEntry>[] biomeLists;

    @Override
    public List<BiomeEntry>[] riftflux$getBopPools() {
        return biomeLists;
    }
}
