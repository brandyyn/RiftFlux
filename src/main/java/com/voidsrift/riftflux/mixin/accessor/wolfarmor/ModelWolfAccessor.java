package com.voidsrift.riftflux.mixin.accessor.wolfarmor;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelWolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ModelWolf.class)
public interface ModelWolfAccessor {
    @Accessor("wolfTail")
    void riftflux$setWolfTail(ModelRenderer tail);

    @Accessor("wolfMane")
    void riftflux$setWolfMane(ModelRenderer mane);
}
