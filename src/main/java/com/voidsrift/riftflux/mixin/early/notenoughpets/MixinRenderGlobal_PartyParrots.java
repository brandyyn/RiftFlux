package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.notenoughpets.EntityParrot;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Parrots near a jukebox dance while it plays (1.12). The jukebox reports start and stop here, so parrots need no
 * per-tick block scanning; a parrot that wanders off stops on its own (EntityRiftBird).
 */
@Mixin(RenderGlobal.class)
public abstract class MixinRenderGlobal_PartyParrots {
    @Inject(method = "playRecord", at = @At("HEAD"))
    private void riftflux$partyParrots(String record, int x, int y, int z, CallbackInfo ci) {
        World world = Minecraft.getMinecraft().theWorld;
        if (world == null) return;
        boolean playing = record != null;
        @SuppressWarnings("unchecked")
        List<EntityParrot> parrots = world.getEntitiesWithinAABB(EntityParrot.class,
                AxisAlignedBB.getBoundingBox(x - 3, y - 3, z - 3, x + 4, y + 4, z + 4));
        for (EntityParrot parrot : parrots) {
            parrot.setPartying(x, y, z, playing);
        }
    }
}
