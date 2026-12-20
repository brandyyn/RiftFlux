package com.voidsrift.riftflux.mixin.late.mekanism;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Eliminates Mekanism RenderTickHandler.tickEnd's per-frame HashSet snapshot and Iterator
 * allocations when Mekanism.jetpackOn or Mekanism.gasmaskOn are empty.
 */
@Pseudo
@Mixin(targets = "mekanism.client.render.RenderTickHandler", remap = false)
public abstract class MixinMekanismRenderTickHandler_SkipIdleWork {

    @Unique
    private static final HashSet<Object> RIFTFLUX$EMPTY_HASH_SET = new HashSet<Object>(0) {
        private static final long serialVersionUID = 1L;

        @Override
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }
    };

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Redirect(
            method = "tickEnd(Lcpw/mods/fml/common/gameevent/TickEvent$RenderTickEvent;)V",
            at = @At(
                    value = "NEW",
                    target = "(Ljava/util/Collection;)Ljava/util/HashSet;",
                    remap = false
            ),
            require = 0
    )
    private HashSet riftflux$skipEmptySetSnapshot(Collection source) {
        if (source == null || source.isEmpty()) {
            return RIFTFLUX$EMPTY_HASH_SET;
        }
        return new HashSet(source);
    }
}
