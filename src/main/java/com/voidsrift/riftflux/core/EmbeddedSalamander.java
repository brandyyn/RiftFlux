package com.voidsrift.riftflux.core;

import cpw.mods.fml.relauncher.CoreModManager;
import cpw.mods.fml.relauncher.FMLRelaunchLog;
import java.io.File;
import java.lang.reflect.Method;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.launchwrapper.LaunchClassLoader;

/**
 * Registers the Salamander coremod that is merged into this jar.
 *
 * <p>FML only reads one {@code FMLCorePlugin} per jar, and RiftFlux's own is {@code RFEarlyMixins}, so
 * Salamander's early mixin loader is never discovered. Its {@code @Mod} is found normally because FML scans
 * every class in the jar. This makes the same call FML makes for each coremod jar.
 *
 * <p>Salamander must not also be installed separately: both jars would define the same mod id and classes.
 */
public final class EmbeddedSalamander {
    private static final String SALAMANDER_COREMOD = "org.fentanylsolutions.salamander.core.EarlyMixinLoader";

    private static boolean registered;

    private EmbeddedSalamander() {
    }

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        LaunchClassLoader classLoader = Launch.classLoader;
        if (classLoader.getResource(SALAMANDER_COREMOD.replace('.', '/') + ".class") == null) {
            // Development runs use the classpath Salamander jar, not a merged one.
            FMLRelaunchLog.info("[RiftFlux] Salamander is not merged into this build");
            return;
        }

        try {
            // FML's coremod loader is private and has no public entry for a second coremod in one jar. A null
            // location is what FML itself passes for command-line coremods; the launcher here exposes this
            // jar through a non-file URI, so its path is not needed. Resolved once at startup.
            Method loadCoreMod = CoreModManager.class.getDeclaredMethod("loadCoreMod", LaunchClassLoader.class,
                    String.class, File.class);
            loadCoreMod.setAccessible(true);
            loadCoreMod.invoke(null, classLoader, SALAMANDER_COREMOD, (File) null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to register the bundled Salamander coremod", e);
        }
    }
}
