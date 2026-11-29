package com.voidsrift.riftflux.deepresonance.block;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.radiation.RadiationManager;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

/** Resonating plate block: radiates while it receives a redstone signal (checked on random ticks, as originally). */
public class BlockResonatingPlate extends BlockDRSimple {
    public BlockResonatingPlate() {
        super(Material.rock, "resonatingPlateBlock", 3.0F, 5.0F, 2, soundTypeStone, false, true);
        setTickRandomly(DeepResonanceConfig.radiation && DeepResonanceConfig.plateRadiationStrength > 0);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.getBlockPowerInput(x, y, z) > 0) {
            RadiationManager.feed(world, x, y, z, DeepResonanceConfig.plateRadiationRadius,
                    DeepResonanceConfig.plateRadiationStrength, DeepResonanceConfig.plateRadiationTicks);
        }
    }
}
