package com.voidsrift.riftflux.mixin.early.chromaticraft;

import Reika.ChromatiCraft.Auxiliary.Render.WorldRenderIntercept;
import Reika.DragonAPI.IO.Shaders.ShaderRegistry;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.chromaticraft.ChromatiCraftWorldShaderState;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.IntBuffer;

/** Skips the inactive DragonAPI world-shader dispatch before native terrain drawing. */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.IO.Shaders.ShaderRegistry", remap = false)
public abstract class MixinShaderRegistry_ChromatiCraftFastPath {

    @Shadow
    private static ShaderRegistry.WorldShaderSystem worldShaderSystem;

    @Inject(method = "applyWorldShaders", at = @At("HEAD"), cancellable = true, require = 0)
    private static void riftflux$drawInactiveChromatiCraftTerrainDirectly(
            IntBuffer displayLists,
            CallbackInfo ci
    ) {
        // Only bypass ChromatiCraft's registered implementation. Any other DragonAPI
        // world-shader provider keeps the original dispatch and behavior.
        if (!ModConfig.optimizeChromatiCraftWorldShaderDispatch
                || !(worldShaderSystem instanceof WorldRenderIntercept)
                || ChromatiCraftWorldShaderState.hasActiveTerrainShader()) {
            return;
        }

        // Keep the driver's batched display-list call. The profile's expensive work is
        // here; removing the Java dispatch must not turn it into one call per list.
        GL11.glCallLists(displayLists);
        ci.cancel();
    }
}
