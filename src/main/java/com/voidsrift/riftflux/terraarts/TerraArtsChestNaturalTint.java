package com.voidsrift.riftflux.terraarts;

import java.util.Random;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineChest;
import com.voidsrift.riftflux.vortex.lib.helper.GlintRuneColors;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;

/** Applies the existing persistent rune tint to newly generated chests. */
public final class TerraArtsChestNaturalTint {
    private TerraArtsChestNaturalTint() { }

    public static void apply(Random random, TileEntityTAChest chest) {
        float chance = ModConfig.terraArtsChestNaturalTintChancePercent;
        if (chance <= 0.0F || !(chest instanceof TileEntityTerraMineChest)) return;
        if (random.nextFloat() * 100.0F >= chance) return;

        double[] weights = ModConfig.terraArtsChestNaturalTintColorWeights;
        double roll = random.nextDouble();
        int lastEligible = -1;
        for (int colour = 0; colour < weights.length; colour++) {
            if (weights[colour] <= 0.0D) continue;
            lastEligible = colour;
            roll -= weights[colour];
            if (roll < 0.0D) {
                ((TileEntityTerraMineChest) chest).setGlintRuneTint(GlintRuneColors.getRgb(colour));
                return;
            }
        }
        // Floating-point normalization may leave a tiny remainder.
        ((TileEntityTerraMineChest) chest).setGlintRuneTint(GlintRuneColors.getRgb(lastEligible));
    }
}
