package com.voidsrift.riftflux.mixin.early;

import java.util.Map;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SimpleReloadableResourceManager.class)
public interface SimpleReloadableResourceManagerAccessor {
    @Accessor("domainResourceManagers")
    Map<?, ?> riftflux$getDomainResourceManagers();
}
