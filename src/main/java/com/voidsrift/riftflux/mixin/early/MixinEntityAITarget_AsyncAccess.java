package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mixinhooks.IEntityAITarget_AsyncAccess;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAITarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(EntityAITarget.class)
public abstract class MixinEntityAITarget_AsyncAccess implements IEntityAITarget_AsyncAccess {
    @Shadow protected EntityCreature taskOwner;

    @Shadow protected abstract double getTargetDistance();

    @Override
    public EntityCreature riftflux$getTaskOwner() {
        return this.taskOwner;
    }

    @Override
    public double riftflux$getTargetDistance() {
        return this.getTargetDistance();
    }
}
