package com.voidsrift.riftflux.deepresonance.client;

import com.voidsrift.riftflux.deepresonance.DRColor;
import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.generator.TileEnergyCollector;
import com.voidsrift.riftflux.deepresonance.tile.TileCrystal;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.Random;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * Collector beams: one additive, camera-facing beam per powered crystal in that crystal's rune colour, plus halos.
 * Star-beam crystals get only the halo; their beam is drawn as sparkle particles by {@link StarBeamParticles}. Nothing
 * is drawn while the generator is off.
 */
public final class CollectorRenderer extends TileEntitySpecialRenderer {
    private static final ResourceLocation BEAM = new ResourceLocation("riftflux", "textures/effects/deepresonance/laserbeam_grey.png");
    private static final ResourceLocation HALO = new ResourceLocation("riftflux", "textures/effects/deepresonance/halo_grey.png");
    private final Random random = new Random();

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
        TileEnergyCollector collector = (TileEnergyCollector) te;
        IntArrayList crystals = collector.getCrystals();
        if (crystals.isEmpty() || !collector.areLasersActive() && collector.getLaserStartup() <= 0) {
            return;
        }
        collector.refreshBeams();
        float startup = collector.getLaserStartup() / (float) DeepResonanceConfig.startupTime;
        double sx = x + 0.5D, sy = y + 0.8D, sz = z + 0.5D;
        Tessellator t = Tessellator.instance;
        BeamRenderer.begin();

        bindTexture(BEAM);
        t.startDrawingQuads();
        t.setBrightness(240);
        for (int i = 0; i < crystals.size(); i++) {
            int p = crystals.getInt(i);
            if (collector.beamKind(i) != TileEnergyCollector.BEAM_SOLID) {
                continue;
            }
            t.setColorOpaque_I(collector.beamColor(i));
            double ex = sx + TileEnergyCollector.unpackX(p), ey = y + TileEnergyCollector.unpackY(p) + 0.5D,
                    ez = sz + TileEnergyCollector.unpackZ(p);
            if (startup > 0.001F && startup <= 0.8F) {
                double mx = (sx + ex) * 0.5D + (random.nextFloat() * 2.0F - 1.0F) * startup;
                double my = (sy + ey) * 0.5D + (random.nextFloat() * 2.0F - 1.0F) * startup;
                double mz = (sz + ez) * 0.5D + (random.nextFloat() * 2.0F - 1.0F) * startup;
                BeamRenderer.beam(t, sx, sy, sz, mx, my, mz, 0.1D);
                BeamRenderer.beam(t, mx, my, mz, ex, ey, ez, 0.1D);
            } else if (startup <= 0.8F) {
                BeamRenderer.beam(t, sx, sy, sz, ex, ey, ez, 0.1D);
            }
        }
        t.draw();

        bindTexture(HALO);
        t.startDrawingQuads();
        t.setBrightness(240);
        t.setColorOpaque_I(0xFFFFFF);
        BeamRenderer.halo(t, sx, y + 0.85D, sz, 0.5D);
        for (int i = 0; i < crystals.size(); i++) {
            int p = crystals.getInt(i);
            if (collector.beamKind(i) == TileEnergyCollector.BEAM_NONE) {
                continue;
            }
            t.setColorOpaque_I(collector.beamColor(i));
            BeamRenderer.halo(t, sx + TileEnergyCollector.unpackX(p), y + TileEnergyCollector.unpackY(p) + 0.5D,
                    sz + TileEnergyCollector.unpackZ(p), 0.3D);
        }
        t.draw();
        BeamRenderer.end();
    }

}
