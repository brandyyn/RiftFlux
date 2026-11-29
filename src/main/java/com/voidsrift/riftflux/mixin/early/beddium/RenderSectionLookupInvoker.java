package com.voidsrift.riftflux.mixin.early.beddium;
import org.embeddedt.embeddium.impl.render.chunk.RenderSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "org.embeddedt.embeddium.impl.render.chunk.RenderSectionManager", remap = false)
public interface RenderSectionLookupInvoker {
    @Invoker("getRenderSection")
    RenderSection riftflux$getRenderSection(int x, int y, int z);
}
