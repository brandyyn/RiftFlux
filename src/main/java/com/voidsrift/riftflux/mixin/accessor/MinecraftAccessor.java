package com.voidsrift.riftflux.mixin.accessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MusicTicker;
import net.minecraft.util.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    @Accessor("timer")
    Timer riftflux$getTimer();

    @Accessor("mcMusicTicker")
    MusicTicker riftflux$getMusicTicker();
}
