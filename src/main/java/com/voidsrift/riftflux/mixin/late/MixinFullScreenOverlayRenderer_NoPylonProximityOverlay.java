package com.voidsrift.riftflux.mixin.late;

import Reika.ChromatiCraft.Auxiliary.Render.FullScreenOverlayRenderer;
import Reika.ChromatiCraft.Registry.CrystalElement;
import Reika.ChromatiCraft.World.IWG.PylonGenerator;
import com.voidsrift.riftflux.ModConfig;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = FullScreenOverlayRenderer.class, remap = false)
public class MixinFullScreenOverlayRenderer_NoPylonProximityOverlay {

    @Redirect(
            method = "renderPylonAura",
            at = @At(
                    value = "INVOKE",
                    target = "LReika/ChromatiCraft/World/IWG/PylonGenerator;getNearestPylonSpawn(Lnet/minecraft/world/World;DDDLReika/ChromatiCraft/Registry/CrystalElement;)LReika/ChromatiCraft/World/IWG/PylonGenerator$PylonEntry;"
            )
    )
    private PylonGenerator.PylonEntry riftflux$disablePylonProximityOverlay(
            PylonGenerator generator,
            World world,
            double x,
            double y,
            double z,
            CrystalElement element) {
        return ModConfig.disableChromatiCraftPylonProximityOverlay
                ? null
                : generator.getNearestPylonSpawn(world, x, y, z, element);
    }
}
