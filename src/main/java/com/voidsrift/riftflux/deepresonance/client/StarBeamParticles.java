package com.voidsrift.riftflux.deepresonance.client;

import com.voidsrift.riftflux.deepresonance.DRColor;
import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.generator.TileEnergyCollector;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

/**
 * Star-rail beams: tinted sparkles drifting along the collector-to-crystal line plus an occasional rune glyph, the same
 * particles a player leaves while riding a star rail. Client only, within 48 blocks of the viewer.
 */
public final class StarBeamParticles {
    private static final double RANGE_SQ = 48.0D * 48.0D;

    private StarBeamParticles() {
    }

    public static void tick(TileEnergyCollector collector) {
        // Legacy Legend Gear owns the particles; its proxy is absent when that module is disabled.
        if (LegendGear.proxy == null) {
            return;
        }
        EntityLivingBase viewer = Minecraft.getMinecraft().renderViewEntity;
        if (viewer == null || viewer.getDistanceSq(collector.xCoord + 0.5D, collector.yCoord + 0.5D, collector.zCoord + 0.5D) > RANGE_SQ) {
            return;
        }
        World world = collector.getWorldObj();
        Random random = world.rand;
        IntArrayList crystals = collector.getCrystals();
        collector.refreshBeams();
        double sx = collector.xCoord + 0.5D, sy = collector.yCoord + 0.8D, sz = collector.zCoord + 0.5D;
        for (int i = 0; i < crystals.size(); i++) {
            int p = crystals.getInt(i);
            int dx = TileEnergyCollector.unpackX(p), dy = TileEnergyCollector.unpackY(p), dz = TileEnergyCollector.unpackZ(p);
            int cx = collector.xCoord + dx, cy = collector.yCoord + dy, cz = collector.zCoord + dz;
            if (collector.beamKind(i) != TileEnergyCollector.BEAM_STAR) {
                continue;
            }
            int rgb = collector.beamColor(i);
            double ex = cx + 0.5D - sx, ey = cy + 0.5D - sy, ez = cz + 0.5D - sz;
            for (int n = 0; n < DeepResonanceConfig.starBeamParticlesPerTick; n++) {
                double f = random.nextDouble();
                LegendGear.proxy.addSparkleParticle(world, sx + ex * f, sy + ey * f, sz + ez * f,
                        random.nextGaussian() * 0.02D, random.nextGaussian() * 0.02D, random.nextGaussian() * 0.02D, 1.5F, rgb);
            }
            if (random.nextInt(6) == 0) {
                double f = random.nextDouble();
                LegendGear.proxy.addRuneParticle(world, sx + ex * f, sy + ey * f, sz + ez * f, 0.0D, 0.0D, 0.0D, 1.0F);
            }
        }
    }
}
