package com.voidsrift.riftflux.mixin.early.thaumcraft;

import com.voidsrift.riftflux.client.thaumcraft.ThaumcraftBiomeAtmosphere;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class MixinWorld_ThaumcraftBiomeAtmosphere {
    @Inject(
            method = "getSkyColor(Lnet/minecraft/entity/Entity;F)Lnet/minecraft/util/Vec3;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void riftflux$fadeThaumcraftBiomeSky(
            Entity view,
            float partialTicks,
            CallbackInfoReturnable<Vec3> cir
    ) {
        World world = (World) (Object) this;
        if (world instanceof WorldClient) {
            cir.setReturnValue(ThaumcraftBiomeAtmosphere.applySkyColor(
                    (WorldClient) world,
                    view,
                    partialTicks,
                    cir.getReturnValue()
            ));
        }
    }
}
