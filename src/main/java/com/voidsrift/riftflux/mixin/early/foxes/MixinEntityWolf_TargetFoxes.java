package com.voidsrift.riftflux.mixin.early.foxes;

import com.voidsrift.riftflux.foxes.EntityFox;
import net.minecraft.entity.ai.EntityAITargetNonTamed;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Untamed wolves hunt foxes, like they hunt sheep. Registered only with the Foxes module and WolvesTargetFoxes. */
@Mixin(EntityWolf.class)
public abstract class MixinEntityWolf_TargetFoxes extends EntityTameable {
    private MixinEntityWolf_TargetFoxes(World world) {
        super(world);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$targetFoxes(World world, CallbackInfo ci) {
        this.targetTasks.addTask(this.targetTasks.taskEntries.size(),
                new EntityAITargetNonTamed(this, EntityFox.class, 200, false));
    }
}
