package com.voidsrift.riftflux.mixin.late.netherlicious;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.RFPlantContext;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Applies AllowPlantsOnAnyBlock to Netherlicious bushes with custom stay checks. */
@Pseudo
@Mixin(targets = {
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.Blossom",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.DoublePlants",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.FlowerBush",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.FoxFireLily",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.Fungus",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.GlisteringVines",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.GloomHibiscus",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.GroundCover",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.MossCrimson",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.MossFoxfire",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.MossWarped",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.NetherFlowerShrub",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.NetherGrass",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.Plants",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.Plants2",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.PotPlants",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.Roots",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.SpectralStalk",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.Sprouts",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.TwistingVines",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.WeepingVines",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.WitherRose",
        "DelirusCrux.Netherlicious.Common.Blocks.NetherPlants.WrigglingVines"
}, remap = false)
public abstract class MixinNetherliciousBush_AnySupport {

    // Netherlicious ships vanilla overrides under SRG names; development
    // dependencies expose MCP names. Match both without remapping mod classes.
    @Inject(method = {
            "canBlockStay(Lnet/minecraft/world/World;III)Z",
            "func_149718_j(Lnet/minecraft/world/World;III)Z"
    }, at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void riftflux$allowStayOnAnySolid(World world, int x, int y, int z,
                                              CallbackInfoReturnable<Boolean> cir) {
        if (!ModConfig.allowPlantsOnAnyBlock
                || (!RFPlantContext.isPlayerPlaced(world, x, y, z)
                && !RFPlantContext.isItemBlockPlacementCall())) {
            return;
        }

        Block ground = world.getBlock(x, y - 1, z);
        cir.setReturnValue(ground != null && ground != Blocks.air);
    }
}
