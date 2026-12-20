package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mixinhooks.ILargeEntityIndexed;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Large-entity flags for {@code IndexLargeEntities}; see {@code LargeEntityIndex}. */
@Mixin(Entity.class)
public abstract class MixinEntity_LargeEntityIndex implements ILargeEntityIndexed {
    @Unique private boolean riftflux$largeEntity;
    @Unique private boolean riftflux$inWorldEntityList;

    @Override
    public boolean riftflux$isLargeEntity() {
        return this.riftflux$largeEntity;
    }

    @Override
    public void riftflux$setLargeEntity(boolean large) {
        this.riftflux$largeEntity = large;
    }

    @Override
    public boolean riftflux$isInWorldEntityList() {
        return this.riftflux$inWorldEntityList;
    }

    @Override
    public void riftflux$setInWorldEntityList(boolean inWorld) {
        this.riftflux$inWorldEntityList = inWorld;
    }
}
