package com.voidsrift.riftflux.mixin.late.flans;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.projectiledetonation.ProjectileDetonation;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Flan's Mod bullets read the struck block once per block hit in onUpdate; detonate explosives there.
 * The original block is returned so the bullet still stops on it.
 * onUpdate overrides Entity.onUpdate, so both dev and SRG names are listed for this pseudo target.
 */
@Pseudo
@Mixin(targets = "com.flansmod.common.guns.EntityBullet", remap = false)
public abstract class MixinFlansEntityBullet_DetonateExplosives {

    @WrapOperation(
            method = {"onUpdate", "func_70071_h_"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getBlock(III)Lnet/minecraft/block/Block;", remap = true),
            require = 0
    )
    private Block riftflux$detonateStruckExplosive(World world, int x, int y, int z, Operation<Block> original) {
        Block block = original.call(world, x, y, z);
        ProjectileDetonation.onBlockHit(world, x, y, z, block, null);
        return block;
    }
}
