package com.voidsrift.riftflux.invasion.wyrm;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

@SideOnly(value=Side.CLIENT)
public class WyrmBossMusicSound
extends MovingSound {
    public final Entity entity;
    private final float targetVolume;
    private static final float FADE_STEP = 0.02f;
    private boolean fadingOut = false;

    public WyrmBossMusicSound(Entity entity, ResourceLocation sound, float volume, float pitch) {
        super(sound);
        this.entity = entity;
        this.field_147666_i = ISound.AttenuationType.NONE;
        this.targetVolume = volume;
        this.volume = 0.1f;
        this.field_147663_c = pitch;
    }

    @Override
    public void update() {
        if ((this.entity == null || this.entity.isDead) && !this.fadingOut) {
            this.fadingOut = true;
        }
        if (this.fadingOut) {
            this.volume -= 0.02f;
            if (this.volume <= 0.0f) {
                this.volume = 0.0f;
                this.donePlaying = true;
            }
            return;
        }
        if (this.volume < this.targetVolume) {
            this.volume = Math.min(this.volume + 0.02f, this.targetVolume);
        }
        this.xPosF = (float)this.entity.posX;
        this.yPosF = (float)this.entity.posY;
        this.zPosF = (float)this.entity.posZ;
    }

    public void beginFadeOut() {
        this.fadingOut = true;
    }

    public void stop() {
        this.donePlaying = true;
    }

    @Override
    public boolean isDonePlaying() {
        return this.donePlaying;
    }
}
