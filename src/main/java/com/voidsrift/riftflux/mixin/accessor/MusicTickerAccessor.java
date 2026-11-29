package com.voidsrift.riftflux.mixin.accessor;

import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MusicTicker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** MusicTicker's current track and countdown have no MCP names in 1.7.10, so the SRG names are used. */
@Mixin(MusicTicker.class)
public interface MusicTickerAccessor {
    @Accessor("field_147678_c")
    ISound riftflux$getCurrentMusic();

    @Accessor("field_147678_c")
    void riftflux$setCurrentMusic(ISound sound);

    @Accessor("field_147676_d")
    int riftflux$getTimeUntilNextMusic();

    @Accessor("field_147676_d")
    void riftflux$setTimeUntilNextMusic(int ticks);
}
