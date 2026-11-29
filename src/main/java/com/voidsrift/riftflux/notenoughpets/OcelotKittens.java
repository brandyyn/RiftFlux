package com.voidsrift.riftflux.notenoughpets;

/** Added to EntityOcelot by MixinEntityOcelot_WildBehaviour (only when OcelotBehaviour is on). */
public interface OcelotKittens {
    /** Rolls the configured kitten chance on the ocelot's next AI tick, after its breed has been set. */
    void riftflux$scheduleKittens();
}
