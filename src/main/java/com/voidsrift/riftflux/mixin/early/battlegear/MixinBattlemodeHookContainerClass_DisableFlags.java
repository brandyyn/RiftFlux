package com.voidsrift.riftflux.mixin.early.battlegear;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.voidsrift.riftflux.ModConfig;

import mods.battlegear2.BattlemodeHookContainerClass;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Skips Battlegear's flag-holder lookup when the flag system is disabled. */
@Pseudo
@Mixin(value = BattlemodeHookContainerClass.class, remap = false)
public abstract class MixinBattlemodeHookContainerClass_DisableFlags {
    @Redirect(
            method = "playerInteract",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;getTileEntity(III)Lnet/minecraft/tileentity/TileEntity;"
            ),
            remap = false,
            require = 0
    )
    private TileEntity riftflux$skipFlagHolderLookup(World world, int x, int y, int z) {
        return ModConfig.battlegearDisableFlagSystem ? null : world.getTileEntity(x, y, z);
    }
}
