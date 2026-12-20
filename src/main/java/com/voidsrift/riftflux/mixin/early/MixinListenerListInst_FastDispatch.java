package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mixinhooks.CompiledEventDispatcher;
import com.voidsrift.riftflux.mixinhooks.FastASMEventHandler;
import com.voidsrift.riftflux.mixinhooks.FastListenerListInst;
import com.voidsrift.riftflux.optimization.EventBusCompiler;
import com.voidsrift.riftflux.optimization.FastEventBusState;
import cpw.mods.fml.common.eventhandler.ASMEventHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.IEventListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces recursive parent shouldRebuild() walks with an O(1) generation check and builds
 * parallel unwrapped handler arrays so EventBus.post avoids double interface dispatch and
 * CallbackInfoReturnable allocation.
 */
@Mixin(targets = "cpw.mods.fml.common.eventhandler.ListenerList$ListenerListInst", remap = false)
public abstract class MixinListenerListInst_FastDispatch implements FastListenerListInst {
    @Shadow
    private IEventListener[] listeners;

    @Shadow
    public abstract IEventListener[] getListeners();

    @Shadow
    protected abstract boolean shouldRebuild();

    @Shadow
    private void buildCache() {
        throw new AssertionError();
    }

    @Unique
    private volatile int riftflux$builtGeneration = -1;

    @Unique
    private int riftflux$buildingGeneration = -1;

    @Unique
    private IEventListener[] riftflux$directHandlers;

    @Unique
    private byte[] riftflux$directKinds;

    @Unique
    private volatile CompiledEventDispatcher riftflux$compiledDispatcher;

    @Unique
    private int riftflux$hotHits;

    @Unique
    private boolean riftflux$compileAttempted;

    @Inject(method = "buildCache()V", at = @At("HEAD"), require = 1)
    private void riftflux$captureBuildGeneration(CallbackInfo ci) {
        this.riftflux$buildingGeneration = FastEventBusState.GENERATION.get();
    }

    @Inject(method = "buildCache()V", at = @At("RETURN"), require = 1)
    private void riftflux$buildDirectDispatchArrays(CallbackInfo ci) {
        IEventListener[] built = this.listeners;
        if (built == null) {
            this.riftflux$directHandlers = null;
            this.riftflux$directKinds = null;
            this.riftflux$compiledDispatcher = null;
            this.riftflux$hotHits = 0;
            this.riftflux$compileAttempted = false;
            this.riftflux$builtGeneration = -1;
            return;
        }
        this.riftflux$populateDirectArrays(built);
        int gen = this.riftflux$buildingGeneration;
        if (gen == FastEventBusState.GENERATION.get()) {
            this.riftflux$builtGeneration = gen;
        } else {
            this.riftflux$builtGeneration = -1;
        }
    }

    @Unique
    private void riftflux$populateDirectArrays(IEventListener[] built) {
        int len = built.length;
        IEventListener[] direct = new IEventListener[len];
        byte[] kinds = new byte[len];
        for (int i = 0; i < len; i++) {
            IEventListener listener = built[i];
            if (listener instanceof EventPriority) {
                direct[i] = listener;
                kinds[i] = KIND_PRIORITY;
            } else if (listener != null && listener.getClass() == ASMEventHandler.class) {
                FastASMEventHandler fast = (FastASMEventHandler) listener;
                IEventListener unwrapped = fast.riftflux$getDirectHandler();
                if (unwrapped != null) {
                    direct[i] = unwrapped;
                    kinds[i] = fast.riftflux$receiveCanceled() ? KIND_ASM_RECEIVE_CANCELED : KIND_ASM_NORMAL;
                } else {
                    direct[i] = listener;
                    kinds[i] = KIND_GENERIC;
                }
            } else {
                direct[i] = listener != null ? listener : FastEventBusState.NOOP_LISTENER;
                kinds[i] = KIND_GENERIC;
            }
        }
        this.riftflux$directHandlers = direct;
        this.riftflux$directKinds = kinds;
        this.riftflux$compiledDispatcher = len == 0 ? EventBusCompiler.EMPTY : null;
        this.riftflux$hotHits = 0;
        this.riftflux$compileAttempted = (len == 0);
    }

    @Inject(method = "register(Lcpw/mods/fml/common/eventhandler/EventPriority;Lcpw/mods/fml/common/eventhandler/IEventListener;)V", at = @At("RETURN"), require = 1)
    private void riftflux$invalidateOnRegister(EventPriority priority, IEventListener listener, CallbackInfo ci) {
        FastEventBusState.GENERATION.incrementAndGet();
    }

    @Inject(method = "unregister(Lcpw/mods/fml/common/eventhandler/IEventListener;)V", at = @At("RETURN"), require = 1)
    private void riftflux$invalidateOnUnregister(IEventListener listener, CallbackInfo ci) {
        IEventListener[] direct = this.riftflux$directHandlers;
        byte[] kinds = this.riftflux$directKinds;
        if (direct != null && kinds != null && listener != null) {
            IEventListener unwrapped = listener.getClass() == ASMEventHandler.class
                    ? ((FastASMEventHandler) listener).riftflux$getDirectHandler()
                    : null;
            for (int i = 0, len = direct.length; i < len; i++) {
                if (direct[i] == listener || (unwrapped != null && direct[i] == unwrapped)) {
                    direct[i] = FastEventBusState.NOOP_LISTENER;
                    kinds[i] = KIND_GENERIC;
                }
            }
        }
        this.riftflux$compiledDispatcher = null;
        this.riftflux$hotHits = 0;
        this.riftflux$compileAttempted = false;
        FastEventBusState.GENERATION.incrementAndGet();
    }

    @Inject(method = "dispose()V", at = @At("RETURN"), require = 1)
    private void riftflux$invalidateOnDispose(CallbackInfo ci) {
        this.riftflux$directHandlers = null;
        this.riftflux$directKinds = null;
        this.riftflux$compiledDispatcher = null;
        this.riftflux$hotHits = 0;
        this.riftflux$compileAttempted = false;
        this.riftflux$builtGeneration = -1;
        FastEventBusState.GENERATION.incrementAndGet();
    }

    @Override
    public IEventListener[] riftflux$getFastListeners() {
        int gen = FastEventBusState.GENERATION.get();
        if (this.riftflux$builtGeneration == gen) {
            IEventListener[] cached = this.listeners;
            if (cached != null) {
                return cached;
            }
        }
        if (this.shouldRebuild()) {
            this.buildCache();
            return this.listeners;
        }
        IEventListener[] cached = this.listeners;
        if (cached != null) {
            if (this.riftflux$directHandlers == null || this.riftflux$directHandlers.length != cached.length) {
                this.riftflux$populateDirectArrays(cached);
            }
            if (gen == FastEventBusState.GENERATION.get()) {
                this.riftflux$builtGeneration = gen;
            }
            return cached;
        }
        return this.getListeners();
    }

    @Override
    public IEventListener[] riftflux$getDirectHandlers() {
        return this.riftflux$directHandlers;
    }

    @Override
    public byte[] riftflux$getDirectKinds() {
        return this.riftflux$directKinds;
    }

    @Override
    public CompiledEventDispatcher riftflux$getOrCompileDispatcher() {
        CompiledEventDispatcher compiled = this.riftflux$compiledDispatcher;
        if (compiled != null) {
            return compiled;
        }
        if (this.riftflux$compileAttempted || !ModConfig.optimizeCompiledEventBusDispatch) {
            return null;
        }
        int hits = ++this.riftflux$hotHits;
        if (hits < EventBusCompiler.COMPILE_THRESHOLD) {
            return null;
        }
        return this.riftflux$compileLocked();
    }

    @Unique
    private synchronized CompiledEventDispatcher riftflux$compileLocked() {
        CompiledEventDispatcher compiled = this.riftflux$compiledDispatcher;
        if (compiled != null || this.riftflux$compileAttempted) {
            return compiled;
        }
        this.riftflux$compileAttempted = true;
        compiled = EventBusCompiler.compile(this.riftflux$directHandlers, this.riftflux$directKinds);
        this.riftflux$compiledDispatcher = compiled;
        return compiled;
    }
}
