package com.voidsrift.riftflux.deepresonance.client;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.generator.TileGeneratorController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.ResourceLocation;

/** Engine start, loop and shut-down sounds for one generator controller, switched on phase changes. */
public final class ControllerSounds {
    private static final ResourceLocation START = new ResourceLocation("riftflux", "deepresonance.engine_start");
    private static final ResourceLocation LOOP = new ResourceLocation("riftflux", "deepresonance.engine_loop");
    private static final ResourceLocation STOP = new ResourceLocation("riftflux", "deepresonance.engine_shutdown");

    private final TileGeneratorController controller;
    private int playingPhase = TileGeneratorController.IDLE;
    private EngineSound sound;

    public ControllerSounds(TileGeneratorController controller) {
        this.controller = controller;
    }

    public void update(int phase) {
        if (phase == playingPhase && (sound == null || !sound.isDonePlaying())) {
            return;
        }
        stopAll();
        playingPhase = phase;
        ResourceLocation id = phase == TileGeneratorController.STARTING ? START
                : phase == TileGeneratorController.RUNNING ? LOOP : phase == TileGeneratorController.STOPPING ? STOP : null;
        if (id != null) {
            sound = new EngineSound(id, controller, phase == TileGeneratorController.RUNNING);
            Minecraft.getMinecraft().getSoundHandler().playSound(sound);
        }
    }

    public void stopAll() {
        if (sound != null) {
            Minecraft.getMinecraft().getSoundHandler().stopSound(sound);
            sound = null;
        }
    }

    private static final class EngineSound extends MovingSound {
        private final TileGeneratorController controller;
        private final boolean loop;
        private float fade = 1.0F;

        EngineSound(ResourceLocation id, TileGeneratorController controller, boolean loop) {
            super(id);
            this.controller = controller;
            this.loop = loop;
            this.xPosF = controller.xCoord + 0.5F;
            this.yPosF = controller.yCoord + 0.5F;
            this.zPosF = controller.zCoord + 0.5F;
            this.repeat = true;
            this.field_147665_h = 0;
            this.volume = DeepResonanceConfig.generatorVolume;
            this.field_147666_i = AttenuationType.LINEAR;
        }

        @Override
        public void update() {
            if (controller.isInvalid()) {
                donePlaying = true;
                return;
            }
            if (loop && fade > DeepResonanceConfig.loopVolumeFactor) {
                fade -= 0.01F;
            }
            volume = DeepResonanceConfig.generatorVolume * fade;
        }
    }
}
