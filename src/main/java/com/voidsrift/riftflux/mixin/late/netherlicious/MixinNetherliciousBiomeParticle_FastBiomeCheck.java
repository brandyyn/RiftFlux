package com.voidsrift.riftflux.mixin.late.netherlicious;

import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Netherlicious BiomeParticle's five per-tick random block/biome/Loader.isModLoaded loops
 * when none of the five sample points around the player (center + +-16 corners) are in a
 * Netherlicious or BoP Nether particle biome.
 */
@Pseudo
@Mixin(targets = "DelirusCrux.Netherlicious.Client.Utility.BiomeParticle", remap = false)
public abstract class MixinNetherliciousBiomeParticle_FastBiomeCheck {

    @Unique
    private static final String[] RIFTFLUX$NETHER_BIOME_FIELDS = {
            "CrimsonForest", "WarpedForest", "FoxfireSwamp", "TaintedShroomCave",
            "BasaltDeltas", "SoulSandValley", "CrystallineCrag", "BurningDesert"
    };

    @Unique
    private static final String[] RIFTFLUX$BOP_BIOME_FIELDS = {
            "phantasmagoricInferno", "corruptedSands"
    };

    @Unique
    private static ReferenceOpenHashSet<BiomeGenBase> riftflux$particleBiomes;

    @Unique
    private static boolean riftflux$biomesResolved;

    @Unique
    private static WeakReference<WorldClient> riftflux$cachedWorld;

    @Unique
    private static int riftflux$cachedChunkX = Integer.MIN_VALUE;

    @Unique
    private static int riftflux$cachedChunkZ = Integer.MIN_VALUE;

    @Unique
    private static boolean riftflux$cachedHasParticleBiome;

    @Unique
    private static void riftflux$ensureBiomesResolved() {
        if (riftflux$biomesResolved) {
            return;
        }
        ReferenceOpenHashSet<BiomeGenBase> set = new ReferenceOpenHashSet<BiomeGenBase>();
        ClassLoader cl = MixinNetherliciousBiomeParticle_FastBiomeCheck.class.getClassLoader();
        riftflux$collectBiomeFields(cl, "DelirusCrux.Netherlicious.Biomes.Utility.NetherBiomeManager",
                RIFTFLUX$NETHER_BIOME_FIELDS, set);
        riftflux$collectBiomeFields(cl, "biomesoplenty.api.content.BOPCBiomes",
                RIFTFLUX$BOP_BIOME_FIELDS, set);
        riftflux$particleBiomes = set;
        riftflux$biomesResolved = true;
    }

    @Unique
    private static void riftflux$collectBiomeFields(ClassLoader cl, String className,
            String[] fields, ReferenceOpenHashSet<BiomeGenBase> target) {
        try {
            Class<?> cls = Class.forName(className, false, cl);
            for (int i = 0; i < fields.length; i++) {
                try {
                    Field f = cls.getField(fields[i]);
                    Object val = f.get(null);
                    if (val instanceof BiomeGenBase) {
                        target.add((BiomeGenBase) val);
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @Unique
    private static boolean riftflux$shouldSkipParticleTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.isGamePaused()) {
            return true;
        }
        EntityPlayer player = mc.thePlayer;
        WorldClient world = mc.theWorld;
        if (player == null || world == null) {
            return true;
        }
        riftflux$ensureBiomesResolved();
        ReferenceOpenHashSet<BiomeGenBase> biomes = riftflux$particleBiomes;
        if (biomes == null || biomes.isEmpty()) {
            return false;
        }
        int px = MathHelper.floor_double(player.posX);
        int pz = MathHelper.floor_double(player.posZ);
        int cx = px >> 4;
        int cz = pz >> 4;
        WorldClient prev = riftflux$cachedWorld == null ? null : riftflux$cachedWorld.get();
        if (prev == world && riftflux$cachedChunkX == cx && riftflux$cachedChunkZ == cz) {
            return !riftflux$cachedHasParticleBiome;
        }
        boolean found = biomes.contains(world.getBiomeGenForCoords(px, pz))
                || biomes.contains(world.getBiomeGenForCoords(px - 16, pz - 16))
                || biomes.contains(world.getBiomeGenForCoords(px + 16, pz - 16))
                || biomes.contains(world.getBiomeGenForCoords(px - 16, pz + 16))
                || biomes.contains(world.getBiomeGenForCoords(px + 16, pz + 16));
        if (prev != world) {
            riftflux$cachedWorld = new WeakReference<WorldClient>(world);
        }
        riftflux$cachedChunkX = cx;
        riftflux$cachedChunkZ = cz;
        riftflux$cachedHasParticleBiome = found;
        return !found;
    }

    @Inject(
            method = {
                    "SporeParticles(Lcpw/mods/fml/common/gameevent/TickEvent$ClientTickEvent;)V",
                    "AshParticles(Lcpw/mods/fml/common/gameevent/TickEvent$ClientTickEvent;)V",
                    "SoulAshParticles(Lcpw/mods/fml/common/gameevent/TickEvent$ClientTickEvent;)V",
                    "CrystallineParticles(Lcpw/mods/fml/common/gameevent/TickEvent$ClientTickEvent;)V",
                    "BurningDesertParticles(Lcpw/mods/fml/common/gameevent/TickEvent$ClientTickEvent;)V"
            },
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipNonNetherBiomeParticles(TickEvent.ClientTickEvent event, CallbackInfo ci) {
        if (riftflux$shouldSkipParticleTick()) {
            ci.cancel();
        }
    }
}
